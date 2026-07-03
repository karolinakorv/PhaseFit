package at.fhj.phasefit

import android.content.Context
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.ActiveCaloriesBurnedRecord
import androidx.health.connect.client.records.HeartRateRecord
import androidx.health.connect.client.records.SleepSessionRecord
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.temporal.ChronoUnit

class HealthConnectManager {

    interface HealthDataListener {
        fun onDataLoaded(sleepHours: Double, steps: Long, avgHeartRate: Int)
        fun onError(exception: Exception)
    }

    companion object {
        private val PERMISSIONS = setOf(
            HealthPermission.getReadPermission(SleepSessionRecord::class),
            HealthPermission.getReadPermission(HeartRateRecord::class),
            HealthPermission.getReadPermission(StepsRecord::class),
            HealthPermission.getReadPermission(ActiveCaloriesBurnedRecord::class)
        )

        @JvmStatic
        fun getRequiredPermissions(): Set<String> {
            return PERMISSIONS
        }

        @JvmStatic
        fun isHealthConnectAvailable(context: Context): Boolean {
            val status = HealthConnectClient.getSdkStatus(context)
            return status == HealthConnectClient.SDK_AVAILABLE
        }
    }

    fun hasAllPermissions(context: Context, callback: PermissionCallback) {
        if (!isHealthConnectAvailable(context)) {
            callback.onResult(false)
            return
        }
        val client = HealthConnectClient.getOrCreate(context)
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val granted = client.permissionController.getGrantedPermissions()
                callback.onResult(granted.containsAll(PERMISSIONS))
            } catch (e: Exception) {
                callback.onResult(false)
            }
        }
    }

    interface PermissionCallback {
        fun onResult(granted: Boolean)
    }

    fun fetchHealthData(context: Context, listener: HealthDataListener) {
        if (!isHealthConnectAvailable(context)) {
            listener.onError(IllegalStateException("Health Connect is not available on this device."))
            return
        }

        val client = HealthConnectClient.getOrCreate(context)
        val now = Instant.now()
        val startOfToday = now.truncatedTo(ChronoUnit.DAYS) // Midnight today
        val startOfYesterday = startOfToday.minus(1, ChronoUnit.DAYS) // Midnight yesterday

        CoroutineScope(Dispatchers.Main).launch {
            try {
                // Fetch sleep in background (suspend calls)
                val sleepHours = withContext(Dispatchers.IO) {
                    val response = client.readRecords(
                        ReadRecordsRequest(
                            SleepSessionRecord::class,
                            timeRangeFilter = TimeRangeFilter.between(startOfYesterday, now)
                        )
                    )
                    // Calculate total sleep hours
                    var totalMillis = 0L
                    for (record in response.records) {
                        totalMillis += (record.endTime.toEpochMilli() - record.startTime.toEpochMilli())
                    }
                    totalMillis.toDouble() / (1000.0 * 60.0 * 60.0)
                }

                // Fetch steps today in background
                val steps = withContext(Dispatchers.IO) {
                    val response = client.readRecords(
                        ReadRecordsRequest(
                            StepsRecord::class,
                            timeRangeFilter = TimeRangeFilter.between(startOfToday, now)
                        )
                    )
                    response.records.sumOf { it.count }
                }

                // Fetch heart rate average today in background
                val avgHeartRate = withContext(Dispatchers.IO) {
                    val response = client.readRecords(
                        ReadRecordsRequest(
                            HeartRateRecord::class,
                            timeRangeFilter = TimeRangeFilter.between(startOfToday, now)
                        )
                    )
                    val hrRecords = response.records
                    if (hrRecords.isEmpty()) {
                        0
                    } else {
                        var sum = 0L
                        var count = 0L
                        for (record in hrRecords) {
                            for (sample in record.samples) {
                                sum += sample.beatsPerMinute
                                count++
                            }
                        }
                        if (count > 0) (sum / count).toInt() else 0
                    }
                }

                listener.onDataLoaded(sleepHours, steps, avgHeartRate)
            } catch (e: Exception) {
                listener.onError(e)
            }
        }
    }

    interface WorkoutMetricsListener {
        fun onMetricsLoaded(activeCalories: Double, avgHeartRate: Int, maxHeartRate: Int)
        fun onError(exception: Exception)
    }

    fun fetchWorkoutMetrics(context: Context, startTime: Instant, endTime: Instant, listener: WorkoutMetricsListener) {
        if (!isHealthConnectAvailable(context)) {
            listener.onError(IllegalStateException("Health Connect is not available on this device."))
            return
        }

        val client = HealthConnectClient.getOrCreate(context)
        CoroutineScope(Dispatchers.Main).launch {
            try {
                // Fetch calories burned during workout
                val calories = withContext(Dispatchers.IO) {
                    val response = client.readRecords(
                        ReadRecordsRequest(
                            ActiveCaloriesBurnedRecord::class,
                            timeRangeFilter = TimeRangeFilter.between(startTime, endTime)
                        )
                    )
                    response.records.sumOf { it.energy.inKilocalories }
                }

                // Fetch heart rate stats during workout
                val hrStats = withContext(Dispatchers.IO) {
                    val response = client.readRecords(
                        ReadRecordsRequest(
                            HeartRateRecord::class,
                            timeRangeFilter = TimeRangeFilter.between(startTime, endTime)
                        )
                    )
                    val hrRecords = response.records
                    if (hrRecords.isEmpty()) {
                        Triple(0.0, 0, 0)
                    } else {
                        var sum = 0L
                        var count = 0L
                        var maxHR = 0
                        for (record in hrRecords) {
                            for (sample in record.samples) {
                                val bpm = sample.beatsPerMinute.toInt()
                                sum += bpm
                                count++
                                if (bpm > maxHR) {
                                    maxHR = bpm
                                }
                            }
                        }
                        val avg = if (count > 0) sum.toDouble() / count else 0.0
                        Triple(avg, avg.toInt(), maxHR)
                    }
                }

                listener.onMetricsLoaded(calories, hrStats.second, hrStats.third)
            } catch (e: Exception) {
                listener.onError(e)
            }
        }
    }
}
