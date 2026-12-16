package com.ali.internetdoctor2.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ali.internetdoctor2.diagnosis.ProblemAnalyzer
import com.ali.internetdoctor2.data.DiagnosisResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val _diagnosisResult = MutableStateFlow<DiagnosisResult?>(null)
    val diagnosisResult: StateFlow<DiagnosisResult?> = _diagnosisResult
    private val analyzer = ProblemAnalyzer(application)
    
    fun diagnoseNetwork() {
        viewModelScope.launch {
            try {
                _diagnosisResult.value = analyzer.analyzeNetwork()
            } catch (e: Exception) {
                _diagnosisResult.value = DiagnosisResult(false, "خطا: ${e.message}", null)
            }
        }
    }
}
