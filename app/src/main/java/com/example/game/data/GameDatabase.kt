package com.example.game.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "career_state")
data class CareerEntity(
    @PrimaryKey val id: Int = 1,
    val rubles: Int = 48000,
    val reputation: Int = 0,
    val carsRestoredCount: Int = 0,
    val wrenchLevel: Int = 1,
    val stillLevel: Int = 1,
    val welderLevel: Int = 1,
    val paintLevel: Int = 1,
    val liftLevel: Int = 1,
    val junkyardLevel: Int = 1,
    val vaporCharge: Int = 100,
    val stillBatchProgress: Int = 45,
    val toastLuckBonusActive: Boolean = false,
    val activeCarJson: String? = null,
    val empireJson: String? = null
)

@Entity(tableName = "sold_cars")
data class SoldCarEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val carName: String,
    val year: Int,
    val boughtFor: Int,
    val partsSpent: Int,
    val soldFor: Int,
    val profit: Int,
    val restorationPercent: Int,
    val soldAtMillis: Long = System.currentTimeMillis()
)

@Dao
interface GarageDao {
    @Query("SELECT * FROM career_state WHERE id = 1")
    fun observeCareer(): Flow<CareerEntity?>

    @Query("SELECT * FROM career_state WHERE id = 1")
    suspend fun getCareerOnce(): CareerEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveCareer(entity: CareerEntity)

    @Query("SELECT * FROM sold_cars ORDER BY soldAtMillis DESC")
    fun observeSoldCars(): Flow<List<SoldCarEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSoldCar(record: SoldCarEntity)

    @Query("DELETE FROM sold_cars")
    suspend fun clearSoldCars()
}

@Database(
    entities = [CareerEntity::class, SoldCarEntity::class],
    version = 2,
    exportSchema = false
)
abstract class GameDatabase : RoomDatabase() {
    abstract fun garageDao(): GarageDao

    companion object {
        @Volatile
        private var INSTANCE: GameDatabase? = null

        fun getInstance(context: Context): GameDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    GameDatabase::class.java,
                    "garazh_u_deda_3d.db"
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
