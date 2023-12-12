package com.ngrob.android.bluemoon

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.annotation.RequiresApi
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.BottomAppBar
import androidx.compose.material.BottomNavigation
import androidx.compose.material.BottomNavigationItem
import androidx.compose.material.FabPosition
import androidx.compose.material.FloatingActionButton
import androidx.compose.material.Icon
import androidx.compose.material.Scaffold
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.ngrob.android.bluemoon.core.ui.theme.Black
import com.ngrob.android.bluemoon.features.calendar.screens.CalendarScreen
import com.ngrob.android.bluemoon.core.ui.theme.BluemoonTheme
import com.ngrob.android.bluemoon.core.ui.theme.Gray600
import com.ngrob.android.bluemoon.core.ui.theme.Gray900
import com.ngrob.android.bluemoon.core.ui.theme.White
import com.ngrob.android.bluemoon.features.dashboard.screens.DashboardScreen
import com.ngrob.android.bluemoon.features.edit_period.screens.EditPeriodScreen
import com.ngrob.android.bluemoon.features.symptom.screens.AddSymptomScreen
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.lifecycle.HiltViewModel

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            BluemoonTheme {
                BluemoonApp()
            }
        }
    }
}

@Composable
fun GreetingText(
    nav: NavHostController,
    message: String,
    from: String,
    modifier: Modifier = Modifier
) {
    Column(verticalArrangement = Arrangement.Top, modifier = modifier.padding(16.dp)) {
        Text(
            text = message,
            fontSize = 100.sp,
            lineHeight = 150.sp,
            textAlign = TextAlign.Left
        )
        Text(
            text = from,
            fontSize = 36.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

    }

}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun BluemoonApp(
    viewModel: BluemoonAppViewModel = hiltViewModel()
) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsState()

    val items = listOf(
        BottomNavItem.Dashboard,
        BottomNavItem.Calendar,
        null,
        BottomNavItem.Statistics,
        BottomNavItem.Settings,
    )
    var currentRoute by remember { mutableStateOf(navController.currentDestination?.route) }

    // Observe changes in the current route
    DisposableEffect(navController) {
        val listener = NavController.OnDestinationChangedListener { _, _, _ ->
            currentRoute = navController.currentDestination?.route
        }
        navController.addOnDestinationChangedListener(listener)
        // Remove the listener when the composable is disposed
        onDispose {
            navController.removeOnDestinationChangedListener(listener)
        }
    }

    Scaffold(
        backgroundColor = White,
        floatingActionButtonPosition = FabPosition.Center,
        isFloatingActionButtonDocked = true,
        floatingActionButton = {
            if (currentRoute != Route.AddSymptom.route && currentRoute != Route.EditPeriod.route) {
                FloatingActionButton(
                    modifier = Modifier.size(65.dp),
                    backgroundColor = Black,
                    contentColor = Color.White,
                    onClick = { navController.navigate("add_symptom") },
                    shape = CircleShape
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = null,
                        Modifier.size(30.dp)
                    )
                }
            }
        },
        bottomBar = {
            if (currentRoute != Route.AddSymptom.route && currentRoute != Route.EditPeriod.route) {
                BottomAppBar(
                    modifier = Modifier
                        .height(65.dp)
                        .clip(RoundedCornerShape(0.dp, 0.dp, 0.dp, 0.dp)),
                    cutoutShape = CircleShape,
                    contentPadding = PaddingValues(0.dp),
                    elevation = 50.dp
                ) {
                    BottomNavigation(Modifier.padding(0.dp), elevation = 0.dp) {
                        val navBackStackEntry by navController.currentBackStackEntryAsState()
                        val currentDestination = navBackStackEntry?.destination
                        items.forEach { screen ->
                            if (screen === null) {
                                BottomNavigationItem(
                                    selected = false,
                                    onClick = { },
                                    icon = {})
                            } else {
                                BottomNavigationItem(
                                    icon = { Icon(screen.icon, contentDescription = null) },
                                    selectedContentColor = Gray900,
                                    unselectedContentColor = Gray600,
                                    label = null,
                                    selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                                    onClick = {
                                        navController.navigate(screen.route) {
                                            // Pop up to the start destination of the graph to
                                            // avoid building up a large stack of destinations
                                            // on the back stack as users select items
                                            popUpTo(navController.graph.findStartDestination().id) {
                                                saveState = true
                                            }
                                            // Avoid multiple copies of the same destination when
                                            // reselecting the same item
                                            launchSingleTop = true
                                            // Restore state when reselecting a previously selected item
                                            restoreState = true
                                        }
                                    }
                                )
                            }

                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController,
            startDestination = BottomNavItem.Dashboard.route,
            enterTransition ={ EnterTransition.None},
            exitTransition ={ ExitTransition.None},
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(BottomNavItem.Dashboard.route) {
                DashboardScreen(
                    navController,
                    )
            }
            composable(BottomNavItem.Calendar.route) {
                CalendarScreen(
                    navController,
                    onSelectedDay = { newDate -> viewModel.selectDay(newDate) })
            }
            composable(BottomNavItem.Statistics.route) {
                GreetingText(
                    navController,
                    message = "Hello",
                    from = "Statistics"
                )
            }
            composable(BottomNavItem.Settings.route) {
                GreetingText(
                    navController,
                    message = "Hello",
                    from = "Settings"
                )
            }
            composable(Route.AddSymptom.route) {
                AddSymptomScreen(navController, currentDate = uiState.selectedDay)
            }
            composable(Route.EditPeriod.route) {
                EditPeriodScreen(navController)
            }
        }
    }


}

@RequiresApi(Build.VERSION_CODES.O)
@Preview(showBackground = true)
@Composable
fun DefaultPreview() {
    BluemoonTheme {
        BluemoonApp()
    }
}