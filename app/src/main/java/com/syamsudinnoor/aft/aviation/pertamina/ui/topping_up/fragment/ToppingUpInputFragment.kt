package com.syamsudinnoor.aft.aviation.pertamina.ui.topping_up.fragment

import android.app.AlertDialog
import android.app.TimePickerDialog
import android.content.Context
import android.content.Context.INPUT_METHOD_SERVICE
import android.graphics.Typeface
import android.os.Build
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.util.TypedValue
import android.view.Gravity
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.NumberPicker
import android.widget.TextView
import android.widget.TimePicker
import android.widget.Toast
import androidx.activity.viewModels
import androidx.annotation.RequiresApi
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat.getSystemService
import androidx.fragment.app.viewModels
import com.syamsudinnoor.aft.aviation.pertamina.R
import com.syamsudinnoor.aft.aviation.pertamina.utility.UtilityChoiceBindings
import com.syamsudinnoor.aft.aviation.pertamina.privateDatabase.options.UtilityGroups
import com.syamsudinnoor.aft.aviation.pertamina.databinding.CardViewHolderBinding
import com.syamsudinnoor.aft.aviation.pertamina.databinding.FragmentToppingUpInputBinding
import com.syamsudinnoor.aft.aviation.pertamina.factoryviewmodel.MainViewModelFactory
import com.syamsudinnoor.aft.aviation.pertamina.factoryviewmodel.ViewModelFactory
import com.syamsudinnoor.aft.aviation.pertamina.privateDatabase.MainDatabase
import com.syamsudinnoor.aft.aviation.pertamina.privateDatabase.SnoorRoomDatabase
import com.syamsudinnoor.aft.aviation.pertamina.privateDatabase.strapping.*
import com.syamsudinnoor.aft.aviation.pertamina.privateDatabase.entity.ToppingUp
import com.syamsudinnoor.aft.aviation.pertamina.privateDatabase.repository.MainRepository
import com.syamsudinnoor.aft.aviation.pertamina.privateDatabase.repository.SNoorRepository
import com.syamsudinnoor.aft.aviation.pertamina.ui.dipping_tank.fragment.FragmentDippingRefeuller
import com.syamsudinnoor.aft.aviation.pertamina.ui.topping_up.viewmodel.DataToppingUpViewModel

import com.syamsudinnoor.aft.aviation.pertamina.ui.topping_up.viewmodel.ToppingUpViewModel
import com.syamsudinnoor.aft.aviation.pertamina.utility.TimeConverter
import com.syamsudinnoor.aft.aviation.pertamina.utility.numberFormatter
import com.syamsudinnoor.aft.aviation.pertamina.utility.formatterNumber
import com.syamsudinnoor.aft.aviation.pertamina.utility.helperSettingEditText
import com.syamsudinnoor.aft.aviation.pertamina.utility.textWatcherWithNumber
import java.sql.Time
import java.util.Calendar
import java.util.Date
import kotlin.getValue
import kotlin.math.min


class ToppingUpInputFragment : Fragment() {


    private lateinit var status : String
    private  var dataUpdate : ToppingUp? = null
    private var _binding : FragmentToppingUpInputBinding? = null
    private val binding get() = _binding!!

    private var statusRefeuller : String? = null

    private var beforeLookup: StrappingLookup? = null
    private var afterLookup: StrappingLookup? = null


    private val viewModel: ToppingUpViewModel by viewModels {
        val database = SnoorRoomDatabase.getDatabase(requireContext())
        val repository = SNoorRepository(database)
        ViewModelFactory(repository)
    }

    private val toppingUpViewModel : DataToppingUpViewModel by viewModels {
        val database = MainDatabase.getDatabase(requireContext())
        val repository = MainRepository(database.getDao())
        MainViewModelFactory(repository)
    }

    private var hourStart : Long? = null
    private var hourEnd : Long? = null
    private var duration : Int? = 0
    private var salesRef : Int? = 0
    private var sisaDipping : Int? = 0
    private var jumlahTopping : Int? = 0
    private var hasilDipstik : Double? = 0.0
    private var mVariabel : String? = ""
    private var totalisatorAwal : String? = ""

    private var totalisatorAkhir : String? = ""
    private var tangki : String? = ""
    private var operator : String? = ""
    private var note : String? = null




