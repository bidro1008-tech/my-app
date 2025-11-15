package com.badro.hayatiai.widget

import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import android.widget.RemoteViewsService
import com.badro.hayatiai.R
import com.badro.hayatiai.data.DailyRoutineData

class RoutineRemoteViewsFactory(private val context: Context) : RemoteViewsService.RemoteViewsFactory {

    private var items = listOf<com.badro.hayatiai.data.RoutineItem>()

    override fun onCreate() {
        // تنفذ مرة واحدة عند إنشاء الويجت
    }

    override fun onDataSetChanged() {
        // هنا يتم جلب الأنشطة اليومية
        items = DailyRoutineData.getTodayRoutines()
    }

    override fun onDestroy() {
        items = emptyList()
    }

    override fun getCount(): Int = items.size

    override fun getViewAt(position: Int): RemoteViews {
        val item = items[position]
        val rv = RemoteViews(context.packageName, R.layout.widget_item)
        val timeText = String.format("%02d:%02d", item.timeHour, item.timeMinute)
        rv.setTextViewText(R.id.item_time, timeText)
        rv.setTextViewText(R.id.item_title, item.title)

        val fillIn = Intent().apply {
            putExtra("title", item.title)
        }
        rv.setOnClickFillInIntent(R.id.item_title, fillIn)
        return rv
    }

    override fun getLoadingView(): RemoteViews? = null
    override fun getViewTypeCount(): Int = 1
    override fun getItemId(position: Int): Long = position.toLong()
    override fun hasStableIds(): Boolean = true
}
