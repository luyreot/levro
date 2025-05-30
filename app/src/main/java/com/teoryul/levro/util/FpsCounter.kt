package com.teoryul.levro.util

class FpsCounter {

    private var lastTimestampSec: Long = System.currentTimeMillis() / 1000
    private var framesThisSecond = 0
    private var fps = 0

    fun countFps() {
        val currentTimestampSec = System.currentTimeMillis() / 1000
        if (currentTimestampSec == lastTimestampSec) {
            framesThisSecond++
        } else {
            fps = framesThisSecond
            framesThisSecond = 1
            lastTimestampSec = currentTimestampSec

            println(">>> fps > $fps")
        }
    }
}