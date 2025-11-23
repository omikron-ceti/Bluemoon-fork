package com.ngrob.android.bluemoon.core.notifications

import android.content.Context
import com.ngrob.android.bluemoon.R

enum class NotificationType(val contentTitleStringRes: Int, val contentDescriptionStringRes: Int) {

    DAILY_REMINDER(
        R.string.log_your_symptoms,
        R.string.don_t_forget_to_track_your_symptoms_for_today
    ),
    PILL_REMINDER(R.string.pill_reminder, R.string.remember_to_take_your_pill),
    UPCOMING_PERIOD_REMINDER(
        R.string.period_is_coming,
        R.string.your_period_is_likely_to_start_in_the_upcoming_days
    );
//  PERIOD_START_REMINDER("Did your period start?", "Don't forget to log the latest begin of your period"),
//  PERIOD_END_REMINDER("Did your period end?", "Don't forget to log the end of your period"),

    fun getTitle(context: Context): String {
        return context.getString(contentTitleStringRes)
    }

    fun getDescription(context: Context): String {
        return context.getString(contentDescriptionStringRes)
    }


}

interface Notifier {
    fun postNotification(notificationType: NotificationType)
}