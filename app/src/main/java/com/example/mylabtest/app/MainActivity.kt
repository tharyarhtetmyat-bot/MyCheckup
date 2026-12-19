package com.example.mylabtest.app

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mylabtest.app.R
import kotlinx.coroutines.delay
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private const val REMINDER_CHANNEL_ID = "mycheckup_next_test_reminders"
private const val REMINDER_NOTIFICATION_ID = 4091

enum class DarkModeOption(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark")
}

data class AppPreferences(
    val showRangeBadges: Boolean = true,
    val testRemindersEnabled: Boolean = true
)

internal data class CustomDefaultRef(
    val min: Double?,
    val max: Double?
)

private data class AppPalette(
    val isDark: Boolean,
    val bg: Color,
    val surface: Color,
    val folderBg: Color,
    val folderExpandedBg: Color,
    val ink: Color,
    val onPrimary: Color,
    val muted: Color,
    val border: Color,
    val warningBg: Color,
    val warningBorder: Color,
    val warningInk: Color,
    val scheduleBg: Color,
    val scheduleBorder: Color,
    val scheduleInk: Color
)

private val LightPalette = AppPalette(
    isDark = false,
    bg = Color(0xFFFFFFFF),
    surface = Color(0xFFF5F5F5),
    folderBg = Color(0xFFF7F7F7),
    folderExpandedBg = Color(0xFFECECEC),
    ink = Color(0xFF111111),
    onPrimary = Color(0xFFFFFFFF),
    muted = Color(0xFF666666),
    border = Color(0xFFE0E0E0),
    warningBg = Color(0xFFFFEBEE),
    warningBorder = Color(0xFFC62828),
    warningInk = Color(0xFFB71C1C),
    scheduleBg = Color(0xFFE8F5E9),
    scheduleBorder = Color(0xFF2E7D32),
    scheduleInk = Color(0xFF1B5E20)
)

private val DarkPalette = AppPalette(
    isDark = true,
    bg = Color(0xFF0E1012),
    surface = Color(0xFF181B1F),
    folderBg = Color(0xFF15181C),
    folderExpandedBg = Color(0xFF1F242A),
    ink = Color(0xFFF3F4F6),
    onPrimary = Color(0xFF0E1012),
    muted = Color(0xFF9CA3AF),
    border = Color(0xFF2B3036),
    warningBg = Color(0xFF2B1418),
    warningBorder = Color(0xFFEF5350),
    warningInk = Color(0xFFFF8A80),
    scheduleBg = Color(0xFF122618),
    scheduleBorder = Color(0xFF4CAF50),
    scheduleInk = Color(0xFF81C784)
)

private val LocalAppPalette = staticCompositionLocalOf { LightPalette }

private fun buildColorScheme(palette: AppPalette): ColorScheme =
    if (palette.isDark) {
        darkColorScheme(
            primary = palette.ink,
            onPrimary = palette.onPrimary,
            primaryContainer = palette.surface,
            onPrimaryContainer = palette.ink,
            secondary = Color(0xFFD1D5DB),
            onSecondary = palette.bg,
            secondaryContainer = palette.surface,
            onSecondaryContainer = palette.ink,
            background = palette.bg,
            onBackground = palette.ink,
            surface = palette.bg,
            onSurface = palette.ink,
            surfaceVariant = palette.surface,
            onSurfaceVariant = palette.muted,
            outline = palette.border,
            outlineVariant = palette.border,
            error = palette.warningInk,
            onError = palette.bg,
            errorContainer = palette.warningBg,
            onErrorContainer = palette.warningInk
        )
    } else {
        lightColorScheme(
            primary = palette.ink,
            onPrimary = palette.onPrimary,
            primaryContainer = palette.surface,
            onPrimaryContainer = palette.ink,
            secondary = Color(0xFF333333),
            onSecondary = palette.onPrimary,
            secondaryContainer = palette.surface,
            onSecondaryContainer = palette.ink,
            background = palette.bg,
            onBackground = palette.ink,
            surface = palette.bg,
            onSurface = palette.ink,
            surfaceVariant = palette.surface,
            onSurfaceVariant = palette.muted,
            outline = palette.border,
            outlineVariant = palette.border,
            error = palette.warningInk,
            onError = palette.onPrimary,
            errorContainer = palette.warningBg,
            onErrorContainer = palette.warningInk
        )
    }

private val utcDateFormatter = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
    timeZone = TimeZone.getTimeZone("UTC")
}

private fun todayDateString(): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

private fun formatUtcMillisToDate(millis: Long): String =
    utcDateFormatter.format(Date(millis))

internal class NextTestReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prefs = context.getSharedPreferences("mylab_prefs", Context.MODE_PRIVATE)
        if (!prefs.getBoolean("test_reminders_enabled", true)) return

        val dateText = intent.getStringExtra("next_test_date").orEmpty()
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                REMINDER_CHANNEL_ID,
                "Next Checkup Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Notifications for scheduled upcoming lab or imaging checkups"
            }
            manager.createNotificationChannel(channel)
        }

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, REMINDER_CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle("MyCheckup Reminder")
            .setContentText(
                if (dateText.isNotBlank()) "Your next checkup is scheduled for $dateText."
                else "You have a scheduled checkup reminder."
            )
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        manager.notify(REMINDER_NOTIFICATION_ID, notification)
    }
}

private fun scheduleNextTestNotification(context: Context, dateStr: String) {
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    val intent = Intent(context, NextTestReminderReceiver::class.java).apply {
        putExtra("next_test_date", dateStr)
    }
    val pendingIntent = PendingIntent.getBroadcast(
        context,
        REMINDER_NOTIFICATION_ID,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    alarmManager.cancel(pendingIntent)
    if (dateStr.isBlank()) return

    val prefs = context.getSharedPreferences("mylab_prefs", Context.MODE_PRIVATE)
    if (!prefs.getBoolean("test_reminders_enabled", true)) return

    val parsed = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(dateStr) ?: return
    val cal = Calendar.getInstance().apply {
        time = parsed
        set(Calendar.HOUR_OF_DAY, 9)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    if (cal.timeInMillis <= System.currentTimeMillis()) return

    alarmManager.setAndAllowWhileIdle(
        AlarmManager.RTC_WAKEUP,
        cal.timeInMillis,
        pendingIntent
    )
}

private fun sendTestReminderNotification(context: Context, dateStr: String) {
    val intent = Intent(context, NextTestReminderReceiver::class.java).apply {
        putExtra("next_test_date", dateStr.ifBlank { todayDateString() })
    }
    context.sendBroadcast(intent)
}

private fun loadScheduledNextTestDate(context: Context): String =
    context.getSharedPreferences("mylab_prefs", Context.MODE_PRIVATE)
        .getString("next_test_date", "") ?: ""

private fun saveScheduledNextTestDate(context: Context, date: String) {
    context.getSharedPreferences("mylab_prefs", Context.MODE_PRIVATE)
        .edit()
        .putString("next_test_date", date)
        .apply()
}

private fun loadSavedGender(context: Context): String =
    context.getSharedPreferences("mylab_prefs", Context.MODE_PRIVATE)
        .getString("user_gender", "") ?: ""

private fun saveUserGender(context: Context, gender: String) {
    context.getSharedPreferences("mylab_prefs", Context.MODE_PRIVATE)
        .edit()
        .putString("user_gender", gender)
        .apply()
}

private fun loadDarkModeOption(context: Context): DarkModeOption {
    val raw = context.getSharedPreferences("mylab_prefs", Context.MODE_PRIVATE)
        .getString("dark_mode", DarkModeOption.SYSTEM.name)
    return DarkModeOption.entries.firstOrNull { it.name == raw } ?: DarkModeOption.SYSTEM
}

private fun saveDarkModeOption(context: Context, option: DarkModeOption) {
    context.getSharedPreferences("mylab_prefs", Context.MODE_PRIVATE)
        .edit()
        .putString("dark_mode", option.name)
        .apply()
}

private fun loadAppPreferences(context: Context): AppPreferences {
    val prefs = context.getSharedPreferences("mylab_prefs", Context.MODE_PRIVATE)
    return AppPreferences(
        showRangeBadges = prefs.getBoolean("show_range_badges", true),
        testRemindersEnabled = prefs.getBoolean("test_reminders_enabled", true)
    )
}

private fun saveAppPreferences(context: Context, value: AppPreferences) {
    context.getSharedPreferences("mylab_prefs", Context.MODE_PRIVATE)
        .edit()
        .putBoolean("show_range_badges", value.showRangeBadges)
        .putBoolean("test_reminders_enabled", value.testRemindersEnabled)
        .remove("app_lock_enabled")
        .apply()
}

internal fun customRefKey(biomarker: String): String =
    biomarker.trim().lowercase(Locale.US)

private fun loadCustomDefaultRefs(context: Context): Map<String, CustomDefaultRef> {
    val prefs = context.getSharedPreferences("mylab_custom_refs", Context.MODE_PRIVATE)
    return prefs.all.mapNotNull { (key, raw) ->
        val str = raw as? String ?: return@mapNotNull null
        val parts = str.split("|")
        if (parts.size != 2) return@mapNotNull null
        val min = parts[0].toDoubleOrNull()
        val max = parts[1].toDoubleOrNull()
        if (min == null && max == null) null else key to CustomDefaultRef(min, max)
    }.toMap()
}

private fun saveCustomDefaultRef(
    context: Context,
    biomarker: String,
    min: Double?,
    max: Double?
) {
    val key = customRefKey(biomarker)
    if (key.isBlank()) return
    val editor = context.getSharedPreferences("mylab_custom_refs", Context.MODE_PRIVATE).edit()
    if (min == null && max == null) {
        editor.remove(key)
    } else {
        editor.putString(key, "${min ?: ""}|${max ?: ""}")
    }
    editor.apply()
}

private fun clearCustomDefaultRef(context: Context, biomarker: String) {
    val key = customRefKey(biomarker)
    if (key.isBlank()) return
    context.getSharedPreferences("mylab_custom_refs", Context.MODE_PRIVATE)
        .edit()
        .remove(key)
        .apply()
}

private fun loadImagingAttachments(context: Context): Map<String, String> {
    val prefs = context.getSharedPreferences("mylab_imaging_paths", Context.MODE_PRIVATE)
    return prefs.all.mapNotNull { (k, v) ->
        val path = v as? String
        if (path != null && File(path).exists()) k to path else null
    }.toMap()
}

private fun saveImagingAttachment(context: Context, key: String, path: String?) {
    val editor = context.getSharedPreferences("mylab_imaging_paths", Context.MODE_PRIVATE).edit()
    if (path.isNullOrBlank()) editor.remove(key) else editor.putString(key, path)
    editor.apply()
}

private fun createImagingCaptureFile(context: Context): Pair<File, Uri> {
    val dir = File(context.filesDir, "imaging_attachments").apply { mkdirs() }
    val outFile = File(dir, "scan_${System.currentTimeMillis()}.jpg")
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
    return outFile to uri
}

private fun copyImagingUriToStorage(context: Context, uri: Uri): String? {
    val dir = File(context.filesDir, "imaging_attachments").apply { mkdirs() }
    val outFile = File(dir, "scan_${System.currentTimeMillis()}.jpg")
    context.contentResolver.openInputStream(uri)?.use { input ->
        FileOutputStream(outFile).use { output ->
            input.copyTo(output)
        }
        return outFile.absolutePath
    }
    return null
}

private fun pendingImagingKeyFor(item: LabResult): String =
    "pending_${item.biomarker.trim().lowercase(Locale.US)}_${item.date}"

private fun imagingKeyFor(item: LabResult): String =
    if (item.id != 0L) "id_${item.id}" else pendingImagingKeyFor(item)

private data class CsvExportResult(
    val fileName: String,
    val file: File
)

private fun shareLabResultsCsv(context: Context, results: List<LabResult>): CsvExportResult {
    val dir = File(context.cacheDir, "exports").apply { mkdirs() }
    val file = File(dir, "mycheckup_export_${todayDateString()}.csv")
    val header = "id,date,category,custom_group,biomarker,value,unit,ref_min,ref_max,next_test_date,show_on_home"
    val rows = results.joinToString("\n") { r ->
        listOf(
            r.id,
            r.date,
            r.category,
            r.customGroup,
            r.biomarker,
            r.value,
            r.unit,
            r.refMin ?: "",
            r.refMax ?: "",
            r.nextTestDate,
            r.showOnHome
        ).joinToString(",") { field ->
            val s = field.toString().replace("\"", "\"\"")
            "\"$s\""
        }
    }
    file.writeText("$header\n$rows\n")
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/csv"
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, "Export MyCheckup CSV"))
    return CsvExportResult(fileName = file.name, file = file)
}

private fun parseCsvLine(line: String): List<String> {
    val fields = mutableListOf<String>()
    val current = StringBuilder()
    var inQuotes = false
    var i = 0
    while (i < line.length) {
        val c = line[i]
        when {
            c == '"' && inQuotes && i + 1 < line.length && line[i + 1] == '"' -> {
                current.append('"')
                i++
            }
            c == '"' -> inQuotes = !inQuotes
            c == ',' && !inQuotes -> {
                fields.add(current.toString())
                current.clear()
            }
            else -> current.append(c)
        }
        i++
    }
    fields.add(current.toString())
    return fields
}

private fun parseLabResultsCsvText(csvText: String): List<LabResult> {
    val lines = csvText
        .lineSequence()
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .toList()
    if (lines.isEmpty()) return emptyList()

    val startIndex = if (lines.first().lowercase().startsWith("id,date,")) 1 else 0
    return lines.drop(startIndex).mapNotNull { line ->
        val cols = parseCsvLine(line)
        if (cols.size < 7) return@mapNotNull null
        val date = cols.getOrElse(1) { todayDateString() }.trim().ifBlank { todayDateString() }
        val category = cols.getOrElse(2) { "Custom Test" }.trim().ifBlank { "Custom Test" }
        val customGroup = cols.getOrElse(3) { "" }.trim()
        val biomarker = cols.getOrElse(4) { "" }.trim()
        val value = cols.getOrElse(5) { "" }.trim().toDoubleOrNull() ?: return@mapNotNull null
        val unit = cols.getOrElse(6) { "" }.trim()
        val refMin = cols.getOrElse(7) { "" }.trim().toDoubleOrNull()
        val refMax = cols.getOrElse(8) { "" }.trim().toDoubleOrNull()
        val nextTestDate = cols.getOrElse(9) { "" }.trim()
        val showOnHome = cols.getOrElse(10) { "true" }.trim().toBooleanStrictOrNull() ?: true

        if (biomarker.isBlank()) return@mapNotNull null
        LabResult(
            id = 0,
            category = category,
            customGroup = customGroup,
            biomarker = biomarker,
            value = value,
            unit = unit,
            refMin = refMin,
            refMax = refMax,
            date = date,
            nextTestDate = nextTestDate,
            showOnHome = showOnHome,
            pinnedToHome = showOnHome
        )
    }
}

private fun importLabResultsFromUri(context: Context, uri: Uri): List<LabResult> {
    val text = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
        ?: return emptyList()
    return parseLabResultsCsvText(text)
}

private data class SheetLabPreset(
    val categoryName: String,
    val name: String,
    val unit: String,
    val maleMin: Double? = null,
    val maleMax: Double? = null,
    val femaleMin: Double? = null,
    val femaleMax: Double? = null
)

private val V1_SHEET_CATEGORIES = listOf(
    "Blood Sugar & Diabetes",
    "Liver Function Test (LFT)",
    "Kidney Function Test (KFT / RFT)",
    "Lipid Profile (Cholesterol)",
    "HBV Combo (Viral market)",
    "Virus Infection",
    "Virus Quantitative",
    "Hematology",
    "Iron Status",
    "Diagnostic Imaging"
)

