package com.earthquake.predictor.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.earthquake.predictor.data.db.AppDatabase
import com.earthquake.predictor.data.db.EarthquakeEntity
import com.earthquake.predictor.data.model.PredictionResult
import com.earthquake.predictor.data.model.SeismicStats
import com.earthquake.predictor.data.repository.EarthquakeRepository
import kotlinx.coroutines.launch

class EarthquakeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: EarthquakeRepository

    private val _earthquakes = MutableLiveData<List<EarthquakeEntity>>()
    val earthquakes: LiveData<List<EarthquakeEntity>> = _earthquakes

    private val _predictions = MutableLiveData<List<PredictionResult>>()
    val predictions: LiveData<List<PredictionResult>> = _predictions

    private val _stats = MutableLiveData<SeismicStats>()
    val stats: LiveData<SeismicStats> = _stats

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    private val _syncResult = MutableLiveData<String?>()
    val syncResult: LiveData<String?> = _syncResult

    init {
        val dao = AppDatabase.getDatabase(application).earthquakeDao()
        repository = EarthquakeRepository(dao)
        loadLocalData()
    }

    /**
     * 加载本地缓存数据
     */
    private fun loadLocalData() {
        viewModelScope.launch {
            try {
                val data = repository.getAllEarthquakes()
                _earthquakes.value = data
                if (data.isNotEmpty()) {
                    updateStats()
                }
            } catch (e: Exception) {
                _errorMessage.value = "加载本地数据失败：${e.message}"
            }
        }
    }

    /**
     * 从USGS API同步最新数据
     */
    fun syncFromApi(days: Int = 30) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val result = repository.fetchAndSaveRecentEarthquakes(days)
                result.onSuccess { count ->
                    _syncResult.value = "成功同步 $count 条地震数据"
                    loadLocalData()
                }.onFailure { error ->
                    _errorMessage.value = "同步失败：${error.message}"
                }
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * 生成预测结果
     */
    fun generatePredictions() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val result = repository.generatePredictions()
                _predictions.value = result
                updateStats()
            } catch (e: Exception) {
                _errorMessage.value = "预测失败：${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * 按震级筛选
     */
    fun filterByMagnitude(minMagnitude: Double) {
        viewModelScope.launch {
            try {
                _earthquakes.value = repository.getEarthquakesByMagnitude(minMagnitude)
            } catch (e: Exception) {
                _errorMessage.value = "筛选失败：${e.message}"
            }
        }
    }

    /**
     * 加载全部数据
     */
    fun loadAll() {
        viewModelScope.launch {
            try {
                _earthquakes.value = repository.getAllEarthquakes()
            } catch (e: Exception) {
                _errorMessage.value = "加载失败：${e.message}"
            }
        }
    }

    /**
     * 更新统计信息
     */
    private suspend fun updateStats() {
        _stats.value = repository.getSeismicStats()
    }

    fun clearError() {
        _errorMessage.value = null
    }

    fun clearSyncResult() {
        _syncResult.value = null
    }
}
