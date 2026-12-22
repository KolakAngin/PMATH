package com.syamsudinnoor.aft.aviation.pertamina.ui.dipping_tank.fragment

import android.content.Context.INPUT_METHOD_SERVICE
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.syamsudinnoor.aft.aviation.pertamina.R
import com.syamsudinnoor.aft.aviation.pertamina.databinding.FragmentDippingRefeullerBinding
import com.syamsudinnoor.aft.aviation.pertamina.factoryviewmodel.ViewModelFactory
import com.syamsudinnoor.aft.aviation.pertamina.privateDatabase.SnoorRoomDatabase
import com.syamsudinnoor.aft.aviation.pertamina.privateDatabase.repository.SNoorRepository
import com.syamsudinnoor.aft.aviation.pertamina.privateDatabase.strapping.*
import com.syamsudinnoor.aft.aviation.pertamina.ui.topping_up.viewmodel.ToppingUpViewModel
import com.syamsudinnoor.aft.aviation.pertamina.utility.numberFormatter

class FragmentDippingRefeuller : Fragment() {
    private var _binding: FragmentDippingRefeullerBinding? = null
    private val binding get() = _binding!!
    private var latest: StrappingLookup? = null
    private val viewModel: ToppingUpViewModel by viewModels {
        ViewModelFactory(SNoorRepository(SnoorRoomDatabase.getDatabase(requireContext())))
    }
    private fun selectedAsset() =
        viewModel.refuellers.value?.firstOrNull { it.displayName == binding.spinnerRefeuller.text.toString() }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentDippingRefeullerBinding.inflate(inflater, container, false)
        viewModel.isValid.observe(viewLifecycleOwner) { binding.buttonSearch.isEnabled = it }
        viewModel.refuellers.observe(viewLifecycleOwner) { assets ->
            binding.spinnerRefeuller.setAdapter(ArrayAdapter(requireContext(), R.layout.spinner_item_holder, assets.map { it.displayName }))
            validate()
        }
        viewModel.result.observe(viewLifecycleOwner) {
            if (it != null && it.asset.code == selectedAsset()?.code &&
                it.requestedValue == binding.editTextMm.text.toString().toDoubleOrNull()) {
                latest = it
                render()
            }
        }
        binding.spinnerRefeuller.doAfterTextChanged { clearResult(); validate() }
        binding.editTextMm.doAfterTextChanged { clearResult(); validate() }
        binding.rgSession.setOnCheckedChangeListener { _, _ -> validate(); render() }
        binding.buttonSearch.setOnClickListener {
            val asset = selectedAsset()
            val value = binding.editTextMm.text.toString().toDoubleOrNull()
            if (asset == null || !StrappingInput.isValid(value, asset.inputUnit)) {
                Toast.makeText(context, R.string.strapping_invalid_input, Toast.LENGTH_SHORT).show()
            } else {
                (requireContext().getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager)
                    .hideSoftInputFromWindow(binding.editTextMm.windowToken, 0)
                viewModel.search(asset, value!!)
            }
        }
        return binding.root
    }

    private fun validate() {
        val asset = selectedAsset()
        binding.containterMM.setHint(if (asset?.inputUnit == StrappingInputUnit.LITER) R.string.inset_liter else R.string.insert_mm)
        viewModel.onRefeullerSelected(asset != null)
        viewModel.onSessionSelected(binding.rgSession.checkedRadioButtonId in listOf(R.id.rb_topping_up, R.id.rb_settle_refeuller))
        viewModel.onMMValid(asset != null && StrappingInput.isValid(binding.editTextMm.text.toString().toDoubleOrNull(), asset.inputUnit))
    }

    private fun clearResult() {
        latest = null
        binding.imgResultIcon.visibility = View.GONE
        binding.tableViewResult.visibility = View.GONE
    }

    private fun render() {
        val result = latest ?: return
        val volume = result.liter
        if (volume == null) {
            binding.imgResultIcon.setImageResource(R.drawable.not_found)
            binding.imgResultIcon.visibility = View.VISIBLE
            binding.tableViewResult.visibility = View.GONE
            return
        }
        val capacity = result.asset.capacityLiters
        binding.imgResultIcon.visibility = View.GONE
        binding.tableViewResult.visibility = View.VISIBLE
        binding.row1Header.setText(R.string.dipping_result_tank)
        binding.row1Body.text = getString(R.string.liter_holder, numberFormatter(volume))
        binding.row2Header.setText(R.string.max_capacity_tank)
        binding.row2Body.text = capacity?.let { getString(R.string.liter_holder, numberFormatter(it)) }
            ?: getString(R.string.strapping_unconfigured)
        binding.row4Header.visibility = View.GONE
        binding.row4Body.visibility = View.GONE
        val topping = binding.rgSession.checkedRadioButtonId == R.id.rb_topping_up
        binding.row3Header.setText(if (topping) R.string.decision_topping_up else R.string.ullage_tank)
        var background = R.drawable.normal_card_background
        if (capacity == null) {
            binding.row3Body.setText(R.string.strapping_unconfigured)
        } else if (topping) {
            val percent = volume / capacity * 100
            binding.row3Body.setText(when {
                volume > capacity -> R.string.strapping_over_capacity
                percent >= 50 -> R.string.strapping_topping_not_needed
                percent >= 25 -> R.string.strapping_topping_soon
                else -> R.string.strapping_topping_now
            })
            background = when {
                volume > capacity -> R.drawable.red_card_background
                percent >= 50 -> R.drawable.green_card_background
                percent >= 25 -> R.drawable.yellow_card_background
                else -> R.drawable.red_card_background
            }
        } else {
            binding.row3Body.text = getString(R.string.liter_holder, numberFormatter((capacity - volume).coerceAtLeast(0.0)))
            val percent = (capacity - volume) / capacity * 100
            background = when {
                volume > capacity || percent >= 75 -> R.drawable.red_card_background
                percent >= 50 -> R.drawable.yellow_card_background
                else -> R.drawable.green_card_background
            }
        }
        binding.cardViewResult.setBackgroundResource(background)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
