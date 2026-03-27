package com.patrickmugenya.datacentermonitor

import com.google.gson.annotations.SerializedName

data class MetricDetail(
    @SerializedName("mem_used_mb")
    val memUsedMb: Double,

    @SerializedName("mem_total_mb")
    val memTotalMb: Double,

    @SerializedName("disk_used_gb")
    val diskUsedGb: Double,

    @SerializedName("disk_total_gb")
    val diskTotalGb: Double
)

data class ServerMetrics(
    val timestamp: String?,
    val cpu: String,
    val memory: String,
    val disk: String,
    val status: String,
    val detail: MetricDetail?
)