"""Bazel entry points for the project's existing local toolchain."""

def _mode(ctx):
    name = ctx.attr.mode or ctx.label.name
    if not name.replace("_", "").replace("-", "").isalnum():
        fail("Invalid build mode: " + name)
    return name

def _build(ctx):
    products = ctx.actions.declare_directory(ctx.label.name + ".products")
    ctx.actions.run(
        mnemonic = "JobsBuild",
        progress_message = "Building %s" % ctx.label,
        executable = "/usr/bin/env",
        arguments = ["ruby", ctx.file._driver.path, "build", _mode(ctx), products.path],
        inputs = depset([ctx.file._driver, ctx.file._project] + ctx.files.srcs),
        outputs = [products],
        use_default_shell_env = True,
        env = {"LANG": "en_US.UTF-8", "LC_ALL": "en_US.UTF-8"},
        # The workspace, installed dependencies and SDK caches are local mutable state.
        execution_requirements = {"local": "1", "no-cache": "1"},
    )
    return [DefaultInfo(files = depset([products]))]

def _command(ctx):
    script = ctx.actions.declare_file(ctx.label.name + ".sh")
    ctx.actions.write(
        output = script,
        content = """#!/bin/sh
set -eu
cd "$BUILD_WORKSPACE_DIRECTORY"
exec ruby Bazel/driver.rb command %s "$@"
""" % _mode(ctx),
        is_executable = True,
    )
    return [DefaultInfo(executable = script)]

def _test(ctx):
    script = ctx.actions.declare_file(ctx.label.name + ".sh")
    ctx.actions.write(
        output = script,
        content = """#!/bin/sh
set -eu
exec ruby "$TEST_SRCDIR/$TEST_WORKSPACE/Bazel/driver.rb" command %s "$@"
""" % _mode(ctx),
        is_executable = True,
    )
    return [DefaultInfo(
        executable = script,
        runfiles = ctx.runfiles(files = [ctx.file._driver, ctx.file._project] + ctx.files.srcs),
    )]

_attrs = {
    "mode": attr.string(),
    "srcs": attr.label_list(allow_files = True),
    "_driver": attr.label(default = "//:Bazel/driver.rb", allow_single_file = True),
    "_project": attr.label(default = "//:Bazel/project.rb", allow_single_file = True),
}

jobs_build = rule(implementation = _build, attrs = _attrs)
jobs_command = rule(implementation = _command, executable = True, attrs = {"mode": attr.string()})
_local_test = rule(implementation = _test, test = True, attrs = _attrs)

def jobs_test(name, mode = "verify", tags = [], **kwargs):
    """Run the real project checks without sandboxing or reusing a previous result."""
    _local_test(
        name = name,
        mode = mode,
        tags = tags + ["local", "no-cache"],
        **kwargs
    )
