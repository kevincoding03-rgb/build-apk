package com.earthquake.predictor.prediction

import com.earthquake.predictor.data.db.EarthquakeEntity
import com.earthquake.predictor.data.model.PredictionResult
import com.earthquake.predictor.data.model.SeismicStats
import kotlin.math.sqrt
import kotlin.random.Random

/**
 * 地震预测引擎
 *
 * 基于历史地震数据的统计分析，提供以下分析能力：
 * 1. 震级频率分析（Gutenberg-Richter定律）
 * 2. 空间聚类分析
 * 3. 时间间隔分析
 * 4. 活跃度趋势判断
 *
 * 注意：地震预测是极其复杂的科学问题，此引擎仅用于学术研究和学习目的，
 * 不应作为实际地震预警的依据。
 */
class PredictionEngine {

    companion object {
        private const val B_VALUE_DEFAULT = 1.0 // Gutenberg-Richter b值
        private const val CLUSTER_RADIUS_KM = 100.0 // 聚类半径（公里）
    }

    /**
     * 基于历史数据生成预测
     */
    fun generatePredictions(earthquakes: List<EarthquakeEntity>): List<PredictionResult> {
        if (earthquakes.isEmpty()) return emptyList()

        val predictions = mutableListOf<PredictionResult>()
        val stats = calculateStats(earthquakes)

        // 基于空间聚类分析预测
        val clusters = findSpatialClusters(earthquakes)
        for (cluster in clusters) {
            val clusterQuakes = cluster.value
            if (clusterQuakes.size >= 3) {
                val prediction = predictForCluster(clusterQuakes, stats)
                predictions.add(prediction)
            }
        }

        // 基于震级频率关系预测（Gutenberg-Richter定律）
        val gutenbergPrediction = predictByGutenbergRichter(earthquakes, stats)
        if (gutenbergPrediction != null) {
            predictions.add(gutenbergPrediction)
        }

        // 全局活跃度评估
        val globalPrediction = assessGlobalActivity(earthquakes, stats)
        predictions.add(globalPrediction)

        return predictions.sortedByDescending { it.probability }
    }

    /**
     * 计算地震统计数据
     */
    fun calculateStats(earthquakes: List<EarthquakeEntity>): SeismicStats {
        if (earthquakes.isEmpty()) {
            return SeismicStats(0, 0.0, 0.0, 0, "无数据", emptyMap())
        }

        val totalEarthquakes = earthquakes.size
        val averageMagnitude = earthquakes.map { it.magnitude }.average()
        val maxMagnitude = earthquakes.maxOf { it.magnitude }
        val significantCount = earthquakes.count { it.magnitude >= 4.5 }

        // 活跃度趋势判断
        val recentTrend = analyzeTrend(earthquakes)

        // 区域活跃度统计
        val regionActivity = earthquakes.groupBy { getRegionName(it.latitude, it.longitude) }
            .mapValues { it.value.size }
            .toList()
            .sortedByDescending { it.second }
            .take(10)
            .toMap()

        return SeismicStats(
            totalEarthquakes = totalEarthquakes,
            averageMagnitude = averageMagnitude,
            maxMagnitude = maxMagnitude,
            significantCount = significantCount,
            recentTrend = recentTrend,
            regionActivity = regionActivity
        )
    }

    /**
     * 分析近期趋势
     */
    private fun analyzeTrend(earthquakes: List<EarthquakeEntity>): String {
        val now = System.currentTimeMillis()
        val oneDayMs = 24 * 60 * 60 * 1000L
        val sevenDaysMs = 7 * oneDayMs

        val recentQuakes = earthquakes.filter { it.time > now - sevenDaysMs }
        val olderQuakes = earthquakes.filter {
            it.time in (now - 14 * oneDayMs)..(now - sevenDaysMs)
        }

        val recentRate = recentQuakes.size.toDouble()
        val olderRate = olderQuakes.size.toDouble()

        return when {
            recentRate > olderRate * 1.5 -> "活跃度上升"
            recentRate < olderRate * 0.5 -> "活跃度下降"
            else -> "活跃度平稳"
        }
    }

    /**
     * 空间聚类分析
     */
    private fun findSpatialClusters(earthquakes: List<EarthquakeEntity>): Map<String, List<EarthquakeEntity>> {
        val clusters = mutableMapOf<String, MutableList<EarthquakeEntity>>()

        for (earthquake in earthquakes) {
            val gridKey = "${(earthquake.latitude / CLUSTER_RADIUS_KM).toInt()}" +
                    "_${(earthquake.longitude / CLUSTER_RADIUS_KM).toInt()}"
            clusters.getOrPut(gridKey) { mutableListOf() }.add(earthquake)
        }

        return clusters
    }

