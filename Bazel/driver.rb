# Bazel executes local actions from its execroot. Resolve the checkout via the source file.
require 'fileutils'
require 'json'
require_relative 'project'

root = File.realpath('..', __dir__)
kind = ARGV.shift
mode = ARGV.shift
abort 'Expected a build or workspace command' unless %w[build command].include?(kind) && mode
output = File.expand_path(ARGV.fetch(0)) if kind == 'build'
ARGV.shift if output
Dir.chdir(root)
# A build and a test can touch the same workspace and its generated files.
File.open(File.join(__dir__, 'project.rb')) do |handle|
  abort 'Cannot lock build workspace' unless handle.flock(File::LOCK_EX)
  FileUtils.mkdir_p(output) if output
  JobsProject.run(mode, output, ARGV)
  abort "No products for #{mode}" if output && Dir.empty?(output)
end
