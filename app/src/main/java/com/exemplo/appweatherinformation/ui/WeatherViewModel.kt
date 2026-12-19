package com.exemplo.appweatherinformation.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.exemplo.appweatherinformation.data.model.RemoteWeather
import com.exemplo.appweatherinformation.data.source.remote.retrofit.WeatherApiService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.io.IOException
import javax.inject.Inject

@HiltViewModel
class WeatherViewModel @Inject constructor(
    private val weatherApiService: WeatherApiService
): ViewModel() {

    private val _weatherData = MutableLiveData<RemoteWeather?>()
    val weatherData: LiveData<RemoteWeather?> get() = _weatherData

    private val _dataSearchState = MutableLiveData<Boolean>()
    val dataSearchState: LiveData<Boolean> get() = _dataSearchState


    fun convertKelvinToCelsius(kelvin: Double): Double {
        return kelvin - 273.15
    }

    fun getWeather(query: String) {
        viewModelScope.launch {
            try {
                val result = weatherApiService.getSpecificWeather(query)
                val remoteWeather = result.body()

                if (result.isSuccessful && remoteWeather != null) {
                    _weatherData.value = remoteWeather
                    _dataSearchState.value = true
                } else {
                    _weatherData.value = null
                    _dataSearchState.value = false
                }

            } catch (exception: IOException) {
                _weatherData.value = null
                _dataSearchState.value = false
            }
        }
    }
}