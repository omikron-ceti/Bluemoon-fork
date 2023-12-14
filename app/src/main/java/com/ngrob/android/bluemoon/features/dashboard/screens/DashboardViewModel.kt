package com.ngrob.android.bluemoon.features.dashboard.screens

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ngrob.android.bluemoon.MenstruationCycleTracker
import com.ngrob.android.bluemoon.core.data.repository.BleedingRepository
import com.ngrob.android.bluemoon.core.domain.GetAllBleedingDaysOfMonthUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.util.stream.Collectors
import java.util.stream.LongStream
import javax.inject.Inject


enum class MainButtonState(private val displayText:String){
    PERIOD_STARTED("Period started"),
    PERIOD_ENDED("Period ended"),
    EDIT_PERIOD("Edit period");

    override fun toString(): String {
        return displayText
    }
}

@RequiresApi(Build.VERSION_CODES.O)
data class DashboardUiState(
    val bleedingDays: Flow<List<LocalDate>> = emptyFlow(),
    val cycleTracker: MenstruationCycleTracker = MenstruationCycleTracker(listOf()),
    val mainButtonState: MainButtonState = MainButtonState.PERIOD_STARTED
    )

@RequiresApi(Build.VERSION_CODES.O)
@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val getAllBleedingDaysOfMonth: GetAllBleedingDaysOfMonthUseCase,
    private val bleedingRepository: BleedingRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState = _uiState.asStateFlow()

    private var fetchBleeding: Job? = null

    init {
        getAllBleedingDates()
        viewModelScope.launch {
            _uiState.collect {
                it.bleedingDays.collect { bleedingDates ->
                    val newCycleTracker = MenstruationCycleTracker(bleedingDates)
                    // Init Button state
                    val recentCycle = newCycleTracker.getRecentCycle()
                    // TODO add mean cycle length to the check instead of 28
                    val newButtonState =
                        if (recentCycle == null || recentCycle.endDate.plusDays(28) <= LocalDate.now()) {
                            MainButtonState.PERIOD_STARTED
                        } else if (recentCycle.endDate <= LocalDate.now()) {
                            MainButtonState.EDIT_PERIOD
                        } else {
                            MainButtonState.PERIOD_ENDED
                        }
                    _uiState.update { currentState ->
                        currentState.copy(
                            cycleTracker = newCycleTracker,
                            mainButtonState = newButtonState
                        )
                    }
                }
            }
        }

    }

    private fun getAllBleedingDates() {
        fetchBleeding?.cancel()
        fetchBleeding = viewModelScope.launch {
            val newBleedingDays = withContext(Dispatchers.IO) {
                bleedingRepository.getAllBleedingDates()
            }

            _uiState.update { currentState ->
                currentState.copy(
                    bleedingDays = newBleedingDays,
                )
            }
        }
    }
    fun startPeriod(){
        var meanPeriodLength = _uiState.value.cycleTracker.getPeriodLengthMean()

        val bleedingDatesToAdd = LongStream.iterate(0) { i -> i + 1 }
            .limit(meanPeriodLength.toLong())
            .mapToObj { i ->
                LocalDate.now().plusDays(
                    i
                )
            }
            .collect(Collectors.toList())

        viewModelScope.launch {
            withContext(Dispatchers.IO){
                bleedingRepository.addBleedings(bleedingDatesToAdd)
            }
        }

        _uiState.update { currentState ->
            currentState.copy(
                mainButtonState = MainButtonState.PERIOD_ENDED
            )
        }

    }

    fun endPeriod(){
        //TODO Maybe delete bleeding dates which are in future but where automatically created upon start period button press
        _uiState.update { currentState ->
            currentState.copy(
                mainButtonState = MainButtonState.EDIT_PERIOD
            )
        }

    }
}