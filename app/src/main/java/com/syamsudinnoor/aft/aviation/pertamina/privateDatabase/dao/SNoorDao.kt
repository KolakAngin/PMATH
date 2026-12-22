package com.syamsudinnoor.aft.aviation.pertamina.privateDatabase.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Query
import com.syamsudinnoor.aft.aviation.pertamina.privateDatabase.entity.CorrFactor
import com.syamsudinnoor.aft.aviation.pertamina.privateDatabase.entity.Density_15
import com.syamsudinnoor.aft.aviation.pertamina.privateDatabase.entity.UserPMATH

@Dao
interface SNoorDao {

    // Mengembalikan LiveData yang bisa bernilai null jika data tidak ditemukan
    @Query("SELECT * FROM density_15 WHERE density_obsd = :density AND temprature = :temprature LIMIT 1")
    fun getResultDensity(density: Double, temprature: Double): LiveData<Density_15?>

    @Query("SELECT * FROM corr_factor WHERE density_real = :densityReal LIMIT 1")
    fun getResultCorrFactor(densityReal: String): LiveData<CorrFactor?>


    @Query("SELECT * FROM user WHERE nama = :username AND password = :password LIMIT 1")
    fun getUser(username: String, password: String): LiveData<UserPMATH?>

    @Query("SELECT * from user where nama = :username")
    fun getUserOnlineName(username: String): LiveData<UserPMATH?>

    @Query("SELECT * from user where password = :password")
    fun getUserOnlyfromPassword(password: String) : LiveData<UserPMATH?>

    @Query("SELECT * FROM user")
    fun getAllUser(): LiveData<List<UserPMATH>>


}