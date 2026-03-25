package com.example.weatherapp.ui.main.weather

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.weatherapp.R
import com.example.weatherapp.data.api.api.RetrofitClient
import com.example.weatherapp.data.api.repository.WeatherRepository
import com.example.weatherapp.utils.Resource
import com.example.weatherapp.viewmodel.WeatherViewModel
import com.example.weatherapp.viewmodel.WeatherViewModelFactory
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices

class WeatherFragment : Fragment(R.layout.fragment_weather) {

    private lateinit var viewModel: WeatherViewModel

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val repository = WeatherRepository(RetrofitClient.api)
        val factory = WeatherViewModelFactory(repository)
        val fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity())
        val etLat = view.findViewById<EditText>(R.id.etLat)
        val etLng = view.findViewById<EditText>(R.id.etLong)
        val btn = view.findViewById<Button>(R.id.getBtn)
        val tvCity = view.findViewById<TextView>(R.id.tvCity)
        val tvTemp = view.findViewById<TextView>(R.id.tvTemp)
        val locationData = view.findViewById<TextView>(R.id.locationData)

        viewModel = ViewModelProvider(this, factory)[WeatherViewModel::class.java]

        btn.setOnClickListener {
            val lat = etLat.text.toString()
            val lng = etLng.text.toString()

            if (lat.isEmpty() || lng.isEmpty()) {
                Toast.makeText(requireContext(), "Enter both values", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            try {
                val lat = lat.toDouble()
                val lng = lng.toDouble()

                viewModel.getWeatherByLatLng(lat, lng)

            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Invalid values", Toast.LENGTH_SHORT).show()
            }
        }

        viewModel.cityWeatherLiveData.observe(viewLifecycleOwner) { response ->
            when (response) {

                is Resource.Loading -> {
                    locationData.text = "... loading"
                }

                is Resource.Success -> {
                    response.data?.let {
                        tvCity.text = it.name
                        tvTemp.text = "${it.main.temp} °C"
                    }
                }

                is Resource.Error -> {
                    Toast.makeText(requireContext(),
                        response.message, Toast.LENGTH_SHORT).show()
                }
            }
        }

        viewModel.locationWeatherLiveData.observe(viewLifecycleOwner) { response ->
            when (response) {

                is Resource.Loading -> {
                    locationData.text = "Loading..."
                }

                is Resource.Success -> {
                    response.data?.let {
                        locationData.text = """
                    City: ${it.name}
                    Temp: ${it.main.temp} °C
                    Humidity: ${it.main.humidity}%
                """.trimIndent()
                    }
                }

                is Resource.Error -> {
                    locationData.text = response.message
                }
            }
        }

        viewModel.getWeather("Hyderabad")

        if (ActivityCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                location?.let {
                    viewModel.getWeatherByLatLng(it.latitude, it.longitude)
                }
            }
            return
        }

        viewModel.getWeatherByLatLng(17.3850, 78.4867)

    }
}