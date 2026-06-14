package com.example.localbookmanager.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AssignmentReturn
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.localbookmanager.di.AppContainer
import com.example.localbookmanager.ui.addbook.AddBookRoute
import com.example.localbookmanager.ui.borrow.BorrowRoute
import com.example.localbookmanager.ui.dashboard.DashboardRoute
import com.example.localbookmanager.ui.manage.ManageBooksRoute
import com.example.localbookmanager.ui.returnbook.ReturnBookRoute
import com.example.localbookmanager.ui.scanner.ScannerRoute

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavHost(container: AppContainer) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBars = currentRoute != Route.Scanner.route
    val title = BottomRoutes.firstOrNull { it.route == currentRoute }?.title ?: "图书管理"

    Scaffold(
        topBar = {
            if (showBars) {
                TopAppBar(title = { Text(title) })
            }
        },
        bottomBar = {
            if (showBars) {
                NavigationBar {
                    BottomRoutes.forEach { route ->
                        NavigationBarItem(
                            selected = backStackEntry?.destination?.hierarchy?.any { it.route == route.route } == true,
                            onClick = {
                                navController.navigate(route.route) {
                                    popUpTo(Route.Dashboard.route) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = when (route) {
                                        Route.Dashboard -> Icons.Outlined.Home
                                        Route.AddBook -> Icons.Outlined.Add
                                        Route.ManageBooks -> Icons.Outlined.Inventory2
                                        Route.Borrow -> Icons.Outlined.MenuBook
                                        Route.ReturnBook -> Icons.Outlined.AssignmentReturn
                                        Route.Scanner -> Icons.Outlined.Home
                                    },
                                    contentDescription = route.title
                                )
                            },
                            label = { Text(route.title) }
                        )
                    }
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Route.Dashboard.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Route.Dashboard.route) {
                DashboardRoute(
                    dashboardRepository = container.dashboardRepository,
                    borrowRepository = container.borrowRepository
                )
            }
            composable(Route.AddBook.route) { entry ->
                AddBookRoute(
                    bookRepository = container.bookRepository,
                    snackbarHostState = snackbarHostState,
                    savedStateHandle = entry.savedStateHandle,
                    onOpenScanner = { navController.navigate(Route.Scanner.route) }
                )
            }
            composable(Route.ManageBooks.route) {
                ManageBooksRoute(
                    bookRepository = container.bookRepository,
                    snackbarHostState = snackbarHostState
                )
            }
            composable(Route.Borrow.route) { entry ->
                BorrowRoute(
                    bookRepository = container.bookRepository,
                    borrowRepository = container.borrowRepository,
                    snackbarHostState = snackbarHostState,
                    savedStateHandle = entry.savedStateHandle,
                    onOpenScanner = { navController.navigate(Route.Scanner.route) }
                )
            }
            composable(Route.ReturnBook.route) { entry ->
                ReturnBookRoute(
                    borrowRepository = container.borrowRepository,
                    snackbarHostState = snackbarHostState,
                    savedStateHandle = entry.savedStateHandle,
                    onOpenScanner = { navController.navigate(Route.Scanner.route) }
                )
            }
            composable(Route.Scanner.route) {
                ScannerRoute(
                    onBarcodeDetected = { barcode ->
                        navController.previousBackStackEntry?.savedStateHandle?.set(SCANNED_BARCODE_KEY, barcode)
                        navController.popBackStack()
                    },
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
