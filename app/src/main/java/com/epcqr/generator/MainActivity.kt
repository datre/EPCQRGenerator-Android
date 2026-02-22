package com.epcqr.generator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.epcqr.generator.data.DraftsViewModel
import com.epcqr.generator.ui.screens.DraftsScreen
import com.epcqr.generator.ui.screens.SimplePaymentScreen
import com.epcqr.generator.ui.theme.EPCQRTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EPCQRTheme {
                EPCQRApp()
            }
        }
    }
}

@Composable
fun EPCQRApp() {
    val vm: DraftsViewModel = viewModel()
    val navController: NavHostController = rememberNavController()
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick  = {
                        selectedTab = 0
                        navController.navigate("create") {
                            popUpTo("create") { inclusive = true }
                        }
                    },
                    icon  = { Icon(Icons.Filled.QrCode, contentDescription = null) },
                    label = { Text(stringResource(R.string.tab_create)) }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick  = {
                        selectedTab = 1
                        navController.navigate("drafts") {
                            popUpTo("drafts") { inclusive = true }
                        }
                    },
                    icon  = { Icon(Icons.Filled.Folder, contentDescription = null) },
                    label = { Text(stringResource(R.string.tab_drafts)) }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController    = navController,
            startDestination = "create",
            modifier         = Modifier.padding(innerPadding)
        ) {
            composable("create") {
                SimplePaymentScreen(vm = vm, navController = navController)
            }
            composable("drafts") {
                DraftsScreen(vm = vm, navController = navController)
            }
        }
    }
}