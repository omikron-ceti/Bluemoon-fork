package com.ngrob.android.bluemoon.core.util

import android.util.Log

class BluemoonAppLogger : AppLogger {
	override fun d(tag: String, message: String) {
		Log.d(tag, message)
	}

	override fun e(tag: String, message: String, error: Throwable?) {
		Log.e(tag, message, error)
	}

	override fun w(tag: String, message: String) {
		Log.w(tag, message)
	}
}
