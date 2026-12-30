package com.personal.neowidget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.widget.RemoteViews

class NeoWidgetProvider : AppWidgetProvider() {

    private val tasks = arrayOf(
        "Morning Yoga",
        "Study / Prep",
        "Cycling"
    )
    private val viewIds = intArrayOf(R.id.task_1, R.id.task_2, R.id.task_3)

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == "com.personal.neowidget.TOGGLE_TASK") {
            val index = intent.getIntExtra("task_index", -1)
            if (index in tasks.indices) {
                val prefs = context.getSharedPreferences("neo_widget_prefs", Context.MODE_PRIVATE)
                val key = "done_$index"
                val current = prefs.getBoolean(key, false)
                prefs.edit().putBoolean(key, !current).apply()

                val mgr = AppWidgetManager.getInstance(context)
                val ids = mgr.getAppWidgetIds(ComponentName(context, NeoWidgetProvider::class.java))
                for (id in ids) {
                    updateWidget(context, mgr, id)
                }
            }
        }
    }

    private fun updateWidget(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int
    ) {
        val views = RemoteViews(context.packageName, R.layout.widget_layout)
        val prefs = context.getSharedPreferences("neo_widget_prefs", Context.MODE_PRIVATE)

        for (i in tasks.indices) {
            val isDone = prefs.getBoolean("done_$i", false)
            val label = if (isDone) "☑ ${tasks[i]}" else "☐ ${tasks[i]}"
            views.setTextViewText(viewIds[i], label)
            views.setInt(
                viewIds[i],
                "setBackgroundColor",
                if (isDone) Color.parseColor("#B8F2C8") else Color.parseColor("#FFFFFF")
            )

            val toggleIntent = Intent(context, NeoWidgetProvider::class.java).apply {
                action = "com.personal.neowidget.TOGGLE_TASK"
                putExtra("task_index", i)
            }
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                i,
                toggleIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(viewIds[i], pendingIntent)
        }

        appWidgetManager.updateAppWidget(appWidgetId, views)
    }
}
