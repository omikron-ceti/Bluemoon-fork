package com.ngrob.android.bluemoon.features.calendar.screens

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ngrob.android.bluemoon.core.data.repository.BleedingRepository
import com.ngrob.android.bluemoon.core.data.repository.SexRepository
import com.ngrob.android.bluemoon.core.domain.GetAllBleedingDaysOfMonthUseCase
import com.ngrob.android.bluemoon.features.calendar.components.CardEntryItem
import com.ngrob.android.bluemoon.features.calendar.components.TrackingTypes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import javax.inject.Inject

data class TrackedItem(
    val id: Int,
    val cardEntryItem: CardEntryItem,
    val values: Map<String, List<String>>,
    val loggedAt: LocalDateTime
)

@RequiresApi(Build.VERSION_CODES.O)
data class CalendarUiState(
    val selectedDay: LocalDate = LocalDate.now(),
    val currentMonth: YearMonth = YearMonth.now(),
    val bleedingDays: Flow<List<LocalDate>> = emptyFlow(),
    val dayEntries: Flow<List<TrackedItem>> = emptyFlow(),
    val fabVisible: Boolean = true
)

@RequiresApi(Build.VERSION_CODES.O)
@HiltViewModel
class CalendarViewModel @Inject constructor(
    private val getAllBleedingDaysOfMonth: GetAllBleedingDaysOfMonthUseCase,
    private val sexRepository: SexRepository,
    private val bleedingRepository: BleedingRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(CalendarUiState())
    val uiState = _uiState.asStateFlow()
    private var fetchBleeding: Job? = null
    private var fetchEntries: Job? = null

    init {
        selectDay(LocalDate.now())
    }
    fun selectDay(newDay: LocalDate) {
        fetchEntries?.cancel()
        fetchEntries = viewModelScope.launch {
            val newFabVisible = newDay <= LocalDate.now()
            val bleedingEntryOfDay = bleedingRepository.getBleedingEntryOfDay(newDay)
            val sexEntries = sexRepository.getSexWithContraceptivesOfDate(newDay)
            val bleedingItemFlow = bleedingEntryOfDay.map { bleedingEntry ->
                if (bleedingEntry != null){
                    return@map listOf(
                        TrackedItem(
                            id= bleedingEntry.id!!,
                            loggedAt = LocalDateTime.parse(
                                bleedingEntry.loggedAt, DateTimeFormatter.ISO_DATE_TIME
                            ) ?: LocalDateTime.now(), values = mapOf(
                                "strength" to listOf(bleedingEntry.strength.toString())
                            ), cardEntryItem = CardEntryItem.Bleeding
                        )
                    )
                }
                listOf()
            }
            val sexItemsFlow = sexEntries.map { entries ->
                entries.map { entry ->
                    TrackedItem(
                        id= entry.sex.id!!,
                        loggedAt = LocalDateTime.parse(
                            entry.sex.loggedAt, DateTimeFormatter.ISO_DATE_TIME
                        ) ?: LocalDateTime.now(),
                        values = mapOf("type" to listOf(entry.sex.type.toString()),
                            "contraceptives" to entry.contraceptives.map {
                                it.contraceptive.toString()
                            }),
                        cardEntryItem = CardEntryItem.Sex
                    )
                }
            }

            val dayEntries = bleedingItemFlow.combine(sexItemsFlow, transform = { F1, F2 ->
                val listCombined = F1 + F2
                listCombined.sortedBy { it.loggedAt }
            })

            _uiState.update { currentState ->
                currentState.copy(
                    selectedDay = newDay, dayEntries = dayEntries, fabVisible = newFabVisible
                )
            }
        }
    }

    fun onDismissed(value: TrackedItem){
        print(value.id)
        viewModelScope.launch {
            withContext(Dispatchers.IO){
                when(value.cardEntryItem.type){
                    TrackingTypes.BLEEDING -> bleedingRepository.deleteBleedingById(value.id)
                    TrackingTypes.SEX -> sexRepository.deleteSexById(value.id)
                    TrackingTypes.MOOD -> TODO()
                    TrackingTypes.MEDICATION -> TODO()
                }
            }
        }

    }
    fun onMonthChanged(newMonth: YearMonth) {
        fetchBleeding?.cancel()
        fetchBleeding = viewModelScope.launch {
            val newBleedingDays = withContext(Dispatchers.IO) {
                getAllBleedingDaysOfMonth(newMonth)
            }
            _uiState.update { currentState ->
                currentState.copy(
                    currentMonth = newMonth, bleedingDays = newBleedingDays
                )
            }
        }
    }
}