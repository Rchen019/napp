package com.moneybunny.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import com.moneybunny.app.data.database.AppDatabase
import com.moneybunny.app.data.repository.AppRepository

class MoneyBunnyApp : Application() {

    val database by lazy { AppDatabase.getInstance(this) }

    val repository by lazy {
        AppRepository(
            database.ledgerDao(),
            database.recordDao(),
            database.budgetDao(),
            database.customCategoryDao()
        )
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            BUDGET_CHANNEL_ID,
            "预算提醒",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply { description = "当支出接近或超过预算时通知你" }
        getSystemService(NotificationManager::class.java)
            .createNotificationChannel(channel)
    }

    companion object {
        const val BUDGET_CHANNEL_ID = "budget_alert"
    }
}
