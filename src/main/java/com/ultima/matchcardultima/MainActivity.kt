package com.ultima.matchcardultima

import android.content.pm.ActivityInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import com.ultima.matchcardultima.ui.screens.GameScreen
import com.ultima.matchcardultima.ui.theme.MatchCardUltimaTheme
import com.ultima.matchcardultima.viewmodel.GameViewModel
import com.ultima.matchcardultima.viewmodel.TwoPlayerViewModel

class MainActivity : ComponentActivity() {
    private val gameViewModel: GameViewModel by viewModels()
    private val twoPlayerViewModel: TwoPlayerViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT

        setContent {
            MatchCardUltimaTheme {
                GameScreen(
                    viewModel = gameViewModel,
                    twoPlayerViewModel = twoPlayerViewModel
                )
            }
        }
    }
}