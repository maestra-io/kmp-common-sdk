#!/usr/bin/env bash
set -euo pipefail

rm -rf maestra-common/build/XCFrameworks/
./gradlew assembleMaestraCommonReleaseXCFramework

cd maestra-common/build/XCFrameworks/release/

zip -r MaestraCommon.xcframework.zip MaestraCommon.xcframework/

swift package compute-checksum MaestraCommon.xcframework.zip