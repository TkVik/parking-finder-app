package com.example.parking_finder_app

import android.content.Context
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.parking_finder_app.repository.ParkingRepository

class SettingsFragment : Fragment() {

    interface SettingsListener {
        fun onMaxPriceChanged(newMaxPrice: Int)
        fun onDarkModeToggled(enabled: Boolean)
        fun onPreferredAreaChanged(area: String)
    }

    private var listener: SettingsListener? = null

    private lateinit var tvMaxPriceValue: TextView
    private lateinit var seekBarMaxPrice: SeekBar
    private lateinit var switchDarkMode: Switch
    private lateinit var etPreferredArea: EditText

    override fun onAttach(context: Context) {
        super.onAttach(context)
        if (context is SettingsListener) {
            listener = context
        }
    }

    override fun onDetach() {
        super.onDetach()
        listener = null
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_settings, container, false)

        tvMaxPriceValue = view.findViewById(R.id.tvMaxPriceValue)
        seekBarMaxPrice = view.findViewById(R.id.seekBarMaxPrice)
        switchDarkMode = view.findViewById(R.id.switchDarkMode)
        etPreferredArea = view.findViewById(R.id.etPreferredArea)
// Fixed it, now should persist the settings
        val savedMaxPrice = ParkingRepository.getMaxPrice()
        seekBarMaxPrice.progress = savedMaxPrice
        updateMaxPriceText(savedMaxPrice)
        val darkEnabled = ParkingRepository.isDarkModeEnabled()
        switchDarkMode.isChecked = darkEnabled

        seekBarMaxPrice.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                updateMaxPriceText(progress)
                listener?.onMaxPriceChanged(progress)
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        switchDarkMode.setOnCheckedChangeListener { _, isChecked ->
            listener?.onDarkModeToggled(isChecked)
        }

        // Load saved preferred area
        val savedPreferredArea = ParkingRepository.getPreferredArea()
        etPreferredArea.setText(savedPreferredArea)

        // Save preferred area when user types
        etPreferredArea.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val area = s?.toString() ?: ""
                listener?.onPreferredAreaChanged(area)
            }
        })

        return view
    }

    private fun updateMaxPriceText(progress: Int) {
        tvMaxPriceValue.text = "$$progress"
    }
}
