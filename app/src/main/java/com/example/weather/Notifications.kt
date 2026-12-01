package com.example.weather

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import java.util.Calendar
import java.util.concurrent.TimeUnit

// LAB 10: the daily reminder. A LOCAL notification: our app asks the phone
// "run this every day at 8:00", and from then on the phone does it by itself,
// even with the app closed. No server involved (that would be a PUSH notification).

private const val CHANNEL = "daily-reminder"
private const val DAILY = "daily-reminder" // the name of the work: the same one replaces or cancels it

// Shows one notification, now. The texts come from strings.xml: in the phone's language.
fun showNotification(context: Context, text: String) {
    // Android 8 (API 26) and later: every notification belongs to a channel, which the user can turn off
    // in the phone's settings ("Daily reminder"). Older phones have no channels: there this code must not run.
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val channel = NotificationChannel(CHANNEL, context.getString(R.string.daily_reminder), NotificationManager.IMPORTANCE_DEFAULT)
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }
    // Android 13 (API 33) and later: without the user's permission, nothing is shown
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
    ) {
        return
    }
    // a tap on the notification opens our activity. PendingIntent: an action the system runs for us, later
    val open = PendingIntent.getActivity(context, 0, Intent(context, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE)
    val notification = NotificationCompat.Builder(context, CHANNEL)
        .setSmallIcon(R.drawable.ic_notification) // the small white icon in the status bar
        .setContentTitle(context.getString(R.string.reminder_title))
        .setContentText(text)
        .setContentIntent(open)
        .setAutoCancel(true) // tapped: it goes away
        .build()
    NotificationManagerCompat.from(context).notify(1, notification)
}

// The work that runs every morning. WorkManager creates it and calls doWork, even if the app is closed
// (it starts the app's process without opening a screen).
class ReminderWorker(context: Context, params: WorkerParameters) : Worker(context, params) {
    override fun doWork(): Result {
        showNotification(applicationContext, applicationContext.getString(R.string.reminder_body))
        return Result.success()
    }
}

// Turns the reminder on: the work every 24 hours, the first time at the next 8:00.
fun turnOnReminder(context: Context) {
    val next = Calendar.getInstance() // now
    next.set(Calendar.HOUR_OF_DAY, 8)
    next.set(Calendar.MINUTE, 0)
    next.set(Calendar.SECOND, 0)
    if (next.timeInMillis < System.currentTimeMillis()) next.add(Calendar.DAY_OF_MONTH, 1) // 8:00 is gone: tomorrow
    val request = PeriodicWorkRequestBuilder<ReminderWorker>(1, TimeUnit.DAYS)
        .setInitialDelay(next.timeInMillis - System.currentTimeMillis(), TimeUnit.MILLISECONDS)
        .build()
    // unique: turning it on twice keeps ONE reminder (UPDATE: the new request replaces the old one)
    WorkManager.getInstance(context).enqueueUniquePeriodicWork(DAILY, ExistingPeriodicWorkPolicy.UPDATE, request)
    // and one right now, to confirm. It also shows that notifications work
    showNotification(context, context.getString(R.string.reminder_confirm))
}

fun turnOffReminder(context: Context) {
    WorkManager.getInstance(context).cancelUniqueWork(DAILY)
}
