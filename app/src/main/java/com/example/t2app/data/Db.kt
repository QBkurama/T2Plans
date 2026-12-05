package com.example.t2app.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "plans", primaryKeys = ["month", "metricId"])
data class MonthlyPlan(
    val month: String,      // "yyyy-MM"
    val metricId: Int,
    val value: Double
)

@Entity(tableName = "results", primaryKeys = ["date", "metricId"])
data class DailyResult(
    val date: String,       // "yyyy-MM-dd"
    val metricId: Int,
    val value: Double
)

@Dao
interface AppDao {

    @Query("SELECT * FROM plans WHERE month = :month")
    fun plansForMonth(month: String): Flow<List<MonthlyPlan>>

    @Query("SELECT * FROM results WHERE date BETWEEN :from AND :to")
    fun resultsForMonth(from: String, to: String): Flow<List<DailyResult>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPlan(plan: MonthlyPlan)

    @Query("DELETE FROM plans WHERE month = :month AND metricId = :metricId")
    suspend fun deletePlan(month: String, metricId: Int)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertResult(result: DailyResult)

    @Query("DELETE FROM results WHERE date = :date AND metricId = :metricId")
    suspend fun deleteResult(date: String, metricId: Int)
}

@Database(entities = [MonthlyPlan::class, DailyResult::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): AppDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        fun get(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "t2_plans.db"
                ).build().also { instance = it }
            }
    }
}
