package com.syamsudinnoor.aft.aviation.pertamina.privateDatabase.repository

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.map
import com.syamsudinnoor.aft.aviation.pertamina.privateDatabase.SnoorRoomDatabase
import com.syamsudinnoor.aft.aviation.pertamina.privateDatabase.dao.SNoorDao
import com.syamsudinnoor.aft.aviation.pertamina.privateDatabase.entity.CorrFactor
import com.syamsudinnoor.aft.aviation.pertamina.privateDatabase.entity.Density_15
import com.syamsudinnoor.aft.aviation.pertamina.privateDatabase.strapping.*

class SNoorRepository(private val sNoorDao: SNoorDao, private val strappingDao: StrappingDao) {
    constructor(database: SnoorRoomDatabase) : this(database.sNoorDao(), database.strappingDao())

    fun getResultDensity(density: Double, temprature: Double): LiveData<Density_15?> =
        sNoorDao.getResultDensity(density, temprature)

    fun getAssets(kind: String): LiveData<List<StrappingAsset>> = strappingDao.observeAssets(kind)

    fun getStrapping(assetCode: String, value: Double): LiveData<StrappingLookup?> {
        if (!value.isFinite() || value < 0) return MutableLiveData(null)
        return strappingDao.observeLookup(assetCode, value)
    }

    fun getResultCorrFactor(densityReal: String): LiveData<CorrFactor?> =
        sNoorDao.getResultCorrFactor(densityReal)

    fun getUserPMATH(username: String, password: String): LiveData<Boolean> =
        sNoorDao.getUser(username, password).map { it != null }
}
