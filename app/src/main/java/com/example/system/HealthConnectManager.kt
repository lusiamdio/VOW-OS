package com.example.system

import android.content.Context
import android.os.Build
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.ActiveCaloriesBurnedRecord
import androidx.health.connect.client.records.HeartRateVariabilityRmssdRecord
import androidx.health.connect.client.records.OxygenSaturationRecord
import androidx.health.connect.client.records.RestingHeartRateRecord
import androidx.health.connect.client.records.SleepSessionRecord
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.request.AggregateRequest
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import java.time.Instant
import java.time.temporal.ChronoUnit

enum class HealthConnectStatus {
    AVAILABLE,
    PROVIDER_UPDATE_REQUIRED,
    UNAVAILABLE
}

data class HealthConnectSnapshot(
    val steps: Int?,
    val activeCalories: Int?,
    val sleepHours: Float?,
    val deepSleepHours: Float?,
    val restingHeartRate: Int?,
    val hrvMs: Int?,
    val bloodOxygen: Int?,
    val sourceLabel: String = "Health Connect"
)

object HealthConnectManager {

    val readPermissions: Set<String>
        get() = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            setOf(
                HealthPermission.getReadPermission(StepsRecord::class),
                HealthPermission.getReadPermission(ActiveCaloriesBurnedRecord::class),
                HealthPermission.getReadPermission(SleepSessionRecord::class),
                HealthPermission.getReadPermission(RestingHeartRateRecord::class),
                HealthPermission.getReadPermission(HeartRateVariabilityRmssdRecord::class),
                HealthPermission.getReadPermission(OxygenSaturationRecord::class)
            )
        } else {
            emptySet()
        }

    fun getStatus(context: Context): HealthConnectStatus {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return HealthConnectStatus.UNAVAILABLE
        }
        return when (runCatching { HealthConnectClient.getSdkStatus(context) }.getOrDefault(HealthConnectClient.SDK_UNAVAILABLE)) {
            HealthConnectClient.SDK_AVAILABLE -> HealthConnectStatus.AVAILABLE
            HealthConnectClient.SDK_UNAVAILABLE_PROVIDER_UPDATE_REQUIRED -> HealthConnectStatus.PROVIDER_UPDATE_REQUIRED
            else -> HealthConnectStatus.UNAVAILABLE
        }
    }

    suspend fun hasAllPermissions(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
        if (getStatus(context) != HealthConnectStatus.AVAILABLE) return false
        return runCatching {
            val client = HealthConnectClient.getOrCreate(context)
            val granted = client.permissionController.getGrantedPermissions()
            granted.containsAll(readPermissions)
        }.getOrDefault(false)
    }

    suspend fun readTodaySnapshot(context: Context): HealthConnectSnapshot? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return null
        if (getStatus(context) != HealthConnectStatus.AVAILABLE) return null

        return runCatching {
            val client = HealthConnectClient.getOrCreate(context)
            val now = Instant.now()
            val startOfDay = now.truncatedTo(ChronoUnit.DAYS)
            val sleepStart = now.minus(20, ChronoUnit.HOURS)

            val agg = client.aggregate(
                AggregateRequest(
                    metrics = setOf(StepsRecord.COUNT_TOTAL, ActiveCaloriesBurnedRecord.ACTIVE_CALORIES_TOTAL),
                    timeRangeFilter = TimeRangeFilter.between(startOfDay, now)
                )
            )
            val steps = agg[StepsRecord.COUNT_TOTAL]?.toInt()
            val calories = agg[ActiveCaloriesBurnedRecord.ACTIVE_CALORIES_TOTAL]?.inKilocalories?.toInt()

            val sleepRecords = client.readRecords(
                ReadRecordsRequest(
                    recordType = SleepSessionRecord::class,
                    timeRangeFilter = TimeRangeFilter.between(sleepStart, now)
                )
            ).records
            val totalSleepSeconds = sleepRecords.sumOf {
                java.time.Duration.between(it.startTime, it.endTime).seconds.coerceAtLeast(0)
            }
            val deepSeconds = sleepRecords.flatMap { it.stages }
                .filter { it.stage == SleepSessionRecord.STAGE_TYPE_DEEP }
                .sumOf { java.time.Duration.between(it.startTime, it.endTime).seconds.coerceAtLeast(0) }

            val rhr = client.readRecords(
                ReadRecordsRequest(
                    recordType = RestingHeartRateRecord::class,
                    timeRangeFilter = TimeRangeFilter.between(sleepStart, now)
                )
            ).records.lastOrNull()?.beatsPerMinute?.toInt()

            val hrv = client.readRecords(
                ReadRecordsRequest(
                    recordType = HeartRateVariabilityRmssdRecord::class,
                    timeRangeFilter = TimeRangeFilter.between(sleepStart, now)
                )
            ).records.lastOrNull()?.heartRateVariabilityMillis?.toInt()

            val spo2 = client.readRecords(
                ReadRecordsRequest(
                    recordType = OxygenSaturationRecord::class,
                    timeRangeFilter = TimeRangeFilter.between(sleepStart, now)
                )
            ).records.lastOrNull()?.percentage?.value?.toInt()

            HealthConnectSnapshot(
                steps = steps,
                activeCalories = calories,
                sleepHours = if (totalSleepSeconds > 0) (totalSleepSeconds / 3600f) else null,
                deepSleepHours = if (deepSeconds > 0) (deepSeconds / 3600f) else null,
                restingHeartRate = rhr,
                hrvMs = hrv,
                bloodOxygen = spo2
            )
        }.getOrNull()
    }
}
