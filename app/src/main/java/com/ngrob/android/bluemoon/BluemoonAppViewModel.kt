package com.ngrob.android.bluemoon

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.time.LocalDate
import javax.inject.Inject

@RequiresApi(Build.VERSION_CODES.O)
data class MainActivityUiState(
    val selectedDay: LocalDate = LocalDate.now(),
)

@RequiresApi(Build.VERSION_CODES.O)
@HiltViewModel
class BluemoonAppViewModel @Inject constructor(
) : ViewModel() {
    private val _uiState = MutableStateFlow(MainActivityUiState())
    val uiState = _uiState.asStateFlow()

    fun selectDay(newDay: LocalDate) {
        _uiState.update { currentState ->
            currentState.copy(
                selectedDay = newDay,
            )
        }
    }

}