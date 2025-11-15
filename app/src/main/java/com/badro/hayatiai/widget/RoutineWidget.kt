package com.badro.hayatiai.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.RemoteViews
import androidx.core.net.toUri
import com.badro.hayatiai.MainActivity
import com.badro.hayatiai.R

class RoutineWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (widgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, widgetId)
        }
    }

    companion object {
        fun updateAppWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
            val views = RemoteViews(context.packageName, R.layout.routine_widget)

            // ربط الخدمة بالقائمة
            val svcIntent = Intent(context, RoutineWidgetService::class.java).apply {
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
                data = toUri(Intent.URI_INTENT_SCHEME).toUri()
            }

            @Suppress("DEPRECATION")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                // Android 12 (API 31) وما فوق
                views.setRemoteAdapter(appWidgetId, R.id.routine_list, svcIntent)
            } else {
                // الإصدارات الأقدم
                @Suppress("DEPRECATION")
                views.setRemoteAdapter(R.id.routine_list, svcIntent)
            }

            views.setEmptyView(R.id.routine_list, R.id.widget_empty)

            // عند الضغط على عنصر في الويجت
            val clickIntent = Intent(context, RoutineWidget::class.java).apply {
                action = "com.badro.hayatiai.ACTION_ITEM_CLICK"
            }

            val pendingTemplate = PendingIntent.getBroadcast(
                context,
                0,
                clickIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            views.setPendingIntentTemplate(R.id.routine_list, pendingTemplate)
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == "com.badro.hayatiai.ACTION_ITEM_CLICK") {
            val title = intent.getStringExtra("title") ?: return
            val openIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
                putExtra("open_title", title)
            }
            context.startActivity(openIntent)
        }
    }
}
