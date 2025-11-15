package com.badro.hayatiai.widget

import android.content.Intent
import android.widget.RemoteViewsService

class RoutineWidgetService : RemoteViewsService() {
    override fun onGetViewFactory(intent: Intent) =
        RoutineRemoteViewsFactory(applicationContext)
}
