package com.example.sleepstage

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry

class SummaryActivity : AppCompatActivity() {

    private lateinit var pieChart: PieChart
    private lateinit var summaryTextView: TextView
    private lateinit var classifier: SleepStageClassifier

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_summary)

        pieChart = findViewById(R.id.pieChart)
        summaryTextView = findViewById(R.id.text_summary)
        classifier = SleepStageClassifier(this)

        val predictedStages = intent.getStringArrayListExtra("predictedStages") ?: return

        // 1. Calculate durations of original stages (W, N1, N2, N3, REM)
        val stageDurations = classifier.calculateStageDurations(predictedStages)

        // 2. Group stages into user-friendly categories
        val groupedDurations = mutableMapOf<String, Int>()

        // Helper to add duration safely
        fun addDuration(category: String, seconds: Int) {
            groupedDurations[category] = groupedDurations.getOrDefault(category, 0) + seconds
        }

        for ((stage, duration) in stageDurations) {
            when (stage) {
                "W" -> addDuration("Awake", duration)
                "N1", "N2" -> addDuration("Light Sleep", duration)
                "N3" -> addDuration("Deep Sleep", duration)
                "REM" -> addDuration("Dream Sleep", duration)
                else -> addDuration("Other", duration)
            }
        }

        // 3. Prepare pie chart entries from grouped data
        val entries = groupedDurations.map { (stage, duration) ->
            PieEntry(duration.toFloat(), stage)
        }

        val dataSet = PieDataSet(entries, "Sleep Stages")

        // Custom colors for grouped stages (matching logical order)
        val customColors = listOf(
            0xFFFFA726.toInt(), // Awake - Orange
            0xFF64B5F6.toInt(), // Light Sleep - Light Blue
            0xFF388E3C.toInt(), // Deep Sleep - Green
            0xFFD81B60.toInt(), // REM Sleep - Pink
            0xFF9E9E9E.toInt()  // Other - Grey
        )
        dataSet.colors = customColors

        val data = PieData(dataSet)
        pieChart.data = data
        pieChart.invalidate()
        // In SummaryActivity.kt after pieChart.invalidate()
        pieChart.animateY(1400, com.github.mikephil.charting.animation.Easing.EaseInOutQuad)
        summaryTextView.alpha = 0f
        summaryTextView.animate().alpha(1f).setDuration(1000).start()


        // 4. Show summary text with user-friendly labels
        val totalDuration = groupedDurations.values.sum()
        val summaryText = groupedDurations.entries.joinToString("\n") { (stage, duration) ->
            val hours = duration / 3600
            val minutes = (duration % 3600) / 60
            "$stage: ${hours}h ${minutes}m"
        }
        summaryTextView.text = "Total Sleep Duration: ${totalDuration / 3600}h ${(totalDuration % 3600) / 60}m\n\n$summaryText"
    }
}