    private var minuteStart : Long? = null
    @RequiresApi(Build.VERSION_CODES.N)
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentToppingUpInputBinding.inflate(inflater, container, false)
        dataUpdate = arguments?.getParcelable<ToppingUp?>("UPDATE_DATA")
        if (dataUpdate != null){
            status = "UPDATE"

        }else{
            status = "INSERT"
        }

        if (status == "UPDATE"){
            setUpdateView()
            setupData(dataUpdate!!)
        }

        validateInput()
        observeStrapping()
        searchToppingUp()

        binding.buttonStartTime.setOnClickListener {
            val selectedTime = Calendar.getInstance().apply {
                hourStart?.let { timeInMillis = it }
            }
            TimePickerDialog(
                requireContext(),
                R.style.Theme_Pmath_NativeTimePicker,
                { _, hour, minute ->
                    hourStart = TimeConverter.concatenateStringDate(
                        selectedTime.time, hour.toString(), minute.toString()
                    )
                    binding.buttonStartTime.text = TimeConverter.toReadableTime(hourStart!!)
                    minuteStart?.let { durationMillis ->
                        hourEnd = hourStart!! + durationMillis
                        binding.timeEnd.text = TimeConverter.toReadableTime(hourEnd!!)
                    }
                },
                selectedTime.get(Calendar.HOUR_OF_DAY),
                selectedTime.get(Calendar.MINUTE),
                true
            ).apply {
                setTitle(R.string.pmath_pump_start_title)
                setButton(
                    android.content.DialogInterface.BUTTON_POSITIVE,
                    getString(R.string.pmath_action_ok),
                    this
                )
                setButton(
                    android.content.DialogInterface.BUTTON_NEGATIVE,
                    getString(R.string.pmath_action_cancel),
                    this
                )
                setOnShowListener {
                    val buttonColor = androidx.core.content.ContextCompat.getColor(
                        context, R.color.colorPrimary
                    )
                    for (which in intArrayOf(
                        android.content.DialogInterface.BUTTON_POSITIVE,
                        android.content.DialogInterface.BUTTON_NEGATIVE
                    )) {
                        getButton(which)?.apply {
                            text = getString(
                                if (which == android.content.DialogInterface.BUTTON_POSITIVE)
                                    R.string.pmath_action_ok else R.string.pmath_action_cancel
                            )
                            visibility = View.VISIBLE
                            isAllCaps = false
                            setTextColor(buttonColor)
                            minimumHeight = (48 * resources.displayMetrics.density).toInt()
                            minimumWidth = (80 * resources.displayMetrics.density).toInt()
                        }
                    }
                }
            }.show()
        }

        binding.buttonMinute.setOnClickListener {
            pickupTime(requireContext())
        }

        viewModel.isValid.observe(viewLifecycleOwner) { isValid ->
            binding.buttonSearch.isEnabled = isValid
        }

        viewModel.isMM2Valid.observe(viewLifecycleOwner){isValid ->
            binding.buttonSearch2.isEnabled = isValid
        }


        binding.buttonSave.setOnClickListener {
            insertData()
        }

        binding.editToppingVolume.apply {
            addTextChangedListener(textWatcherWithNumber(binding.editToppingVolume))
        }

