package com.hivemind.spellingbee

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hivemind.spellingbee.game.SpellingBeeViewModel
import com.hivemind.spellingbee.ui.SpellingBeeApp
import com.hivemind.spellingbee.ui.theme.HiveMindTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HiveMindTheme {
                val vm: SpellingBeeViewModel = viewModel()
                SpellingBeeApp(viewModel = vm)
            }
        }
    }
}
