package com.example.civiccomplainttracker

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.civiccomplainttracker.ui.screens.ComplaintDetailScreen
import com.example.civiccomplainttracker.ui.screens.ComplaintListScreen
import com.example.civiccomplainttracker.ui.screens.ReportComplaintScreen
import com.example.civiccomplainttracker.ui.screens.StartScreen
import com.example.civiccomplainttracker.ui.screens.AdminLoginScreen
import com.example.civiccomplainttracker.ui.theme.CivicTheme
import com.example.civiccomplainttracker.vm.ComplaintViewModel

class MainActivity : ComponentActivity() {
    private val vm: ComplaintViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val permissionLauncher = registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { }
        permissionLauncher.launch(arrayOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ))

        setContent {
            CivicTheme {
                val nav = rememberNavController()
                Scaffold { padding ->
                    NavHost(
                        navController = nav,
                        startDestination = "start",
                        modifier = Modifier.padding(padding)
                    ) {
                        composable("start") {
                            StartScreen(
                                onUser = { nav.navigate("list") },
                                onAdmin = { nav.navigate("adminLogin") }
                            )
                        }
                        composable("adminLogin") {
                            AdminLoginScreen(
                                onBack = { nav.popBackStack() },
                                onSuccess = { nav.navigate("admin") }
                            )
                        }
                        composable("list") {
                            val complaints by vm.listState.collectAsState(initial = emptyList())
                            ComplaintListScreen(
                                state = complaints,
                                onRefresh = { vm.refresh() },
                                onOpen = { id -> nav.navigate("detail/$id?admin=false") },
                                onCreate = { nav.navigate("report") },
                                showReport = true
                            )
                        }
                        composable("admin") {
                            val complaints by vm.listState.collectAsState(initial = emptyList())
                            ComplaintListScreen(
                                state = complaints,
                                onRefresh = { vm.refresh() },
                                onOpen = { id -> nav.navigate("detail/$id?admin=true") },
                                onCreate = {},
                                showReport = false
                            )
                        }
                        composable("report") {
                            ReportComplaintScreen(
                                onSubmit = { req, callback -> vm.submit(req, callback) },
                                onBack = { nav.popBackStack() }
                            )
                        }
                        composable(
                            route = "detail/{id}?admin={admin}",
                            arguments = listOf(
                                navArgument("id") { type = NavType.StringType },
                                navArgument("admin") { type = NavType.BoolType; defaultValue = false }
                            )
                        ) {
                            val id = it.arguments?.getString("id") ?: return@composable
                            val isAdmin = it.arguments?.getBoolean("admin") ?: false
                            val complaint by vm.observeComplaint(id).collectAsState(initial = null)
                            ComplaintDetailScreen(
                                complaint = complaint,
                                onBack = { nav.popBackStack() },
                                onUpdateStatus = { s -> vm.updateStatus(id, s) },
                                isAdmin = isAdmin
                            )
                        }
                    }
                }
            }
        }
    }
}

