package com.example.mylabtest.app

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

enum class LabCategory(val displayName: String) {
    ALL_TESTS("All Test"),
    GENERAL("General"),
    HBV("HBV"),
    BLOOD_SUGAR("Blood Sugar"),
    KIDNEY("Kidney"),
    HBC("HBC (CBC)"),
    OTHERS("Others")
}

@Entity(tableName = "lab_results")
data class LabResult(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val category: String,
    val customGroup: String = "",
    val biomarker: String,
    val value: Double,
    val unit: String,
    val refMin: Double?,
    val refMax: Double?,
    val date: String,
    val nextTestDate: String = "",
    val showOnHome: Boolean = true,
    val pinnedToHome: Boolean = true,
    val notes: String = ""
) {
    val isOutOfRange: Boolean
        get() = (refMin != null && value < refMin) || (refMax != null && value > refMax)

    val statusLabel: String
        get() = when {
            refMin != null && value < refMin -> "LOW"
            refMax != null && value > refMax -> "HIGH"
            else -> "NORMAL"
        }
}

@Entity(tableName = "custom_folders")
data class CustomFolder(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String
)

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Int = 1,
    val name: String = "",
    val age: String = "",
    val bloodType: String = "",
    val emergencyContact: String = "",
    val medication: String = "",
    val allergy: String = ""
)

@Dao
interface LabDao {
    @Query("SELECT * FROM lab_results ORDER BY date DESC, id DESC")
    fun getAllResults(): Flow<List<LabResult>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertResult(result: LabResult)

    @Delete
    suspend fun deleteResult(result: LabResult)

    @Query("SELECT * FROM custom_folders ORDER BY name ASC")
    fun getAllFolders(): Flow<List<CustomFolder>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertFolder(folder: CustomFolder)

    @Delete
    suspend fun deleteFolder(folder: CustomFolder)

    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun getProfile(): Flow<UserProfile?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveProfile(profile: UserProfile)
}

@Database(
    entities = [LabResult::class, CustomFolder::class, UserProfile::class],
    version = 2,
    exportSchema = false
)
abstract class LabDatabase : RoomDatabase() {
    abstract fun labDao(): LabDao

    companion object {
        @Volatile private var INSTANCE: LabDatabase? = null

        fun getDatabase(context: Context): LabDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    LabDatabase::class.java,
                    "my_lab_test.db"
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}