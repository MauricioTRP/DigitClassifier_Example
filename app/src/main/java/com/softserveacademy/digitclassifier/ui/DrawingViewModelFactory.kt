package com.softserveacademy.digitclassifier.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.softserveacademy.digitclassifier.DigitClassifier

class DrawingViewModelFactory(
    private val digitClassifier: DigitClassifier
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DrawingViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return DrawingViewModel(digitClassifier) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}