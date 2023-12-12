package com.ngrob.android.bluemoon.features.calendar.components

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ngrob.android.bluemoon.R
import com.ngrob.android.bluemoon.core.ui.theme.BleedingRed
import com.ngrob.android.bluemoon.core.ui.theme.BluemoonTheme
import com.ngrob.android.bluemoon.core.ui.theme.MedicationBlue
import com.ngrob.android.bluemoon.core.ui.theme.MoodGreen
import com.ngrob.android.bluemoon.core.ui.theme.SexYellow
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

enum class TrackingTypes(val displayString: String) {
    BLEEDING("Bleeding"),
    SEX("Sex"),
    MOOD("Mood"),
    MEDICATION("Medication"),
}

sealed class CardEntryItem(
    val type: TrackingTypes,
    @StringRes val displayEmoji: Int,
    val color: Color
) {
    object Bleeding : CardEntryItem(TrackingTypes.BLEEDING, R.string.blood_emoji, BleedingRed)
    object Sex : CardEntryItem(TrackingTypes.SEX, R.string.sex_emoji, SexYellow)
    object Mood : CardEntryItem(TrackingTypes.MOOD, R.string.smiley_emoji, MoodGreen)
    object Medication : CardEntryItem(TrackingTypes.MEDICATION, R.string.pill_emoji, MedicationBlue)
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun EntryCard(
    modifier: Modifier = Modifier,
    entryItem: CardEntryItem,
    values: Map<String, List<String>>,
    loggedAt: LocalDateTime
) {
    val loggedAtFormatted = loggedAt.format(DateTimeFormatter.ofLocalizedDateTime(FormatStyle.SHORT))
    Card(modifier = modifier, shape = RoundedCornerShape(10.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .background(entryItem.color)
                .padding(10.dp)

        ) {
            Column {
                Text(text = "${entryItem.type.displayString}", fontWeight = FontWeight.Bold)
                values.map {
                    Row {
                        Text(text = "${it.key}: ", fontWeight = FontWeight.W500)
                        it.value.map {
                            Text(text = "${it}, ")
                        }

                    }
                }
                Text(text = "logged @ $loggedAtFormatted")
            }
            Text(stringResource(entryItem.displayEmoji), fontSize = 50.sp)
        }
    }

}

@RequiresApi(Build.VERSION_CODES.O)
@Preview(showBackground = false)
@Composable
fun EntryCardPreview() {
    BluemoonTheme {
        EntryCard(
            entryItem = CardEntryItem.Sex,
            values = mapOf("type" to listOf("partner"), "contraceptives" to listOf("pill", "condom")),
            loggedAt = LocalDateTime.now(),
        )
    }
}