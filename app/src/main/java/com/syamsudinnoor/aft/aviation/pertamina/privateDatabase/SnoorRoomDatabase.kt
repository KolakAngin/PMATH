package com.syamsudinnoor.aft.aviation.pertamina.privateDatabase

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.syamsudinnoor.aft.aviation.pertamina.privateDatabase.strapping.*
import com.syamsudinnoor.aft.aviation.pertamina.privateDatabase.options.*
import com.syamsudinnoor.aft.aviation.pertamina.privateDatabase.dao.SNoorDao
import com.syamsudinnoor.aft.aviation.pertamina.privateDatabase.entity.CorrFactor
import com.syamsudinnoor.aft.aviation.pertamina.privateDatabase.entity.Snr_20
import com.syamsudinnoor.aft.aviation.pertamina.privateDatabase.entity.Snr_21
import com.syamsudinnoor.aft.aviation.pertamina.privateDatabase.entity.Snr_22
import com.syamsudinnoor.aft.aviation.pertamina.privateDatabase.entity.Tangki_9
import com.syamsudinnoor.aft.aviation.pertamina.privateDatabase.entity.Density_15
import com.syamsudinnoor.aft.aviation.pertamina.privateDatabase.entity.Tangki_10
import com.syamsudinnoor.aft.aviation.pertamina.privateDatabase.entity.Tangki_11
import com.syamsudinnoor.aft.aviation.pertamina.privateDatabase.entity.UserPMATH

@Database(entities = [Density_15::class, Tangki_9::class, Tangki_10::class, Tangki_11::class,
    Snr_20::class, Snr_21::class, Snr_22::class, CorrFactor::class, UserPMATH::class,
    StrappingAsset::class, StrappingRevision::class, StrappingPoint::class, ActiveStrapping::class,
    UtilityGroup::class, UtilityOption::class], version = 3, exportSchema = true)
abstract class SnoorRoomDatabase : RoomDatabase() {
    abstract fun sNoorDao() : SNoorDao
    abstract fun strappingDao(): StrappingDao
    abstract fun utilityOptionsDao(): UtilityOptionsDao

    companion object{
        @Volatile
        private var INSTANCE : SnoorRoomDatabase? = null

        fun getDatabase(context: Context) : SnoorRoomDatabase{
            val tempInstance = INSTANCE
            if (tempInstance != null) {
                return tempInstance
            }else{
                synchronized(this){
                    INSTANCE?.let { return it }
                    val instance = Room.databaseBuilder(
                        context.applicationContext,
                        SnoorRoomDatabase::class.java,
                        "aft_syamsudin_noor_utility"
                    ).createFromAsset(UtilityOptionsSchema.ASSET_PATH)
                        .addMigrations(StrappingSchema.migration1To2(context), UtilityOptionsSchema.migration2To3(context))
                        .addCallback(UtilityOptionsSchema.historyCallback(context))
                        .build()
                    INSTANCE = instance
                    return  instance
                }
            }
        }
    }
}