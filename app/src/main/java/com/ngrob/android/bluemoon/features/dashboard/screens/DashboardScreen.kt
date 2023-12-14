package com.ngrob.android.bluemoon.features.dashboard.screens

import android.annotation.SuppressLint
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.Text
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.ngrob.android.bluemoon.core.ui.theme.BleedingRed
import com.ngrob.android.bluemoon.core.ui.theme.Gray600
import com.ngrob.android.bluemoon.core.ui.theme.Gray900
import com.ngrob.android.bluemoon.core.ui.theme.MedicationBlue
import com.ngrob.android.bluemoon.core.ui.theme.White
import com.ngrob.android.bluemoon.features.dashboard.components.CycleCircle
import com.ngrob.android.bluemoon.features.dashboard.components.GreetingHeader
import com.ngrob.android.bluemoon.features.dashboard.components.PhaseBarData
import com.ngrob.android.bluemoon.features.dashboard.components.WeekCalendar
import io.github.boguszpawlowski.composecalendar.rememberWeekCalendarState
import java.time.LocalDate
import java.time.Period
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import kotlin.math.roundToInt

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun DashboardScreen(
    nav: NavHostController,
    modifier: Modifier = Modifier,
    viewModel: DashboardViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val bleedingDays = uiState.bleedingDays.collectAsState(initial = listOf())
    var cycleDayNumber = 0
    val recentCycle = uiState.cycleTracker.getRecentCycle()
    if (recentCycle != null) {
        cycleDayNumber = Period.between(recentCycle.startDate, LocalDate.now()).days + 1
    }

    val calendarState = rememberWeekCalendarState()

    Scaffold {
        Column(Modifier.background(color = Gray900)) {
            GreetingHeader(name = "Hanna", modifier = Modifier.padding(15.dp, 10.dp, 15.dp, 25.dp))
            WeekCalendar(calendarState = calendarState, bleedingDays = bleedingDays.value)
            CycleCircle(
                modifier = Modifier
                    .size(200.dp)
                    .padding(16.dp)
                    .align(Alignment.CenterHorizontally),
                progressBars = listOf(
                    PhaseBarData(BleedingRed, 0.2f, 0.3f),
                    PhaseBarData(MedicationBlue, 0.3f, 0.0f),
                ),
                currentDayIndicationAngle = (((cycleDayNumber / 28f) * 360) % 360).roundToInt(),
                cycleDayNumber = cycleDayNumber,
            )
            Button(
                enabled = true, onClick = {
                    if (uiState.mainButtonState != MainButtonState.PERIOD_STARTED) {
                        nav.navigate("edit_period")
                        viewModel.endPeriod()
                        return@Button
                    }
                    viewModel.startPeriod()
                }, colors = ButtonDefaults.buttonColors(
                    disabledContainerColor = Gray600,
                    containerColor = White
                ), modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(0.dp, 0.dp, 0.dp, 20.dp)
            ) {
                Text(
                    text = uiState.mainButtonState.toString(),
                    color = Gray900,
                    fontWeight = FontWeight.Bold
                )
            }
            Card(
                modifier = Modifier.fillMaxSize(),
                backgroundColor = White,
                elevation = 0.dp,
                shape = RoundedCornerShape(30.dp, 30.dp, 0.dp, 0.dp)
            ) {
                Column {
                    Text(
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 20.dp),
                        text = LocalDate.now()
                            .format(DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL)),
                        fontWeight = FontWeight.W500,
                        fontSize = 18.sp,
                        color = Gray600
                    )
                }
            }
        }
    }
}