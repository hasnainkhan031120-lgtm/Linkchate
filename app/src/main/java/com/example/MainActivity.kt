package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.example.ui.screens.CallScreen
import com.example.ui.screens.ChatDetailScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.ChatViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: ChatViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val isLoggedIn by viewModel.isLoggedIn.collectAsState()
                val showOnboarding by viewModel.showOnboarding.collectAsState()
                val activeChatId by viewModel.activeChatId.collectAsState()
                val activeCallType by viewModel.activeCallType.collectAsState()
                val activeCallName by viewModel.activeCallName.collectAsState()

                Box(modifier = Modifier.fillMaxSize()) {
                    when {
                        showOnboarding -> {
                            OnboardingScreen(onFinish = { viewModel.skipOnboarding() })
                        }
                        !isLoggedIn -> {
                            LoginScreen(
                                onLoginSuccess = { email, name ->
                                    viewModel.login(email, name)
                                }
                            )
                        }
                        activeChatId != null -> {
                            ChatDetailScreen(
                                viewModel = viewModel,
                                onBack = { viewModel.selectChat(null) }
                            )
                        }
                        else -> {
                            HomeScreen(
                                viewModel = viewModel,
                                onNavigateToChat = {}
                            )
                        }
                    }

                    // Call Overlay
                    if (activeCallType != null) {
                        CallScreen(
                            callerName = activeCallName,
                            callType = activeCallType!!,
                            onHangUp = { viewModel.endCall() }
                        )
                    }
                }
            }
        }
    }
}

