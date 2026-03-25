package com.example.weatherapp.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.weatherapp.data.api.model.WeatherResponse
import com.example.weatherapp.data.api.repository.WeatherRepository
import com.example.weatherapp.utils.Resource
import kotlinx.coroutines.launch

class WeatherViewModel(
    private val repository: WeatherRepository
) : ViewModel() {

    //    val weatherLiveData = MutableLiveData<Resource<WeatherResponse>>()
    val cityWeatherLiveData = MutableLiveData<Resource<WeatherResponse>>()
    val locationWeatherLiveData = MutableLiveData<Resource<WeatherResponse>>()
    fun getWeather(city: String) {
        viewModelScope.launch {
            cityWeatherLiveData.postValue(Resource.Loading())

            try {
                val response = repository.getWeather(city)
                if (response.isSuccessful && response.body() != null) {
                    cityWeatherLiveData.postValue(Resource.Success(response.body()!!))
                } else {
                    cityWeatherLiveData.postValue(Resource.Error("Error"))
                }
            } catch (e: Exception) {
                cityWeatherLiveData.postValue(Resource.Error("Network Error"))
            }
        }
    }

    fun getWeatherByLatLng(lat: Double, lng: Double) {
        viewModelScope.launch {
            locationWeatherLiveData.postValue(Resource.Loading())

            try {
                val response = repository.getWeatherByLatLng(lat, lng)
                if (response.isSuccessful && response.body() != null) {
                    locationWeatherLiveData.postValue(Resource.Success(response.body()!!))
                } else {
                    locationWeatherLiveData.postValue(Resource.Error("Error"))
                }
            } catch (e: Exception) {
                locationWeatherLiveData.postValue(Resource.Error("Network Error"))
            }
        }
    }
}

class WeatherViewModelFactory(
    private val repository: WeatherRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return WeatherViewModel(repository) as T
    }
}