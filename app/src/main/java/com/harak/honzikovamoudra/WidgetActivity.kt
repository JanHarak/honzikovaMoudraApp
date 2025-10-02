package com.harak.honzikovamoudra

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Color
import android.util.Log
import android.widget.RemoteViews
import androidx.core.app.NotificationCompat
import com.harak.honzikovamoudra.Common.Common
import com.harak.honzikovamoudra.Model.Moudro
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

/**
 * Implementation of App Widget functionality.
 */


class WidgetActivity : AppWidgetProvider() {



    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray

    ) {

        // There may be multiple widgets active, so update all of them
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }


    }

    override fun onReceive(context: Context?, intent: Intent?) {
        super.onReceive(context, intent)
    }


    override fun onEnabled(context: Context) {

        // Enter relevant functionality for when the first widget is created

    }

    override fun onDisabled(context: Context) {
        // Enter relevant functionality for when the last widget is disabled
        val sharedPreferences = context.getSharedPreferences("MyPreferences", Context.MODE_PRIVATE)
        val editor = sharedPreferences.edit()
        editor.putString("dailyMoudro", null)
        editor.putString("dailyId", null)
        editor.apply()
    }
}

private fun isNightMode(context: Context): Boolean {
    val currentNightMode = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
    return currentNightMode == Configuration.UI_MODE_NIGHT_YES
}

internal fun updateAppWidget(
    context: Context,
    appWidgetManager: AppWidgetManager,
    appWidgetId: Int
) {


//    val isNightMode = isNightMode(context)
//    val colorPrimary = if (isNightMode) {
//        ContextCompat.getColor(context, R.color.textColorNight)
//    } else {
//        ContextCompat.getColor(context, R.color.textColorDay)
//    }
//    val views = RemoteViews(context.packageName, R.layout.widget_activity)
//    views.setTextColor(R.id.appwidget_text, colorPrimary)
//    views.setTextColor(R.id.appwidget_textHeader, colorPrimary)

    val views = RemoteViews(context.packageName, R.layout.widget_activity)

    appWidgetManager.updateAppWidget(appWidgetId, views)
    loadData(views,appWidgetManager,appWidgetId,context)

    val intent = Intent(context, MainActivity::class.java)
    val pendingIntent = PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_IMMUTABLE)
    views.setOnClickPendingIntent(R.id.appwidget_text, pendingIntent)
    views.setOnClickPendingIntent(R.id.appwidget_textHeader, pendingIntent)

    }

fun createNotification(moudro: String?, context: Context) {
    val intent = Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
    }
    val pendingIntent: PendingIntent = PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_IMMUTABLE)

    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
        val channelId = "your_channel_id"
        val channel = NotificationChannel(
            channelId,
            "Channel Name",
            NotificationManager.IMPORTANCE_HIGH
        )
        channel.lightColor = Color.BLUE
        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.createNotificationChannel(channel)
    }

    // Vytvoření notifikace
    val notificationBuilder = NotificationCompat.Builder(context, "your_channel_id")
        .setSmallIcon(R.mipmap.app_icon)
        .setContentTitle("Honzíkovo moudro pro dnešní den")
        .setContentText(moudro)
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setContentIntent(pendingIntent)
        .setAutoCancel(true)

    // Získání instance NotificationManager
    val notificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    // Zobrazení notifikace
    notificationManager.notify(0, notificationBuilder.build())

}

fun saveMoudro(id: String?, moudro: String?, context: Context) {
    val sharedPreferences = context.getSharedPreferences("MyPreferences", Context.MODE_PRIVATE)
    val editor = sharedPreferences.edit()
    editor.putString("dailyMoudro", moudro)
    editor.putString("dailyId", id)
    println("moudro ze saves" + moudro)
    editor.apply()
}




fun loadData(
    views: RemoteViews,
    appWidgetManager: AppWidgetManager,
    appWidgetId: Int,
    context: Context
) {
    CoroutineScope(Dispatchers.IO).launch {
        try {
            val apiService = Common.retrofitService
            apiService.getRandomData(Common.API_KEY).enqueue(object : Callback<Moudro> {
                override fun onResponse(call: Call<Moudro>, response: Response<Moudro>) {
                    if (response.isSuccessful) {
                        val detail: Moudro? = response.body()
                        if (detail != null) {

                            val moudro = detail.MOUDRO
                            val id = detail.ID
                            views.setTextViewText(R.id.appwidget_text, detail.MOUDRO)
                            appWidgetManager.updateAppWidget(appWidgetId, views)
                            createNotification(moudro, context)
                            saveMoudro(id,moudro, context)
                        }
                    } else {
                        // Handle unsuccessful response
                    }

                }

                override fun onFailure(call: Call<Moudro>, t: Throwable) {
                    Log.e(ContentValues.TAG, "onResponse: " + t.message)
                }
            })
        } catch (e: Exception) {
            // Handle error
            withContext(Dispatchers.Main) {
                views.setTextViewText(R.id.appwidget_text, "Error fetching data")
                appWidgetManager.updateAppWidget(appWidgetId, views)
            }
        }

}
}


