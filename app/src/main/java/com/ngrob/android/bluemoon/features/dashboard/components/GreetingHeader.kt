package com.ngrob.android.bluemoon.features.dashboard.components

import android.content.Context
import androidx.compose.foundation.layout.Column
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import com.ngrob.android.bluemoon.R
import com.ngrob.android.bluemoon.core.ui.theme.BluemoonTheme
import com.ngrob.android.bluemoon.core.ui.theme.White
import com.ngrob.android.bluemoon.core.util.TranslatableEnum
import java.time.LocalTime

enum class Greetings(val displayStringId: Int) : TranslatableEnum {
    MORNING(R.string.good_morning),
    AFTERNOON(R.string.good_afternoon),
    EVENING(R.string.good_evening);

    override fun getString(context: Context): String {
        return context.getString(displayStringId)
    }
}

@Composable
fun GreetingHeader(
    name: String,
    modifier: Modifier = Modifier,
) {
    val ctx = LocalContext.current
    val currentTime = LocalTime.now()

    Column(modifier = modifier) {
        Text(
            text = when {
                currentTime.isAfter(LocalTime.MIDNIGHT) && currentTime.isBefore(LocalTime.NOON) -> Greetings.MORNING.getString(
                    ctx
                )
                currentTime.isAfter(LocalTime.NOON) && currentTime.isBefore(
                    LocalTime.of(
                        18,
                        0
                    )
                ) -> Greetings.AFTERNOON.getString(ctx)

                else -> Greetings.EVENING.getString(ctx)
            },
            color = White,
            fontSize = 20.sp,
            textAlign = TextAlign.Left
        )

    }

}

@Preview(showBackground = false)
@Composable
fun GreetingHeaderPreview() {
    BluemoonTheme {
        GreetingHeader(name = "Hanna", Modifier)
    }
}