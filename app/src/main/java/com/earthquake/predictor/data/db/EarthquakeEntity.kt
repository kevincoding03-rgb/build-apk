package com.earthquake.predictor.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 本地数据库中的地震记录实体
 */
@Entity(tableName = "earthquakes")
data class EarthquakeEntity(
    @PrimaryKey val id: String,
    val magnitude: Double,
    val place: String,
    val time: Long,
    val latitude: Double,
    val longitude: Double,
    val depth: Double,
    val alertLevel: String = "none",
    val tsunami: Boolean = false,
    val significance: Int = 0,
    val isPredicted: Boolean = false
)
