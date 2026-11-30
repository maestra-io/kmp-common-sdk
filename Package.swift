// swift-tools-version: 5.6
// The swift-tools-version declares the minimum version of Swift
// required to build this package.
import PackageDescription

let package = Package(
    name: "MaestraCommon",
    platforms: [.iOS(.v12)],
    products: [
        .library(
            name: "MaestraCommon",
            targets: ["MaestraCommon"]
        ),
    ],
    dependencies: [],
    targets: [
        .binaryTarget(
            name: "MaestraCommon",
            path: "maestra-common/build/XCFrameworks/release/MaestraCommon.xcframework"
        )
    ]
)