package com.mayad7474.android.logger

import android.util.Log
import com.mayad7474.core.logger.ILogger
import javax.inject.Inject

class AndroidLogger @Inject constructor(): ILogger {
    override fun d(tag: String, message: String) {
        Log.d(tag, message)
    }

    override fun i(tag: String, message: String) {
        Log.i(tag, message)
    }

    override fun w(tag: String, message: String, throwable: Throwable?) {
        Log.w(tag, message, throwable)
    }

    override fun e(tag: String, message: String, throwable: Throwable?) {
        Log.e(tag, message, throwable)
    }
}