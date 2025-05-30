package com.teoryul.vevroiline.util

import com.teoryul.vevroiline.BuildConfig

object AppUtils {

    fun isRelease(): Boolean = BuildConfig.BUILD_TYPE == "release"
}