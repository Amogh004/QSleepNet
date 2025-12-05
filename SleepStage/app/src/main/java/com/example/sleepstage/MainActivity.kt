package com.example.sleepstage

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import java.io.File
import java.util.concurrent.Executors

class MainActivity : AppCompatActivity() {

    private lateinit var classifier: SleepStageClassifier
    private lateinit var resultTextView: TextView
    private lateinit var selectCsvButton: Button
    private lateinit var shareButton: Button
    private lateinit var viewSummaryButton: Button
    private lateinit var viewFlipper: ViewFlipper
    private lateinit var loadingText: TextView
    private var lastSavedFile: File? = null
    private var predictedStages: List<String> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        classifier = SleepStageClassifier(this)

        resultTextView = findViewById(R.id.text_result)
        selectCsvButton = findViewById(R.id.button_load_csv)
        shareButton = findViewById(R.id.button_share_txt)
        viewSummaryButton = findViewById(R.id.button_view_summary)
        viewFlipper = findViewById(R.id.imageSlideshow)
        loadingText = findViewById(R.id.loadingText)

        selectCsvButton.setOnClickListener {
            openFilePicker()
        }

        shareButton.setOnClickListener {
            lastSavedFile?.let { shareFile(it) }
        }

        viewSummaryButton.setOnClickListener {
            if (predictedStages.isEmpty()) {
                resultTextView.text = "Please load a CSV file first."
            } else {
                val intent = Intent(this, SummaryActivity::class.java)
                intent.putExtra("predictedStages", ArrayList(predictedStages))
                startActivity(intent)
            }
        }

        setupSlideshow()
    }

    private val getContent = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val data: Intent? = result.data
            val uri: Uri? = data?.data
            if (uri != null) {
                processCsvFile(uri)
            } else {
                resultTextView.text = "No file selected."
            }
        }
    }

    private fun openFilePicker() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "text/*"
        }
        getContent.launch(intent)
    }

    private fun processCsvFile(uri: Uri) {
        resultTextView.text = ""
        loadingText.visibility = View.VISIBLE
        viewFlipper.visibility = View.VISIBLE
        viewFlipper.startFlipping()

        Executors.newSingleThreadExecutor().execute {
            try {
                val inputStream = contentResolver.openInputStream(uri)
                if (inputStream == null) {
                    runOnUiThread {
                        resultTextView.text = "Failed to open file."
                        loadingText.visibility = View.GONE
                        viewFlipper.visibility = View.GONE
                    }
                    return@execute
                }

                val lines = inputStream.bufferedReader().useLines { it.toList() }

                if (lines.isEmpty()) {
                    runOnUiThread {
                        resultTextView.text = "CSV file is empty."
                        loadingText.visibility = View.GONE
                        viewFlipper.visibility = View.GONE
                    }
                    return@execute
                }

                predictedStages = classifier.classifyFromCsvLines(lines)

                val displayText = predictedStages.mapIndexed { index, stage ->
                    "Epoch $index: Sleep Stage - $stage"
                }.joinToString("\n")

                lastSavedFile = saveTextToFile(displayText)

                runOnUiThread {
                    loadingText.visibility = View.GONE
                    viewFlipper.stopFlipping()
                    viewFlipper.visibility = View.GONE
                    resultTextView.text = displayText
                }

            } catch (e: Exception) {
                runOnUiThread {
                    resultTextView.text = "Error processing file: ${e.message}"
                    loadingText.visibility = View.GONE
                    viewFlipper.visibility = View.GONE
                }
            }
        }
    }

    private fun saveTextToFile(text: String): File {
        val fileName = "sleep_predictions.txt"
        val file = File(filesDir, fileName)
        file.writeText(text)
        return file
    }

    private fun shareFile(file: File) {
        val uri = FileProvider.getUriForFile(this, "$packageName.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        startActivity(Intent.createChooser(intent, "Share predictions file"))
    }

    private fun setupSlideshow() {
        val imageIds = listOf(
            R.drawable.slide1,
            R.drawable.slide2,
            R.drawable.slide3,
            R.drawable.slide4,
            R.drawable.slide5,
            R.drawable.slide6
        )

        viewFlipper.removeAllViews()

        for (id in imageIds) {
            val imageView = ImageView(this)
            imageView.setImageResource(id)
            imageView.scaleType = ImageView.ScaleType.FIT_CENTER
            imageView.layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
            viewFlipper.addView(imageView)
        }

        viewFlipper.flipInterval = 5000
    }
}
