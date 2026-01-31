package com.cloudi.task

import android.os.Build.VERSION_CODES.O
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.cloudi.task.navigation.topNavItems
import com.cloudi.task.ui.screens.CalendarScreen
import com.cloudi.task.ui.screens.HomeScreen
import com.cloudi.task.ui.screens.PendingScreen
import com.cloudi.task.ui.screens.ProfileScreen
import com.cloudi.task.ui.screens.RegisterScreen
import com.cloudi.task.ui.screens.SplashScreen
import com.cloudi.task.ui.theme.GrayPrimary
import com.cloudi.task.ui.theme.QuoteSeeTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @RequiresApi(O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            QuoteSeeTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    AppNavigation()
                }
            }
        }
    }
}

@RequiresApi(O)
@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "splash"
    ) {
        composable("splash") {
            SplashScreen(
                onNavigate = {
                    navController.navigate("home") {
                        popUpTo("home") {
                            inclusive = false
                        }
                    }
                }
            )
        }

        composable("register") {
            RegisterScreen(
                onRegisterClick = { navController.popBackStack() },
                onLoginClick = { navController.navigate("login") }
            )
        }

        composable(route = "home") {
            BottomNavigationContainer(navController)
        }

        composable(route = "profile_tab") {
            ProfileScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}

@RequiresApi(O)
@Composable
fun BottomNavigationContainer(mainNavController: NavHostController) {
    val bottomNavController = rememberNavController()

    Scaffold(bottomBar = { BottomBar(bottomNavController, mainNavController) }) { innerPadding ->
        NavHost(
            navController = bottomNavController,
            startDestination = "home_tab",
            modifier = Modifier
                .background(Color.Transparent)
                .padding(innerPadding)
        ) {
            composable("home_tab") {
                HomeScreen(
                    onClick = { type ->
                        bottomNavController.navigate(type) {
                            popUpTo("home_tab") { inclusive = true }
                        }
                    }
                )
            }

            composable("pending") {
                PendingScreen()
            }

            composable("calendar_tab") {
                CalendarScreen()
            }
        }
    }
}

@Composable
fun BottomBar(navController: NavHostController, mainNavController: NavHostController) {
    val items = topNavItems

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar(
        containerColor = Color.Transparent,
        contentColor = Color.Transparent,
        modifier = Modifier
            .background(Color.White, RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
            .height(126.dp)
    ) {
        items.forEach { item ->
            val isSelected = currentRoute == item.route

            NavigationBarItem(
                modifier = Modifier.height(130.dp),
                icon = {
                    Icon(
                        painter = painterResource(item.icon),
                        contentDescription = "Gradient Icon",
                        modifier = Modifier.size(28.dp),
                        tint = if (isSelected) Color.White else GrayPrimary
                    )
                },
                label = {
                    Text(
                        text = item.label,
                        color = GrayPrimary
                    )
                },
                selected = currentRoute == item.route,
                onClick = {
                    if (currentRoute != item.route) {
                        if (item.route == "profile_tab") {
                            mainNavController.navigate(item.route)
                        } else {
                            navController.navigate(item.route) {
                                popUpTo(navController.graph.startDestinationId) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    }
                },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = if (isSelected) GrayPrimary else Color.Transparent
                )
            )
        }
    }
}