require 'json'

package = JSON.parse(File.read(File.join(__dir__, 'package.json')))

Pod::Spec.new do |s|
  s.name           = 'react-native-m3ekit'
  s.module_name    = 'ReactNativeM3EKit'
  s.version        = package['version']
  s.summary        = package['description']
  s.license        = package['license']
  s.author         = package['author']
  s.homepage       = package['homepage']
  s.platforms      = { :ios => '16.4' }
  s.swift_version  = '5.9'
  s.source         = { :git => package['repository']['url'].sub(/^git\+/, ''), :tag => s.version.to_s }
  s.source_files   = 'ios/**/*.{h,m,mm,swift}'
  s.pod_target_xcconfig = { 'DEFINES_MODULE' => 'YES' }

  # React Native + Fabric dependencies (codegen, React-Core, ...).
  install_modules_dependencies(s)
end
