Pod::Spec.new do |s|
    s.name         = 'MaestraCommon'
    s.version      = '3.0.0'
    s.summary      = 'Maestra KMP Common framework (Local)'
    s.homepage     = 'https://github.com/maestra-io/kmp-common-sdk'
    s.author       = { "Maestra" => "support@maestra.io" }
    s.license      = { :type => "Proprietary", :file => "LICENSE" }
    
    s.source       = { :git => 'https://github.com/maestra-io/kmp-common-sdk.git', :tag => s.version.to_s }
    
    s.prepare_command = <<-CMD
        chmod +x gradlew
        ./gradlew assembleMaestraCommonReleaseXCFramework
    CMD
    
    s.platform     = :ios, '12.0'
    s.vendored_frameworks = 'maestra-common/build/XCFrameworks/release/MaestraCommon.xcframework'
  end