package com.example.rentcare

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { RentCareTheme { RentCareApp() } }
    }
}

@Composable
fun RentCareApp(vm: AppViewModel = viewModel()) {
    val nav = rememberNavController()
    NavHost(navController = nav, startDestination = "login") {
        composable("login") { LoginScreen(nav, vm) }
        composable("signup") { SignupScreen(nav, vm) }
        composable("profile") { ProfileScreen(nav, vm) }
        composable("notifications") { NotificationsScreen(nav, vm) }
        composable("home") { TenantHome(nav, vm) }
        composable("bills") { BillsScreen(nav, vm) }
        composable(
            "bill/{id}",
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { entry -> BillDetailScreen(nav, vm, entry.arguments?.getInt("id") ?: 0) }
        composable("complaints") { ComplaintsScreen(nav, vm) }
        composable("addComplaint") { AddComplaintScreen(nav, vm) }
        composable("lhome") { LandlordHome(nav, vm) }
        composable("tenants") { TenantsScreen(nav, vm) }
        composable("lbills") { LandlordBillsScreen(nav, vm) }
        composable(
            "billForm/{tenantId}/{billId}",
            arguments = listOf(
                navArgument("tenantId") { type = NavType.IntType },
                navArgument("billId") { type = NavType.IntType }
            )
        ) { entry ->
            BillFormScreen(
                nav, vm,
                entry.arguments?.getInt("tenantId") ?: 0,
                entry.arguments?.getInt("billId") ?: 0
            )
        }
        composable("properties") { PropertiesScreen(nav, vm) }
        composable("lcomplaints") { LandlordComplaintsScreen(nav, vm) }
    }
}