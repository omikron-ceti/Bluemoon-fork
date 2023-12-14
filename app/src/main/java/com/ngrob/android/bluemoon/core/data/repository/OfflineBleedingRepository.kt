package com.ngrob.android.bluemoon.core.data.repository

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.compose.runtime.structuralEqualityPolicy
import com.ngrob.android.bluemoon.core.database.dao.BleedingDao
import com.ngrob.android.bluemoon.core.database.model.Bleeding
import com.ngrob.android.bluemoon.core.database.model.BleedingStrength
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.lastOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.Year
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import java.time.temporal.TemporalAdjusters.*;


class OfflineBleedingRepository @Inject constructor(
    private val bleedingDao: BleedingDao,
) : BleedingRepository {

    @RequiresApi(Build.VERSION_CODES.O)
    override fun getAllBleedingsOfMonth(month: YearMonth): Flow<List<LocalDate>> {
        val startDate = month.atDay(1)
        val endDate = month.atEndOfMonth()
        val bleedingFlow = bleedingDao.getAllBleedingDaysOfMonth(
            startDate.format(DateTimeFormatter.ISO_LOCAL_DATE),
            endDate.format(DateTimeFormatter.ISO_LOCAL_DATE)
        )
        return bleedingFlow.map { dateStrings ->
            val bleedingDays: MutableList<LocalDate> = mutableListOf();
            dateStrings.forEach { value ->
                bleedingDays.add(LocalDate.parse(value, DateTimeFormatter.ISO_LOCAL_DATE))
            }
            bleedingDays.toList()
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun getAllBleedingDates(): Flow<List<LocalDate>> {
        val bleedingFlow = bleedingDao.getAllBleedingDates()
        return bleedingFlow.map { dateStrings ->
            val bleedingDays: MutableList<LocalDate> = mutableListOf();
            dateStrings.forEach { value ->
                bleedingDays.add(LocalDate.parse(value, DateTimeFormatter.ISO_LOCAL_DATE))
            }
            bleedingDays.toList()
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun getBleedingEntryOfDay(day: LocalDate): Flow<Bleeding?> {
        return bleedingDao.getBleedingOfDay(day.format(DateTimeFormatter.ISO_LOCAL_DATE))
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun addBleeding(strength: BleedingStrength, date: LocalDate) {
        val bleedingEntity = Bleeding(
            id = null,
            strength = strength,
            date = date.format(DateTimeFormatter.ISO_LOCAL_DATE),
            loggedAt = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
        )
        bleedingDao.insertBleedings(bleedingEntity)
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override suspend fun updateBleeding(strength: BleedingStrength, date: LocalDate) {
        var bleedingEntity =
            bleedingDao.getBleedingOfDay(date.format(DateTimeFormatter.ISO_LOCAL_DATE))
                .firstOrNull()

        Log.d("OfflineBleedingRepository", "bleedingEntity: $bleedingEntity")
        if (bleedingEntity == null) {
            bleedingDao.upsertBleedings(
                Bleeding(
                    id = null,
                    strength = strength,
                    date = date.format(DateTimeFormatter.ISO_LOCAL_DATE),
                    loggedAt = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
                )
            )
            Log.d("OfflineBleedingRepository", "new bleeing added")
            return
        }
        Log.d("OfflineBleedingRepository", "updated Bleeding")
        bleedingEntity.strength = strength
        bleedingEntity.loggedAt = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
        bleedingDao.upsertBleedings(bleedingEntity)
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun addBleedings(dates: List<LocalDate>) {
        val entities = dates.map { date ->
            val bleedingEntity = Bleeding(
                id = null,
                strength = null,
                date = date.format(DateTimeFormatter.ISO_LOCAL_DATE),
                loggedAt = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
            )
            bleedingEntity
        }
        bleedingDao.insertBleedings(*entities.toTypedArray())
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun deleteBleedings(dates: List<LocalDate>) {
        val datesToDeleteIso = dates.map { date ->
            date.format(DateTimeFormatter.ISO_LOCAL_DATE)
        }
        bleedingDao.deleteBleedingDates(datesToDeleteIso)
    }

    override fun deleteBleedingById(id: Int) {
        bleedingDao.deleteBleedingById(id)
    }

    override fun deleteAllBleeding() {
        bleedingDao.deleteAllBleeding()
    }


}