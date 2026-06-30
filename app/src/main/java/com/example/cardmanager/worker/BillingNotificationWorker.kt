package com.example.cardmanager.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.hilt.work.HiltWorker
import androidx.work.*
import com.example.cardmanager.data.local.dao.CreditCardDao
import com.example.cardmanager.util.DateCalculator
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit

@HiltWorker
class BillingNotificationWorker @AssistedInject constructor(
    @Assisted private val ctx: Context,
    @Assisted params: WorkerParameters,
    private val cardDao: CreditCardDao
) : CoroutineWorker(ctx, params) {

    companion object {
        const val CHANNEL_ID = "billing_alerts"
        const val WORK_NAME  = "billing_daily_check"

        fun schedule(wm: WorkManager) {
            val req = PeriodicWorkRequestBuilder<BillingNotificationWorker>(1, TimeUnit.DAYS)
                .setConstraints(Constraints.Builder().setRequiresBatteryNotLow(true).build())
                .build()
            wm.enqueueUniquePeriodicWork(WORK_NAME, ExistingPeriodicWorkPolicy.KEEP, req)
        }
    }

    override suspend fun doWork(): Result {
        createChannel()
        val cards = cardDao.getAllCards().first()
        var notifId = 1000

        cards.forEach { card ->
            val info = DateCalculator.calculate(card.statementDay, card.gracePeriodDays)
            if (info.daysUntilStatement == 1) {
                notify(notifId++,
                    "Sắp chốt sao kê: ${card.bankName}",
                    "Ngày mai (${info.statementDate}) là ngày chốt sao kê. " +
                    "Đã dùng: ${card.currentUsedAmount / 1_000}k"
                )
            }
            if (info.daysUntilDue == 3) {
                notify(notifId++,
                    "Sắp đến hạn thanh toán: ${card.bankName}",
                    "Còn 3 ngày đến hạn thanh toán (${info.dueDate}). Nhớ thanh toán để tránh lãi!"
                )
            }
            if (info.daysUntilDue == 1) {
                notify(notifId++,
                    "NGÀY MAI đến hạn TT: ${card.bankName}",
                    "Ngày mai (${info.dueDate}) là hạn thanh toán. Hãy thanh toán ngay hôm nay!"
                )
            }
            if (info.daysUntilDue == 0) {
                notify(notifId++,
                    "HÔM NAY đến hạn TT: ${card.bankName}",
                    "Hôm nay (${info.dueDate}) là hạn cuối thanh toán thẻ ${card.bankName}!"
                )
            }
        }
        return Result.success()
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val ch = NotificationChannel(
                CHANNEL_ID, "Nhắc thẻ tín dụng", NotificationManager.IMPORTANCE_HIGH
            ).apply { description = "Nhắc ngày sao kê và đến hạn thanh toán" }
            ctx.getSystemService(NotificationManager::class.java).createNotificationChannel(ch)
        }
    }

    private fun notify(id: Int, title: String, body: String) {
        val notif = NotificationCompat.Builder(ctx, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()
        ctx.getSystemService(NotificationManager::class.java).notify(id, notif)
    }
}
