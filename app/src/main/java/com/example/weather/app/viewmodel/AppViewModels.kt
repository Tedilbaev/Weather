package com.example.weather.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.weather.R
import com.example.weather.app.data.AppAuthRepository
import com.example.weather.app.data.AppCity
import com.example.weather.app.data.AppCityRepository
import com.example.weather.app.data.AppWeatherRepository
import com.example.weather.app.data.CityWeather
import com.example.weather.app.data.DailyForecast
import com.example.weather.app.data.HourlyForecast
import kotlinx.coroutines.launch

sealed interface AppAuthState {
    data object Idle : AppAuthState
    data object Loading : AppAuthState
    data class Success(val userId: Long) : AppAuthState
    data class Error(val message: Int) : AppAuthState
}

class AppAuthViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = AppAuthRepository(application)
    private val _state = MutableLiveData<AppAuthState>(AppAuthState.Idle)
    val state: LiveData<AppAuthState> = _state

    fun login(login: String, password: String) {
        if (!validate(login, password)) return
        viewModelScope.launch {
            _state.value = AppAuthState.Loading
            val userId = repository.login(login, password)
            _state.value = if (userId == null) AppAuthState.Error(R.string.login_failed) else AppAuthState.Success(userId)
        }
    }

    fun register(login: String, password: String, confirmation: String) {
        if (!validate(login, password)) return
        if (password != confirmation) {
            _state.value = AppAuthState.Error(R.string.error_password_mismatch)
            return
        }
        viewModelScope.launch {
            _state.value = AppAuthState.Loading
            val userId = repository.register(login, password)
            _state.value = if (userId == null) AppAuthState.Error(R.string.register_failed) else AppAuthState.Success(userId)
        }
    }

    private fun validate(login: String, password: String): Boolean {
        val error = when {
            login.isBlank() -> R.string.error_empty_login
            password.isBlank() -> R.string.error_empty_password
            password.length < 4 -> R.string.error_short_password
            else -> null
        } ?: return true
        _state.value = AppAuthState.Error(error)
        return false
    }

    override fun onCleared() {
        repository.close()
        super.onCleared()
    }
}

class AppCityListViewModel(application: Application, userId: Long) : AndroidViewModel(application) {
    class Factory(private val application: Application, private val userId: Long) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(AppCityListViewModel::class.java)) return AppCityListViewModel(application, userId) as T
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }

    private val citiesRepo = AppCityRepository(application, userId)
    private val weatherRepo = AppWeatherRepository(application)
    private val _cities = MutableLiveData<List<AppCity>>(emptyList())
    private val _weather = MutableLiveData<Map<Long, CityWeather>>(emptyMap())
    private val _loading = MutableLiveData(false)
    private val _message = MutableLiveData<String?>()
    val cities: LiveData<List<AppCity>> = _cities
    val weather: LiveData<Map<Long, CityWeather>> = _weather
    val loading: LiveData<Boolean> = _loading
    val message: LiveData<String?> = _message

    init { refreshCities(true) }

    fun refreshCities(loadWeather: Boolean) {
        viewModelScope.launch {
            val list = citiesRepo.getCities()
            _cities.value = list
            if (loadWeather) loadWeather(list)
        }
    }

    fun refreshWeather() { viewModelScope.launch { loadWeather(_cities.value.orEmpty()) } }

    fun add(name: String, note: String) {
        if (name.isBlank()) return
        viewModelScope.launch { citiesRepo.addCity(name, note); refreshAfterChange() }
    }

    fun update(city: AppCity, name: String, note: String) {
        if (name.isBlank()) return
        viewModelScope.launch { citiesRepo.updateCity(city, name, note); refreshAfterChange() }
    }

    fun delete(city: AppCity) {
        viewModelScope.launch { citiesRepo.deleteCity(city); refreshAfterChange() }
    }

    private suspend fun refreshAfterChange() {
        val list = citiesRepo.getCities()
        _cities.value = list
        loadWeather(list)
    }

    private suspend fun loadWeather(list: List<AppCity>) {
        if (list.isEmpty()) { _weather.value = emptyMap(); return }
        _loading.value = true
        val results = list.map { it to weatherRepo.load(it) }
        _weather.value = results.mapNotNull { (city, result) -> result.getOrNull()?.let { city.id to it } }.toMap()
        results.firstOrNull { it.second.isFailure }?.second?.exceptionOrNull()?.let { _message.value = it.message ?: "Network error" }
        _loading.value = false
    }

    fun clearMessage() { _message.value = null }

    override fun onCleared() { citiesRepo.close(); super.onCleared() }
}

class AppWeatherDetailViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = AppWeatherRepository(application)
    private val _weather = MutableLiveData<CityWeather?>()
    private val _forecast = MutableLiveData<List<DailyForecast>>(emptyList())
    private val _loading = MutableLiveData(false)
    val weather: LiveData<CityWeather?> = _weather
    val forecast: LiveData<List<DailyForecast>> = _forecast
    val loading: LiveData<Boolean> = _loading

    fun load(city: AppCity) {
        viewModelScope.launch {
            _loading.value = true
            _weather.value = repository.load(city).getOrNull()
            _forecast.value = repository.loadForecast(city).getOrNull().orEmpty()
            _loading.value = false
        }
    }
}

class AppHourlyViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = AppWeatherRepository(application)
    private val _hours = MutableLiveData<List<HourlyForecast>>(emptyList())
    private val _loading = MutableLiveData(false)
    private val _error = MutableLiveData<Int?>()
    val hours: LiveData<List<HourlyForecast>> = _hours
    val loading: LiveData<Boolean> = _loading
    val error: LiveData<Int?> = _error

    fun load(city: AppCity, dayStartMillis: Long) {
        viewModelScope.launch {
            _loading.value = true
            val result = repository.loadHourly(city, dayStartMillis)
            _hours.value = result.getOrNull().orEmpty()
            if (result.isFailure) _error.value = R.string.lab14_network_error
            _loading.value = false
        }
    }

    fun clearError() { _error.value = null }
}
