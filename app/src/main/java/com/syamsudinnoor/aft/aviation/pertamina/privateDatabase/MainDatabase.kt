package com.syamsudinnoor.aft.aviation.pertamina.privateDatabase

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.syamsudinnoor.aft.aviation.pertamina.privateDatabase.dao.MainDao
import com.syamsudinnoor.aft.aviation.pertamina.privateDatabase.entity.AnalisaVolumeControlQuality
import com.syamsudinnoor.aft.aviation.pertamina.privateDatabase.entity.BridgerQualityControl
import com.syamsudinnoor.aft.aviation.pertamina.privateDatabase.entity.DetailKompartemen
import com.syamsudinnoor.aft.aviation.pertamina.privateDatabase.entity.ToppingUp


@Database(entities = [BridgerQualityControl::class, ToppingUp::class,
    AnalisaVolumeControlQuality::class, DetailKompartemen::class], version = 3)
@TypeConverters(Converters::class)
abstract class MainDatabase : RoomDatabase() {
    abstract fun getDao(): MainDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                val columns = listOf(
                    "mainhole_1", "mainhole_2", "mainhole_3", "mainhole_4",
                    "bottom_loader_cover", "bottom_loader_valve_1", "bottom_loader_valve_2",
                    "bottom_loader_valve_3", "bottom_loader_valve_4"
                )
                columns.forEach { column ->
                    db.execSQL("ALTER TABLE analisa_volume_control_quality ADD COLUMN segel_$column TEXT")
                }
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE analisa_volume_control_quality ADD COLUMN jam_masuk TEXT")
                db.execSQL("ALTER TABLE analisa_volume_control_quality ADD COLUMN jam_keluar TEXT")
                db.execSQL("ALTER TABLE analisa_volume_control_quality ADD COLUMN operator TEXT")
                db.execSQL("ALTER TABLE volume_control_quality_detail ADD COLUMN kering INTEGER NOT NULL DEFAULT 0")
            }
        }

        @Volatile
        private var INSTANCE: MainDatabase? = null

        fun getDatabase(context: Context): MainDatabase {
            val tempInstance = INSTANCE
            if (tempInstance != null) {
                return tempInstance
            } else {
                synchronized(this) {
                    val instance = Room.databaseBuilder(
                        context.applicationContext,
                        MainDatabase::class.java,
                        "main_database"
                    )
                        .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                        .build()

                    INSTANCE = instance
                    return instance
                }
            }

        }
    }
}
