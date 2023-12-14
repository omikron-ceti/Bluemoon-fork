package com.ngrob.android.bluemoon.features.calendar.screens

import android.annotation.SuppressLint
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.FloatingActionButton
import androidx.compose.material.Icon
import androidx.compose.material.Scaffold
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.ngrob.android.bluemoon.core.ui.theme.Black
import com.ngrob.android.bluemoon.features.calendar.components.Calendar
import com.ngrob.android.bluemoon.core.ui.theme.BluemoonTheme
import com.ngrob.android.bluemoon.core.ui.theme.Gray600
import com.ngrob.android.bluemoon.core.ui.theme.Gray900
import com.ngrob.android.bluemoon.core.ui.theme.White
import com.ngrob.android.bluemoon.features.calendar.components.EntriesList
import io.github.boguszpawlowski.composecalendar.CalendarState
import io.github.boguszpawlowski.composecalendar.header.MonthState
import io.github.boguszpawlowski.composecalendar.rememberSelectableCalendarState
import io.github.boguszpawlowski.composecalendar.selection.DynamicSelectionState
import io.github.boguszpawlowski.composecalendar.selection.SelectionMode
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@SuppressLint("UnusedMaterialScaffoldPaddingParameter")
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun CalendarScreen(
    nav: NavHostController,
    modifier: Modifier = Modifier,
    viewModel: CalendarViewModel = hiltViewModel(),
    onSelectedDay: (LocalDate) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val monthState = rememberSaveable(saver = MonthState.Saver()) {
        MonthState(initialMonth = YearMonth.now())
    }

    LaunchedEffect(monthState) {
        snapshotFlow { monthState.currentMonth }
            .onEach { viewModel.onMonthChanged(it) }
            .launchIn(this)
    }

    val calendarState: CalendarState<DynamicSelectionState> = rememberSelectableCalendarState(
        confirmSelectionChange = {
            if (it.isEmpty()) {
                viewModel.selectDay(LocalDate.now())
                onSelectedDay(LocalDate.now())
            } else {
                viewModel.selectDay(it[0])
                onSelectedDay(it[0])
            }
            true
        },
        initialSelectionMode = SelectionMode.Single,
        initialSelection = listOf(uiState.selectedDay),
        monthState = monthState
    )


    val bleedingDays = uiState.bleedingDays.collectAsState(initial = listOf())
    val dayEntries = uiState.dayEntries.collectAsState(initial = listOf())
    val dateFormatted = uiState.selectedDay.format(
        DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)
    )
    Scaffold(
        floatingActionButton = {
            if (uiState.fabVisible) {
                FloatingActionButton(
                    modifier = Modifier.size(65.dp),
                    backgroundColor = Black,
                    contentColor = Color.White,
                    onClick = { nav.navigate("add_symptom") },
                    shape = CircleShape,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = null,
                        Modifier.size(30.dp)
                    )
                }
            }
        }
    ) {
        Column(Modifier.background(color = Gray900)) {
            Calendar(modifier, calendarState = calendarState, bleedingDays = bleedingDays.value)
            Card(
                modifier = Modifier.fillMaxSize(),
                backgroundColor = White,
                elevation = 0.dp,
                shape = RoundedCornerShape(30.dp, 30.dp, 0.dp, 0.dp)
            ) {
                Column {
                    Text(
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 20.dp),
                        text = dateFormatted,
                        fontWeight = FontWeight.W500,
                        fontSize = 18.sp,
                        color = Gray600
                    )
                    EntriesList(
                        items = dayEntries.value, onDismissed = {
                            viewModel.onDismissed(it)
                        })
                }

            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Preview(showBackground = true)
@Composable
fun CalendarViewPreview() {
    BluemoonTheme {
        CalendarScreen(
            rememberNavController(),
            onSelectedDay = {}
        )
    }
}