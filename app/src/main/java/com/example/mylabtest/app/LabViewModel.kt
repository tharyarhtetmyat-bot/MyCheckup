package com.example.mylabtest.app

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class BiomarkerPreset(
    val category: LabCategory,
    val name: String,
    val unit: String,
    val refMin: Double?,
    val refMax: Double?,
    val referenceNote: String = "WHO (Asia)"
)

val DEFAULT_PRESETS = listOf(
    // Blood Sugar (WHO Asia / fasting & HbA1c general reference ranges)
    BiomarkerPreset(LabCategory.BLOOD_SUGAR, "Fasting Blood Glucose", "mg/dL", 70.0, 100.0, "WHO (Asia)"),
    BiomarkerPreset(LabCategory.BLOOD_SUGAR, "2-Hr Postprandial Glucose", "mg/dL", 70.0, 140.0, "WHO (Asia)"),
    BiomarkerPreset(LabCategory.BLOOD_SUGAR, "HbA1c", "%", 4.0, 5.6, "WHO (Asia)"),

    // HBV & Liver (WHO Asia)
    BiomarkerPreset(LabCategory.HBV, "HBV Viral Load (DNA)", "IU/mL", 0.0, 20.0, "WHO (Asia)"),
    BiomarkerPreset(LabCategory.HBV, "HBsAg Quantitative", "IU/mL", 0.0, 0.05, "WHO (Asia)"),
    BiomarkerPreset(LabCategory.HBV, "ALT (SGPT)", "U/L", 7.0, 40.0, "WHO (Asia)"),
    BiomarkerPreset(LabCategory.HBV, "AST (SGOT)", "U/L", 8.0, 40.0, "WHO (Asia)"),

    // Kidney (WHO Asia)
    BiomarkerPreset(LabCategory.KIDNEY, "Creatinine", "mg/dL", 0.6, 1.2, "WHO (Asia)"),
    BiomarkerPreset(LabCategory.KIDNEY, "Blood Urea Nitrogen (BUN)", "mg/dL", 7.0, 20.0, "WHO (Asia)"),
    BiomarkerPreset(LabCategory.KIDNEY, "eGFR", "mL/min", 90.0, 120.0, "WHO (Asia)"),
    BiomarkerPreset(LabCategory.KIDNEY, "Uric Acid", "mg/dL", 2.6, 7.0, "WHO (Asia)"),

    // HBC / CBC (WHO Asia)
    BiomarkerPreset(LabCategory.HBC, "Hemoglobin (Hb)", "g/dL", 12.0, 17.0, "WHO (Asia)"),
    BiomarkerPreset(LabCategory.HBC, "WBC Count", "10^3/uL", 4.0, 10.0, "WHO (Asia)"),
    BiomarkerPreset(LabCategory.HBC, "Platelets", "10^3/uL", 150.0, 450.0, "WHO (Asia)"),
    BiomarkerPreset(LabCategory.HBC, "Hematocrit (Hct)", "%", 36.0, 50.0, "WHO (Asia)"),

    // General & Others (WHO Asia)
    BiomarkerPreset(LabCategory.GENERAL, "Total Cholesterol", "mg/dL", 125.0, 200.0, "WHO (Asia)"),
    BiomarkerPreset(LabCategory.GENERAL, "Triglycerides", "mg/dL", 35.0, 150.0, "WHO (Asia)"),
    BiomarkerPreset(LabCategory.GENERAL, "HDL Cholesterol", "mg/dL", 40.0, 90.0, "WHO (Asia)"),
    BiomarkerPreset(LabCategory.GENERAL, "LDL Cholesterol", "mg/dL", 0.0, 130.0, "WHO (Asia)"),
    BiomarkerPreset(LabCategory.GENERAL, "Vitamin D (25-OH)", "ng/mL", 30.0, 100.0, "WHO (Asia)"),
    BiomarkerPreset(LabCategory.OTHERS, "TSH", "mIU/L", 0.4, 4.0, "WHO (Asia)")
)

class LabViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = LabDatabase.getDatabase(application).labDao()

    val results: StateFlow<List<LabResult>> = dao.getAllResults()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val folders: StateFlow<List<CustomFolder>> = dao.getAllFolders()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val profile: StateFlow<UserProfile> = dao.getProfile()
        .map { it ?: UserProfile() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserProfile())

    fun addResult(result: LabResult) {
        viewModelScope.launch { dao.insertResult(result) }
    }

    fun deleteResult(result: LabResult) {
        viewModelScope.launch { dao.deleteResult(result) }
    }

    fun addFolder(name: String) {
        val trimmed = name.trim()
        if (trimmed.isNotEmpty()) {
            viewModelScope.launch { dao.insertFolder(CustomFolder(name = trimmed)) }
        }
    }

    fun saveProfile(updated: UserProfile) {
        viewModelScope.launch { dao.saveProfile(updated) }
    }
}