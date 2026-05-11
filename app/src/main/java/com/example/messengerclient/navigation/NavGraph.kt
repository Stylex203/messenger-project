package com.example.messengerclient.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.compose.rememberNavController
import com.example.messengerclient.domain.repository.AuthRepository
import com.example.messengerclient.presentation.auth.LoginScreen
import com.example.messengerclient.presentation.auth.LoginViewModel
import com.example.messengerclient.presentation.auth.RegisterScreen
import com.example.messengerclient.presentation.auth.RegisterViewModel
import com.example.messengerclient.presentation.chat.ChatListScreen
import com.example.messengerclient.presentation.chat.ChatListViewModel
import com.example.messengerclient.presentation.chat.ChatScreen
import com.example.messengerclient.presentation.chat.ChatViewModel
import com.example.messengerclient.presentation.home.HomeScreen
import com.example.messengerclient.presentation.users.UsersScreen
import com.example.messengerclient.presentation.users.UsersViewModel
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject

@Composable
fun NavGraph(
    isLoggedIn: Boolean,
    isDarkTheme: Boolean,
    onToggleTheme: (Boolean) -> Unit
) {
    val navController = rememberNavController()
    val authRepository: AuthRepository = koinInject()
    var logoutRequested by remember { mutableStateOf(false) }

    LaunchedEffect(logoutRequested) {
        if (logoutRequested) {
            authRepository.logout()
            navController.navigate(Screen.Login.route) {
                popUpTo(navController.graph.id) { inclusive = true }
                launchSingleTop = true
            }
            logoutRequested = false
        }
    }

    NavHost(
        navController = navController,
        startDestination = if (isLoggedIn) Screen.Home.route else Screen.Login.route
    ) {
        composable(Screen.Login.route) {
            val viewModel: LoginViewModel = koinViewModel()
            LoginScreen(
                viewModel = viewModel,
                onLoginSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(Screen.Register.route)
                }
            )
        }

        composable(Screen.Register.route) {
            val viewModel: RegisterViewModel = koinViewModel()
            RegisterScreen(
                viewModel = viewModel,
                onRegisterSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Register.route) { inclusive = true }
                    }
                },
                onNavigateToLogin = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Home.route) {
            HomeScreen(
                onOpenUsers = { navController.navigate(Screen.Users.route) },
                onOpenChats = { navController.navigate(Screen.Chats.route) },
                onLogout = {
                    logoutRequested = true
                },
                isDarkTheme = isDarkTheme,
                onToggleTheme = onToggleTheme
            )
        }

        composable(Screen.Users.route) {
            val viewModel: UsersViewModel = koinViewModel()
            UsersScreen(
                viewModel = viewModel,
                onChatCreated = { chatId ->
                    navController.navigate(Screen.Chat.createRoute(chatId))
                }
            )
        }

        composable(Screen.Chats.route) {
            val viewModel: ChatListViewModel = koinViewModel()
            ChatListScreen(
                viewModel = viewModel,
                onChatClick = { chatId ->
                    navController.navigate(Screen.Chat.createRoute(chatId))
                }
            )
        }

        composable(
            route = Screen.Chat.route,
            arguments = listOf(
                navArgument("chatId") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val chatId = backStackEntry.arguments?.getLong("chatId") ?: -1L
            val viewModel: ChatViewModel = koinViewModel()
            ChatScreen(
                chatId = chatId,
                viewModel = viewModel
            )
        }
    }
}
