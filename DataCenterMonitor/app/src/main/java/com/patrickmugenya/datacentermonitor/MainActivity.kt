package com.patrickmugenya.datacentermonitor

import android.content.res.ColorStateList
import android.os.Bundle
import android.util.Log
import android.view.View                                   // ✅ fixes Unresolved reference 'View'
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.graphics.drawable.DrawableCompat      // ✅ fixes deprecated setColorFilter
import androidx.core.graphics.toColorInt                   // ✅ fixes toColorInt suggestions
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MainActivity : AppCompatActivity() {

    private lateinit var cpuText: TextView
    private lateinit var memoryText: TextView
    private lateinit var diskText: TextView
    private lateinit var statusText: TextView
    private lateinit var statusDot: View
    private lateinit var cpuProgress: ProgressBar
    private lateinit var memoryProgress: ProgressBar
    private lateinit var diskProgress: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        cpuText      = findViewById(R.id.cpuText)
        memoryText   = findViewById(R.id.memoryText)
        diskText     = findViewById(R.id.diskText)
        statusText   = findViewById(R.id.statusText)
        statusDot    = findViewById(R.id.statusDot)
        cpuProgress  = findViewById(R.id.cpuProgress)
        memoryProgress = findViewById(R.id.memoryProgress)
        diskProgress = findViewById(R.id.diskProgress)

        fetchServerMetrics()
        fetchHistory()
    }

    private fun colorForUsage(percent: Int): Int = when {
        percent < 70 -> "#4CAF50".toColorInt()   // green
        percent < 90 -> "#FF9800".toColorInt()   // orange
        else         -> "#F44336".toColorInt()   // red
    }

    private fun applyProgressColor(bar: ProgressBar, percent: Int) {
        val color = colorForUsage(percent)
        // ✅ DrawableCompat.setTint replaces deprecated setColorFilter
        DrawableCompat.setTint(DrawableCompat.wrap(bar.progressDrawable).mutate(), color)
        bar.progress = percent
    }

    // ✅ backgroundTintList replaces the broken .background.mutate().setColorFilter() chain
    private fun setDotColor(color: Int) {
        statusDot.backgroundTintList = ColorStateList.valueOf(color)
    }

    private fun fetchServerMetrics() {
        // ✅ Explicit type on Callback fixes "Cannot infer type parameter T"
        RetrofitClient.instance.getMetrics().enqueue(object : Callback<ServerMetrics> {
            override fun onResponse(call: Call<ServerMetrics>, response: Response<ServerMetrics>) {
                if (response.isSuccessful) {
                    val metrics = response.body()
                    metrics?.let { data ->
                        val cpuPercent = data.cpu
                            .replace("%", "")
                            .trim()
                            .toDoubleOrNull()
                            ?.toInt() ?: 0
                        cpuText.text = data.cpu
                        applyProgressColor(cpuProgress, cpuPercent)

                        val isOnline = data.status.lowercase() == "online"
                        val statusColor = if (isOnline) "#4CAF50".toColorInt()
                        else          "#F44336".toColorInt()
                        setDotColor(statusColor)
                        statusText.text = data.status
                        statusText.setTextColor(statusColor)

                        data.detail?.let { detail ->
                            memoryText.text = getString(
                                R.string.memory_display,
                                data.memory,
                                detail.memUsedMb,
                                detail.memTotalMb
                            )
                            diskText.text = getString(
                                R.string.disk_display,
                                data.disk,
                                detail.diskUsedGb,
                                detail.diskTotalGb
                            )

                            val memPercent = if (detail.memTotalMb > 0)
                                (detail.memUsedMb / detail.memTotalMb * 100).toInt() else 0
                            val diskPercent = if (detail.diskTotalGb > 0)
                                (detail.diskUsedGb / detail.diskTotalGb * 100).toInt() else 0

                            applyProgressColor(memoryProgress, memPercent)
                            applyProgressColor(diskProgress, diskPercent)
                        }
                        Log.d("METRICS", "UI updated")
                    }
                }
            }

            override fun onFailure(call: Call<ServerMetrics>, t: Throwable) {
                Log.e("METRICS", "Network Failure: ${t.message}")
                val offlineColor = "#F44336".toColorInt()
                statusText.text = getString(R.string.status_offline)
                statusText.setTextColor(offlineColor)
                setDotColor(offlineColor)
            }
        })
    }

    private fun fetchHistory() {
        RetrofitClient.instance.getHistory().enqueue(object : Callback<List<ServerMetrics>> {
            override fun onResponse(
                call: Call<List<ServerMetrics>>,
                response: Response<List<ServerMetrics>>
            ) {
                if (response.isSuccessful) {
                    val historyList = response.body()
                    Log.d("METRICS_HISTORY", "Received ${historyList?.size} snapshots")
                    historyList?.forEach { snapshot ->
                        Log.d("METRICS_HISTORY", "Time: ${snapshot.timestamp} | CPU: ${snapshot.cpu}")
                    }
                }
            }

            override fun onFailure(call: Call<List<ServerMetrics>>, t: Throwable) {
                Log.e("METRICS_HISTORY", "Failed to fetch history: ${t.message}")
            }
        })
    }
}