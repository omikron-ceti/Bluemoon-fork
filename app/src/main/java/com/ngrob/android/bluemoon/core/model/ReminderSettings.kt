package com.ngrob.android.bluemoon.core.model

import java.time.LocalTime

data class ReminderSettings(
    val remindForUpcomingPeriod: Boolean,
    val remindForTrackingSymptomsDaily: Boolean,
    val remindForTakingPill: Boolean,
    val pillReminderTime: LocalTime
)
