package com.teoryul.levro.util

import com.teoryul.levro.BuildConfig

object AppUtils {

    fun isRelease(): Boolean = BuildConfig.BUILD_TYPE == "release"
}