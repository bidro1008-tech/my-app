package com.badro.hayatiai.util

import android.content.Context
import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics

fun logRoutineAdded(context: Context, title: String) {
    val analytics = FirebaseAnalytics.getInstance(context)
    val bundle = Bundle().apply {
        putString("title", title)
        putLong("time", System.currentTimeMillis())
    }
    analytics.logEvent("routine_added", bundle)
}
