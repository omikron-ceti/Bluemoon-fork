package com.ngrob.android.bluemoon.features.settings.screens

import android.annotation.SuppressLint
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Scaffold
import androidx.compose.material.Text
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.ngrob.android.bluemoon.BuildConfig
import com.ngrob.android.bluemoon.core.ui.theme.Gray600
import com.ngrob.android.bluemoon.core.ui.theme.Gray900
import com.ngrob.android.bluemoon.core.ui.theme.White

@RequiresApi(Build.VERSION_CODES.O)
@SuppressLint("UnusedMaterialScaffoldPaddingParameter")
@Composable
fun SettingsScreen(
    nav: NavHostController,
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val openAlertDialog = remember { mutableStateOf(false) }

    Scaffold {
        Column(Modifier.background(color = Gray900)) {
            Text(
                text = "Settings",
                style = MaterialTheme.typography.h2,
                modifier = Modifier.padding(20.dp, 15.dp, 15.dp, 0.dp)
            )
            Card(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(0.dp, 20.dp, 0.dp, 0.dp),
                backgroundColor = White,
                elevation = 0.dp,
                shape = RoundedCornerShape(30.dp, 30.dp, 0.dp, 0.dp)
            ) {
                Column {
                    Spacer(modifier.padding(10.dp))

                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            Text(
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 20.dp),
                                text = "Data Storage",
                                fontWeight = FontWeight.W500,
                                fontSize = 18.sp,
                                color = Gray900
                            )
                            Text(
                                modifier = Modifier.padding(vertical = 2.dp, horizontal = 20.dp),
                                text = "Delete all recorded data\non your device",
                                fontWeight = FontWeight.W500,
                                fontSize = 12.sp,
                                color = Gray900
                            )
                        }

                        TextButton(
                            enabled = true,
                            onClick = {
                                openAlertDialog.value = true
                            },
                            modifier = Modifier
                                .padding(horizontal = 20.dp)
                                .align(Alignment.Bottom)
                        ) {
                            Text(text = "Delete Data", color = Color.Red)
                        }
                    }
                    Spacer(
                        modifier
                            .padding(20.dp)
                            .height(1.dp)
                            .border(2.dp, Color.Gray)
                            .fillMaxWidth()
                    )
                    Column {
                        Text(
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 20.dp),
                            text = "Version",
                            fontWeight = FontWeight.W500,
                            fontSize = 18.sp,
                            color = Gray900
                        )
                        Text(
                            modifier = Modifier.padding(vertical = 2.dp, horizontal = 20.dp),
                            text = BuildConfig.VERSION_NAME,
                            fontWeight = FontWeight.W500,
                            fontSize = 12.sp,
                            color = Gray900
                        )
                        Text(
                            modifier = Modifier.padding(vertical = 2.dp, horizontal = 20.dp),
                            text = "Copyright Nils Grob\nLicensed under the GNU AGPLv3",
                            fontWeight = FontWeight.W500,
                            fontSize = 12.sp,
                            color = Gray600
                        )
                    }
                }
            }
        }
        when {
            // ...
            openAlertDialog.value -> {
                AlertDialog(
                    title = {
                        Text(
                            text = "Delete all data", fontWeight = FontWeight.W500,
                            fontSize = 18.sp,
                            color = Gray900
                        )
                    },
                    text = {
                        Text(text = "Do you really want to delete all data?")
                    },
                    onDismissRequest = {

                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                viewModel.deleteAllData()
                                openAlertDialog.value = false
                            }
                        ) {
                            Text("Delete", color = Color.Red)
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = {
                                openAlertDialog.value = false
                            }
                        ) {
                            Text("Cancel")
                        }
                    }
                )

            }
        }

    }
}