private val V1_SHEET_PRESETS = listOf(
    SheetLabPreset("Blood Sugar & Diabetes", "Fasting Blood Sugar", "mg/dL", 70.0, 100.0, 70.0, 100.0),
    SheetLabPreset("Blood Sugar & Diabetes", "Post Prandial Blood Sugar", "mg/dL", null, 140.0, null, 140.0),
    SheetLabPreset("Blood Sugar & Diabetes", "Random Blood Sugar", "mg/dL", null, 140.0, null, 140.0),
    SheetLabPreset("Blood Sugar & Diabetes", "HbA1c", "%", null, 5.7, null, 5.7),
    SheetLabPreset("Blood Sugar & Diabetes", "Fasting Insulin", "mIU/L", 2.6, 24.9, 2.6, 24.9),

    SheetLabPreset("Liver Function Test (LFT)", "SGOT (AST)", "U/L", 10.0, 40.0, 10.0, 35.0),
    SheetLabPreset("Liver Function Test (LFT)", "SGPT (ALT)", "U/L", 10.0, 40.0, 10.0, 35.0),
    SheetLabPreset("Liver Function Test (LFT)", "Alkaline Phosphatase (ALP)", "U/L", 44.0, 147.0, 44.0, 147.0),
    SheetLabPreset("Liver Function Test (LFT)", "GGT", "U/L", 8.0, 61.0, 5.0, 36.0),
    SheetLabPreset("Liver Function Test (LFT)", "Total Bilirubin", "mg/dL", 0.1, 1.2, 0.1, 1.2),
    SheetLabPreset("Liver Function Test (LFT)", "Direct Bilirubin", "mg/dL", 0.0, 0.3, 0.0, 0.3),
    SheetLabPreset("Liver Function Test (LFT)", "Total Protein", "g/dL", 6.0, 8.3, 6.0, 8.3),
    SheetLabPreset("Liver Function Test (LFT)", "Albumin", "g/dL", 3.5, 5.5, 3.5, 5.5),
    SheetLabPreset("Liver Function Test (LFT)", "Globulin", "g/dL", 2.0, 3.5, 2.0, 3.5),
    SheetLabPreset("Liver Function Test (LFT)", "Alpha-Fetoprotein (AFP)", "IU/mL", null, 5.8, null, 5.8),
    SheetLabPreset("Liver Function Test (LFT)", "A/G Ratio", "ratio", 1.0, 2.0, 1.0, 2.0),

    SheetLabPreset("Kidney Function Test (KFT / RFT)", "Creatinine", "mg/dL", 0.7, 1.3, 0.6, 1.1),
    SheetLabPreset("Kidney Function Test (KFT / RFT)", "Blood Urea", "mg/dL", 15.0, 40.0, 15.0, 40.0),
    SheetLabPreset("Kidney Function Test (KFT / RFT)", "BUN", "mg/dL", 7.0, 20.0, 7.0, 20.0),
    SheetLabPreset("Kidney Function Test (KFT / RFT)", "Uric Acid", "mg/dL", 3.4, 7.0, 2.4, 6.0),
    SheetLabPreset("Kidney Function Test (KFT / RFT)", "eGFR", "mL/min/1.73m²", 60.0, null, 60.0, null),
    SheetLabPreset("Kidney Function Test (KFT / RFT)", "Sodium", "mEq/L", 136.0, 145.0, 136.0, 145.0),
    SheetLabPreset("Kidney Function Test (KFT / RFT)", "Potassium", "mEq/L", 3.5, 5.0, 3.5, 5.0),
    SheetLabPreset("Kidney Function Test (KFT / RFT)", "Urea", "", null, null, null, null),
    SheetLabPreset("Kidney Function Test (KFT / RFT)", "Bicarbonate", "", null, null, null, null),
    SheetLabPreset("Kidney Function Test (KFT / RFT)", "Chloride", "mEq/L", 98.0, 106.0, 98.0, 106.0),

    SheetLabPreset("Lipid Profile (Cholesterol)", "Total Cholesterol", "mg/dL", null, 200.0, null, 200.0),
    SheetLabPreset("Lipid Profile (Cholesterol)", "LDL Cholesterol", "mg/dL", null, 100.0, null, 100.0),
    SheetLabPreset("Lipid Profile (Cholesterol)", "HDL Cholesterol", "mg/dL", 40.0, null, 50.0, null),
    SheetLabPreset("Lipid Profile (Cholesterol)", "Triglycerides", "mg/dL", null, 150.0, null, 150.0),
    SheetLabPreset("Lipid Profile (Cholesterol)", "VLDL Cholesterol", "mg/dL", 5.0, 40.0, 5.0, 40.0),
    SheetLabPreset("Lipid Profile (Cholesterol)", "Total Cholesterol/HDL Ratio", "ratio", null, 5.0, null, 4.5),

    SheetLabPreset("HBV Combo (Viral market)", "HBs Ag", "Positive/Negative"),
    SheetLabPreset("HBV Combo (Viral market)", "HBs Ab", "Positive/Negative"),
    SheetLabPreset("HBV Combo (Viral market)", "Hbe Ag", "Positive/Negative"),
    SheetLabPreset("HBV Combo (Viral market)", "Hbe Ab", "Positive/Negative"),
    SheetLabPreset("HBV Combo (Viral market)", "HBc Ab", "Positive/Negative"),

    SheetLabPreset("Virus Infection", "HBV (Screening)", "Positive/Negative"),
    SheetLabPreset("Virus Infection", "HCV (Screening)", "Positive/Negative"),
    SheetLabPreset("Virus Infection", "HIV (Screening)", "Positive/Negative"),

    SheetLabPreset("Virus Quantitative", "HBV DNA Viral Load (Ultra)", "IU/mL"),
    SheetLabPreset("Virus Quantitative", "HBsAg II Quant", "IU/mL"),
    SheetLabPreset("Virus Quantitative", "HCV RNA Viral Load (RT-{CR)", "IU/mL"),
    SheetLabPreset("Virus Quantitative", "HIV RNA Viral Load", "IU/mL"),

    SheetLabPreset("Hematology", "RBC", "10^6/uL", 4.23, 9.07, 3.98, 10.04),
    SheetLabPreset("Hematology", "WBC", "10^3/uL", 4.63, 6.08, 3.93, 5.22),
    SheetLabPreset("Hematology", "HCT", "%", 40.1, 51.0, 34.1, 44.9),
    SheetLabPreset("Hematology", "ESR", "mm/hr", null, 15.0, null, 20.0),
    SheetLabPreset("Hematology", "PT/INR", "seconds", 11.0, 13.5, 11.0, 13.5),
    SheetLabPreset("Hematology", "Platelet", "10^3/uL", 163.0, 337.0, 182.0, 369.0),

    SheetLabPreset("Iron Status", "Ferritin", "ng/mL", 24.0, 566.0, 11.0, 307.0),
    SheetLabPreset("Iron Status", "Serum Iron", "mcg/dL", 75.0, 180.0, 60.0, 160.0),
    SheetLabPreset("Iron Status", "TIBC", "mcg/dL", 171.0, 105.0, 149.0, 492.0),
    SheetLabPreset("Iron Status", "TSAT", "%", 20.0, 50.0, 20.0, 50.0),

    SheetLabPreset("Diagnostic Imaging", "X-Rays", ""),
    SheetLabPreset("Diagnostic Imaging", "Ultra Sound", ""),
    SheetLabPreset("Diagnostic Imaging", "Mammogram", ""),
    SheetLabPreset("Diagnostic Imaging", "Fibro Scan", ""),
    SheetLabPreset("Diagnostic Imaging", "CT Scan", "")
)

private val NO_REF_RANGE_CATEGORIES = setOf(
    "Diagnostic Imaging",
    "HBV Combo (Viral market)",
    "Virus Infection",
    "Virus Quantitative"
)

private fun isDiagnosticImagingItem(
    categoryName: String = "",
    unit: String = "",
    biomarker: String = ""
): Boolean {
    if (categoryName.equals("Diagnostic Imaging", ignoreCase = true)) return true
    if (unit.trim().equals("Remark", ignoreCase = true)) return true
    val preset = V1_SHEET_PRESETS.firstOrNull { it.name.equals(biomarker.trim(), ignoreCase = true) }
    return preset?.categoryName.equals("Diagnostic Imaging", ignoreCase = true)
}

private fun usesNumericReferenceRange(
    categoryName: String = "",
    unit: String = "",
    biomarker: String = ""
): Boolean {
    if (categoryName in NO_REF_RANGE_CATEGORIES) return false
    val normalizedUnit = unit.trim().lowercase()
    if (normalizedUnit == "remark" || normalizedUnit == "positive/negative") return false
    val preset = V1_SHEET_PRESETS.firstOrNull { it.name.equals(biomarker.trim(), ignoreCase = true) }
    if (preset != null && preset.categoryName in NO_REF_RANGE_CATEGORIES) return false
    return true
}

private data class AdaptiveRefRange(
    val min: Double?,
    val max: Double?,
    val sourceLabel: String
)

private fun resolveAdaptiveReference(
    biomarker: String,
    fallbackMin: Double?,
    fallbackMax: Double?,
    ageYears: Int?,
    gender: String,
    customDefaultRefs: Map<String, CustomDefaultRef> = emptyMap()
): AdaptiveRefRange {
    val custom = customDefaultRefs[customRefKey(biomarker)]
    if (custom != null && (custom.min != null || custom.max != null)) {
        return AdaptiveRefRange(
            min = custom.min,
            max = custom.max,
            sourceLabel = "Custom Default"
        )
    }

    val preset = V1_SHEET_PRESETS.firstOrNull { it.name.equals(biomarker.trim(), ignoreCase = true) }
    val isFemale = gender.equals("Female", ignoreCase = true)
    val isMale = gender.equals("Male", ignoreCase = true)

    if (preset != null) {
        if (preset.name.equals("ESR", ignoreCase = true)) {
            val maxEsr = when {
                isFemale -> if ((ageYears ?: 0) >= 50) 30.0 else 20.0
                else -> if ((ageYears ?: 0) >= 50) 20.0 else 15.0
            }
            return AdaptiveRefRange(null, maxEsr, "V1.0 Lab Test List")
        }
        return when {
            isFemale -> AdaptiveRefRange(preset.femaleMin, preset.femaleMax, "V1.0 Lab Test List")
            isMale -> AdaptiveRefRange(preset.maleMin, preset.maleMax, "V1.0 Lab Test List")
            else -> AdaptiveRefRange(
                min = preset.maleMin ?: preset.femaleMin,
                max = preset.maleMax ?: preset.femaleMax,
                sourceLabel = "V1.0 Lab Test List"
            )
        }
    }

    return AdaptiveRefRange(fallbackMin, fallbackMax, "Custom")
}

private fun evaluateWarningStatus(
    item: LabResult,
    ageYears: Int?,
    gender: String,
    customDefaultRefs: Map<String, CustomDefaultRef>
): String? {
    if (isDiagnosticImagingItem(item.category, item.unit, item.biomarker)) return null
    if (!usesNumericReferenceRange(item.category, item.unit, item.biomarker)) return null

    val resolved = resolveAdaptiveReference(
        biomarker = item.biomarker,
        fallbackMin = item.refMin,
        fallbackMax = item.refMax,
        ageYears = ageYears,
        gender = gender,
        customDefaultRefs = customDefaultRefs
    )
    val min = item.refMin ?: resolved.min
    val max = item.refMax ?: resolved.max

    return when {
        min != null && item.value < min -> "Low"
        max != null && item.value > max -> "High"
        item.isOutOfRange -> item.statusLabel
        else -> null
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            var darkModeOption by remember { mutableStateOf(loadDarkModeOption(context)) }
            val systemDark = isSystemInDarkTheme()
            val isDark = when (darkModeOption) {
                DarkModeOption.SYSTEM -> systemDark
                DarkModeOption.LIGHT -> false
                DarkModeOption.DARK -> true
            }
            val palette = if (isDark) DarkPalette else LightPalette
            val colorScheme = remember(palette) { buildColorScheme(palette) }

            CompositionLocalProvider(LocalAppPalette provides palette) {
                MaterialTheme(colorScheme = colorScheme) {
                    MyCheckupApp(
                        darkModeOption = darkModeOption,
                        onDarkModeChange = { chosen ->
                            darkModeOption = chosen
                            saveDarkModeOption(context, chosen)
                        }
                    )
                }
            }
        }
    }
}

internal data class DraftLabItem(
    val categoryName: String,
    val customGroup: String,
    val biomarker: String,
    val valueText: String,
    val unit: String,
    val refMinText: String,
    val refMaxText: String,
    val date: String,
    val nextTestDate: String,
    val showOnHome: Boolean,
    val imagingPath: String? = null,
    val remark: String = ""
) {
    fun toLabResultOrNull(existingId: Long = 0): LabResult? {
        if (biomarker.isBlank()) return null
        val isImaging = isDiagnosticImagingItem(categoryName, unit, biomarker)
        val numericVal = if (isImaging) {
            valueText.trim().toDoubleOrNull() ?: 0.0
        } else {
            valueText.trim().toDoubleOrNull() ?: return null
        }
        val allowRange = usesNumericReferenceRange(categoryName, unit, biomarker)
        val effectiveGroup = if (isImaging && remark.isNotBlank()) {
            remark.trim()
        } else {
            customGroup.trim()
        }
        return LabResult(
            id = existingId,
            category = categoryName,
            customGroup = effectiveGroup,
            biomarker = biomarker.trim(),
            value = numericVal,
            unit = if (isImaging) "" else unit.trim(),
            refMin = if (allowRange) refMinText.trim().toDoubleOrNull() else null,
            refMax = if (allowRange) refMaxText.trim().toDoubleOrNull() else null,
            date = date.trim().ifBlank { todayDateString() },
            nextTestDate = nextTestDate.trim(),
            showOnHome = true,
            pinnedToHome = true
        )
    }
}

private data class TestTypeChipSummary(
    val title: String,
    val count: Int,
    val chronologicalValues: List<Float>,
    val hasWarning: Boolean
)

