package com.earthquake.predictor.data.model

import com.google.gson.annotations.SerializedName

/**
 * USGS Earthquake API 响应模型
 */
data class EarthquakeResponse(
    val type: String,
    val metadata: Metadata,
    val features: List<Feature>
)

data class Metadata(
    val generated: Long,
    val url: String,
    val title: String,
    val count: Int
)

data class Feature(
    val type: String,
    val properties: Properties,
    val geometry: Geometry,
    val id: String
)

data class Properties(
    val mag: Double?,
    val place: String?,
    val time: Long?,
    val updated: Long?,
    val url: String?,
    val detail: String?,
    val felt: Int?,
    val cdi: Double?,
    val mmi: Double?,
    val alert: String?,
    val status: String?,
    val tsunami: Int?,
    val sig: Int?,
    val net: String?,
    val code: String?,
    val ids: String?,
    val sources: String?,
    val types: String?,
    val nst: Int?,
    val dmin: Double?,
    val rms: Double?,
    val gap: Double?,
    val magType: String?,
    val type: String?,
    val title: String?
)

data class Geometry(
    val type: String,
    val coordinates: List<Double> // [longitude, latitude, depth]
)

/**
 * 预测结果模型
 */
data class PredictionResult(
    val region: String,
    val probability: Double,
    val estimatedMagnitude: Double,
    val confidenceLevel: String,
    val timeframe: String,
    val analysisDetails: String,
    val timestamp: Long = System.currentTimeMillis()
)

/**
 * 地震统计分析模型
 */
data class SeismicStats(
    val totalEarthquakes: Int,
    val averageMagnitude: Double,
    val maxMagnitude: Double,
    val significantCount: Int,
    val recentTrend: String,
    val regionActivity: Map<String, Int>
)
