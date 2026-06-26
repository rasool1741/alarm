package com.darooyad

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.darooyad.ui.components.BottomNavBar
import com.darooyad.ui.home.HomeScreen
import com.darooyad.ui.medications.AddMedicineScreen
import com.darooyad.ui.medications.MedicineListScreen
import com.darooyad.ui.calendar.CalendarScreen
import com.darooyad.ui.settings.SettingsScreen
import com.darooyad.ui.theme.DarooYadTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as DarooYadApp
        setContent {
            DarooYadTheme {
                MainContent(repository = app.repository)
            }
        }
    }
}

@Composable
private fun MainContent(repository: com.darooyad.data.repository.MedicineRepository) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val showBottomBar = currentRoute in listOf(
        "home", "medicines", "calendar", "settings"
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (showBottomBar) {
                BottomNavBar(
                    currentRoute = currentRoute ?: "home",
                    onNavigate = { route ->
                        navController.navigate(route) {
                            popUpTo("home") { inclusive = false }
                            launchSingleTop = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("home") {
                HomeScreen(repository = repository, onAddMedicine = {
                    navController.navigate("add_medicine/-1")
                })
            }
            composable("medicines") {
                MedicineListScreen(
                    repository = repository,
                    onAdd = { navController.navigate("add_medicine/-1") },
                    onEdit = { id -> navController.navigate("add_medicine/$id") }
                )
            }
            composable(
                route = "add_medicine/{medicineId}",
                arguments = listOf(navArgument("medicineId") { type = NavType.LongType })
            ) { backStack ->
                val id = backStack.arguments?.getLong("medicineId") ?: -1L
                AddMedicineScreen(
                    repository = repository,
                    medicineId = id,
                    onBack = { navController.popBackStack() }
                )
            }
            composable("calendar") {
                CalendarScreen(repository = repository)
            }
            composable("settings") {
                SettingsScreen()
            }
        }
    }
}
