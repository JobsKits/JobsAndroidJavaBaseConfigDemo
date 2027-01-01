# Gradle owns the Android plugin, SDK selection, dependency graph and incremental outputs.
module JobsProject
  APP = 'app/build/outputs/apk/debug/app-debug.apk'
  EXAMPLE = 'JobsByGradle/Example/consumer/build/outputs/apk/debug/consumer-debug.apk'

  def self.gradle(tasks, args, workers: 3)
    options = ['--console=plain', "--max-workers=#{workers}"]
    options << '--no-daemon' if ENV['CI'] == 'true'
    return if system('./gradlew', *tasks, *options, *args)

    status = $?
    exit(status.exitstatus || 128 + status.termsig)
  end

  def self.export(path, output)
    abort "Missing Android archive: #{path}" unless File.file?(path) && File.size?(path)
    abort "Invalid Android archive: #{path}" unless system('unzip', '-tqq', path)
    entries = IO.popen(['unzip', '-Z1', path], &:read).lines.map(&:chomp)
    required = ['AndroidManifest.xml', path.end_with?('.aar') ? 'classes.jar' : 'classes.dex']
    required << 'assets/catalog.json' if path == APP
    abort "Incomplete Android archive: #{path}" unless $?.success? && (required - entries).empty?
    FileUtils.cp(path, output) if output
  end

  def self.run(mode, output, args)
    libraries = Dir.glob('JobsByGradle/Jobs*/build.gradle').map { |path| File.basename(File.dirname(path)) }.sort
    abort 'No Gradle libraries found' if libraries.empty?
    case mode
    when 'prepare'
      return gradle(%w[:app:verifyDemoInputs verifyJobsSources], args)
    when 'example'
      gradle(%w[-p JobsByGradle/Example :consumer:assembleDebug], args, workers: 2)
      return export(EXAMPLE, output)
    when 'verify'
      gradle(%w[:app:verifyDemoInputs verifyJobsByGradle], args)
      export(APP, output)
    when 'assemble'
      tasks = %w[verifyJobsSources :app:assembleDebug]
      gradle(tasks + libraries.map { |name| ":#{name}:assembleDebug" }, args)
      export(APP, output)
    else
      abort "Unknown Android library: #{mode}" unless libraries.include?(mode)
      gradle([":#{mode}:assembleDebug"], args)
      libraries = [mode]
    end
    libraries.each do |name|
      export("JobsByGradle/#{name}/build/outputs/aar/#{name}-debug.aar", output)
    end
  end
end
