package com.ngrob.android.bluemoon.features.edit_period.components

import android.R
import android.annotation.SuppressLint
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.absolutePadding
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.modifier.modifierLocalConsumer
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.ngrob.android.bluemoon.MenstruationCycleTracker
import com.ngrob.android.bluemoon.core.ui.theme.BleedingRed
import com.ngrob.android.bluemoon.core.ui.theme.BluemoonTheme
import com.ngrob.android.bluemoon.core.ui.theme.Gray600
import com.ngrob.android.bluemoon.core.ui.theme.Gray900
import com.ngrob.android.bluemoon.features.calendar.components.CustomWeekHeader
import com.ngrob.android.bluemoon.features.calendar.components.MonthHeader

import io.github.boguszpawlowski.composecalendar.CalendarState
import io.github.boguszpawlowski.composecalendar.SelectableCalendar
import io.github.boguszpawlowski.composecalendar.StaticCalendar
import io.github.boguszpawlowski.composecalendar.day.DayState
import io.github.boguszpawlowski.composecalendar.header.MonthState
import io.github.boguszpawlowski.composecalendar.rememberCalendarState
import io.github.boguszpawlowski.composecalendar.rememberSelectableCalendarState
import io.github.boguszpawlowski.composecalendar.selection.DynamicSelectionState
import io.github.boguszpawlowski.composecalendar.selection.EmptySelectionState
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale



@SuppressLint("SuspiciousIndentation")
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun CustomEditDay(
    state: DayState<EmptySelectionState>,
    isBleedingDay: Boolean,
    cycleDay: Long?,
    onDayClicked: (date: LocalDate) -> Unit
) {
    val selectionState = state.selectionState
    val date = state.date
    Box(modifier= Modifier.padding(8.dp)){
        Box(
            modifier = Modifier
                .padding(2.dp)
                .border(1.dp, Color.White, shape = CircleShape)
                .padding(5.dp)
                .clickable { selectionState.onDateSelected(date); onDayClicked(date) }, contentAlignment = Alignment.Center
        ) {
            Column(
                Modifier
                    .size(25.dp)
                    .clip(CircleShape)
                    .background(if (isBleedingDay) BleedingRed else Color.Transparent),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = date.dayOfMonth.toString(),
                    color = Color.White,
                    fontWeight = if (state.isCurrentDay) FontWeight.Bold else FontWeight.Normal,

                    )
            }
        }
        if (cycleDay != null ){
            Box(
                modifier = Modifier
                    .zIndex(1f)
                    .size(15.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                ,
                contentAlignment = Alignment.Center

            ) {
                Text(
                    text = cycleDay.toString(),
                    fontSize=8.sp,
                    color = Color.Black,
                    fontWeight = if (state.isCurrentDay) FontWeight.Bold else FontWeight.Normal,

                    )
            }
        }

    }

}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun EditCalendar(
    modifier: Modifier = Modifier,
    calendarState: CalendarState<EmptySelectionState>,
    bleedingDays: List<LocalDate>,
    cycleTracker: MenstruationCycleTracker,
    onDayClicked: (date: LocalDate) -> Unit,
) {

    StaticCalendar(
        Modifier.background(color = Gray900),
        dayContent = { dayState ->
            val isBleedingDay = dayState.date in bleedingDays
            val cycleDay= if (isBleedingDay ) cycleTracker. getCycleDayOfBleedingDate(dayState.date) else null;
            CustomEditDay(dayState, isBleedingDay, cycleDay, onDayClicked )
        },
        daysOfWeekHeader = { CustomWeekHeader(daysOfWeek = it) },
        showAdjacentMonths = false,
        monthHeader = { MonthHeader(monthState = it) },
        calendarState = calendarState,
        horizontalSwipeEnabled = false
    )
}

@RequiresApi(Build.VERSION_CODES.O)
@Preview(showBackground = true)
@Composable
fun EditCalendarPreview() {
    BluemoonTheme {
        EditCalendar(
            calendarState = rememberCalendarState(),
            bleedingDays = listOf(LocalDate.now(), LocalDate.of(2023, 12, 4)),
            cycleTracker = MenstruationCycleTracker(bleedingDates = listOf(LocalDate.now(), LocalDate.of(2023, 12, 4))),
            onDayClicked = {}
        )
    }
}