@Composable
private fun ImagingThumbnailCard(
    imagePath: String,
    modifier: Modifier = Modifier
) {
    val palette = LocalAppPalette.current
    val bitmap = remember(imagePath) {
        val file = File(imagePath)
        if (file.exists()) BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap() else null
    }
    if (bitmap != null) {
        Surface(
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(1.dp, palette.border),
            modifier = modifier
                .fillMaxWidth()
                .height(150.dp)
        ) {
            Image(
                bitmap = bitmap,
                contentDescription = "Diagnostic imaging attachment",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
private fun ImagingAttachmentPicker(
    imagePath: String?,
    onImageSaved: (String) -> Unit,
    onClearImage: () -> Unit
) {
    val palette = LocalAppPalette.current
    val context = LocalContext.current
    var pendingCapture by remember { mutableStateOf<Pair<File, Uri>?>(null) }
    var cameraError by remember { mutableStateOf<String?>(null) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            copyImagingUriToStorage(context, uri)?.let(onImageSaved)
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success: Boolean ->
        val capture = pendingCapture
        pendingCapture = null
        if (success && capture != null && capture.first.exists() && capture.first.length() > 0L) {
            onImageSaved(capture.first.absolutePath)
        } else {
            capture?.first?.delete()
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Button(
                onClick = {
                    cameraError = null
                    try {
                        val target = createImagingCaptureFile(context)
                        pendingCapture = target
                        cameraLauncher.launch(target.second)
                    } catch (e: Exception) {
                        cameraError = e.message ?: "Unable to open camera."
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.ink,
                    contentColor = palette.onPrimary
                ),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Outlined.PhotoCamera, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Take Photo", fontSize = 13.sp, maxLines = 1)
            }
            OutlinedButton(
                onClick = { galleryLauncher.launch("image/*") },
                border = BorderStroke(1.dp, palette.ink),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Outlined.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(16.dp), tint = palette.ink)
                Spacer(Modifier.width(6.dp))
                Text(
                    if (imagePath.isNullOrBlank()) "Gallery" else "Replace",
                    fontSize = 13.sp,
                    color = palette.ink,
                    maxLines = 1
                )
            }
            if (!imagePath.isNullOrBlank()) {
                OutlinedButton(
                    onClick = onClearImage,
                    border = BorderStroke(1.dp, palette.border),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Outlined.DeleteOutline, contentDescription = "Remove photo", modifier = Modifier.size(16.dp), tint = palette.warningInk)
                }
            }
        }
        cameraError?.let { msg ->
            Text(text = msg, fontSize = 12.sp, color = palette.warningInk)
        }
        if (!imagePath.isNullOrBlank()) {
            ImagingThumbnailCard(imagePath = imagePath)
        }
    }
}

@Composable
private fun UniversalLabFootnoteStrip(
    onOpenDisclaimer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalAppPalette.current
    Surface(
        color = palette.surface,
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenDisclaimer)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = null,
                    tint = palette.muted,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "Ref ranges vary by assay · Verify with your lab",
                    fontSize = 11.sp,
                    color = palette.muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = "Disclaimer",
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = palette.ink,
                textDecoration = TextDecoration.Underline,
                maxLines = 1
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LabDisclaimerSheet(onDismiss: () -> Unit) {
    val palette = LocalAppPalette.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = palette.bg,
        contentColor = palette.ink
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Reference Range & Clinical Notice",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = palette.ink
            )
            Text(
                text = "Default intervals and flags in MyCheckup are for personal tracking only and do not constitute medical advice, diagnosis, or treatment.",
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = palette.ink
            )
            Text(
                text = "Always verify reference ranges, units, and assay methods directly with your testing laboratory and discuss results with a licensed clinician.",
                fontSize = 13.sp,
                lineHeight = 19.sp,
                color = palette.muted
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyCheckupApp(
    darkModeOption: DarkModeOption = DarkModeOption.SYSTEM,
    onDarkModeChange: (DarkModeOption) -> Unit = {},
    vm: LabViewModel = viewModel()
) {
    val palette = LocalAppPalette.current
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var showAddSheet by remember { mutableStateOf(false) }
    var showCustomAddSheet by remember { mutableStateOf(false) }
    var queuedCustomTests by remember { mutableStateOf<List<DraftLabItem>>(emptyList()) }
    var queuedStandardTests by remember { mutableStateOf<List<DraftLabItem>>(emptyList()) }
    var preselectedCategory by remember { mutableStateOf<String?>(null) }
    var preselectedBiomarker by remember { mutableStateOf<String?>(null) }
    var editingResult by remember { mutableStateOf<LabResult?>(null) }
    var pendingDeleteResult by remember { mutableStateOf<LabResult?>(null) }
    var deleteConfirmStep by remember { mutableIntStateOf(1) }
    var inspectedBiomarkerTitle by remember { mutableStateOf<String?>(null) }
    var showNewFolderDialog by remember { mutableStateOf(false) }
    var scheduledNextDate by remember { mutableStateOf(loadScheduledNextTestDate(context)) }
    var showSchedulePicker by remember { mutableStateOf(false) }
    var savedGender by remember { mutableStateOf(loadSavedGender(context)) }
    var appPreferences by remember { mutableStateOf(loadAppPreferences(context)) }
    var showDisclaimerSheet by remember { mutableStateOf(false) }
    var imagingAttachments by remember { mutableStateOf(loadImagingAttachments(context)) }
    var customDefaultRefs by remember { mutableStateOf(loadCustomDefaultRefs(context)) }

    val onSaveCustomDefaultRef: (String, Double?, Double?) -> Unit = { name, min, max ->
        saveCustomDefaultRef(context, name, min, max)
        customDefaultRefs = loadCustomDefaultRefs(context)
    }
    val onClearCustomDefaultRef: (String) -> Unit = { name ->
        clearCustomDefaultRef(context, name)
        customDefaultRefs = loadCustomDefaultRefs(context)
    }

    val results by vm.results.collectAsState()
    val folders by vm.folders.collectAsState()
    val profile by vm.profile.collectAsState()
    val userAgeYears = remember(profile.age) { profile.age.trim().toIntOrNull() }

    LaunchedEffect(results) {
        val currentPrefs = context.getSharedPreferences("mylab_imaging_paths", Context.MODE_PRIVATE)
        val pendingEntries = currentPrefs.all.filterKeys { it.startsWith("pending_") }
        if (pendingEntries.isEmpty()) return@LaunchedEffect

        var changed = false
        val updatedMap = imagingAttachments.toMutableMap()
        results.forEach { row ->
            if (row.id == 0L) return@forEach
            val pKey = pendingImagingKeyFor(row)
            val path = (pendingEntries[pKey] as? String) ?: updatedMap[pKey]
            if (!path.isNullOrBlank() && File(path).exists()) {
                val idKey = "id_${row.id}"
                saveImagingAttachment(context, idKey, path)
                saveImagingAttachment(context, pKey, null)
                updatedMap[idKey] = path
                updatedMap.remove(pKey)
                changed = true
            }
        }
        if (changed) {
            imagingAttachments = updatedMap
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        scheduleNextTestNotification(context, if (appPreferences.testRemindersEnabled) scheduledNextDate else "")
    }

    fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    fun persistDraftBatch(batch: List<DraftLabItem>) {
        batch.forEach { draft ->
            val saved = draft.toLabResultOrNull() ?: return@forEach
            vm.addResult(saved)
            if (!draft.imagingPath.isNullOrBlank()) {
                val primaryKey = imagingKeyFor(saved)
                val pendingKey = pendingImagingKeyFor(saved)
                saveImagingAttachment(context, primaryKey, draft.imagingPath)
                saveImagingAttachment(context, pendingKey, draft.imagingPath)
                imagingAttachments = imagingAttachments +
                        (primaryKey to draft.imagingPath) +
                        (pendingKey to draft.imagingPath)
            }
        }
    }

    fun requestDeleteTest(item: LabResult) {
        pendingDeleteResult = item
        deleteConfirmStep = 1
    }

    Scaffold(
        containerColor = palette.bg,
        topBar = {
            Column {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = palette.bg,
                        titleContentColor = palette.ink
                    ),
                    title = {
                        if (selectedTab == 0) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_mycheckup_home),
                                    contentDescription = null,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                )
                                Text(
                                    text = "MyCheckup",
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 18.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        } else {
                            Text(
                                text = when (selectedTab) {
                                    1 -> "Test Category"
                                    2 -> "My Test"
                                    else -> "Medical Profile"
                                },
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 18.sp
                            )
                        }
                    },
                    actions = {
                        if (selectedTab == 1) {
                            OutlinedButton(
                                onClick = { showCustomAddSheet = true },
                                border = BorderStroke(1.dp, palette.ink),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = palette.ink,
                                    contentColor = palette.onPrimary
                                ),
                                modifier = Modifier.padding(end = 12.dp)
                            ) {
                                Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Add New tests", fontSize = 13.sp)
                            }
                        } else if (selectedTab != 3) {
                            OutlinedButton(
                                onClick = {
                                    preselectedCategory = null
                                    preselectedBiomarker = null
                                    showAddSheet = true
                                },
                                border = BorderStroke(1.dp, palette.ink),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = palette.ink,
                                    contentColor = palette.onPrimary
                                ),
                                modifier = Modifier.padding(end = 12.dp)
                            ) {
                                Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Add Tests", fontSize = 13.sp)
                            }
                        }
                    }
                )
                HorizontalDivider(thickness = 1.dp, color = palette.border)
            }
        },
        bottomBar = {
            Column {
                if (selectedTab != 3) {
                    HorizontalDivider(thickness = 1.dp, color = palette.border)
                    UniversalLabFootnoteStrip(
                        onOpenDisclaimer = { showDisclaimerSheet = true }
                    )
                }
                HorizontalDivider(thickness = 1.dp, color = palette.border)
                NavigationBar(
                    containerColor = palette.bg,
                    tonalElevation = 0.dp
                ) {
                    NavigationBarItem(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        icon = { Icon(Icons.Outlined.Home, contentDescription = "Home") },
                        label = { Text("Home", fontSize = 11.sp, maxLines = 1) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = palette.ink,
                            selectedTextColor = palette.ink,
                            unselectedIconColor = palette.muted,
                            unselectedTextColor = palette.muted,
                            indicatorColor = palette.surface
                        )
                    )
                    NavigationBarItem(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        icon = { Icon(Icons.Outlined.Category, contentDescription = "Test Category") },
                        label = { Text("Category", fontSize = 11.sp, maxLines = 1) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = palette.ink,
                            selectedTextColor = palette.ink,
                            unselectedIconColor = palette.muted,
                            unselectedTextColor = palette.muted,
                            indicatorColor = palette.surface
                        )
                    )
                    NavigationBarItem(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        icon = { Icon(Icons.Outlined.Assignment, contentDescription = "My Test") },
                        label = { Text("My Test", fontSize = 11.sp, maxLines = 1) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = palette.ink,
                            selectedTextColor = palette.ink,
                            unselectedIconColor = palette.muted,
                            unselectedTextColor = palette.muted,
                            indicatorColor = palette.surface
                        )
                    )
                    NavigationBarItem(
                        selected = selectedTab == 3,
                        onClick = { selectedTab = 3 },
                        icon = { Icon(Icons.Outlined.Person, contentDescription = "Profile") },
                        label = { Text("Profile", fontSize = 11.sp, maxLines = 1) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = palette.ink,
                            selectedTextColor = palette.ink,
                            unselectedIconColor = palette.muted,
                            unselectedTextColor = palette.muted,
                            indicatorColor = palette.surface
                        )
                    )
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(palette.bg)
        ) {
            when (selectedTab) {
                0 -> HomeScreen(
                    results = results,
                    imagingAttachments = imagingAttachments,
                    scheduledNextDate = scheduledNextDate,
                    showRangeBadges = appPreferences.showRangeBadges,
                    remindersEnabled = appPreferences.testRemindersEnabled,
                    userAgeYears = userAgeYears,
                    userGender = savedGender,
                    customDefaultRefs = customDefaultRefs,
                    onScheduleClick = {
                        requestNotificationPermissionIfNeeded()
                        showSchedulePicker = true
                    },
                    onOpenBiomarkerGraph = { inspectedBiomarkerTitle = it }
                )
                1 -> TestCategoryScreen(
                    results = results,
                    userAgeYears = userAgeYears,
                    userGender = savedGender,
                    customDefaultRefs = customDefaultRefs,
                    onAddTestFromPreset = { categoryName, biomarkerName ->
                        preselectedCategory = categoryName
                        preselectedBiomarker = biomarkerName
                        showAddSheet = true
                    },
                    onInspectLoggedBiomarker = { inspectedBiomarkerTitle = it }
                )
                2 -> MyTestArchivesScreen(
                    results = results,
                    imagingAttachments = imagingAttachments,
                    customFolders = folders,
                    onInspectBiomarker = { inspectedBiomarkerTitle = it },
                    onEditResult = { editingResult = it },
                    onDeleteResult = { requestDeleteTest(it) },
                    onAddFolderClick = { showNewFolderDialog = true }
                )
                3 -> ProfileScreen(
                    profile = profile,
                    initialGender = savedGender,
                    darkModeOption = darkModeOption,
                    onDarkModeChange = onDarkModeChange,
                    preferences = appPreferences,
                    onPreferencesChange = { updated ->
                        appPreferences = updated
                        saveAppPreferences(context, updated)
                        if (updated.testRemindersEnabled) {
                            requestNotificationPermissionIfNeeded()
                            scheduleNextTestNotification(context, scheduledNextDate)
                        } else {
                            scheduleNextTestNotification(context, "")
                        }
                    },
                    onSendTestNotification = {
                        requestNotificationPermissionIfNeeded()
                        sendTestReminderNotification(context, scheduledNextDate)
                    },
                    resultCount = results.size,
                    onExportCsv = {
                        shareLabResultsCsv(context, results).fileName
                    },
                    onImportCsvUri = { uri ->
                        val imported = importLabResultsFromUri(context, uri)
                        imported.forEach { vm.addResult(it) }
                        imported.size
                    },
                    onOpenDisclaimer = { showDisclaimerSheet = true },
                    onClearAllResults = {
                        results.forEach {
                            val key = imagingKeyFor(it)
                            saveImagingAttachment(context, key, null)
                            vm.deleteResult(it)
                        }
                        imagingAttachments = emptyMap()
                    },
                    onSave = { updatedProfile, chosenGender ->
                        vm.saveProfile(updatedProfile)
                        savedGender = chosenGender
                        saveUserGender(context, chosenGender)
                    }
                )
            }
        }

        pendingDeleteResult?.let { target ->
            AlertDialog(
                onDismissRequest = {
                    pendingDeleteResult = null
                    deleteConfirmStep = 1
                },
                containerColor = palette.bg,
                titleContentColor = palette.ink,
                textContentColor = palette.muted,
                title = {
                    Text(
                        text = if (deleteConfirmStep == 1) "Delete logged test?" else "Confirm permanent deletion",
                        fontWeight = FontWeight.SemiBold
                    )
                },
                text = {
                    Text(
                        text = if (deleteConfirmStep == 1) {
                            "Remove ${target.biomarker} (${target.date})?"
                        } else {
                            "This is step 2 of 2. ${target.biomarker} and any attached photo will be permanently deleted."
                        }
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (deleteConfirmStep == 1) {
                                deleteConfirmStep = 2
                            } else {
                                val key = imagingKeyFor(target)
                                saveImagingAttachment(context, key, null)
                                imagingAttachments = imagingAttachments - key
                                vm.deleteResult(target)
                                pendingDeleteResult = null
                                deleteConfirmStep = 1
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.warningInk,
                            contentColor = palette.onPrimary
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(if (deleteConfirmStep == 1) "Continue" else "Delete Permanently")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            pendingDeleteResult = null
                            deleteConfirmStep = 1
                        }
                    ) {
                        Text("Cancel", color = palette.muted)
                    }
                }
            )
        }

        if (showDisclaimerSheet) {
            LabDisclaimerSheet(onDismiss = { showDisclaimerSheet = false })
        }

        if (showCustomAddSheet) {
            AddCustomTestSheet(
                customFolders = folders.map { it.name },
                queuedTests = queuedCustomTests,
                onQueueChange = { queuedCustomTests = it },
                customDefaultRefs = customDefaultRefs,
                onSaveCustomDefaultRef = onSaveCustomDefaultRef,
                onClearCustomDefaultRef = onClearCustomDefaultRef,
                onDismiss = { showCustomAddSheet = false },
                onSaveBatchDrafts = { batch ->
                    persistDraftBatch(batch)
                    queuedCustomTests = emptyList()
                    showCustomAddSheet = false
                }
            )
        }

        if (showAddSheet) {
            AddTestSheet(
                initialEdit = null,
                initialCategory = preselectedCategory,
                initialBiomarker = preselectedBiomarker,
                initialImagingPath = null,
                queuedTests = queuedStandardTests,
                onQueueChange = { queuedStandardTests = it },
                customFolders = folders.map { it.name },
                userAgeYears = userAgeYears,
                userGender = savedGender,
                customDefaultRefs = customDefaultRefs,
                onSaveCustomDefaultRef = onSaveCustomDefaultRef,
                onClearCustomDefaultRef = onClearCustomDefaultRef,
                onDismiss = {
                    showAddSheet = false
                    preselectedCategory = null
                    preselectedBiomarker = null
                },
                onSaveBatchDrafts = { batch ->
                    persistDraftBatch(batch)
                    queuedStandardTests = emptyList()
                    showAddSheet = false
                    preselectedCategory = null
                    preselectedBiomarker = null
                }
            )
        }

        editingResult?.let { target ->
            val targetKey = imagingKeyFor(target)
            AddTestSheet(
                initialEdit = target,
                initialCategory = target.category,
                initialBiomarker = target.biomarker,
                initialImagingPath = imagingAttachments[targetKey],
                queuedTests = emptyList(),
                onQueueChange = {},
                customFolders = folders.map { it.name },
                userAgeYears = userAgeYears,
                userGender = savedGender,
                customDefaultRefs = customDefaultRefs,
                onSaveCustomDefaultRef = onSaveCustomDefaultRef,
                onClearCustomDefaultRef = onClearCustomDefaultRef,
                onDismiss = { editingResult = null },
                onSaveBatchDrafts = { batch ->
                    batch.forEach { draft ->
                        val updated = draft.toLabResultOrNull(existingId = target.id) ?: return@forEach
                        vm.addResult(updated)
                        val key = imagingKeyFor(updated)
                        saveImagingAttachment(context, key, draft.imagingPath)
                        imagingAttachments = if (draft.imagingPath.isNullOrBlank()) {
                            imagingAttachments - key
                        } else {
                            imagingAttachments + (key to draft.imagingPath)
                        }
                    }
                    editingResult = null
                }
            )
        }

        inspectedBiomarkerTitle?.let { biomarkerTitle ->
            val matchingSeries = remember(results, biomarkerTitle) {
                results.filter { it.biomarker.equals(biomarkerTitle, ignoreCase = true) }
            }
            BiomarkerGraphDetailSheet(
                title = matchingSeries.firstOrNull()?.biomarker ?: biomarkerTitle,
                entries = matchingSeries,
                imagingAttachments = imagingAttachments,
                userAgeYears = userAgeYears,
                userGender = savedGender,
                customDefaultRefs = customDefaultRefs,
                onDismiss = { inspectedBiomarkerTitle = null },
                onEdit = { editingResult = it },
                onDelete = { requestDeleteTest(it) }
            )
        }

        if (showNewFolderDialog) {
            NewFolderDialog(
                onDismiss = { showNewFolderDialog = false },
                onCreate = { name ->
                    vm.addFolder(name)
                    showNewFolderDialog = false
                }
            )
        }

        if (showSchedulePicker) {
            val pickerState = rememberDatePickerState()
            DatePickerDialog(
                onDismissRequest = { showSchedulePicker = false },
                confirmButton = {
                    TextButton(
                        onClick = {
                            pickerState.selectedDateMillis?.let { millis ->
                                val picked = formatUtcMillisToDate(millis)
                                scheduledNextDate = picked
                                saveScheduledNextTestDate(context, picked)
                                if (appPreferences.testRemindersEnabled) {
                                    scheduleNextTestNotification(context, picked)
                                }
                            }
                            showSchedulePicker = false
                        }
                    ) { Text("Save", color = palette.scheduleInk) }
                },
                dismissButton = {
                    Row {
                        if (scheduledNextDate.isNotBlank()) {
                            TextButton(
                                onClick = {
                                    scheduledNextDate = ""
                                    saveScheduledNextTestDate(context, "")
                                    scheduleNextTestNotification(context, "")
                                    showSchedulePicker = false
                                }
                            ) { Text("Clear", color = palette.warningInk) }
                        }
                        TextButton(onClick = { showSchedulePicker = false }) {
                            Text("Cancel", color = palette.muted)
                        }
                    }
                }
            ) {
                DatePicker(state = pickerState)
            }
        }
    }
}

private data class WarningEntry(
    val result: LabResult,
    val status: String
)

private data class ScheduledTestEntry(
    val date: String,
    val label: String,
    val biomarker: String? = null
)

@Composable
internal fun HomeScreen(
    results: List<LabResult>,
    imagingAttachments: Map<String, String> = emptyMap(),
    scheduledNextDate: String,
    showRangeBadges: Boolean = true,
    remindersEnabled: Boolean = true,
    userAgeYears: Int? = null,
    userGender: String = "",
    customDefaultRefs: Map<String, CustomDefaultRef> = emptyMap(),
    onScheduleClick: () -> Unit,
    onOpenBiomarkerGraph: (String) -> Unit
) {
    val palette = LocalAppPalette.current
    var warningsExpanded by remember { mutableStateOf(false) }
    var nextDatesExpanded by remember { mutableStateOf(false) }

    val latestSixResults = remember(results) { results.take(6) }

    val warningEntries = remember(results, userAgeYears, userGender, customDefaultRefs) {
        results
            .mapNotNull { item ->
                val status = evaluateWarningStatus(item, userAgeYears, userGender, customDefaultRefs)
                if (status != null) WarningEntry(item, status) else null
            }
            .groupBy { it.result.biomarker.trim().lowercase(Locale.US) }
            .map { (_, items) -> items.first() }
    }

    val warningKeySet = remember(warningEntries) {
        warningEntries.map { it.result.biomarker.trim().lowercase(Locale.US) }.toSet()
    }

    val scheduledEntries = remember(results, scheduledNextDate) {
        buildList {
            if (scheduledNextDate.isNotBlank()) {
                add(ScheduledTestEntry(date = scheduledNextDate.trim(), label = "General reminder"))
            }
            results
                .filter { it.nextTestDate.isNotBlank() }
                .forEach { item ->
                    add(
                        ScheduledTestEntry(
                            date = item.nextTestDate.trim(),
                            label = item.biomarker,
                            biomarker = item.biomarker
                        )
                    )
                }
        }
            .distinctBy { "${it.date}|${it.label.lowercase(Locale.US)}" }
            .sortedBy { it.date }
    }

    val upcomingNextDate = scheduledEntries.firstOrNull()?.date

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (remindersEnabled) {
            item(key = "next_test_accordion") {
                val hasScheduled = scheduledEntries.isNotEmpty()
                Surface(
                    color = palette.scheduleBg,
                    border = BorderStroke(1.dp, palette.scheduleBorder),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateContentSize(
                                animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing)
                            )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { nextDatesExpanded = !nextDatesExpanded }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    Icons.Outlined.Event,
                                    contentDescription = null,
                                    tint = palette.scheduleInk,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Column {
                                    Text(
                                        "Next Test Dates",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = palette.scheduleInk
                                    )
                                    Text(
                                        text = when {
                                            nextDatesExpanded -> "Tap to collapse"
                                            hasScheduled -> "${scheduledEntries.size} scheduled (next: $upcomingNextDate) — tap to view"
                                            else -> "No dates scheduled — tap to view"
                                        },
                                        fontSize = 11.sp,
                                        color = palette.scheduleInk
                                    )
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                OutlinedButton(
                                    onClick = onScheduleClick,
                                    border = BorderStroke(1.dp, palette.scheduleBorder),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    modifier = Modifier.height(32.dp)
                                ) {
                                    Text(
                                        if (scheduledNextDate.isBlank()) "Schedule" else "Change",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = palette.scheduleInk
                                    )
                                }
                                Icon(
                                    imageVector = if (nextDatesExpanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                                    contentDescription = if (nextDatesExpanded) "Collapse dates" else "Expand dates",
                                    tint = palette.scheduleInk
                                )
                            }
                        }

                        if (nextDatesExpanded) {
                            HorizontalDivider(thickness = 1.dp, color = palette.scheduleBorder)
                            if (!hasScheduled) {
                                Text(
                                    text = "No scheduled dates yet. Use Schedule to set a reminder date or add one when logging a test.",
                                    fontSize = 13.sp,
                                    color = palette.scheduleInk,
                                    modifier = Modifier.padding(14.dp)
                                )
                            } else {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    scheduledEntries.forEach { entry ->
                                        Card(
                                            colors = CardDefaults.cardColors(containerColor = palette.bg),
                                            border = BorderStroke(1.dp, palette.scheduleBorder),
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable(enabled = entry.biomarker != null) {
                                                    entry.biomarker?.let(onOpenBiomarkerGraph)
                                                }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = entry.date,
                                                        fontWeight = FontWeight.SemiBold,
                                                        fontSize = 14.sp,
                                                        color = palette.scheduleInk
                                                    )
                                                    Text(
                                                        text = entry.label,
                                                        fontSize = 12.sp,
                                                        color = palette.muted
                                                    )
                                                }
                                                if (entry.biomarker != null) {
                                                    Icon(
                                                        Icons.Outlined.ChevronRight,
                                                        contentDescription = "Open test",
                                                        tint = palette.scheduleInk
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item(key = "warnings_accordion") {
            val hasWarnings = warningEntries.isNotEmpty()
            Surface(
                color = if (hasWarnings) palette.warningBg else palette.surface,
                border = BorderStroke(
                    1.dp,
                    if (warningsExpanded && hasWarnings) palette.warningBorder
                    else if (hasWarnings) palette.warningBorder
                    else palette.border
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateContentSize(
                            animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing)
                        )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { warningsExpanded = !warningsExpanded }
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.WarningAmber,
                                contentDescription = null,
                                tint = if (hasWarnings) palette.warningInk else palette.muted,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Test Warnings",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (hasWarnings) palette.warningInk else palette.ink
                                )
                                Text(
                                    text = when {
                                        warningsExpanded -> "Tap to collapse"
                                        hasWarnings -> "${warningEntries.size} out-of-range — tap to view"
                                        else -> "No out-of-range tests"
                                    },
                                    fontSize = 11.sp,
                                    color = if (hasWarnings) palette.warningInk else palette.muted
                                )
                            }
                        }
                        Icon(
                            imageVector = if (warningsExpanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                            contentDescription = if (warningsExpanded) "Collapse warnings" else "Expand warnings",
                            tint = if (hasWarnings) palette.warningInk else palette.ink
                        )
                    }

                    if (warningsExpanded) {
                        HorizontalDivider(
                            thickness = 1.dp,
                            color = if (hasWarnings) palette.warningBorder else palette.border
                        )
                        if (!hasWarnings) {
                            Text(
                                text = "All logged numeric tests are within reference ranges.",
                                fontSize = 13.sp,
                                color = palette.muted,
                                modifier = Modifier.padding(14.dp)
                            )
                        } else {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                warningEntries.forEach { entry ->
                                    val item = entry.result
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = palette.bg),
                                        border = BorderStroke(1.dp, palette.warningBorder),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onOpenBiomarkerGraph(item.biomarker) }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                Icons.Outlined.WarningAmber,
                                                contentDescription = null,
                                                tint = palette.warningInk,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(Modifier.width(10.dp))
                                            Column(Modifier.weight(1f)) {
                                                Text(
                                                    item.biomarker,
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 14.sp,
                                                    color = palette.warningInk
                                                )
                                                Text(
                                                    "${item.value} ${item.unit} (${entry.status}) • ${item.date}",
                                                    fontSize = 12.sp,
                                                    color = palette.warningInk
                                                )
                                            }
                                            Icon(
                                                Icons.Outlined.ChevronRight,
                                                contentDescription = "Open graph",
                                                tint = palette.warningInk
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item(key = "latest_results_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "LATEST TEST RESULTS",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.8.sp,
                    color = palette.muted
                )
                Text(
                    "${latestSixResults.size} of ${results.size.coerceAtMost(6)} shown",
                    fontSize = 11.sp,
                    color = palette.muted
                )
            }
        }

        if (latestSixResults.isEmpty()) {
            item(key = "latest_empty") {
                Card(
                    colors = CardDefaults.cardColors(containerColor = palette.bg),
                    border = BorderStroke(1.dp, palette.border),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "No test results yet. Add a test or check My Test.",
                        modifier = Modifier.padding(16.dp),
                        color = palette.muted,
                        fontSize = 14.sp
                    )
                }
            }
        } else {
            items(latestSixResults, key = { it.id }) { item ->
                val isImaging = isDiagnosticImagingItem(item.category, item.unit, item.biomarker)
                val warningStatus = if (!isImaging) {
                    evaluateWarningStatus(item, userAgeYears, userGender, customDefaultRefs)
                } else null
                val flagged = !isImaging && showRangeBadges && (
                        warningStatus != null || item.biomarker.trim().lowercase(Locale.US) in warningKeySet
                        )
                val hasRange = usesNumericReferenceRange(item.category, item.unit, item.biomarker) &&
                        (item.refMin != null || item.refMax != null)
                val attachedImage = imagingAttachments[imagingKeyFor(item)]
                Card(
                    colors = CardDefaults.cardColors(containerColor = palette.bg),
                    border = BorderStroke(1.dp, if (flagged) palette.warningBorder else palette.border),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenBiomarkerGraph(item.biomarker) }
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.biomarker, fontWeight = FontWeight.Medium, fontSize = 15.sp, color = palette.ink)
                                val subtitle = when {
                                    isImaging && item.customGroup.isNotBlank() ->
                                        "Remark: ${item.customGroup} • ${item.date}"
                                    isImaging -> item.date
                                    hasRange ->
                                        "Ref: ${item.refMin ?: "-"} – ${item.refMax ?: "-"} ${item.unit} • ${item.date}"
                                    else -> item.date
                                }
                                Text(subtitle, fontSize = 12.sp, color = palette.muted)
                                if (item.nextTestDate.isNotBlank()) {
                                    Text(
                                        "Next: ${item.nextTestDate}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = palette.scheduleInk
                                    )
                                }
                            }
                            if (isImaging) {
                                Text(
                                    text = "Remark",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = palette.muted
                                )
                            } else {
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        "${item.value} ${item.unit}",
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 15.sp,
                                        color = if (flagged) palette.warningInk else palette.ink
                                    )
                                    if (showRangeBadges && (warningStatus != null || hasRange)) {
                                        Text(
                                            warningStatus ?: item.statusLabel,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (flagged) palette.warningInk else palette.muted
                                        )
                                    }
                                }
                            }
                        }
                        if (!attachedImage.isNullOrBlank()) {
                            ImagingThumbnailCard(imagePath = attachedImage)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InlineSparkline(
    values: List<Float>,
    strokeColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.width(34.dp).height(16.dp)) {
        if (values.size < 2) {
            drawCircle(
                color = strokeColor,
                radius = 3f,
                center = Offset(size.width / 2f, size.height / 2f)
            )
            return@Canvas
        }
        val minVal = values.min()
        val maxVal = values.max()
        val range = (maxVal - minVal).takeIf { it > 0f } ?: 1f
        val stepX = size.width / (values.size - 1)
        val path = Path()
        values.forEachIndexed { idx, v ->
            val x = idx * stepX
            val y = size.height - ((v - minVal) / range) * size.height
            if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(
            path = path,
            color = strokeColor,
            style = Stroke(width = 2.5f, cap = StrokeCap.Round)
        )
    }
}

private data class CategoryPresetRow(
    val categoryName: String,
    val name: String,
    val rangeText: String,
    val loggedCount: Int
)

@Composable
internal fun TestCategoryScreen(
    results: List<LabResult>,
    userAgeYears: Int?,
    userGender: String,
    customDefaultRefs: Map<String, CustomDefaultRef> = emptyMap(),
    onAddTestFromPreset: (categoryName: String, biomarkerName: String) -> Unit,
    onInspectLoggedBiomarker: (String) -> Unit
) {
    val palette = LocalAppPalette.current
    var query by remember { mutableStateOf("") }
    var debouncedQuery by remember { mutableStateOf("") }
    var expandedCategories by remember { mutableStateOf<Set<String>>(emptySet()) }

    LaunchedEffect(query) {
        if (query.isEmpty()) {
            debouncedQuery = ""
        } else {
            delay(120)
            debouncedQuery = query
        }
    }

    val loggedCountsByName = remember(results) {
        val counts = HashMap<String, Int>(results.size)
        for (r in results) {
            val key = r.biomarker.trim().lowercase()
            counts[key] = (counts[key] ?: 0) + 1
        }
        counts
    }

    val presetRanges = remember(userAgeYears, userGender, customDefaultRefs) {
        val ranges = HashMap<String, String>(V1_SHEET_PRESETS.size)
        for (preset in V1_SHEET_PRESETS) {
            val isImaging = isDiagnosticImagingItem(preset.categoryName, preset.unit, preset.name)
            val hasRange = usesNumericReferenceRange(preset.categoryName, preset.unit, preset.name)
            val ref = if (hasRange) {
                resolveAdaptiveReference(
                    biomarker = preset.name,
                    fallbackMin = preset.maleMin ?: preset.femaleMin,
                    fallbackMax = preset.maleMax ?: preset.femaleMax,
                    ageYears = userAgeYears,
                    gender = userGender,
                    customDefaultRefs = customDefaultRefs
                )
            } else {
                AdaptiveRefRange(null, null, "")
            }
            val rangeText = when {
                isImaging -> "Remark"
                !hasRange -> preset.unit.ifBlank { "Qualitative / Lab" }
                ref.min != null && ref.max != null -> "${ref.min} – ${ref.max} ${preset.unit}"
                ref.max != null -> "< ${ref.max} ${preset.unit}"
                ref.min != null -> "> ${ref.min} ${preset.unit}"
                preset.unit.isNotBlank() -> preset.unit
                else -> "Qualitative / Lab"
            }
            ranges["${preset.categoryName}_${preset.name}"] = rangeText
        }
        ranges
    }

    val groupedCategories = remember(debouncedQuery, loggedCountsByName, presetRanges) {
        val q = debouncedQuery.trim().lowercase()
        val filtered = if (q.isEmpty()) {
            V1_SHEET_PRESETS
        } else {
            V1_SHEET_PRESETS.filter { preset ->
                preset.name.lowercase().contains(q) ||
                        preset.categoryName.lowercase().contains(q) ||
                        preset.unit.lowercase().contains(q)
            }
        }

        val map = LinkedHashMap<String, MutableList<CategoryPresetRow>>()
        for (preset in filtered) {
            val key = "${preset.categoryName}_${preset.name}"
            map.getOrPut(preset.categoryName) { ArrayList() }.add(
                CategoryPresetRow(
                    categoryName = preset.categoryName,
                    name = preset.name,
                    rangeText = presetRanges[key] ?: preset.unit.ifBlank { "Qualitative / Lab" },
                    loggedCount = loggedCountsByName[preset.name.trim().lowercase()] ?: 0
                )
            )
        }
        map.entries.toList()
    }

    val isSearching = debouncedQuery.trim().isNotEmpty()

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(palette.bg)
    ) {
        item(key = "category_search") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search folders or sub-tests") },
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = palette.muted) },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(Icons.Outlined.Close, contentDescription = "Clear", tint = palette.muted)
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                if (!isSearching && groupedCategories.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${groupedCategories.size} CATEGORIES",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.6.sp,
                            color = palette.muted
                        )
                        Text(
                            text = if (expandedCategories.size == groupedCategories.size) "Collapse all" else "Expand all",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = palette.ink,
                            modifier = Modifier.clickable {
                                expandedCategories = if (expandedCategories.size == groupedCategories.size) {
                                    emptySet()
                                } else {
                                    groupedCategories.map { it.key }.toSet()
                                }
                            }
                        )
                    }
                }
            }
        }

        if (groupedCategories.isEmpty()) {
            item(key = "category_empty") {
                Surface(
                    color = palette.surface,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, palette.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No categories or tests match \"${debouncedQuery.trim()}\".",
                        color = palette.muted,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(
                items = groupedCategories,
                key = { (categoryName, _) -> "folder_$categoryName" }
            ) { (categoryName, subTests) ->
                val isExpanded = isSearching || categoryName in expandedCategories
                val totalLoggedInFolder = subTests.sumOf { it.loggedCount }

                Surface(
                    color = palette.folderBg,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, if (isExpanded) palette.ink else palette.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateContentSize(
                                animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing)
                            )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(if (isExpanded) palette.folderExpandedBg else palette.folderBg)
                                .clickable {
                                    if (!isSearching) {
                                        expandedCategories = if (categoryName in expandedCategories) {
                                            expandedCategories - categoryName
                                        } else {
                                            expandedCategories + categoryName
                                        }
                                    }
                                }
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = if (isExpanded) Icons.Outlined.FolderOpen else Icons.Outlined.Folder,
                                    contentDescription = null,
                                    tint = palette.ink,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = categoryName,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 15.sp,
                                        color = palette.ink,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = buildString {
                                            append("${subTests.size} tests")
                                            if (totalLoggedInFolder > 0) append(" • $totalLoggedInFolder logged")
                                        },
                                        fontSize = 12.sp,
                                        color = palette.muted
                                    )
                                }
                            }
                            Icon(
                                imageVector = if (isExpanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                                contentDescription = if (isExpanded) "Collapse" else "Expand",
                                tint = palette.muted
                            )
                        }

                        if (isExpanded) {
                            HorizontalDivider(thickness = 1.dp, color = palette.border)
                            subTests.forEachIndexed { index, subTest ->
                                CategorySubTestRow(
                                    item = subTest,
                                    onAdd = { onAddTestFromPreset(subTest.categoryName, subTest.name) },
                                    onInspect = { onInspectLoggedBiomarker(subTest.name) }
                                )
                                if (index < subTests.lastIndex) {
                                    HorizontalDivider(
                                        thickness = 1.dp,
                                        color = palette.border,
                                        modifier = Modifier.padding(start = 46.dp, end = 14.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CategorySubTestRow(
    item: CategoryPresetRow,
    onAdd: () -> Unit,
    onInspect: () -> Unit
) {
    val palette = LocalAppPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onAdd)
            .padding(start = 46.dp, end = 14.dp, top = 11.dp, bottom = 11.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.name,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                color = palette.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (item.rangeText == "Remark" || item.rangeText == "Positive/Negative") item.rangeText else "Ref: ${item.rangeText}",
                fontSize = 11.sp,
                color = palette.muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(Modifier.width(8.dp))
        if (item.loggedCount > 0) {
            Text(
                text = "${item.loggedCount} logged",
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = palette.ink,
                modifier = Modifier
                    .clickable(onClick = onInspect)
                    .padding(horizontal = 6.dp, vertical = 4.dp)
            )
        }
        Icon(
            imageVector = Icons.Outlined.AddCircleOutline,
            contentDescription = "Log ${item.name}",
            tint = palette.ink,
            modifier = Modifier
                .size(22.dp)
                .clickable(onClick = onAdd)
        )
    }
}

@Composable
fun NewFolderDialog(onDismiss: () -> Unit, onCreate: (String) -> Unit) {
    val palette = LocalAppPalette.current
    var folderName by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.bg,
        titleContentColor = palette.ink,
        textContentColor = palette.ink,
        title = { Text("New Group Tag", fontWeight = FontWeight.SemiBold) },
        text = {
            OutlinedTextField(
                value = folderName,
                onValueChange = { folderName = it },
                label = { Text("Group / Tag Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = { onCreate(folderName) },
                enabled = folderName.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = palette.ink, contentColor = palette.onPrimary),
                shape = RoundedCornerShape(8.dp)
            ) { Text("Create") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = palette.muted) }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyTestArchivesScreen(
    results: List<LabResult>,
    imagingAttachments: Map<String, String> = emptyMap(),
    customFolders: List<CustomFolder>,
    onInspectBiomarker: (String) -> Unit,
    onEditResult: (LabResult) -> Unit,
    onDeleteResult: (LabResult) -> Unit,
    onAddFolderClick: () -> Unit
) {
    val palette = LocalAppPalette.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedTestFilter by remember { mutableStateOf<String?>(null) }

    val warningCount = remember(results) {
        results.count { !isDiagnosticImagingItem(it.category, it.unit, it.biomarker) && it.isOutOfRange }
    }
    val latestDate = remember(results) { results.maxOfOrNull { it.date } ?: "—" }

    val testTypeSummaries = remember(results) {
        results
            .groupBy { it.biomarker.trim().lowercase() }
            .map { (_, items) ->
                val latest = items.first()
                val isImaging = isDiagnosticImagingItem(latest.category, latest.unit, latest.biomarker)
                TestTypeChipSummary(
                    title = latest.biomarker,
                    count = items.size,
                    chronologicalValues = if (isImaging) emptyList() else items.reversed().map { it.value.toFloat() },
                    hasWarning = !isImaging && items.any { it.isOutOfRange }
                )
            }
    }

    val filteredArchive = remember(results, searchQuery, selectedTestFilter) {
        val q = searchQuery.trim().lowercase()
        results.filter { item ->
            val matchesType = selectedTestFilter == null ||
                    item.biomarker.equals(selectedTestFilter, ignoreCase = true)
            val matchesQuery = q.isEmpty() ||
                    item.biomarker.lowercase().contains(q) ||
                    item.date.lowercase().contains(q) ||
                    item.customGroup.lowercase().contains(q) ||
                    item.category.lowercase().contains(q)
            matchesType && matchesQuery
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "archive_summary_strip") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = palette.surface,
                    border = BorderStroke(1.dp, palette.border),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("SUMMARY", fontSize = 10.sp, color = palette.muted, fontWeight = FontWeight.SemiBold)
                        Text("${results.size} tests", fontSize = 16.sp, color = palette.ink, fontWeight = FontWeight.Bold)
                    }
                }
                Surface(
                    color = if (warningCount > 0) palette.warningBg else palette.surface,
                    border = BorderStroke(1.dp, if (warningCount > 0) palette.warningBorder else palette.border),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            "OUT OF RANGE",
                            fontSize = 10.sp,
                            color = if (warningCount > 0) palette.warningInk else palette.muted,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            "$warningCount",
                            fontSize = 16.sp,
                            color = if (warningCount > 0) palette.warningInk else palette.ink,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Surface(
                    color = palette.surface,
                    border = BorderStroke(1.dp, palette.border),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1.2f)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("LATEST TEST", fontSize = 10.sp, color = palette.muted, fontWeight = FontWeight.SemiBold)
                        Text(latestDate, fontSize = 13.sp, color = palette.ink, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        item(key = "archive_search_and_types") {
            Card(
                colors = CardDefaults.cardColors(containerColor = palette.surface),
                border = BorderStroke(1.dp, palette.border),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "MY LOGGED TESTS (${results.size})",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.6.sp,
                            color = palette.muted
                        )
                        Text(
                            "+ Group Tag",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.ink,
                            modifier = Modifier.clickable { onAddFolderClick() }
                        )
                    }

                    Surface(
                        color = palette.bg,
                        border = BorderStroke(1.dp, palette.border),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(42.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 10.dp)
                        ) {
                            Icon(Icons.Outlined.Search, contentDescription = null, tint = palette.muted, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(8.dp))
                            Box(contentAlignment = Alignment.CenterStart, modifier = Modifier.weight(1f)) {
                                if (searchQuery.isEmpty()) {
                                    Text(
                                        text = "Search title, date, or group",
                                        fontSize = 13.sp,
                                        color = palette.muted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                BasicTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    singleLine = true,
                                    textStyle = LocalTextStyle.current.copy(fontSize = 13.sp, color = palette.ink),
                                    cursorBrush = SolidColor(palette.ink),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            if (searchQuery.isNotEmpty() || selectedTestFilter != null) {
                                IconButton(
                                    onClick = {
                                        searchQuery = ""
                                        selectedTestFilter = null
                                    },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(Icons.Outlined.Close, contentDescription = "Clear filter", tint = palette.muted, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }

                    if (testTypeSummaries.isNotEmpty()) {
                        Text("Tap chip to filter • Tap chart icon for full graph:", fontSize = 11.sp, color = palette.muted)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                        ) {
                            FilterChip(
                                selected = selectedTestFilter == null,
                                onClick = { selectedTestFilter = null },
                                label = { Text("All (${results.size})", fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = palette.ink,
                                    selectedLabelColor = palette.onPrimary,
                                    containerColor = palette.bg,
                                    labelColor = palette.ink
                                )
                            )
                            testTypeSummaries.forEach { summary ->
                                val isSelected = selectedTestFilter?.equals(summary.title, ignoreCase = true) == true
                                val activeStroke = when {
                                    isSelected -> palette.onPrimary
                                    summary.hasWarning -> palette.warningInk
                                    else -> palette.ink
                                }
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { selectedTestFilter = if (isSelected) null else summary.title },
                                    label = {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text("${summary.title} (${summary.count})", fontSize = 12.sp)
                                            if (summary.chronologicalValues.isNotEmpty()) {
                                                Spacer(Modifier.width(6.dp))
                                                InlineSparkline(values = summary.chronologicalValues, strokeColor = activeStroke)
                                                Spacer(Modifier.width(4.dp))
                                                IconButton(
                                                    onClick = { onInspectBiomarker(summary.title) },
                                                    modifier = Modifier.size(22.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Outlined.ShowChart,
                                                        contentDescription = "Open ${summary.title} graph",
                                                        tint = activeStroke,
                                                        modifier = Modifier.size(15.dp)
                                                    )
                                                }
                                            }
                                        }
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = palette.ink,
                                        selectedLabelColor = palette.onPrimary,
                                        containerColor = palette.bg,
                                        labelColor = if (summary.hasWarning) palette.warningInk else palette.ink
                                    )
                                )
                            }
                        }
                    }

                    if (customFolders.isNotEmpty()) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                        ) {
                            customFolders.forEach { folder ->
                                AssistChip(
                                    onClick = { searchQuery = folder.name },
                                    border = BorderStroke(1.dp, palette.border),
                                    colors = AssistChipDefaults.assistChipColors(containerColor = palette.bg, labelColor = palette.ink),
                                    label = { Text("# ${folder.name}", fontSize = 11.sp) }
                                )
                            }
                        }
                    }
                }
            }
        }

        if (filteredArchive.isEmpty()) {
            item(key = "archive_empty") {
                Card(
                    colors = CardDefaults.cardColors(containerColor = palette.bg),
                    border = BorderStroke(1.dp, palette.border),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (results.isEmpty()) "No logged tests yet. Tap + Add Tests or pick one from Category."
                        else "No logged tests match your current search or filter.",
                        modifier = Modifier.padding(16.dp),
                        color = palette.muted,
                        fontSize = 14.sp
                    )
                }
            }
        } else {
            items(filteredArchive, key = { it.id }) { item ->
                val isImaging = isDiagnosticImagingItem(item.category, item.unit, item.biomarker)
                val hasRange = usesNumericReferenceRange(item.category, item.unit, item.biomarker) &&
                        (item.refMin != null || item.refMax != null)
                val attachedImage = imagingAttachments[imagingKeyFor(item)]
                Card(
                    colors = CardDefaults.cardColors(containerColor = palette.bg),
                    border = BorderStroke(1.dp, if (!isImaging && item.isOutOfRange) palette.warningBorder else palette.border),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onInspectBiomarker(item.biomarker) }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(item.biomarker, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = palette.ink)
                                    if (!isImaging) {
                                        IconButton(
                                            onClick = { onInspectBiomarker(item.biomarker) },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(Icons.Outlined.ShowChart, contentDescription = "View Graph", tint = palette.muted, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                                if (isImaging) {
                                    val remarkLine = if (item.customGroup.isNotBlank()) {
                                        "Remark: ${item.customGroup} • ${item.date}"
                                    } else {
                                        "Remark • ${item.date}"
                                    }
                                    Text(remarkLine, fontSize = 13.sp, color = palette.muted)
                                } else {
                                    Text(
                                        text = "${item.value} ${item.unit} • ${item.date}",
                                        fontSize = 13.sp,
                                        fontWeight = if (item.isOutOfRange) FontWeight.SemiBold else FontWeight.Normal,
                                        color = if (item.isOutOfRange) palette.warningInk else palette.muted
                                    )
                                }
                                val metaParts = buildList {
                                    if (!isImaging && hasRange) add("Ref: ${item.refMin ?: "-"} – ${item.refMax ?: "-"} ${item.unit}")
                                    if (!isImaging && item.customGroup.isNotBlank()) add("#${item.customGroup}")
                                    if (item.nextTestDate.isNotBlank()) add("Next: ${item.nextTestDate}")
                                    if (!attachedImage.isNullOrBlank()) add("Photo attached")
                                }
                                if (metaParts.isNotEmpty()) {
                                    Text(metaParts.joinToString(" • "), fontSize = 11.sp, color = palette.muted)
                                }
                            }
                            Row {
                                IconButton(onClick = { onEditResult(item) }) {
                                    Icon(Icons.Outlined.Edit, contentDescription = "Edit", tint = palette.ink)
                                }
                                IconButton(onClick = { onDeleteResult(item) }) {
                                    Icon(Icons.Outlined.Delete, contentDescription = "Delete", tint = palette.muted)
                                }
                            }
                        }
                        if (!attachedImage.isNullOrBlank()) {
                            ImagingThumbnailCard(imagePath = attachedImage)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun BiomarkerGraphDetailSheet(
    title: String,
    entries: List<LabResult>,
    imagingAttachments: Map<String, String> = emptyMap(),
    userAgeYears: Int?,
    userGender: String,
    customDefaultRefs: Map<String, CustomDefaultRef> = emptyMap(),
    onDismiss: () -> Unit,
    onEdit: (LabResult) -> Unit,
    onDelete: (LabResult) -> Unit
) {
    val palette = LocalAppPalette.current
    val chronological = remember(entries) { entries.reversed() }
    val latest = entries.firstOrNull()
    val presetMatch = remember(title) {
        V1_SHEET_PRESETS.firstOrNull { it.name.equals(title, ignoreCase = true) }
    }
    val isImaging = isDiagnosticImagingItem(
        categoryName = latest?.category ?: presetMatch?.categoryName ?: "",
        unit = latest?.unit ?: presetMatch?.unit ?: "",
        biomarker = title
    )
    val hasRange = !isImaging && usesNumericReferenceRange(
        categoryName = latest?.category ?: presetMatch?.categoryName ?: "",
        unit = latest?.unit ?: presetMatch?.unit ?: "",
        biomarker = title
    )
    val adaptiveRef = remember(title, latest, userAgeYears, userGender, hasRange, customDefaultRefs) {
        if (hasRange) {
            resolveAdaptiveReference(
                biomarker = title,
                fallbackMin = latest?.refMin,
                fallbackMax = latest?.refMax,
                ageYears = userAgeYears,
                gender = userGender,
                customDefaultRefs = customDefaultRefs
            )
        } else {
            AdaptiveRefRange(null, null, "")
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = palette.bg,
        contentColor = palette.ink
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = palette.ink)
                    val unitStr = latest?.unit ?: presetMatch?.unit ?: ""
                    if (isImaging) {
                        Text("Diagnostic Imaging • Remark", fontSize = 12.sp, color = palette.muted)
                    } else if (hasRange && (adaptiveRef.min != null || adaptiveRef.max != null)) {
                        Text(
                            text = "Ref (${adaptiveRef.sourceLabel}): ${adaptiveRef.min ?: "-"} – ${adaptiveRef.max ?: "-"} $unitStr",
                            fontSize = 12.sp,
                            color = palette.muted
                        )
                    } else if (unitStr.isNotBlank()) {
                        Text(unitStr, fontSize = 12.sp, color = palette.muted)
                    }
                }
                Text("${entries.size} logged", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = palette.muted)
            }

            Spacer(Modifier.height(12.dp))

            if (!isImaging) {
                if (chronological.size >= 2) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = palette.surface),
                        border = BorderStroke(1.dp, palette.border),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().height(175.dp)
                    ) {
                        Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
                            Text(
                                "TREND GRAPH (${chronological.first().date} → ${chronological.last().date})",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.5.sp,
                                color = palette.muted
                            )
                            Spacer(Modifier.height(6.dp))
                            TrendLineChart(values = chronological.map { it.value.toFloat() }, modifier = Modifier.fillMaxSize())
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                } else if (chronological.size == 1) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = palette.surface),
                        border = BorderStroke(1.dp, palette.border),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Add one more ${chronological.first().biomarker} entry to plot a trend line graph.",
                            modifier = Modifier.padding(14.dp),
                            fontSize = 12.sp,
                            color = palette.muted
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                }
            }

            if (entries.isEmpty()) {
                Text("No logged entries for $title.", color = palette.muted, modifier = Modifier.padding(vertical = 24.dp))
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.heightIn(max = 320.dp)
                ) {
                    items(entries, key = { it.id }) { item ->
                        val attachedImage = imagingAttachments[imagingKeyFor(item)]
                        Card(
                            colors = CardDefaults.cardColors(containerColor = palette.bg),
                            border = BorderStroke(1.dp, if (!isImaging && item.isOutOfRange) palette.warningBorder else palette.border),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        if (isImaging) {
                                            Text(
                                                text = if (item.customGroup.isNotBlank()) "Remark: ${item.customGroup}" else "Remark",
                                                fontWeight = FontWeight.SemiBold,
                                                color = palette.ink
                                            )
                                        } else {
                                            val statusSuffix = if (hasRange) " (${item.statusLabel})" else ""
                                            Text(
                                                text = "${item.value} ${item.unit}$statusSuffix",
                                                fontWeight = FontWeight.SemiBold,
                                                color = if (item.isOutOfRange) palette.warningInk else palette.ink
                                            )
                                        }
                                        Text(
                                            text = "Date: ${item.date}" +
                                                    if (item.nextTestDate.isNotBlank()) " • Next: ${item.nextTestDate}" else "",
                                            fontSize = 12.sp,
                                            color = palette.muted
                                        )
                                    }
                                    Row {
                                        IconButton(onClick = { onEdit(item) }) {
                                            Icon(Icons.Outlined.Edit, contentDescription = "Edit", tint = palette.ink)
                                        }
                                        IconButton(onClick = { onDelete(item) }) {
                                            Icon(Icons.Outlined.Delete, contentDescription = "Delete", tint = palette.muted)
                                        }
                                    }
                                }
                                if (!attachedImage.isNullOrBlank()) {
                                    ImagingThumbnailCard(imagePath = attachedImage)
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
fun TrendLineChart(values: List<Float>, modifier: Modifier = Modifier.fillMaxSize()) {
    val palette = LocalAppPalette.current
    Canvas(modifier = modifier.padding(horizontal = 12.dp, vertical = 14.dp)) {
        if (values.size < 2) return@Canvas
        val minVal = values.min()
        val maxVal = values.max()
        val range = (maxVal - minVal).takeIf { it > 0f } ?: 1f

        val stepX = size.width / (values.size - 1)
        val path = Path()

        values.forEachIndexed { index, v ->
            val x = index * stepX
            val y = size.height - ((v - minVal) / range) * size.height
            if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
            drawCircle(color = palette.ink, radius = 7f, center = Offset(x, y))
        }

        drawPath(path = path, color = palette.ink, style = Stroke(width = 3.5f, cap = StrokeCap.Round))
    }
}

@Composable
private fun PreferenceSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val palette = LocalAppPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = palette.ink)
            Text(subtitle, fontSize = 11.sp, color = palette.muted)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = palette.onPrimary,
                checkedTrackColor = palette.ink,
                uncheckedThumbColor = palette.muted,
                uncheckedTrackColor = palette.bg,
                uncheckedBorderColor = palette.border
            )
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    profile: UserProfile,
    initialGender: String,
    darkModeOption: DarkModeOption = DarkModeOption.SYSTEM,
    onDarkModeChange: (DarkModeOption) -> Unit = {},
    preferences: AppPreferences = AppPreferences(),
    onPreferencesChange: (AppPreferences) -> Unit = {},
    onSendTestNotification: () -> Unit = {},
    resultCount: Int = 0,
    onExportCsv: () -> String = { "" },
    onImportCsvUri: (Uri) -> Int = { 0 },
    onOpenDisclaimer: () -> Unit = {},
    onClearAllResults: () -> Unit = {},
    onSave: (UserProfile, String) -> Unit
) {
    val palette = LocalAppPalette.current
    val bloodTypeOptions = listOf("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-")
    val genderOptions = listOf("Female", "Male", "Other")

    var name by remember(profile) { mutableStateOf(profile.name) }
    var age by remember(profile) { mutableStateOf(profile.age) }
    var gender by remember(initialGender) { mutableStateOf(initialGender) }
    var genderExpanded by remember { mutableStateOf(false) }
    var bloodType by remember(profile) { mutableStateOf(profile.bloodType) }
    var bloodTypeExpanded by remember { mutableStateOf(false) }
    var emergency by remember(profile) { mutableStateOf(profile.emergencyContact) }
    var medication by remember(profile) { mutableStateOf(profile.medication) }
    var allergy by remember(profile) { mutableStateOf(profile.allergy) }
    var savedBanner by remember { mutableStateOf(false) }
    var preferencesExpanded by remember { mutableStateOf(false) }
    var exportStatus by remember { mutableStateOf<String?>(null) }
    var showClearConfirm by remember { mutableStateOf(false) }
    var clearCountdown by remember { mutableIntStateOf(5) }

    val csvPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            exportStatus = try {
                val importedCount = onImportCsvUri(uri)
                "Loaded $importedCount records from CSV."
            } catch (_: Exception) {
                "Failed to load selected CSV file."
            }
        }
    }

    LaunchedEffect(showClearConfirm) {
        if (showClearConfirm) {
            clearCountdown = 5
            while (clearCountdown > 0) {
                delay(1000L)
                clearCountdown--
            }
        }
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            containerColor = palette.bg,
            titleContentColor = palette.ink,
            textContentColor = palette.muted,
            title = { Text("Delete all logged tests?", fontWeight = FontWeight.SemiBold) },
            text = {
                Text(
                    if (clearCountdown > 0) {
                        "This permanently removes $resultCount local lab records and attached photos. Confirmation unlocks in ${clearCountdown}s."
                    } else {
                        "This permanently removes $resultCount local lab records and attached photos from this device."
                    }
                )
            },
            confirmButton = {
                Button(
                    enabled = clearCountdown == 0,
                    onClick = {
                        onClearAllResults()
                        showClearConfirm = false
                        exportStatus = "Cleared all local lab records."
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.warningInk, contentColor = palette.onPrimary),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(if (clearCountdown > 0) "Wait (${clearCountdown}s)" else "Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) { Text("Cancel", color = palette.muted) }
            }
        )
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("MEDICAL DETAILS", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.6.sp, color = palette.muted)
        }
        item {
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = age,
                    onValueChange = { age = it },
                    label = { Text("Age") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                ExposedDropdownMenuBox(
                    expanded = genderExpanded,
                    onExpandedChange = { genderExpanded = it },
                    modifier = Modifier.weight(1f)
                ) {
                    OutlinedTextField(
                        value = gender,
                        onValueChange = {},
                        readOnly = true,
                        singleLine = true,
                        label = { Text("Gender") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = genderExpanded) },
                        modifier = Modifier.fillMaxWidth().menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                    )
                    ExposedDropdownMenu(expanded = genderExpanded, onDismissRequest = { genderExpanded = false }, containerColor = palette.bg) {
                        genderOptions.forEach { option ->
                            DropdownMenuItem(text = { Text(option, color = palette.ink) }, onClick = { gender = option; genderExpanded = false })
                        }
                    }
                }
            }
        }
        item {
            ExposedDropdownMenuBox(
                expanded = bloodTypeExpanded,
                onExpandedChange = { bloodTypeExpanded = it },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = bloodType,
                    onValueChange = {},
                    readOnly = true,
                    singleLine = true,
                    label = { Text("Blood Type") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = bloodTypeExpanded) },
                    modifier = Modifier.fillMaxWidth().menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                )
                ExposedDropdownMenu(expanded = bloodTypeExpanded, onDismissRequest = { bloodTypeExpanded = false }, containerColor = palette.bg) {
                    bloodTypeOptions.forEach { option ->
                        DropdownMenuItem(text = { Text(option, color = palette.ink) }, onClick = { bloodType = option; bloodTypeExpanded = false })
                    }
                }
            }
        }
        item {
            OutlinedTextField(value = emergency, onValueChange = { emergency = it }, label = { Text("Emergency Contact") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        }
        item {
            OutlinedTextField(value = medication, onValueChange = { medication = it }, label = { Text("Medication") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
        }
        item {
            OutlinedTextField(value = allergy, onValueChange = { allergy = it }, label = { Text("Allergy") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
        }
        item {
            Button(
                onClick = {
                    onSave(UserProfile(1, name, age, bloodType, emergency, medication, allergy), gender)
                    savedBanner = true
                },
                colors = ButtonDefaults.buttonColors(containerColor = palette.ink, contentColor = palette.onPrimary),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) { Text("Save Medical Profile") }
            if (savedBanner) {
                Spacer(Modifier.height(8.dp))
                Text("Saved locally to device database.", color = palette.muted, fontSize = 13.sp)
            }
        }
        item {
            Spacer(Modifier.height(4.dp))
            HorizontalDivider(thickness = 1.dp, color = palette.border)
            Spacer(Modifier.height(4.dp))
            Surface(
                color = palette.surface,
                border = BorderStroke(1.dp, if (preferencesExpanded) palette.ink else palette.border),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateContentSize(
                            animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing)
                        )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { preferencesExpanded = !preferencesExpanded }
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Preferences & Settings",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.ink
                            )
                            Text(
                                text = if (preferencesExpanded) {
                                    "Tap to collapse"
                                } else {
                                    "${darkModeOption.label} • Reminders ${if (preferences.testRemindersEnabled) "On" else "Off"}"
                                },
                                fontSize = 11.sp,
                                color = palette.muted
                            )
                        }
                        Icon(
                            imageVector = if (preferencesExpanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                            contentDescription = if (preferencesExpanded) "Collapse preferences" else "Expand preferences",
                            tint = palette.ink
                        )
                    }

                    if (preferencesExpanded) {
                        HorizontalDivider(thickness = 1.dp, color = palette.border)

                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Appearance", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = palette.ink)
                                Text("Applies immediately", fontSize = 11.sp, color = palette.muted)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                DarkModeOption.entries.forEach { option ->
                                    FilterChip(
                                        selected = darkModeOption == option,
                                        onClick = { onDarkModeChange(option) },
                                        label = { Text(option.label, fontSize = 12.sp) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = palette.ink,
                                            selectedLabelColor = palette.onPrimary,
                                            containerColor = palette.bg,
                                            labelColor = palette.ink
                                        )
                                    )
                                }
                            }
                        }

                        HorizontalDivider(thickness = 1.dp, color = palette.border)

                        PreferenceSwitchRow(
                            title = "Out-of-Range Flags",
                            subtitle = "Highlight abnormal values and warnings on Home",
                            checked = preferences.showRangeBadges,
                            onCheckedChange = { onPreferencesChange(preferences.copy(showRangeBadges = it)) }
                        )

                        HorizontalDivider(thickness = 1.dp, color = palette.border)

                        PreferenceSwitchRow(
                            title = "Next-Test Reminders",
                            subtitle = "Send a notification on the scheduled next test date",
                            checked = preferences.testRemindersEnabled,
                            onCheckedChange = { onPreferencesChange(preferences.copy(testRemindersEnabled = it)) }
                        )

                        OutlinedButton(
                            onClick = {
                                onSendTestNotification()
                                exportStatus = "Sent test reminder notification."
                            },
                            border = BorderStroke(1.dp, palette.border),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.NotificationsActive,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = palette.ink
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Send Test Notification", fontSize = 13.sp, color = palette.ink)
                        }
                    }
                }
            }
        }
        item {
            Surface(
                color = palette.surface,
                border = BorderStroke(1.dp, palette.border),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("DATA & COMPLIANCE", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.6.sp, color = palette.muted)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                exportStatus = try {
                                    val fileName = onExportCsv()
                                    "Prepared $fileName ($resultCount records)."
                                } catch (_: Exception) {
                                    "Export failed — check FileProvider setup in AndroidManifest."
                                }
                            },
                            border = BorderStroke(1.dp, palette.ink),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Outlined.Download, contentDescription = null, modifier = Modifier.size(16.dp), tint = palette.ink)
                            Spacer(Modifier.width(6.dp))
                            Text("Export CSV", fontSize = 13.sp, color = palette.ink)
                        }
                        OutlinedButton(
                            onClick = {
                                csvPickerLauncher.launch(arrayOf("text/csv", "text/comma-separated-values", "application/csv", "*/*"))
                            },
                            border = BorderStroke(1.dp, palette.border),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Outlined.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp), tint = palette.ink)
                            Spacer(Modifier.width(6.dp))
                            Text("Load CSV", fontSize = 13.sp, color = palette.ink)
                        }
                    }
                    OutlinedButton(
                        onClick = onOpenDisclaimer,
                        border = BorderStroke(1.dp, palette.border),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Outlined.Info, contentDescription = null, modifier = Modifier.size(16.dp), tint = palette.ink)
                        Spacer(Modifier.width(6.dp))
                        Text("Disclaimer", fontSize = 13.sp, color = palette.ink)
                    }
                    OutlinedButton(
                        onClick = { showClearConfirm = true },
                        enabled = resultCount > 0,
                        border = BorderStroke(1.dp, palette.warningBorder),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Outlined.DeleteForever, contentDescription = null, modifier = Modifier.size(16.dp), tint = palette.warningInk)
                        Spacer(Modifier.width(6.dp))
                        Text("Delete All Logged Tests ($resultCount)", fontSize = 13.sp, color = palette.warningInk)
                    }
                    exportStatus?.let { msg -> Text(msg, fontSize = 12.sp, color = palette.muted) }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AddCustomTestSheet(
    customFolders: List<String>,
    queuedTests: List<DraftLabItem>,
    onQueueChange: (List<DraftLabItem>) -> Unit,
    customDefaultRefs: Map<String, CustomDefaultRef> = emptyMap(),
    onSaveCustomDefaultRef: (String, Double?, Double?) -> Unit = { _, _, _ -> },
    onClearCustomDefaultRef: (String) -> Unit = {},
    onDismiss: () -> Unit,
    onSaveBatchDrafts: (List<DraftLabItem>) -> Unit
) {
    val palette = LocalAppPalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val categorySuggestions = remember { listOf("Custom Test") + V1_SHEET_CATEGORIES }
    val unitPresets = remember {
        listOf("mg/dL", "mmol/L", "U/L", "g/dL", "%", "IU/mL", "ng/mL", "mcg/dL", "ratio", "Positive/Negative")
    }

    var categoryName by remember { mutableStateOf("Custom Test") }
    var categoryDropdownExpanded by remember { mutableStateOf(false) }
    var customGroup by remember { mutableStateOf("") }
    var groupDropdownExpanded by remember { mutableStateOf(false) }
    var testName by remember { mutableStateOf("") }
    var valueText by remember { mutableStateOf("") }
    var unit by remember { mutableStateOf("mg/dL") }
    var refMinText by remember { mutableStateOf("") }
    var refMaxText by remember { mutableStateOf("") }
    var saveRefAsDefault by remember(testName) { mutableStateOf(false) }
    var remark by remember { mutableStateOf("") }
    var imagingPath by remember { mutableStateOf<String?>(null) }
    var date by remember { mutableStateOf(todayDateString()) }
    var nextTestDate by remember { mutableStateOf("") }

    var pickingNextDate by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    val isImaging = isDiagnosticImagingItem(categoryName, unit, testName)
    val showRefRange = !isImaging && usesNumericReferenceRange(categoryName, unit, testName)

    fun saveDefaultRefIfChecked() {
        if (saveRefAsDefault && showRefRange && testName.isNotBlank()) {
            onSaveCustomDefaultRef(
                testName,
                refMinText.trim().toDoubleOrNull(),
                refMaxText.trim().toDoubleOrNull()
            )
        }
    }

    fun currentDraftOrNull(): DraftLabItem? {
        val candidate = DraftLabItem(
            categoryName = categoryName.ifBlank { "Custom Test" },
            customGroup = customGroup,
            biomarker = testName,
            valueText = if (isImaging) "0" else valueText,
            unit = if (isImaging) "" else unit,
            refMinText = if (showRefRange) refMinText else "",
            refMaxText = if (showRefRange) refMaxText else "",
            date = date,
            nextTestDate = nextTestDate,
            showOnHome = true,
            imagingPath = if (isImaging) imagingPath else null,
            remark = if (isImaging) remark else ""
        )
        return if (candidate.toLabResultOrNull() != null) candidate else null
    }

    fun addCurrentFormToQueue() {
        val draft = currentDraftOrNull()
        if (draft == null) {
            statusMessage = if (isImaging) "Enter a custom imaging test name first."
            else "Enter a custom test name and numeric result value first."
            return
        }
        saveDefaultRefIfChecked()
        val updated = queuedTests + draft
        onQueueChange(updated)
        testName = ""
        valueText = ""
        refMinText = ""
        refMaxText = ""
        saveRefAsDefault = false
        remark = ""
        imagingPath = null
        statusMessage = "Queued ${draft.biomarker} (${updated.size} in batch)."
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val picked = formatUtcMillisToDate(millis)
                            if (pickingNextDate) nextTestDate = picked else date = picked
                        }
                        showDatePicker = false
                    }
                ) { Text("OK", color = palette.ink) }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Cancel", color = palette.muted) } }
        ) { DatePicker(state = datePickerState) }
    }

    val totalSaveCount = queuedTests.size + if (currentDraftOrNull() != null) 1 else 0

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState, containerColor = palette.bg, contentColor = palette.ink) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 20.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("Add New Custom Test", fontSize = 19.sp, fontWeight = FontWeight.SemiBold, color = palette.ink)
                    Text(
                        text = if (queuedTests.isEmpty()) "Create your own lab test" else "${queuedTests.size} queued for batch save",
                        fontSize = 12.sp,
                        color = palette.muted
                    )
                }
                IconButton(onClick = onDismiss) { Icon(Icons.Outlined.Close, contentDescription = "Close", tint = palette.muted) }
            }

            Spacer(Modifier.height(10.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth().heightIn(max = 520.dp)) {
                item {
                    Surface(color = palette.surface, shape = RoundedCornerShape(10.dp), border = BorderStroke(1.dp, palette.border), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("1. CUSTOM TEST IDENTITY", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.6.sp, color = palette.muted)
                            OutlinedTextField(
                                value = testName,
                                onValueChange = { testName = it },
                                label = { Text("Custom Test Name") },
                                placeholder = { Text("e.g., Vitamin D3, ApoB, Chest X-Ray") },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = palette.bg, unfocusedContainerColor = palette.bg),
                                modifier = Modifier.fillMaxWidth()
                            )
                            ExposedDropdownMenuBox(expanded = categoryDropdownExpanded, onExpandedChange = { categoryDropdownExpanded = it }) {
                                OutlinedTextField(
                                    value = categoryName,
                                    onValueChange = { categoryName = it },
                                    singleLine = true,
                                    label = { Text("Category (Custom or Existing)") },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryDropdownExpanded) },
                                    colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = palette.bg, unfocusedContainerColor = palette.bg),
                                    modifier = Modifier.fillMaxWidth().menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable)
                                )
                                ExposedDropdownMenu(expanded = categoryDropdownExpanded, onDismissRequest = { categoryDropdownExpanded = false }, containerColor = palette.bg) {
                                    categorySuggestions.forEach { cat ->
                                        DropdownMenuItem(text = { Text(cat, fontSize = 13.sp, color = palette.ink) }, onClick = { categoryName = cat; categoryDropdownExpanded = false })
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Surface(color = palette.surface, shape = RoundedCornerShape(10.dp), border = BorderStroke(1.dp, palette.border), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (isImaging) {
                                Text("2. REMARK & PHOTO", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.6.sp, color = palette.muted)
                                OutlinedTextField(
                                    value = remark,
                                    onValueChange = { remark = it },
                                    label = { Text("Remark") },
                                    placeholder = { Text("Enter imaging remark (no unit)") },
                                    colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = palette.bg, unfocusedContainerColor = palette.bg),
                                    modifier = Modifier.fillMaxWidth(),
                                    minLines = 2
                                )
                                ImagingAttachmentPicker(imagePath = imagingPath, onImageSaved = { imagingPath = it }, onClearImage = { imagingPath = null })
                            } else {
                                Text(
                                    if (showRefRange) "2. VALUE, UNIT & REFERENCE RANGE" else "2. VALUE & UNIT",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = 0.6.sp,
                                    color = palette.muted
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = valueText,
                                        onValueChange = { valueText = it },
                                        label = { Text("Result Value") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = palette.bg, unfocusedContainerColor = palette.bg),
                                        modifier = Modifier.weight(1.3f)
                                    )
                                    OutlinedTextField(
                                        value = unit,
                                        onValueChange = { unit = it },
                                        label = { Text("Unit") },
                                        singleLine = true,
                                        colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = palette.bg, unfocusedContainerColor = palette.bg),
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
                                    unitPresets.forEach { presetUnit ->
                                        FilterChip(
                                            selected = unit == presetUnit,
                                            onClick = { unit = presetUnit },
                                            label = { Text(presetUnit, fontSize = 11.sp) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = palette.ink,
                                                selectedLabelColor = palette.onPrimary,
                                                containerColor = palette.bg,
                                                labelColor = palette.ink
                                            )
                                        )
                                    }
                                }
                                if (showRefRange) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedTextField(
                                            value = refMinText,
                                            onValueChange = { refMinText = it },
                                            label = { Text("Ref Min") },
                                            singleLine = true,
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                            colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = palette.bg, unfocusedContainerColor = palette.bg),
                                            modifier = Modifier.weight(1f)
                                        )
                                        OutlinedTextField(
                                            value = refMaxText,
                                            onValueChange = { refMaxText = it },
                                            label = { Text("Ref Max") },
                                            singleLine = true,
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                            colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = palette.bg, unfocusedContainerColor = palette.bg),
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    val hasCustomDefault = customDefaultRefs.containsKey(customRefKey(testName))
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { saveRefAsDefault = !saveRefAsDefault }
                                            .padding(top = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Checkbox(
                                            checked = saveRefAsDefault,
                                            onCheckedChange = { saveRefAsDefault = it },
                                            colors = CheckboxDefaults.colors(
                                                checkedColor = palette.ink,
                                                checkmarkColor = palette.onPrimary,
                                                uncheckedColor = palette.muted
                                            ),
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = "Use as default ref for future tests",
                                            fontSize = 12.sp,
                                            color = palette.ink,
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (hasCustomDefault) {
                                            Text(
                                                text = "Reset",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = palette.warningInk,
                                                modifier = Modifier
                                                    .clickable {
                                                        onClearCustomDefaultRef(testName)
                                                        saveRefAsDefault = false
                                                        refMinText = ""
                                                        refMaxText = ""
                                                    }
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Surface(color = palette.surface, shape = RoundedCornerShape(10.dp), border = BorderStroke(1.dp, palette.border), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("3. DATES & GROUPING", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.6.sp, color = palette.muted)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                OutlinedButton(
                                    onClick = { pickingNextDate = false; showDatePicker = true },
                                    border = BorderStroke(1.dp, palette.border),
                                    colors = ButtonDefaults.outlinedButtonColors(containerColor = palette.bg),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Outlined.CalendarToday, contentDescription = null, modifier = Modifier.size(15.dp), tint = palette.ink)
                                    Spacer(Modifier.width(6.dp))
                                    Text(date, fontSize = 12.sp, color = palette.ink)
                                }
                                OutlinedButton(
                                    onClick = { pickingNextDate = true; showDatePicker = true },
                                    border = BorderStroke(1.dp, palette.border),
                                    colors = ButtonDefaults.outlinedButtonColors(containerColor = palette.bg),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Outlined.Event, contentDescription = null, modifier = Modifier.size(15.dp), tint = palette.ink)
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (nextTestDate.isBlank()) "Next Test Date" else nextTestDate, fontSize = 12.sp, color = if (nextTestDate.isBlank()) palette.muted else palette.ink)
                                }
                            }
                            if (!isImaging && customFolders.isNotEmpty()) {
                                ExposedDropdownMenuBox(expanded = groupDropdownExpanded, onExpandedChange = { groupDropdownExpanded = it }) {
                                    OutlinedTextField(
                                        value = customGroup,
                                        onValueChange = { customGroup = it },
                                        label = { Text("Group Tag (Optional)") },
                                        singleLine = true,
                                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = groupDropdownExpanded) },
                                        modifier = Modifier.fillMaxWidth().menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable)
                                    )
                                    ExposedDropdownMenu(expanded = groupDropdownExpanded, onDismissRequest = { groupDropdownExpanded = false }, containerColor = palette.bg) {
                                        DropdownMenuItem(text = { Text("None", color = palette.muted) }, onClick = { customGroup = ""; groupDropdownExpanded = false })
                                        customFolders.forEach { folder ->
                                            DropdownMenuItem(text = { Text(folder, color = palette.ink) }, onClick = { customGroup = folder; groupDropdownExpanded = false })
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                statusMessage?.let { msg -> item { Text(text = msg, fontSize = 12.sp, color = palette.muted) } }

                if (queuedTests.isNotEmpty()) {
                    item { Text("BATCH QUEUE (${queuedTests.size})", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.6.sp, color = palette.muted) }
                    items(queuedTests.size) { index ->
                        val item = queuedTests[index]
                        val itemImaging = isDiagnosticImagingItem(item.categoryName, item.unit, item.biomarker)
                        Surface(color = palette.surface, border = BorderStroke(1.dp, palette.border), shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
                            Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.biomarker, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = palette.ink)
                                    Text(if (itemImaging) "Remark • ${item.categoryName}" else "${item.valueText} ${item.unit} • ${item.categoryName}", fontSize = 11.sp, color = palette.muted)
                                }
                                IconButton(onClick = { onQueueChange(queuedTests.filterIndexed { i, _ -> i != index }) }, modifier = Modifier.size(28.dp)) {
                                    Icon(Icons.Outlined.Close, contentDescription = "Remove", tint = palette.muted, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = { addCurrentFormToQueue() },
                    border = BorderStroke(1.dp, palette.ink),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Outlined.PlaylistAdd, contentDescription = null, modifier = Modifier.size(18.dp), tint = palette.ink)
                    Spacer(Modifier.width(6.dp))
                    Text("Queue", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = palette.ink)
                }
                Button(
                    onClick = {
                        saveDefaultRefIfChecked()
                        val allToSave = buildList {
                            addAll(queuedTests)
                            currentDraftOrNull()?.let { add(it) }
                        }
                        if (allToSave.isNotEmpty()) onSaveBatchDrafts(allToSave)
                    },
                    enabled = totalSaveCount > 0,
                    colors = ButtonDefaults.buttonColors(containerColor = palette.ink, contentColor = palette.onPrimary),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1.3f).height(48.dp)
                ) {
                    Text(if (totalSaveCount > 1) "Save All ($totalSaveCount)" else "Save Custom Test", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AddTestSheet(
    initialEdit: LabResult?,
    initialCategory: String? = null,
    initialBiomarker: String? = null,
    initialImagingPath: String? = null,
    queuedTests: List<DraftLabItem>,
    onQueueChange: (List<DraftLabItem>) -> Unit,
    customFolders: List<String>,
    userAgeYears: Int?,
    userGender: String,
    customDefaultRefs: Map<String, CustomDefaultRef> = emptyMap(),
    onSaveCustomDefaultRef: (String, Double?, Double?) -> Unit = { _, _, _ -> },
    onClearCustomDefaultRef: (String) -> Unit = {},
    onDismiss: () -> Unit,
    onSaveBatchDrafts: (List<DraftLabItem>) -> Unit
) {
    val palette = LocalAppPalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val categoryOptions = remember { listOf("All Categories") + V1_SHEET_CATEGORIES }

    var selectedCategory by remember(initialEdit, initialCategory) {
        mutableStateOf(
            initialEdit?.category?.takeIf { it in V1_SHEET_CATEGORIES }
                ?: initialCategory?.takeIf { it in V1_SHEET_CATEGORIES }
                ?: "All Categories"
        )
    }
    var categoryMenuExpanded by remember { mutableStateOf(false) }

    var customGroup by remember(initialEdit) { mutableStateOf(initialEdit?.customGroup ?: "") }
    var biomarker by remember(initialEdit, initialBiomarker) { mutableStateOf(initialEdit?.biomarker ?: initialBiomarker ?: "") }
    var testMenuExpanded by remember { mutableStateOf(false) }
    var isTypingSearch by remember { mutableStateOf(false) }

    val initialIsImaging = initialEdit?.let { isDiagnosticImagingItem(it.category, it.unit, it.biomarker) } ?: false

    var valueText by remember(initialEdit) { mutableStateOf(if (initialIsImaging) "0" else initialEdit?.value?.toString() ?: "") }
    var unit by remember(initialEdit, initialBiomarker) {
        val preset = initialBiomarker?.let { name -> V1_SHEET_PRESETS.firstOrNull { it.name.equals(name, ignoreCase = true) } }
        val defaultUnit = when {
            initialIsImaging -> ""
            initialEdit != null -> initialEdit.unit
            preset?.categoryName == "Diagnostic Imaging" -> ""
            else -> preset?.unit ?: "mg/dL"
        }
        mutableStateOf(defaultUnit)
    }
    var remark by remember(initialEdit) { mutableStateOf(if (initialIsImaging) initialEdit?.customGroup ?: "" else "") }
    var refMinText by remember(initialEdit) { mutableStateOf(initialEdit?.refMin?.toString() ?: "") }
    var refMaxText by remember(initialEdit) { mutableStateOf(initialEdit?.refMax?.toString() ?: "") }
    var refSourceNote by remember { mutableStateOf<String?>(null) }
    var saveRefAsDefault by remember(initialEdit, biomarker) { mutableStateOf(false) }
    var hasInitializedEdit by remember(initialEdit) { mutableStateOf(false) }
    var imagingPath by remember(initialEdit, initialImagingPath) { mutableStateOf(initialImagingPath) }
    var date by remember(initialEdit) { mutableStateOf(initialEdit?.date ?: todayDateString()) }
    var nextTestDate by remember(initialEdit) { mutableStateOf(initialEdit?.nextTestDate ?: "") }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    var pickingNextDate by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var groupDropdownExpanded by remember { mutableStateOf(false) }

    val isImaging = isDiagnosticImagingItem(selectedCategory, unit, biomarker)
    val showRefRange = !isImaging && usesNumericReferenceRange(selectedCategory, unit, biomarker)

    fun saveDefaultRefIfChecked() {
        if (saveRefAsDefault && showRefRange && biomarker.isNotBlank()) {
            onSaveCustomDefaultRef(
                biomarker,
                refMinText.trim().toDoubleOrNull(),
                refMaxText.trim().toDoubleOrNull()
            )
        }
    }

    fun applyAdaptiveRangeFor(name: String, baseMin: Double?, baseMax: Double?) {
        if (isDiagnosticImagingItem(selectedCategory, unit, name) || !usesNumericReferenceRange(selectedCategory, unit, name)) {
            refMinText = ""
            refMaxText = ""
            refSourceNote = null
            return
        }
        val resolved = resolveAdaptiveReference(name, baseMin, baseMax, userAgeYears, userGender, customDefaultRefs)
        refMinText = resolved.min?.toString() ?: ""
        refMaxText = resolved.max?.toString() ?: ""
        refSourceNote = resolved.sourceLabel
    }

    LaunchedEffect(userAgeYears, userGender, biomarker, selectedCategory, unit, customDefaultRefs) {
        if (initialEdit != null && !hasInitializedEdit) {
            hasInitializedEdit = true
            return@LaunchedEffect
        }
        if (biomarker.isNotBlank()) {
            if (isDiagnosticImagingItem(selectedCategory, unit, biomarker) || !usesNumericReferenceRange(selectedCategory, unit, biomarker)) {
                refMinText = ""
                refMaxText = ""
                refSourceNote = null
            } else {
                val matchedPreset = V1_SHEET_PRESETS.firstOrNull { it.name.equals(biomarker, ignoreCase = true) }
                applyAdaptiveRangeFor(
                    name = biomarker,
                    baseMin = matchedPreset?.maleMin ?: matchedPreset?.femaleMin,
                    baseMax = matchedPreset?.maleMax ?: matchedPreset?.femaleMax
                )
            }
        }
    }

    val dropdownPresets = remember(selectedCategory, biomarker, isTypingSearch) {
        val q = biomarker.trim().lowercase()
        val categoryScoped = if (selectedCategory == "All Categories") V1_SHEET_PRESETS else V1_SHEET_PRESETS.filter { it.categoryName == selectedCategory }
        val exactMatch = categoryScoped.any { it.name.equals(biomarker.trim(), ignoreCase = true) }
        if (q.isEmpty() || (exactMatch && !isTypingSearch)) categoryScoped
        else categoryScoped.filter { it.name.lowercase().contains(q) || it.categoryName.lowercase().contains(q) || it.unit.lowercase().contains(q) }
    }

    fun effectiveCategoryForSave(): String {
        if (selectedCategory != "All Categories") return selectedCategory
        return V1_SHEET_PRESETS.firstOrNull { it.name.equals(biomarker.trim(), ignoreCase = true) }?.categoryName ?: V1_SHEET_CATEGORIES.first()
    }

    fun currentDraftOrNull(): DraftLabItem? {
        val categoryForSave = effectiveCategoryForSave()
        val imagingSave = isDiagnosticImagingItem(categoryForSave, unit, biomarker)
        val allowRange = !imagingSave && usesNumericReferenceRange(categoryForSave, unit, biomarker)
        val candidate = DraftLabItem(
            categoryName = categoryForSave,
            customGroup = if (imagingSave) remark else customGroup,
            biomarker = biomarker,
            valueText = if (imagingSave) "0" else valueText,
            unit = if (imagingSave) "" else unit,
            refMinText = if (allowRange) refMinText else "",
            refMaxText = if (allowRange) refMaxText else "",
            date = date,
            nextTestDate = nextTestDate,
            showOnHome = true,
            imagingPath = if (imagingSave) imagingPath else null,
            remark = if (imagingSave) remark else ""
        )
        return if (candidate.toLabResultOrNull() != null) candidate else null
    }

    fun addCurrentFormToQueue() {
        val draft = currentDraftOrNull()
        if (draft == null) {
            statusMessage = if (isImaging) "Pick or type an imaging test first." else "Pick or type a test and enter a numeric value first."
            return
        }
        saveDefaultRefIfChecked()
        val updated = queuedTests + draft
        onQueueChange(updated)
        biomarker = ""
        isTypingSearch = false
        valueText = ""
        remark = ""
        refMinText = ""
        refMaxText = ""
        refSourceNote = null
        saveRefAsDefault = false
        imagingPath = null
        statusMessage = "Queued ${draft.biomarker} (${updated.size} in batch)."
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val picked = formatUtcMillisToDate(millis)
                            if (pickingNextDate) nextTestDate = picked else date = picked
                        }
                        showDatePicker = false
                    }
                ) { Text("OK", color = palette.ink) }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Cancel", color = palette.muted) } }
        ) { DatePicker(state = datePickerState) }
    }

    val totalSaveCount = queuedTests.size + if (currentDraftOrNull() != null) 1 else 0

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState, containerColor = palette.bg, contentColor = palette.ink) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 20.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text(if (initialEdit != null) "Edit Lab Test" else "Add Lab Tests", fontSize = 19.sp, fontWeight = FontWeight.SemiBold, color = palette.ink)
                    if (initialEdit == null && queuedTests.isNotEmpty()) {
                        Text("${queuedTests.size} queued for batch save", fontSize = 12.sp, color = palette.muted)
                    }
                }
                IconButton(onClick = onDismiss) { Icon(Icons.Outlined.Close, contentDescription = "Close", tint = palette.muted) }
            }

            Spacer(Modifier.height(10.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth().heightIn(max = 520.dp)) {
                item {
                    Surface(color = palette.surface, shape = RoundedCornerShape(10.dp), border = BorderStroke(1.dp, palette.border), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("1. SELECT TEST", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.6.sp, color = palette.muted)

                            ExposedDropdownMenuBox(expanded = categoryMenuExpanded, onExpandedChange = { categoryMenuExpanded = it }) {
                                OutlinedTextField(
                                    value = selectedCategory,
                                    onValueChange = {},
                                    readOnly = true,
                                    singleLine = true,
                                    label = { Text("Category") },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryMenuExpanded) },
                                    colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = palette.bg, unfocusedContainerColor = palette.bg),
                                    modifier = Modifier.fillMaxWidth().menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                                )
                                ExposedDropdownMenu(expanded = categoryMenuExpanded, onDismissRequest = { categoryMenuExpanded = false }, containerColor = palette.bg) {
                                    categoryOptions.forEach { cat ->
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    text = cat,
                                                    fontSize = 13.sp,
                                                    color = if (cat == selectedCategory) palette.ink else palette.muted,
                                                    fontWeight = if (cat == selectedCategory) FontWeight.SemiBold else FontWeight.Normal
                                                )
                                            },
                                            onClick = {
                                                selectedCategory = cat
                                                if (cat == "Diagnostic Imaging") {
                                                    unit = ""
                                                    valueText = "0"
                                                }
                                                categoryMenuExpanded = false
                                                isTypingSearch = false
                                                testMenuExpanded = true
                                            }
                                        )
                                    }
                                }
                            }

                            ExposedDropdownMenuBox(
                                expanded = testMenuExpanded,
                                onExpandedChange = { expanded ->
                                    testMenuExpanded = expanded
                                    if (!expanded) isTypingSearch = false
                                }
                            ) {
                                OutlinedTextField(
                                    value = biomarker,
                                    onValueChange = { typed ->
                                        biomarker = typed
                                        isTypingSearch = true
                                        testMenuExpanded = true
                                    },
                                    singleLine = true,
                                    label = { Text("Test Name (Search or Dropdown)") },
                                    placeholder = { Text("Type to search or tap arrow") },
                                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = palette.muted, modifier = Modifier.size(18.dp)) },
                                    trailingIcon = {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            if (biomarker.isNotEmpty()) {
                                                IconButton(
                                                    onClick = {
                                                        biomarker = ""
                                                        isTypingSearch = false
                                                        testMenuExpanded = true
                                                    },
                                                    modifier = Modifier.size(28.dp)
                                                ) {
                                                    Icon(Icons.Outlined.Close, contentDescription = "Clear test", tint = palette.muted, modifier = Modifier.size(16.dp))
                                                }
                                            }
                                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = testMenuExpanded)
                                        }
                                    },
                                    colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = palette.bg, unfocusedContainerColor = palette.bg),
                                    modifier = Modifier.fillMaxWidth().menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable)
                                )
                                ExposedDropdownMenu(
                                    expanded = testMenuExpanded,
                                    onDismissRequest = { testMenuExpanded = false; isTypingSearch = false },
                                    containerColor = palette.bg,
                                    modifier = Modifier.heightIn(max = 280.dp)
                                ) {
                                    if (dropdownPresets.isEmpty()) {
                                        DropdownMenuItem(
                                            text = { Text("No matching preset — keep \"${biomarker.trim()}\" as custom test", fontSize = 12.sp, color = palette.muted) },
                                            onClick = { testMenuExpanded = false; isTypingSearch = false }
                                        )
                                    } else {
                                        dropdownPresets.forEach { preset ->
                                            val presetImaging = isDiagnosticImagingItem(preset.categoryName, preset.unit, preset.name)
                                            val presetHasRange = !presetImaging && usesNumericReferenceRange(preset.categoryName, preset.unit, preset.name)
                                            val chipRange = if (presetHasRange) {
                                                resolveAdaptiveReference(preset.name, preset.maleMin ?: preset.femaleMin, preset.maleMax ?: preset.femaleMax, userAgeYears, userGender, customDefaultRefs)
                                            } else AdaptiveRefRange(null, null, "")
                                            val rangeLabel = when {
                                                presetImaging -> "Remark"
                                                !presetHasRange -> preset.unit.ifBlank { "Custom" }
                                                chipRange.min != null && chipRange.max != null -> "${chipRange.min}–${chipRange.max} ${preset.unit}"
                                                chipRange.max != null -> "< ${chipRange.max} ${preset.unit}"
                                                chipRange.min != null -> "> ${chipRange.min} ${preset.unit}"
                                                preset.unit.isNotBlank() -> preset.unit
                                                else -> "Custom"
                                            }
                                            DropdownMenuItem(
                                                text = {
                                                    Column(modifier = Modifier.fillMaxWidth()) {
                                                        Text(preset.name, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = palette.ink)
                                                        Text("${preset.categoryName} • $rangeLabel", fontSize = 11.sp, color = palette.muted)
                                                    }
                                                },
                                                onClick = {
                                                    selectedCategory = preset.categoryName
                                                    biomarker = preset.name
                                                    unit = if (presetImaging) "" else preset.unit
                                                    if (presetImaging) valueText = "0"
                                                    isTypingSearch = false
                                                    testMenuExpanded = false
                                                    applyAdaptiveRangeFor(preset.name, preset.maleMin ?: preset.femaleMin, preset.maleMax ?: preset.femaleMax)
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Surface(color = palette.surface, shape = RoundedCornerShape(10.dp), border = BorderStroke(1.dp, palette.border), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (isImaging) {
                                Text("2. REMARK & PHOTO", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.6.sp, color = palette.muted)
                                OutlinedTextField(
                                    value = remark,
                                    onValueChange = { remark = it },
                                    label = { Text("Remark") },
                                    placeholder = { Text("Enter imaging remark (no unit)") },
                                    colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = palette.bg, unfocusedContainerColor = palette.bg),
                                    modifier = Modifier.fillMaxWidth(),
                                    minLines = 2
                                )
                                ImagingAttachmentPicker(imagePath = imagingPath, onImageSaved = { imagingPath = it }, onClearImage = { imagingPath = null })
                            } else {
                                Text(if (showRefRange) "2. RESULT & RANGE" else "2. RESULT", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.6.sp, color = palette.muted)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = valueText,
                                        onValueChange = { valueText = it },
                                        label = { Text("Result Value") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        modifier = Modifier.weight(1.3f)
                                    )
                                    OutlinedTextField(
                                        value = unit,
                                        onValueChange = { unit = it },
                                        label = { Text("Unit") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (unit.equals("Positive/Negative", ignoreCase = true)) {
                                    Text("Qualitative test: enter a numeric code (e.g., 0 = Negative, 1 = Positive) to save with trend charts.", fontSize = 11.sp, color = palette.muted)
                                }
                                if (showRefRange) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedTextField(
                                            value = refMinText,
                                            onValueChange = { refMinText = it },
                                            label = { Text("Ref Min") },
                                            singleLine = true,
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                            modifier = Modifier.weight(1f)
                                        )
                                        OutlinedTextField(
                                            value = refMaxText,
                                            onValueChange = { refMaxText = it },
                                            label = { Text("Ref Max") },
                                            singleLine = true,
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    val hasCustomDefault = customDefaultRefs.containsKey(customRefKey(biomarker))
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { saveRefAsDefault = !saveRefAsDefault }
                                            .padding(top = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Checkbox(
                                            checked = saveRefAsDefault,
                                            onCheckedChange = { saveRefAsDefault = it },
                                            colors = CheckboxDefaults.colors(
                                                checkedColor = palette.ink,
                                                checkmarkColor = palette.onPrimary,
                                                uncheckedColor = palette.muted
                                            ),
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = "Use as default ref for future tests",
                                            fontSize = 12.sp,
                                            color = palette.ink,
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (hasCustomDefault) {
                                            Text(
                                                text = "Reset",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = palette.warningInk,
                                                modifier = Modifier
                                                    .clickable {
                                                        onClearCustomDefaultRef(biomarker)
                                                        saveRefAsDefault = false
                                                        val matchedPreset = V1_SHEET_PRESETS.firstOrNull {
                                                            it.name.equals(biomarker, ignoreCase = true)
                                                        }
                                                        val restored = resolveAdaptiveReference(
                                                            biomarker = biomarker,
                                                            fallbackMin = matchedPreset?.maleMin ?: matchedPreset?.femaleMin,
                                                            fallbackMax = matchedPreset?.maleMax ?: matchedPreset?.femaleMax,
                                                            ageYears = userAgeYears,
                                                            gender = userGender,
                                                            customDefaultRefs = emptyMap()
                                                        )
                                                        refMinText = restored.min?.toString() ?: ""
                                                        refMaxText = restored.max?.toString() ?: ""
                                                        refSourceNote = restored.sourceLabel
                                                    }
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    val profileSummary = buildList {
                                        if (userAgeYears != null) add("Age $userAgeYears")
                                        if (userGender.isNotBlank()) add(userGender)
                                        refSourceNote?.let { add(it) }
                                    }
                                    if (profileSummary.isNotEmpty()) {
                                        Text("Adapted for ${profileSummary.joinToString(" • ")}", fontSize = 11.sp, color = palette.muted)
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Surface(color = palette.surface, shape = RoundedCornerShape(10.dp), border = BorderStroke(1.dp, palette.border), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("3. DATES & OPTIONS", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.6.sp, color = palette.muted)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                OutlinedButton(
                                    onClick = { pickingNextDate = false; showDatePicker = true },
                                    border = BorderStroke(1.dp, palette.border),
                                    colors = ButtonDefaults.outlinedButtonColors(containerColor = palette.bg),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Outlined.CalendarToday, contentDescription = null, modifier = Modifier.size(15.dp), tint = palette.ink)
                                    Spacer(Modifier.width(6.dp))
                                    Text(date, fontSize = 12.sp, color = palette.ink)
                                }
                                OutlinedButton(
                                    onClick = { pickingNextDate = true; showDatePicker = true },
                                    border = BorderStroke(1.dp, palette.border),
                                    colors = ButtonDefaults.outlinedButtonColors(containerColor = palette.bg),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Outlined.Event, contentDescription = null, modifier = Modifier.size(15.dp), tint = palette.ink)
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (nextTestDate.isBlank()) "Next Test Date" else nextTestDate, fontSize = 12.sp, color = if (nextTestDate.isBlank()) palette.muted else palette.ink)
                                }
                            }
                            if (!isImaging && customFolders.isNotEmpty()) {
                                ExposedDropdownMenuBox(expanded = groupDropdownExpanded, onExpandedChange = { groupDropdownExpanded = it }) {
                                    OutlinedTextField(
                                        value = customGroup,
                                        onValueChange = { customGroup = it },
                                        label = { Text("Group Tag (Optional)") },
                                        singleLine = true,
                                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = groupDropdownExpanded) },
                                        modifier = Modifier.fillMaxWidth().menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable)
                                    )
                                    ExposedDropdownMenu(expanded = groupDropdownExpanded, onDismissRequest = { groupDropdownExpanded = false }, containerColor = palette.bg) {
                                        DropdownMenuItem(text = { Text("None", color = palette.muted) }, onClick = { customGroup = ""; groupDropdownExpanded = false })
                                        customFolders.forEach { folder ->
                                            DropdownMenuItem(text = { Text(folder, color = palette.ink) }, onClick = { customGroup = folder; groupDropdownExpanded = false })
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                statusMessage?.let { msg -> item { Text(text = msg, fontSize = 12.sp, color = palette.muted) } }

                if (queuedTests.isNotEmpty()) {
                    item { Text("BATCH QUEUE (${queuedTests.size})", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.6.sp, color = palette.muted) }
                    items(queuedTests.size) { index ->
                        val item = queuedTests[index]
                        val itemImaging = isDiagnosticImagingItem(item.categoryName, item.unit, item.biomarker)
                        Surface(color = palette.surface, border = BorderStroke(1.dp, palette.border), shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
                            Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.biomarker, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = palette.ink)
                                    Text(if (itemImaging) "Remark • ${item.date}" else "${item.valueText} ${item.unit} • ${item.date}", fontSize = 11.sp, color = palette.muted)
                                }
                                IconButton(onClick = { onQueueChange(queuedTests.filterIndexed { i, _ -> i != index }) }, modifier = Modifier.size(28.dp)) {
                                    Icon(Icons.Outlined.Close, contentDescription = "Remove", tint = palette.muted, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                if (initialEdit == null) {
                    OutlinedButton(
                        onClick = { addCurrentFormToQueue() },
                        border = BorderStroke(1.dp, palette.ink),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Outlined.PlaylistAdd, contentDescription = null, modifier = Modifier.size(18.dp), tint = palette.ink)
                        Spacer(Modifier.width(6.dp))
                        Text("Queue", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = palette.ink)
                    }
                }
                Button(
                    onClick = {
                        saveDefaultRefIfChecked()
                        if (initialEdit != null) {
                            currentDraftOrNull()?.let { updatedDraft -> onSaveBatchDrafts(listOf(updatedDraft)) }
                        } else {
                            val allToSave = buildList {
                                addAll(queuedTests)
                                currentDraftOrNull()?.let { add(it) }
                            }
                            if (allToSave.isNotEmpty()) onSaveBatchDrafts(allToSave)
                        }
                    },
                    enabled = totalSaveCount > 0,
                    colors = ButtonDefaults.buttonColors(containerColor = palette.ink, contentColor = palette.onPrimary),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1.3f).height(48.dp)
                ) {
                    Text(
                        when {
                            initialEdit != null -> "Update Test"
                            totalSaveCount > 1 -> "Save All ($totalSaveCount)"
                            else -> "Save Test"
                        },
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}