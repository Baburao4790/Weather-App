package com.example.weatherapp.data.api.repository

import com.example.weatherapp.data.api.api.WeatherApi
import com.example.weatherapp.data.api.model.WeatherResponse
import com.example.weatherapp.utils.Constants
import retrofit2.Response

class WeatherRepository(private val api: WeatherApi) {

    suspend fun getWeather(city: String): Response<WeatherResponse> {
        return api.getWeather(city, Constants.API_KEY)
    }

    suspend fun getWeatherByLatLng(lat: Double, lon: Double) =
        api.getWeatherByLatLng(lat, lon, Constants.API_KEY)

}