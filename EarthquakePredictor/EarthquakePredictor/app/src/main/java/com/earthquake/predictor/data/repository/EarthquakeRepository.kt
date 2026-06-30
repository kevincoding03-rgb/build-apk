package com.earthquake.predictor.data.repository

import com.earthquake.predictor.data.db.EarthquakeDao
import com.earthquake.predictor.data.db.EarthquakeEntity
import com.earthquake.predictor.data.model.EarthquakeResponse
import com.earthquake.predictor.data.model.PredictionResult
import com.earthquake.predictor.data.model.SeismicStats
import com.earthquake.predictor.data.network.RetrofitClient
import com.earthquake.predictor.prediction.PredictionEngine
import java.text.SimpleDateFormat
import java.util.*

class EarthquakeRepository(
    private val earthquakeDao: EarthquakeDao
) {
    private val apiService = RetrofitClient.usgsApiService
    private val predictionEngine = PredictionEngine()
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    /**
     * 从USGS API获取最近地震数据并存入数据库
     */
    suspend fun fetchAndSaveRecentEarthquakes(days: Int = 30): Result<Int> {
        return try {
            val calendar = Calendar.getInstance()
            val endTime = dateFormat.format(calendar.time)
            calendar.add(Calendar.DAY_OF_YEAR, -days)
            val startTime = dateFormat.format(calendar.time)

            val response: EarthquakeResponse = apiService.getEarthquakes(
                startTime = startTime,
                endTime = endTime,
                minMagnitude = 2.5,
                limit = 200
            )

            val entities = response.features.mapNotNull { feature ->
                feature.properties?.let { props ->
                    feature.geometry?.let { geo ->
                        EarthquakeEntity(
                            id = feature.id,
                            magnitude = props.mag ?: 0.0,
                            place = props.place ?: "未知位置",
                            time = props.time ?: 0L,
                            latitude = geo.coordinates.getOrNull(1) ?: 0.0,
                            longitude = geo.coordinates.getOrNull(0) ?: 0.0,
                            depth = geo.coordinates.getOrNull(2) ?: 0.0,
                            alertLevel = props.alert ?: "none",
                            tsunami = (props.tsunami ?: 0) == 1,
                            significance = props.sig ?: 0,
                            isPredicted = false
                        )
                    }
                }
            }

            earthquakeDao.insertAll(entities)
            Result.success(entities.size)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 获取所有本地缓存的地震数据
     */
    suspend fun getAllEarthquakes(): List<EarthquakeEntity> {
        return earthquakeDao.getAllEarthquakes()
    }

    /**
     * 获取历史地震数据
     */
    suspend fun getHistoricalEarthquakes(): List<EarthquakeEntity> {
        return earthquakeDao.getHistoricalEarthquakes()
    }

    /**
     * 获取指定震级以上的地震
     */
    suspend fun getEarthquakesByMagnitude(minMagnitude: Double): List<EarthquakeEntity> {
        return earthquakeDao.getEarthquakesByMinMagnitude(minMagnitude)
    }

    /**
     * 获取区域地震数据
     */
    suspend fun getEarthquakesByRegion(
        minLat: Double, maxLat: Double,
        minLng: Double, maxLng: Double
    ): List<EarthquakeEntity> {
        return earthquakeDao.getEarthquakesByRegion(minLat, maxLat, minLng, maxLng)
    }

    /**
     * 生成地震预测
     */
    suspend fun generatePredictions(): List<PredictionResult> {
        val earthquakes = earthquakeDao.getHistoricalEarthquakes()
        return predictionEngine.generatePredictions(earthquakes)
    }

    /**
     * 获取地震统计数据
     */
    suspend fun getSeismicStats(): SeismicStats {
        val earthquakes = earthquakeDao.getHistoricalEarthquakes()
        return predictionEngine.calculateStats(earthquakes)
    }

    /**
     * 清理30天前的旧数据
     */
    suspend fun cleanupOldData() {
        val thirtyDaysAgo = System.currentTimeMillis() - 30L * 24 * 60 * 60 * 1000
        earthquakeDao.deleteOlderThan(thirtyDaysAgo)
    }

    /**
     * 获取数据库中的记录总数
     */
    suspend fun getDatabaseCount(): Int {
        return earthquakeDao.getCount()
    }
}
