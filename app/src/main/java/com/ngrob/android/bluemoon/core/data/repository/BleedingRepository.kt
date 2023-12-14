package com.ngrob.android.bluemoon.core.data.repository

import com.ngrob.android.bluemoon.core.database.model.Bleeding
import com.ngrob.android.bluemoon.core.database.model.BleedingStrength
import com.ngrob.android.bluemoon.features.calendar.components.CardEntryItem
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.YearMonth

interface BleedingRepository {
    fun getAllBleedingsOfMonth(month: YearMonth): Flow<List<LocalDate>>
    fun getAllBleedingDates(): Flow<List<LocalDate>>
    fun getBleedingEntryOfDay(day: LocalDate): Flow<Bleeding?>
    fun addBleeding(strength: BleedingStrength, date: LocalDate)
    suspend fun updateBleeding(strength: BleedingStrength, date: LocalDate)
    fun addBleedings(dates: List<LocalDate>)
    fun deleteBleedings(dates: List<LocalDate>)
    fun deleteBleedingById(id: Int)

    fun deleteAllBleeding()
}