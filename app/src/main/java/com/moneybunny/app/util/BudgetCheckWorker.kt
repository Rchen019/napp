package com.moneybunny.app.util

import android.app.NotificationManager
import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.work.*
import com.moneybunny.app.MoneyBunnyApp
import com.moneybunny.app.R
import kotlinx.coroutines.flow.firstOrNull
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.concurrent.TimeUnit

class BudgetCheckWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val app  = applicationContext as MoneyBunnyApp
        val repo = app.repository
        val ym   = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM"))

        // Collect the first emission of the ledgers Flow inside this coroutine
        val ledgers = repo.allLedgers.firstOrNull() ?: return Result.success()

        for (ledger in ledgers) {
            val (spent, budget) = repo.budgetStatus(ledger.id, ym)
            if (budget != null && budget.amount > 0) {
                val pct = (spent / budget.amount * 100).toInt()
                when {
                    pct >= 100 ->
                        notify(
                            ledger.name,
                            "⚠️ 已超出本月预算！已花 ¥%.2f，预算 ¥%.2f".format(spent, budget.amount),
                            ledger.id.toInt()
                        )
                    pct >= budget.alertPercent ->
                        notify(
                            ledger.name,
                            "📊 已用 $pct% 预算（¥%.2f / ¥%.2f）".format(spent, budget.amount),
                            ledger.id.toInt()
                        )
                }
            }
        }
        return Result.success()
    }

    private fun notify(ledgerName: String, message: String, notifId: Int) {
        val nm = applicationContext.getSystemService(NotificationManager::class.java)
        val notif = NotificationCompat.Builder(applicationContext, MoneyBunnyApp.BUDGET_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("🐰 $ledgerName 预算提醒")
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setAutoCancel(true)
            .build()
        nm.notify(notifId, notif)
    }

    companion object {
        const val WORK_NAME = "budget_daily_check"

        fun schedule(context: Context) {
            val request = PeriodicWorkRequestBuilder<BudgetCheckWorker>(1, TimeUnit.DAYS)
                .setInitialDelay(calculateInitialDelay(), TimeUnit.MILLISECONDS)
                .setConstraints(
                    Constraints.Builder()
                        .setRequiresBatteryNotLow(true)
                        .build()
                )
                .build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }

        private fun calculateInitialDelay(): Long {
            val now  = java.time.LocalDateTime.now()
            var next = now.withHour(9).withMinute(0).withSecond(0).withNano(0)
            if (now >= next) next = next.plusDays(1)
            return java.time.Duration.between(now, next).toMillis()
        }
    }
}