        return binding.root
    }


    private fun setUpdateView(){
        binding.buttonSearch.visibility = View.GONE
        binding.cardView1.cardViewResult.visibility = View.GONE
        binding.viewHide.visibility = View.VISIBLE
    }

    private fun setupData(toppingUp: ToppingUp){
        searchToppingUp()
        val ref  = toppingUp.sales_ref ?: 0
        binding.spinnerOperatorName.setText(toppingUp.operator)
        binding.spinnerRefeuller.setText(toppingUp.snr_no)
        binding.editTextMm.setText(toppingUp.sisa_dipping.toString())
        binding.editRef.setText(ref.toString())
        binding.editToppingVolume.setText(toppingUp.jumlah_topping.toString())
        binding.editTotalisatorAwal.setText(toppingUp.totalisator_awal)
        binding.editTotalisatorAkhir.setText(toppingUp.totalisator_akhir)
        binding.spinnerM.setText(toppingUp.m_number)
        binding.buttonStartTime.text = TimeConverter.toReadableTime(toppingUp.start_time?: System.currentTimeMillis())
        binding.buttonMinute.text = getString(R.string.pmath_pump_duration_minutes, toppingUp.duration ?: 0)
        binding.editDippingAfterTopping.setText(toppingUp.hasil_dipstik?.toInt()?.toString() ?: "")
        binding.spinnerTankQc.setText(toppingUp.tanki)
        binding.spinnerM.setText(toppingUp.m_number)
        binding.timeEnd.text = toppingUp.end_time?.let { TimeConverter.toReadableTime(it) } ?: "--:--"

        hourStart = toppingUp.start_time
        hourEnd = toppingUp.end_time
        duration = toppingUp.duration
        minuteStart = toppingUp.duration?.toLong()?.times(60_000L)
        statusRefeuller = toppingUp.snr_no
        sisaDipping = toppingUp.sisa_dipping
        salesRef = toppingUp.sales_ref
        jumlahTopping = toppingUp.jumlah_topping
        hasilDipstik = toppingUp.hasil_dipstik
        mVariabel = toppingUp.m_number
        totalisatorAwal = toppingUp.totalisator_awal
        totalisatorAkhir = toppingUp.totalisator_akhir
        tangki = toppingUp.tanki
        operator = toppingUp.operator
        note = toppingUp.catatan
        binding.buttonSearch2.isEnabled = true


    }



    private fun insertData(){

        if (beforeLookup?.liter == null || afterLookup?.liter == null) {
            Toast.makeText(context, R.string.strapping_calculate_first, Toast.LENGTH_SHORT).show()
            return
        }
        val topping = binding.editToppingVolume.text.toString()
        if (topping == "" || hourStart == null || hourEnd == null || duration == null){
            Toast.makeText(requireContext(), "Data tidak lengkap", Toast.LENGTH_SHORT).show()
            return
        }

        tangki = binding.spinnerTankQc.text.toString()
        operator = binding.spinnerOperatorName.text.toString()
        salesRef = binding.editRef.text.toString().toIntOrNull()
        jumlahTopping = binding.editToppingVolume.text.toString().replace(".","").toInt()
        totalisatorAwal = binding.editTotalisatorAwal.text.toString()
        totalisatorAkhir = binding.editTotalisatorAkhir.text.toString()
        mVariabel = binding.spinnerM.text.toString()
        note = binding.editCatatan.text.toString()


        val data = ToppingUp(
            start_time = hourStart,
            end_time = hourEnd,
            duration = duration,
            snr_no = statusRefeuller ?: "",
            sisa_dipping = sisaDipping,
            sales_ref = salesRef,
            jumlah_topping = jumlahTopping,
            hasil_dipstik = hasilDipstik,
            m_number = mVariabel,
            totalisator_awal = totalisatorAwal,
            tanki = tangki,
            operator = operator,
            totalisator_akhir = totalisatorAkhir,
            catatan = note,
            status = STATUS
            )


        if (status == "INSERT"){
            toppingUpViewModel.insert(data)
            Toast.makeText(requireContext(), "Data berhasil disimpan", Toast.LENGTH_SHORT).show()
        }else if (status == "UPDATE"){
            val dataToUpdate = ToppingUp(
                id = dataUpdate?.id!!,
                start_time = hourStart,
                end_time = hourEnd,
                duration = duration,
                snr_no = statusRefeuller ?: "",
                sisa_dipping = sisaDipping,
                sales_ref = salesRef,
                jumlah_topping = jumlahTopping,
                hasil_dipstik = hasilDipstik,
                m_number = mVariabel,
                totalisator_awal = totalisatorAwal,
                tanki = tangki,
                operator = operator,
                totalisator_akhir = totalisatorAkhir,
                catatan = note,
                status =  STATUS
            )
            toppingUpViewModel.updateToppingUp(dataToUpdate)
            Toast.makeText(requireContext(), "Data berhasil diupdate", Toast.LENGTH_SHORT).show()
            activity?.finish()
        }
        binding.buttonSave.isEnabled = false

    }


    private fun pickupTime(context: Context){
        val dialogView = layoutInflater.inflate(R.layout.layout_picker_duration,null)
        val hourPicker  = dialogView.findViewById<NumberPicker>(com.syamsudinnoor.aft.aviation.pertamina.R.id.hourPicker)
        val minutePicker = dialogView.findViewById<NumberPicker>(com.syamsudinnoor.aft.aviation.pertamina.R.id.minutePicker)

        hourPicker.minValue = 0
        hourPicker.maxValue = 2

        minutePicker.minValue = 0
        minutePicker.maxValue = 60


        com.google.android.material.dialog.MaterialAlertDialogBuilder(context)
            .setTitle("Total Waktu Pengisian")
            .setView(dialogView)
            .setPositiveButton("OK"){_,_ ->

                val result = when{
                    hourPicker.value == 0 -> minutePicker.value * 60 * 1000L
                    else -> hourPicker.value * 60 * 60 * 1000L + minutePicker.value * 60 * 1000L
                }

                val resultShow = when{
                    hourPicker.value == 0 -> minutePicker.value
                    else -> hourPicker.value * 60  + minutePicker.value
                }
                minuteStart = result
                duration = resultShow
                binding.buttonMinute.text = getString(R.string.pmath_pump_duration_minutes, resultShow)
                if (hourStart != null){
                    hourEnd = hourStart!! + minuteStart!!
                    binding.timeEnd.text = TimeConverter.toReadableTime(hourEnd!!)
                }

            }
            .setNegativeButton("Batal",null)
            .show()

    }

    private fun selectedAsset(): StrappingAsset? =
        viewModel.refuellers.value?.firstOrNull { it.displayName == binding.spinnerRefeuller.text.toString() }

    private fun observeStrapping() {
        viewModel.refuellers.observe(viewLifecycleOwner) { assets ->
            binding.spinnerRefeuller.setAdapter(ArrayAdapter(requireContext(), R.layout.spinner_item_holder, assets.map { it.displayName }))
            validateDippingInputs()
        }
        viewModel.tanks.observe(viewLifecycleOwner) { assets ->
            binding.spinnerTankQc.setAdapter(ArrayAdapter(requireContext(), R.layout.spinner_item_holder, assets.map { it.displayName }))
        }
        viewModel.result.observe(viewLifecycleOwner) { result ->
            if (result != null && result.asset.code == selectedAsset()?.code &&
                result.requestedValue == binding.editTextMm.text.toString().toDoubleOrNull()) {
                beforeLookup = result
                if (result.liter != null) {
                    sisaDipping = result.requestedValue.toInt()
                    renderStrapping(binding.cardView1, result, false)
                } else showMissingStrapping(binding.cardView1)
                updateSaveAvailability()
            }
        }
        viewModel.resultAfter.observe(viewLifecycleOwner) { result ->
            if (result != null && result.asset.code == selectedAsset()?.code &&
                result.requestedValue == binding.editDippingAfterTopping.text.toString().toDoubleOrNull()) {
                afterLookup = result
                if (result.liter != null) {
                    hasilDipstik = result.requestedValue
                    renderStrapping(binding.cardView2, result, true)
                } else showMissingStrapping(binding.cardView2)
                updateSaveAvailability()
            }
        }
        binding.buttonSave.isEnabled = false
    }

    private fun searchToppingUp() {
        binding.buttonSearch.setOnClickListener { searchStrapping(false) }
        binding.buttonSearch2.setOnClickListener {
            // Saat mengedit record, dipping awal tetap harus terselesaikan dari input tersimpan.
            if (beforeLookup?.liter == null) searchStrapping(false)
            searchStrapping(true)
        }
    }

    private fun searchStrapping(after: Boolean) {
        val asset = selectedAsset()
        val field = if (after) binding.editDippingAfterTopping else binding.editTextMm
        val value = field.text.toString().toDoubleOrNull()
        if (asset == null || !StrappingInput.isValid(value, asset.inputUnit) ||
            (!after && (value!! > Int.MAX_VALUE || value % 1.0 != 0.0))) {
            Toast.makeText(context, R.string.strapping_invalid_input, Toast.LENGTH_SHORT).show()
            return
        }
        (requireContext().getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager)
            .hideSoftInputFromWindow(field.windowToken, 0)
        binding.viewHide.visibility = View.VISIBLE
        viewModel.search(asset, value!!, after)
    }

    fun validateInput() {
        binding.spinnerRefeuller.addTextChangedListener(helperSettingEditText { value ->
            statusRefeuller = value
            beforeLookup = null
            afterLookup = null
            viewModel.clearResults()
            binding.cardView1.tableViewResult.visibility = View.GONE
            binding.cardView2.tableViewResult.visibility = View.GONE
            validateDippingInputs()
        })
        binding.editTextMm.addTextChangedListener(helperSettingEditText {
            beforeLookup = null
            binding.cardView1.tableViewResult.visibility = View.GONE
            validateDippingInputs()
        })
        binding.editDippingAfterTopping.addTextChangedListener(helperSettingEditText {
            afterLookup = null
            binding.cardView2.tableViewResult.visibility = View.GONE
            validateDippingInputs()
        })
    }

    private fun validateDippingInputs() {
        val asset = selectedAsset()
        binding.containterMM.setHint(if (asset?.inputUnit == StrappingInputUnit.LITER) R.string.inset_liter else R.string.insert_mm)
        binding.editDippingAfterTopping.hint = getString(
            if (asset?.inputUnit == StrappingInputUnit.LITER) R.string.inset_liter else R.string.insert_mm
        )
        val before = binding.editTextMm.text.toString().toDoubleOrNull()
        val after = binding.editDippingAfterTopping.text.toString().toDoubleOrNull()
        val beforeValid = asset != null && StrappingInput.isValid(before, asset.inputUnit) &&
            before!! <= Int.MAX_VALUE && before % 1.0 == 0.0
        val afterValid = asset != null && StrappingInput.isValid(after, asset.inputUnit)
        viewModel.onRefeullerSelected(asset != null)
        viewModel.onSessionSelected(true)
        viewModel.onMMValid(beforeValid)
        viewModel.onMM2Valid(afterValid && beforeValid)
        updateSaveAvailability()
    }

    private fun updateSaveAvailability() {
        binding.buttonSave.isEnabled = beforeLookup?.liter != null && afterLookup?.liter != null
    }

    private fun showMissingStrapping(card: CardViewHolderBinding) {
        card.imgResultIcon.setImageResource(R.drawable.not_found)
        card.imgResultIcon.visibility = View.VISIBLE
        card.tableViewResult.visibility = View.GONE
    }

    private fun renderStrapping(card: CardViewHolderBinding, result: StrappingLookup, after: Boolean) {
        val volume = result.liter ?: return
        val capacity = result.asset.capacityLiters
        card.imgResultIcon.visibility = View.GONE
        card.tableViewResult.visibility = View.VISIBLE
        card.row1Header.setText(R.string.dipping_result_tank)
        card.row1Body.text = getString(R.string.liter_holder, numberFormatter(volume))
        card.row2Header.setText(R.string.max_capacity_tank)
        card.row2Body.text = capacity?.let { getString(R.string.liter_holder, numberFormatter(it)) }
            ?: getString(R.string.strapping_unconfigured)
        card.row3Header.visibility = if (after) View.GONE else View.VISIBLE
        card.row3Body.visibility = if (after) View.GONE else View.VISIBLE
        card.row3Header.setText(R.string.decision_topping_up)
        card.row4Header.setText(if (after) R.string.ullage_tank else R.string.recomendation)
        var background = R.drawable.normal_card_background
        if (capacity == null) {
            card.row3Body.setText(R.string.strapping_unconfigured)
            card.row4Body.setText(R.string.strapping_unconfigured)
        } else {
            val percent = volume / capacity * 100
            card.row3Body.setText(when {
                volume > capacity -> R.string.strapping_over_capacity
                percent >= 50 -> R.string.strapping_topping_not_needed
                percent >= 25 -> R.string.strapping_topping_soon
                else -> R.string.strapping_topping_now
            })
            card.row4Body.text = formatterNumber((capacity - volume).coerceAtLeast(0.0))
            background = when {
                volume > capacity -> R.drawable.red_card_background
                percent >= 50 -> R.drawable.green_card_background
                percent >= 25 -> R.drawable.yellow_card_background
                else -> R.drawable.red_card_background
            }
        }
        card.cardViewResult.setBackgroundResource(background)
    }


    override fun onResume() {
        super.onResume()
        UtilityChoiceBindings.bindDropdown(binding.spinnerOperatorName, UtilityGroups.OPERATOR)
        UtilityChoiceBindings.bindDropdown(binding.spinnerM, UtilityGroups.PUMP)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {

        fun newInstance(toppings : ToppingUp?) = ToppingUpInputFragment().apply {
            arguments = Bundle().apply {
                putParcelable("UPDATE_DATA",toppings)
            }
        }

        const val APP_NAME = "APP_NAME"

        private const val STATUS = "topping up"

    }

}


