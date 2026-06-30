package com.earthquake.predictor.data.network

import com.earthquake.predictor.data.model.EarthquakeResponse
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * USGS Earthquake Hazards Program API
 * https://earthquake.usgs.gov/fdsnws/event/1/
 */
interface UsgsApiService {

    @GET("fdsnws/event/1/query")
    suspend fun getEarthquakes(
        @Query("format") format: String = "geojson",
        @Query("starttime") startTime: String,
        @Query("endtime") endTime: String,
        @Query("minmagnitude") minMagnitude: Double = 0.0,
        @Query("orderby") orderBy: String = "time",
        @Query("limit") limit: Int = 100
    ): EarthquakeResponse

    @GET("fdsnws/event/1/query")
    suspend fun getEarthquakesByRegion(
        @Query("format") format: String = "geojson",
        @Query("starttime") startTime: String,
        @Query("endtime") endTime: String,
        @Query("minlatitude") minLat: Double,
        @Query("maxlatitude") maxLat: Double,
        @Query("minlongitude") minLng: Double,
        @Query("maxlongitude") maxLng: Double,
        @Query("minmagnitude") minMagnitude: Double = 0.0,
        @Query("limit") limit: Int = 100
    ): EarthquakeResponse

    @GET("fdsnws/event/1/query")
    suspend fun getSignificantEarthquakes(
        @Query("format") format: String = "geojson",
        @Query("starttime") startTime: String,
        @Query("endtime") endTime: String,
        @Query("minmagnitude") minMagnitude: Double = 4.5,
        @Query("orderby") orderBy: String = "magnitude",
        @Query("limit") limit: Int = 50
    ): EarthquakeResponse
}
