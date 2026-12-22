package com.syamsudinnoor.aft.aviation.pertamina.ui.topping_up.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.switchMap
import com.syamsudinnoor.aft.aviation.pertamina.privateDatabase.repository.SNoorRepository
import com.syamsudinnoor.aft.aviation.pertamina.privateDatabase.strapping.*

class ToppingUpViewModel(private val repository: SNoorRepository) : ViewModel() {
    val refuellers = repository.getAssets(StrappingKind.REFUELLER)
    val tanks = repository.getAssets(StrappingKind.TANK)
    private data class Search(val code: String, val value: Double)
    private val before = MutableLiveData<Search?>()
    private val after = MutableLiveData<Search?>()
    val result: LiveData<StrappingLookup?> = before.switchMap {
        if (it == null) MutableLiveData(null) else repository.getStrapping(it.code, it.value)
    }
    val resultAfter: LiveData<StrappingLookup?> = after.switchMap {
        if (it == null) MutableLiveData(null) else repository.getStrapping(it.code, it.value)
    }

    fun search(asset: StrappingAsset, value: Double, afterTopping: Boolean = false) {
        require(StrappingInput.isValid(value, asset.inputUnit)) { "Input dipping tidak valid." }
        if (afterTopping) after.value = Search(asset.code, value) else before.value = Search(asset.code, value)
    }

    fun clearResults() {
        before.value = null
        after.value = null
    }

    private val refuellerSelected = MutableLiveData(false)
    private val sessionSelected = MutableLiveData(false)
    private val mmValid = MutableLiveData(false)
    private val mm2Valid = MutableLiveData(false)
    val isMM2Valid: LiveData<Boolean> = mm2Valid
    private val valid = MediatorLiveData<Boolean>()
    val isValid: LiveData<Boolean> = valid

    init {
        valid.addSource(refuellerSelected) { validate() }
        valid.addSource(sessionSelected) { validate() }
        valid.addSource(mmValid) { validate() }
    }

    fun onRefeullerSelected(selected: Boolean) { refuellerSelected.value = selected }
    fun onSessionSelected(selected: Boolean) { sessionSelected.value = selected }
    fun onMMValid(isValid: Boolean) { mmValid.value = isValid }
    fun onMM2Valid(isValid: Boolean) { mm2Valid.value = isValid }
    private fun validate() {
        valid.value = refuellerSelected.value == true && sessionSelected.value == true && mmValid.value == true
    }
}
