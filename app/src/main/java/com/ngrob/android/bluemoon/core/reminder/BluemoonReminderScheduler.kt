package com.ngrob.android.bluemoon.core.reminder

import com.ngrob.android.bluemoon.core.model.UserData
import java.time.LocalDate

interface BluemoonReminderScheduler {
    fun scheduleUpcomingPeriodReminder(userData: UserData, bleedings: List<LocalDate>)
    fun scheduleAll(userData: UserData, bleedings: List<LocalDate>)
}