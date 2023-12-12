package com.ngrob.android.bluemoon.features.dashboard.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ngrob.android.bluemoon.core.ui.theme.BluemoonTheme
import com.ngrob.android.bluemoon.core.ui.theme.White

@Composable
fun GreetingHeader(
    name: String,
    modifier: Modifier= Modifier,
) {
    Column(modifier = modifier) {
        Text(
            text = "Good morning",
            color= White,
            fontSize = 21.sp,
            lineHeight = 150.sp,
            textAlign = TextAlign.Left
        )
        Text(
            text = name,
            color= White,
            fontSize = 21.sp,
            textAlign = TextAlign.Left,
            fontWeight = FontWeight.Bold
        )

    }

}

@Preview(showBackground = false)
@Composable
fun GreetingHeaderPreview() {
    BluemoonTheme {
        GreetingHeader(name= "Hanna", Modifier)
    }
}