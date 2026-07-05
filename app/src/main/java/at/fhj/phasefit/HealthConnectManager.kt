package at.fhj.phasefit

import android.content.Context
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.ActiveCaloriesBurnedRecord
import androidx.health.connect.client.records.ExerciseSessionRecord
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
            HealthPermission.getReadPermission(ActiveCaloriesBurnedRecord::class),
            HealthPermission.getReadPermission(ExerciseSessionRecord::class)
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

    class ExternalWorkout(
        @JvmField val name: String,
        @JvmField val startTimeMillis: Long,
        @JvmField val endTimeMillis: Long,
        @JvmField val calories: Double,
        @JvmField val avgHeartRate: Int,
        @JvmField val maxHeartRate: Int
    )

    interface ExternalWorkoutsListener {
        fun onWorkoutsLoaded(workouts: List<ExternalWorkout>)
        fun onError(exception: Exception)
    }

    fun fetchExternalWorkouts(context: Context, daysAgo: Int, listener: ExternalWorkoutsListener) {
        if (!isHealthConnectAvailable(context)) {
            listener.onWorkoutsLoaded(emptyList())
            return
        }

        val client = HealthConnectClient.getOrCreate(context)
        val startTime = Instant.now().minus(daysAgo.toLong(), ChronoUnit.DAYS)
        val endTime = Instant.now()

        CoroutineScope(Dispatchers.Main).launch {
            try {
                val workoutsList = withContext(Dispatchers.IO) {
                    val sessionsResponse = client.readRecords(
                        ReadRecordsRequest(
                            ExerciseSessionRecord::class,
                            timeRangeFilter = TimeRangeFilter.between(startTime, endTime)
                        )
                    )
                    val results = mutableListOf<ExternalWorkout>()
                    for (session in sessionsResponse.records) {
                        // Skip our own app's sessions to prevent duplicates
                        if (session.metadata.dataOrigin.packageName == context.packageName) {
                            continue
                        }

                        val sTime = session.startTime
                        val eTime = session.endTime

                        // Fetch active calories for this session
                        val calResponse = client.readRecords(
                            ReadRecordsRequest(
                                ActiveCaloriesBurnedRecord::class,
                                timeRangeFilter = TimeRangeFilter.between(sTime, eTime)
                             )
                        )
                        val calories = calResponse.records.sumOf { it.energy.inKilocalories }

                        // Fetch heart rate for this session
                        val hrResponse = client.readRecords(
                            ReadRecordsRequest(
                                HeartRateRecord::class,
                                timeRangeFilter = TimeRangeFilter.between(sTime, eTime)
                            )
                        )
                        var sumHR = 0L
                        var countHR = 0L
                        var maxHR = 0
                        for (record in hrResponse.records) {
                            for (sample in record.samples) {
                                val bpm = sample.beatsPerMinute.toInt()
                                sumHR += bpm
                                countHR++
                                if (bpm > maxHR) maxHR = bpm
                             }
                        }
                        val avgHR = if (countHR > 0) (sumHR / countHR).toInt() else 0

                        val typeName = getExerciseTypeName(session.exerciseType)
                        val sessionName = session.title ?: typeName

                        results.add(
                            ExternalWorkout(
                                sessionName,
                                sTime.toEpochMilli(),
                                eTime.toEpochMilli(),
                                calories,
                                avgHR,
                                maxHR
                            )
                        )
                    }
                    results
                }
                listener.onWorkoutsLoaded(workoutsList)
            } catch (e: Exception) {
                listener.onError(e)
            }
        }
    }

    private fun getExerciseTypeName(type: Int): String {
        return when (type) {
            ExerciseSessionRecord.EXERCISE_TYPE_RUNNING -> "Laufen"
            ExerciseSessionRecord.EXERCISE_TYPE_BIKING -> "Radfahren"
            ExerciseSessionRecord.EXERCISE_TYPE_SWIMMING_POOL,
            ExerciseSessionRecord.EXERCISE_TYPE_SWIMMING_OPEN_WATER -> "Schwimmen"
            ExerciseSessionRecord.EXERCISE_TYPE_YOGA -> "Yoga"
            ExerciseSessionRecord.EXERCISE_TYPE_WALKING -> "Gehen"
            ExerciseSessionRecord.EXERCISE_TYPE_PILATES -> "Pilates"
            ExerciseSessionRecord.EXERCISE_TYPE_HIGH_INTENSITY_INTERVAL_TRAINING -> "HIIT"
            ExerciseSessionRecord.EXERCISE_TYPE_STRENGTH_TRAINING -> "Krafttraining"
            else -> "Aktivität"
        }
    }

    /**
     * Schreibt ein in PhaseFit durchgeführtes Workout zurück in Health Connect.
     */
    fun writeWorkoutSession(
        context: Context,
        title: String,
        startTime: Instant,
        endTime: Instant,
        calories: Double = 0.0
    ) {
        if (!isHealthConnectAvailable(context)) return

        val client = HealthConnectClient.getOrCreate(context)
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val records = mutableListOf<androidx.health.connect.client.records.Record>()
                
                // 1. Die eigentliche Trainingssitzung
                records.add(
                    ExerciseSessionRecord(
                        startTime = startTime,
                        startZoneOffset = null,
                        endTime = endTime,
                        endZoneOffset = null,
                        exerciseType = ExerciseSessionRecord.EXERCISE_TYPE_STRENGTH_TRAINING,
                        title = title,
                        notes = "Logged via PhaseFit"
                    )
                )

                // 2. Kalorienverbrauch (falls vorhanden)
                if (calories > 0) {
                    records.add(
                        ActiveCaloriesBurnedRecord(
                            startTime = startTime,
                            startZoneOffset = null,
                            endTime = endTime,
                            endZoneOffset = null,
                            energy = androidx.health.connect.client.units.Energy.kilocalories(calories)
                        )
                    )
                }

                client.insertRecords(records)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
