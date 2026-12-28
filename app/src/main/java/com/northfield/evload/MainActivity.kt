package com.northfield.evload

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.northfield.evload.ui.EvLoadApp
import com.northfield.evload.ui.viewmodel.EvLoadViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: EvLoadViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val launchAction = intent?.action

        setContent {
            var handledLaunchAction by rememberSaveable { mutableStateOf(false) }
            LaunchedEffect(handledLaunchAction) {
                if (!handledLaunchAction) {
                    viewModel.applyShortcutAction(launchAction)
                    handledLaunchAction = true
                }
            }
            EvLoadApp(viewModel = viewModel)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        viewModel.applyShortcutAction(intent.action)
    }

    override fun onResume() {
        super.onResume()
        viewModel.onAppResumed()
    }
}
