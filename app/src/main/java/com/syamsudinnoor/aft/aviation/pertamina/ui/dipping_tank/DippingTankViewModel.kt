package com.syamsudinnoor.aft.aviation.pertamina.ui.dipping_tank

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.switchMap
import com.syamsudinnoor.aft.aviation.pertamina.privateDatabase.repository.SNoorRepository
import com.syamsudinnoor.aft.aviation.pertamina.privateDatabase.strapping.*

class DippingTankViewModel(private val repository: SNoorRepository) : ViewModel() {
    val tanks = repository.getAssets(StrappingKind.TANK)
    private data class Search(val code: String, val value: Double)
    private val request = MutableLiveData<Search>()
    val result: LiveData<StrappingLookup?> = request.switchMap {
        repository.getStrapping(it.code, it.value)
    }

    fun search(asset: StrappingAsset, value: Double) {
        require(StrappingInput.isValid(value, asset.inputUnit)) { "Input dipping tidak valid." }
        request.value = Search(asset.code, value)
    }

    private val tankSelected = MutableLiveData(false)
    private val sessionSelected = MutableLiveData(false)
    private val mmValid = MutableLiveData(false)
    private val allValid = MediatorLiveData<Boolean>()
    val isAllItemValid: LiveData<Boolean> = allValid

    init {
        allValid.addSource(tankSelected) { validate() }
        allValid.addSource(sessionSelected) { validate() }
        allValid.addSource(mmValid) { validate() }
    }

    fun onTankSelected(selected: Boolean) { tankSelected.value = selected }
    fun onSessionSelected(selected: Boolean) { sessionSelected.value = selected }
    fun onMMInputValid(valid: Boolean) { mmValid.value = valid }
    private fun validate() {
        allValid.value = tankSelected.value == true && sessionSelected.value == true && mmValid.value == true
    }
}