    /**
     * 基于聚类预测
     */
    private fun predictForCluster(
        clusterQuakes: List<EarthquakeEntity>,
        stats: SeismicStats
    ): PredictionResult {
        val avgMag = clusterQuakes.map { it.magnitude }.average()
        val recentCount = clusterQuakes.count {
            it.time > System.currentTimeMillis() - 7 * 24 * 60 * 60 * 1000L
        }

        // 频率越高，概率越大
        val baseProbability = (recentCount.toDouble() / clusterQuakes.size).coerceIn(0.1, 0.95)
        val frequencyFactor = when {
            recentCount >= 10 -> 1.2
            recentCount >= 5 -> 1.0
            else -> 0.8
        }

        val probability = (baseProbability * frequencyFactor).coerceIn(0.05, 0.95)
        val estimatedMag = avgMag * 1.1 // 略高于平均值的估计
        val region = getRegionName(
            clusterQuakes.map { it.latitude }.average(),
            clusterQuakes.map { it.longitude }.average()
        )

        val confidenceLevel = when {
            clusterQuakes.size >= 20 && recentCount >= 5 -> "高"
            clusterQuakes.size >= 10 -> "中"
            else -> "低"
        }

        return PredictionResult(
            region = region,
            probability = probability,
            estimatedMagnitude = estimatedMag,
            confidenceLevel = confidenceLevel,
            timeframe = "未来7-30天",
            analysisDetails = "基于${clusterQuakes.size}条历史记录和${recentCount}条近期记录的聚类分析"
        )
    }

    /**
     * 基于Gutenberg-Richter定律的预测
     * log10(N) = a - b*M
     */
    private fun predictByGutenbergRichter(
        earthquakes: List<EarthquakeEntity>,
        stats: SeismicStats
    ): PredictionResult? {
        if (earthquakes.size < 10) return null

        // 计算b值
        val mags = earthquakes.map { it.magnitude }.sorted()
        val bValue = estimateBValue(mags)

        // 预测大震概率
        val targetMag = 5.0
        val smallMagCount = mags.count { it >= 3.0 }
        if (smallMagCount == 0) return null

        val logRatio = bValue * (targetMag - 3.0)
        val expectedCount = smallMagCount / Math.pow(10.0, logRatio)
        val probability = (expectedCount / 30.0).coerceIn(0.01, 0.9) // 月度概率

        return PredictionResult(
            region = "全球",
            probability = probability,
            estimatedMagnitude = targetMag,
            confidenceLevel = when {
                bValue < 0.8 -> "高" // b值低表示应力积累
                bValue < 1.2 -> "中"
                else -> "低"
            },
            timeframe = "未来30天",
            analysisDetails = "Gutenberg-Richter b值=${String.format("%.2f", bValue)}，" +
                    "基于${earthquakes.size}条数据拟合"
        )
    }

    /**
     * 估计Gutenberg-Richter b值
     * 使用最大似然估计法
     */
    private fun estimateBValue(magnitudes: List<Double>): Double {
        val filtered = magnitudes.filter { it >= 3.0 }
        if (filtered.isEmpty()) return B_VALUE_DEFAULT

        val minMag = filtered.min()
        val meanMag = filtered.average()
        return Math.log(10.0) / (meanMag - minMag).coerceAtLeast(0.1)
    }

    /**
     * 全局活跃度评估
     */
    private fun assessGlobalActivity(
        earthquakes: List<EarthquakeEntity>,
        stats: SeismicStats
    ): PredictionResult {
        val activityScore = when {
            stats.recentTrend == "活跃度上升" -> 0.6
            stats.recentTrend == "活跃度下降" -> 0.2
            else -> 0.4
        }

        val magFactor = when {
            stats.averageMagnitude > 3.0 -> 1.3
            stats.averageMagnitude > 2.0 -> 1.0
            else -> 0.8
        }

        val probability = (activityScore * magFactor).coerceIn(0.05, 0.85)

        return PredictionResult(
            region = "全球",
            probability = probability,
            estimatedMagnitude = stats.averageMagnitude * 1.2,
            confidenceLevel = "中",
            timeframe = "未来7天",
            analysisDetails = "当前趋势：${stats.recentTrend}，平均震级：" +
                    String.format("%.1f", stats.averageMagnitude) +
                    "，显著地震数：${stats.significantCount}"
        )
    }

    /**
     * 根据经纬度获取大致区域名称
     */
    private fun getRegionName(lat: Double, lng: Double): String {
        return when {
            lat > 30 && lng > 100 && lng < 145 -> "东亚"
            lat > 20 && lng > 65 && lng < 100 -> "南亚"
            lat > -10 && lng > 95 && lng < 140 -> "东南亚"
            lat > 25 && lng > -10 && lng < 40 -> "欧洲-地中海"
            lat > -40 && lng > -30 && lng < 20 -> "非洲"
            lat > 15 && lng > -130 && lng < -60 -> "北美"
            lat > -60 && lng > -80 && lng < -35 -> "南美"
            lat > -50 && lng > 110 && lng < 180 -> "大洋洲"
            lat > 60 -> "北极地区"
            lat < -60 -> "南极地区"
            else -> "其他区域"
        }
    }
}
