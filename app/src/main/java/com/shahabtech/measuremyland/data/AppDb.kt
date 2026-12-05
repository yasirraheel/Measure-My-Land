package com.shahabtech.measuremyland.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/** One measured plot: a named survey with an ordered list of corner points. */
@Entity(tableName = "surveys")
data class SurveyEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val createdAt: Long,
    val updatedAt: Long
)

/**
 * One corner of a plot.
 * [source] is "GPS" (averaged from live fixes) or "MANUAL" (long-press on the
 * map). For manual points [accuracyMeters] is null and [satellites] is 0.
 */
@Entity(
    tableName = "points",
    foreignKeys = [
        ForeignKey(
            entity = SurveyEntity::class,
            parentColumns = ["id"],
            childColumns = ["surveyId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("surveyId")]
)
data class PointEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val surveyId: Long,
    val seq: Int,
    val lat: Double,
    val lng: Double,
    val accuracyMeters: Float?,
    val satellites: Int,
    val source: String,
    val capturedAt: Long
)

@Dao
interface SurveyDao {
    @Query("SELECT * FROM surveys ORDER BY updatedAt DESC")
    fun observeSurveys(): Flow<List<SurveyEntity>>

    @Query("SELECT * FROM surveys WHERE id = :id")
    fun observeSurvey(id: Long): Flow<SurveyEntity?>

    @Query("SELECT * FROM surveys WHERE id = :id")
    suspend fun getSurvey(id: Long): SurveyEntity?

    @Insert
    suspend fun insertSurvey(survey: SurveyEntity): Long

    @Update
    suspend fun updateSurvey(survey: SurveyEntity)

    @Delete
    suspend fun deleteSurvey(survey: SurveyEntity)

    @Query("SELECT * FROM points WHERE surveyId = :surveyId ORDER BY seq ASC")
    fun observePoints(surveyId: Long): Flow<List<PointEntity>>

    @Query("SELECT * FROM points WHERE surveyId = :surveyId ORDER BY seq ASC")
    suspend fun getPoints(surveyId: Long): List<PointEntity>

    @Query("SELECT COUNT(*) FROM points WHERE surveyId = :surveyId")
    fun observePointCount(surveyId: Long): Flow<Int>

    @Insert
    suspend fun insertPoint(point: PointEntity): Long

    @Update
    suspend fun updatePoint(point: PointEntity)

    @Delete
    suspend fun deletePoint(point: PointEntity)
}

@Database(entities = [SurveyEntity::class, PointEntity::class], version = 1, exportSchema = false)
abstract class AppDb : RoomDatabase() {
    abstract fun surveyDao(): SurveyDao

    companion object {
        @Volatile
        private var instance: AppDb? = null

        fun get(context: Context): AppDb = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                AppDb::class.java,
                "measure_my_land.db"
            ).build().also { instance = it }
        }
    }
}
