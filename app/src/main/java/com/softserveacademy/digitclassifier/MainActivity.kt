package com.softserveacademy.digitclassifier

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.softserveacademy.digitclassifier.ui.DrawingAction
import com.softserveacademy.digitclassifier.ui.DrawingCanvas
import com.softserveacademy.digitclassifier.ui.DrawingViewModel
import com.softserveacademy.digitclassifier.ui.DrawingViewModelFactory
import com.softserveacademy.digitclassifier.ui.theme.DigitClassifierTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private lateinit var digitClassifier: DigitClassifier

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        digitClassifier = DigitClassifier(this)
        setContent {
            DigitClassifierTheme {
                Scaffold { innerPadding ->
                    // State handling
                    val viewModelFactory = DrawingViewModelFactory(digitClassifier)
                    val viewModel: DrawingViewModel = viewModel(factory = viewModelFactory)
                    val state by viewModel.state.collectAsStateWithLifecycle()
                    val scope = rememberCoroutineScope()

                    Column(modifier = Modifier
                        .fillMaxWidth()
                        .padding(innerPadding)
                    ) {
                        BoxWithConstraints(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(450.dp)
                        ) {
                            val canvasWidth = constraints.maxWidth
                            val canvasHeight = constraints.maxHeight

                            DrawingCanvas(
                                paths = state.paths,
                                onAction = { action ->
                                    scope.launch {
                                        viewModel.onAction(action, canvasWidth, canvasHeight)
                                    }
                                },
                                currentPath = state.currentPath,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        Spacer(modifier = Modifier.height(32.dp))

                        Text("Predicted digit ${state.predictedDigit}")

                        Spacer(modifier = Modifier.height(32.dp))

                        Button(
                            onClick = {
                                scope.launch {
                                    viewModel.onAction(DrawingAction.OnClearCanvas)
                                }
                            }
                        ) {
                            Text("Clear Canvas")
                        }

                    }
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        digitClassifier.close()
    }
}