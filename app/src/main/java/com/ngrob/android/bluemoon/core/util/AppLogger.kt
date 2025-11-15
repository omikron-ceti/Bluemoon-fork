package com.ngrob.android.bluemoon.core.util

interface AppLogger {
	/**
	 * Send a `DEBUG` log message.
	 */
	fun d(tag: String, message: String)

	/**
	 * Send a `ERROR` log message and log the exception.
	 */
	fun e(tag: String, message: String, error: Throwable? = null)

	/**
	 * Send a `WARN` log message.
	 */
	fun w(tag: String, message: String)
}
