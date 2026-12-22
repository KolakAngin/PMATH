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
import com.syamsudinnoor.aft.aviation.pertamina.databinding.FragmentDippingTankBinding
import com.syamsudinnoor.aft.aviation.pertamina.factoryviewmodel.ViewModelFactory
import com.syamsudinnoor.aft.aviation.pertamina.privateDatabase.SnoorRoomDatabase
import com.syamsudinnoor.aft.aviation.pertamina.privateDatabase.repository.SNoorRepository
import com.syamsudinnoor.aft.aviation.pertamina.privateDatabase.strapping.*
import com.syamsudinnoor.aft.aviation.pertamina.ui.dipping_tank.DippingTankViewModel
import com.syamsudinnoor.aft.aviation.pertamina.utility.numberFormatter

class FragmentDippingTank : Fragment() {
    private var _binding: FragmentDippingTankBinding? = null
    private val binding get() = _binding!!
    private val viewModel: DippingTankViewModel by viewModels {
        ViewModelFactory(SNoorRepository(SnoorRoomDatabase.getDatabase(requireContext())))
    }

    private var latest: StrappingLookup? = null
    private fun selectedAsset(): StrappingAsset? =
        viewModel.tanks.value?.firstOrNull { it.displayName == binding.spinnerTank.text.toString() }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentDippingTankBinding.inflate(inflater, container, false)
        viewModel.isAllItemValid.observe(viewLifecycleOwner) { binding.buttonSearch.isEnabled = it }
        viewModel.tanks.observe(viewLifecycleOwner) { assets ->
            binding.spinnerTank.setAdapter(ArrayAdapter(requireContext(), R.layout.spinner_item_holder, assets.map { it.displayName }))
            validate()
        }
        viewModel.result.observe(viewLifecycleOwner) { result ->
            if (result != null && result.asset.code == selectedAsset()?.code &&
                result.requestedValue == binding.editTextMm.text.toString().toDoubleOrNull()) {
                latest = result
                render()
            }
        }
        binding.spinnerTank.doAfterTextChanged { invalidateResult(); validate() }
        binding.editTextMm.doAfterTextChanged { invalidateResult(); validate() }
        binding.rgSession.setOnCheckedChangeListener { _, _ -> validate(); render() }
        binding.buttonSearch.setOnClickListener {
            val asset = selectedAsset()
            val value = binding.editTextMm.text.toString().toDoubleOrNull()
            if (asset == null || !StrappingInput.isValid(value, asset.inputUnit)) {
                Toast.makeText(context, R.string.strapping_invalid_input, Toast.LENGTH_SHORT).show()
            } else {
                binding.editTextMm.clearFocus()
                (requireContext().getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager)
                    .hideSoftInputFromWindow(binding.editTextMm.windowToken, 0)
                binding.cardViewResult.setBackgroundResource(R.drawable.normal_card_background)
                viewModel.search(asset, value!!)
            }
        }
        return binding.root
    }

    private fun validate() {
        val asset = selectedAsset()
        viewModel.onTankSelected(asset != null)
        viewModel.onSessionSelected(binding.rgSession.checkedRadioButtonId in
            listOf(R.id.rb_receiving_tank, R.id.rb_distribution_tank, R.id.rb_settle_tank))
        viewModel.onMMInputValid(asset != null &&
            StrappingInput.isValid(binding.editTextMm.text.toString().toDoubleOrNull(), asset.inputUnit))
    }

    private fun invalidateResult() {
        latest = null
        binding.tableViewResult.visibility = View.GONE
        binding.imgResultIcon.visibility = View.GONE
    }

    private fun liters(value: Double?): String =
        value?.let { getString(R.string.liter_holder, numberFormatter(it)) }
            ?: getString(R.string.strapping_unconfigured)

    private fun render() {
        val result = latest ?: return
        val volume = result.liter
        if (volume == null) {
            binding.imgResultIcon.setImageResource(R.drawable.not_found)
            binding.imgResultIcon.visibility = View.VISIBLE
            binding.tableViewResult.visibility = View.GONE
            return
        }
        val asset = result.asset
        val capacity = asset.capacityLiters
        binding.imgResultIcon.visibility = View.GONE
        binding.tableViewResult.visibility = View.VISIBLE
        binding.row2Header.setText(R.string.dipping_result_tank)
        binding.row2Body.text = liters(volume)
        binding.row4Header.visibility = View.VISIBLE
        binding.row4Body.visibility = View.VISIBLE
        var background = R.drawable.normal_card_background
        when (binding.rgSession.checkedRadioButtonId) {
            R.id.rb_receiving_tank -> {
                binding.row1Header.setText(R.string.max_capacity_tank)
                binding.row1Body.text = liters(capacity)
                binding.row3Header.setText(R.string.receiving_capacity_tank)
                binding.row3Body.text = liters(capacity?.let { (it - volume).coerceAtLeast(0.0) })
                binding.row4Header.setText(R.string.save_caps)
                binding.row4Body.text = liters(asset.safeCapacityLiters)
                if (capacity != null) {
                    val percent = volume / capacity * 100
                    background = when {
                        percent >= 75 -> R.drawable.red_card_background
                        percent >= 50 -> R.drawable.yellow_card_background
                        else -> R.drawable.green_card_background
                    }
                }
            }
            R.id.rb_distribution_tank -> {
                val dead = asset.deadStockLiters
                val pumpable = dead?.let { (volume - it).coerceAtLeast(0.0) }
                binding.row1Header.setText(R.string.death_stock_tank)
                binding.row1Body.text = liters(dead)
                binding.row3Header.setText(R.string.is_pumpable_tank)
                binding.row3Body.text = getString(when {
                    pumpable == null -> R.string.strapping_unconfigured
                    pumpable > 0 -> R.string.strapping_yes
                    else -> R.string.strapping_no
                })
                binding.row4Header.setText(R.string.pumpable_stock_tank)
                binding.row4Body.text = liters(pumpable)
                if (pumpable != null && dead != null) background = when {
                    pumpable <= 0 -> R.drawable.red_card_background
                    pumpable <= dead -> R.drawable.yellow_card_background
                    else -> R.drawable.green_card_background
                }
            }
            R.id.rb_settle_tank -> {
                binding.row1Header.setText(R.string.max_capacity_tank)
                binding.row1Body.text = liters(capacity)
                binding.row3Header.setText(R.string.ullage_tank)
                binding.row3Body.text = liters(capacity?.let { (it - volume).coerceAtLeast(0.0) })
                binding.row4Header.visibility = View.GONE
                binding.row4Body.visibility = View.GONE
                if (capacity != null) {
                    val percent = (capacity - volume) / capacity * 100
                    background = when {
                        volume > capacity || percent >= 75 -> R.drawable.red_card_background
                        percent >= 50 -> R.drawable.yellow_card_background
                        else -> R.drawable.green_card_background
                    }
                }
            }
        }
        binding.cardViewResult.setBackgroundResource(background)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
