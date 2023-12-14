package com.ngrob.android.bluemoon.features.edit_period.screens

import android.annotation.SuppressLint
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.Text
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.ngrob.android.bluemoon.core.ui.component.Button
import com.ngrob.android.bluemoon.core.ui.theme.Gray600
import com.ngrob.android.bluemoon.core.ui.theme.Gray900
import com.ngrob.android.bluemoon.core.ui.theme.White
import com.ngrob.android.bluemoon.features.edit_period.components.EditCalendar
import io.github.boguszpawlowski.composecalendar.rememberCalendarState
import kotlinx.coroutines.launch
import java.time.Period
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun EditPeriodScreen(
    nav: NavHostController,
    modifier: Modifier = Modifier,
    viewModel: EditPeriodViewModel = hiltViewModel(),
) {

    val uiState by viewModel.uiState.collectAsState()
    val bleedingDays = uiState.bleedingDays.collectAsState(initial = listOf())
    val currentCycle = uiState.cycleTracker.getRecentCycle()

    val calendarListState = rememberLazyListState(initialFirstVisibleItemIndex = 1)

    var periodLength = "-"
    var periodEnd = "-"
    var periodStart = "-"
    if (currentCycle != null) {
        periodLength = "${
            Period.between(
                currentCycle?.startDate,
                currentCycle?.endDate
            ).days + 1
        } Days"
        periodEnd = currentCycle.endDate.format(
            DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)
        )
        periodStart = currentCycle.startDate.format(
            DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)
        )
    }
    Scaffold {
        Column(Modifier.background(color = Gray900)) {
            LazyColumn(
                state = calendarListState,
                modifier = Modifier
                    .fillMaxWidth()
                    .size(500.dp)
            ) {
                item {
                    EditCalendar(
                        calendarState = rememberCalendarState(
                            initialMonth = YearMonth.now().minusMonths(1)
                        ),
                        bleedingDays = bleedingDays.value,
                        cycleTracker = uiState.cycleTracker,
                        onDayClicked = { it -> viewModel.onBleedingDayClicked(it) }
                    )
                }
                item {

                    EditCalendar(
                        calendarState = rememberCalendarState(
                            initialMonth = YearMonth.now()
                        ),
                        bleedingDays = bleedingDays.value,
                        cycleTracker = uiState.cycleTracker,
                        onDayClicked = { it -> viewModel.onBleedingDayClicked(it) }
                    )
                }
                item {
                    EditCalendar(
                        calendarState = rememberCalendarState(
                            initialMonth = YearMonth.now().plusMonths(1)
                        ),
                        bleedingDays = bleedingDays.value,
                        cycleTracker = uiState.cycleTracker,
                        onDayClicked = { it -> viewModel.onBleedingDayClicked(it) }
                    )
                }

            }

            Card(
                modifier = Modifier.fillMaxSize(),
                backgroundColor = White,
                elevation = 0.dp,
                shape = RoundedCornerShape(30.dp, 30.dp, 0.dp, 0.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxHeight(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 20.dp),
                            text = "Latest Period",
                            fontWeight = FontWeight.W500,
                            fontSize = 18.sp,
                            color = Gray600
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 20.dp),
                                text = "Start",
                                fontWeight = FontWeight.W500,
                                fontSize = 16.sp,
                                color = Gray600
                            )
                            Text(
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 20.dp),
                                text = periodStart,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp,
                                color = Gray600
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 20.dp),
                                text = "End",
                                fontWeight = FontWeight.W500,
                                fontSize = 16.sp,
                                color = Gray600
                            )
                            Text(
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 20.dp),
                                text = periodEnd,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp,
                                color = Gray600
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 20.dp),
                                text = "Length",
                                fontWeight = FontWeight.W500,
                                fontSize = 16.sp,
                                color = Gray600
                            )
                            Text(
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 20.dp),
                                text = periodLength,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp,
                                color = Gray600
                            )
                        }
                    }
                    Button(
                        label = "Save Data",
                        enabled = uiState.saveButtonEnabled,
                        onClick = {
                            viewModel.saveData()
                            nav.popBackStack()
                        },
                        primary = false,
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }
        }
    }
}