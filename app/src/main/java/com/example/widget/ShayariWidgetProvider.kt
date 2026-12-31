package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.ShayariCategory
import com.example.data.ShayariDatabase
import com.example.data.ShayariRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ShayariWidgetProvider : AppWidgetProvider() {

    companion object {
        const val ACTION_NEXT_SHAYARI = "com.example.ACTION_NEXT_SHAYARI"

        fun updateAllWidgets(context: Context) {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val componentName = ComponentName(context, ShayariWidgetProvider::class.java)
            val ids = appWidgetManager.getAppWidgetIds(componentName)
            if (ids.isNotEmpty()) {
                val intent = Intent(context, ShayariWidgetProvider::class.java).apply {
                    action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
                }
                context.sendBroadcast(intent)
            }
        }

        private suspend fun buildWidgetViews(context: Context): RemoteViews {
            val repo = ShayariRepository(ShayariDatabase.getInstance(context).shayariDao(), context.applicationContext)
            repo.ensureSeeded()
            val shayari = repo.getRandomShayari()

            val views = RemoteViews(context.packageName, R.layout.widget_shayari)
            if (shayari != null) {
                val cat = ShayariCategory.fromId(shayari.categoryId)
                views.setTextViewText(R.id.widget_category, cat.title.uppercase())
                views.setTextViewText(R.id.widget_shayari_text, shayari.text)
                views.setTextViewText(R.id.widget_author, "— ${shayari.author}")
            }

            // Clicking widget opens app
            val openAppIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra("extra_shayari_id", shayari?.id ?: -1)
            }
            val openPending = PendingIntent.getActivity(
                context,
                4001,
                openAppIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, openPending)

            // Clicking Next Shayari refreshes with a new random shayari offline
            val nextIntent = Intent(context, ShayariWidgetProvider::class.java).apply {
                action = ACTION_NEXT_SHAYARI
            }
            val nextPending = PendingIntent.getBroadcast(
                context,
                4002,
                nextIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_next_btn, nextPending)
            return views
        }
    }

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                for (id in appWidgetIds) {
                    val views = buildWidgetViews(context)
                    appWidgetManager.updateAppWidget(id, views)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_NEXT_SHAYARI) {
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val manager = AppWidgetManager.getInstance(context)
                    val ids = manager.getAppWidgetIds(
                        ComponentName(context, ShayariWidgetProvider::class.java)
                    )
                    val views = buildWidgetViews(context)
                    for (id in ids) {
                        manager.updateAppWidget(id, views)
                    }
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }
}
