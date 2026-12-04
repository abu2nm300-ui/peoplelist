package com.example.myapplication

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.CompoundButton
import android.widget.RadioGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.observe
import com.example.myapplication.databinding.ActivityMainBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.util.*

class MainActivity : AppCompatActivity() {
    private lateinit var viewModel: MainViewModel
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView(this, R.layout.activity_main)
        binding.lifecycleOwner = this

        viewModel = ViewModelProvider(this).get(MainViewModel::class.java)
        binding.vm = viewModel

        setupCitySpinner()
        setupTemperatureScale()
        setupWindDirectionCheckbox()
    }

    private fun setupCitySpinner() {
        ArrayAdapter.createFromResource(
            this,
            R.array.cities_array,
            android.R.layout.simple_spinner_item
        ).also { adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            binding.cityChoice.adapter = adapter
        }

        binding.cityChoice.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p0: AdapterView<*>?, p1: View?, p2: Int, p3: Long) {
                viewModel.submitCityId(p2)
                loadWeather()
            }

            override fun onNothingSelected(p0: AdapterView<*>?) {}
        }

        viewModel.cityId.observe(this) { value ->
            if (value >= 0 && binding.cityChoice.selectedItemPosition != value) {
                binding.cityChoice.setSelection(value)
            }
        }
    }

    private fun setupTemperatureScale() {
        binding.rgTemperatureScale.setOnCheckedChangeListener { _: RadioGroup, checkedId: Int ->
            when (checkedId) {
                R.id.rb_celsius -> viewModel.setTemperatureScale(false)
                R.id.rb_fahrenheit -> viewModel.setTemperatureScale(true)
            }
        }
    }

    private fun setupWindDirectionCheckbox() {
        binding.cbShowWindDirection.setOnCheckedChangeListener { _: CompoundButton, isChecked: Boolean ->
            viewModel.setShowWindDirection(isChecked)
        }
    }

    private fun loadWeather() {
        lifecycleScope.launch {
            try {
                val data = withContext(Dispatchers.IO) {
                    val API_KEY = resources.getString(R.string.api_key)
                    val cityCrds = viewModel.cityCoordinates
                    val weatherURL =
                        "https://api.openweathermap.org/data/2.5/weather?lat=${cityCrds[0]}&lon=${cityCrds[1]}&appid=${API_KEY}&units=metric&lang=ru"
                    viewModel.dataParse(fetchWeather(weatherURL))
                }
                viewModel.submitWeather(data)
            } catch (e: IOException) {
                Log.e("MainActivity", "Ошибка загрузки погоды: ${e.message}")
            }
        }
    }

    private fun fetchWeather(weatherURL: String): String {
        var connection: HttpURLConnection? = null
        try {
            connection = URL(weatherURL).openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = 10_000
            connection.readTimeout = 10_000

            val code = connection.responseCode
            if (code !in 200..299) {
                Log.v("try", "HTTP error: $code")
                return "error"
            }

            connection.inputStream.use { stream ->
                val data = Scanner(stream).useDelimiter("\\A").nextLine()
                if (data.isNullOrBlank()) {
                    Log.v("try", "Пустой ответ от сервера")
                }
                return data
            }
        } catch (e: IOException) {
            Log.v("try", "Ошибка сети: ${e.message}")
            return "error"
        } finally {
            connection?.disconnect()
        }
    }
}