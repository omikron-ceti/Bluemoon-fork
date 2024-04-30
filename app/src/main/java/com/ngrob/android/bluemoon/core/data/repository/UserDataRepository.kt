package com.ngrob.android.bluemoon.core.data.repository

import com.ngrob.android.bluemoon.core.model.PillRecipe
import com.ngrob.android.bluemoon.core.model.ReminderSettings
import com.ngrob.android.bluemoon.core.model.UserData
import kotlinx.coroutines.flow.Flow

interface UserDataRepository {

    val userData: Flow<UserData>
    suspend fun setTrackBirthControl(trackBirthControl: Boolean)
    suspend fun setPillRecipe(pillRecipe: PillRecipe)
    suspend fun setReminderSettings(reminderSettings: ReminderSettings)
}