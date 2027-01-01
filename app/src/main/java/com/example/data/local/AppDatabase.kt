package com.example.data.local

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

@Entity(tableName = "prayer_alarms")
data class PrayerAlarmEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val label: String,
    val hour: Int,
    val minute: Int,
    val prayerTypeId: String?, // null for custom wake-up alarm
    val offsetMinutes: Int = 0, // minutes relative to prayer time (negative = before)
    val enabled: Boolean = true,
    val vibrateOnly: Boolean = false
)

@Entity(tableName = "adhkar_progress")
data class AdhkarProgressEntity(
    @PrimaryKey val dhikrId: String,
    val currentCount: Int,
    val updatedAtMillis: Long
)

@Dao
interface PrayerAlarmDao {
    @Query("SELECT * FROM prayer_alarms ORDER BY hour ASC, minute ASC")
    fun observeAlarms(): Flow<List<PrayerAlarmEntity>>

    @Query("SELECT * FROM prayer_alarms WHERE enabled = 1")
    suspend fun getEnabledAlarms(): List<PrayerAlarmEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAlarm(alarm: PrayerAlarmEntity): Long

    @Delete
    suspend fun deleteAlarm(alarm: PrayerAlarmEntity)

    @Query("UPDATE prayer_alarms SET enabled = :enabled WHERE id = :id")
    suspend fun setEnabled(id: Int, enabled: Boolean)
}

@Dao
interface AdhkarProgressDao {
    @Query("SELECT * FROM adhkar_progress")
    fun observeProgress(): Flow<List<AdhkarProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: AdhkarProgressEntity)

    @Query("DELETE FROM adhkar_progress WHERE dhikrId IN (:ids)")
    suspend fun resetByIds(ids: List<String>)
}

@Database(
    entities = [PrayerAlarmEntity::class, AdhkarProgressEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun alarmDao(): PrayerAlarmDao
    abstract fun adhkarDao(): AdhkarProgressDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "al_muazzin_local.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
