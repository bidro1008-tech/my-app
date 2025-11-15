package com.badro.hayatiai.util

import com.google.firebase.crashlytics.FirebaseCrashlytics

fun sendNonFatalTestException() {
    val crashlytics = FirebaseCrashlytics.getInstance()
    crashlytics.log("Non-fatal test at ${System.currentTimeMillis()}")
    crashlytics.recordException(Exception("Non-fatal test from Hayatiai"))
}
