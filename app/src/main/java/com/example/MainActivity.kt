package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.AuthUiState
import com.example.ui.AuthViewModel
import com.example.ui.ChatScreen
import com.example.ui.ChatViewModel
import com.example.ui.SignInScreen
import com.example.ui.theme.SadduAITheme
import com.example.util.configureAppCheck

class MainActivity : ComponentActivity() {

    private val authViewModel: AuthViewModel by viewModels()
    private val chatViewModel: ChatViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Mandatory App Check configuration with launch intent before any UI or Firebase operations
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        // STEP 2: Initialize UI with reactive Auth Gate
        setContent {
            SadduAITheme {
                AppRoot(
                    authViewModel = authViewModel,
                    chatViewModel = chatViewModel
                )
            }
        }
    }
}

@Composable
fun AppRoot(
    authViewModel: AuthViewModel,
    chatViewModel: ChatViewModel
) {
    val authState by authViewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Crossfade(targetState = authState, label = "auth_screen_crossfade") { state ->
        when (state) {
            is AuthUiState.Authenticated -> {
                ChatScreen(
                    viewModel = chatViewModel,
                    currentUser = state.user,
                    onSignOut = { authViewModel.signOut(context) }
                )
            }
            else -> {
                SignInScreen(
                    viewModel = authViewModel
                )
            }
        }
    }
}
