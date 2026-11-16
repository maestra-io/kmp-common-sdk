package io.maestra.common

import io.maestra.mobile_sdk.abtests.CustomerAbMixer

public object MaestraCommon {

    public const val VERSION: Long = 1
    public const val VERSION_NAME: String = BuildConfig.VERSION_NAME

    @Suppress("unused")
    private fun check() {
        CustomerAbMixer.impl()
    }
}

internal enum class MaestraCommonPlatform {
    ANDROID,
    IOS,
    UNKNOWN
}

internal expect fun getPlatform(): MaestraCommonPlatform
