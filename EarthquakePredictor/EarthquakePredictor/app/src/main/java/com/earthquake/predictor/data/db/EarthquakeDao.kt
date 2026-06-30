package com.earthquake.predictor.data.db

import androidx.room.*

@Dao
interface EarthquakeDao {

    @Query("SELECT * FROM earthquakes ORDER BY time DESC")
    suspend fun getAllEarthquakes(): List<EarthquakeEntity>

    @Query("SELECT * FROM earthquakes WHERE isPredicted = 0 ORDER BY time DESC")
    suspend fun getHistoricalEarthquakes(): List<EarthquakeEntity>

    @Query("SELECT * FROM earthquakes WHERE isPredicted = 1 ORDER BY time DESC")
    suspend fun getPredictedEarthquakes(): List<EarthquakeEntity>

    @Query("SELECT * FROM earthquakes WHERE magnitude >= :minMagnitude ORDER BY time DESC")
    suspend fun getEarthquakesByMinMagnitude(minMagnitude: Double): List<EarthquakeEntity>

    @Query("SELECT * FROM earthquakes WHERE time BETWEEN :startTime AND :endTime ORDER BY time DESC")
    suspend fun getEarthquakesByTimeRange(startTime: Long, endTime: Long): List<EarthquakeEntity>

    @Query("SELECT AVG(magnitude) FROM earthquakes WHERE isPredicted = 0")
    suspend fun getAverageMagnitude(): Double?

    @Query("SELECT COUNT(*) FROM earthquakes WHERE magnitude >= :threshold AND isPredicted = 0")
    suspend fun getCountAboveThreshold(threshold: Double): Int

    @Query("SELECT * FROM earthquakes WHERE latitude BETWEEN :minLat AND :maxLat AND longitude BETWEEN :minLng AND :maxLng ORDER BY time DESC")
    suspend fun getEarthquakesByRegion(
        minLat: Double, maxLat: Double,
        minLng: Double, maxLng: Double
    ): List<EarthquakeEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(earthquakes: List<EarthquakeEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(earthquake: EarthquakeEntity)

    @Delete
    suspend fun delete(earthquake: EarthquakeEntity)

    @Query("DELETE FROM earthquakes WHERE time < :timestamp")
    suspend fun deleteOlderThan(timestamp: Long)

    @Query("SELECT COUNT(*) FROM earthquakes")
    suspend fun getCount(): Int
}
