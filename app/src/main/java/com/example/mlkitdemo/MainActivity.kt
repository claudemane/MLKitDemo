package com.example.mlkitdemo

import android.animation.ValueAnimator
import android.os.Bundle
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.mlkitdemo.databinding.ActivityMainBinding
import com.google.mlkit.nl.languageid.LanguageIdentification
import com.google.mlkit.nl.languageid.LanguageIdentifier

// Simple data class to mirror the ML Kit EntityConfidence interface
data class EntityConfidence(val text: String, val confidence: Float)

// On-device sentiment classifier — replaces com.google.mlkit:text-classification
// which was never publicly released by Google.
object SentimentClassifier {

    private val positiveWords = setOf(
        "love", "loved", "amazing", "great", "excellent", "wonderful", "fantastic",
        "awesome", "outstanding", "brilliant", "superb", "perfect", "best", "good",
        "happy", "happiness", "joy", "joyful", "pleased", "pleasant", "delighted",
        "glad", "grateful", "thankful", "appreciate", "appreciated", "enjoy",
        "enjoyed", "enjoying", "beautiful", "incredible", "extraordinary", "exceptional",
        "impressive", "magnificent", "terrific", "marvelous", "splendid", "positive",
        "helpful", "friendly", "kind", "generous", "caring", "warm", "nice",
        "satisfied", "satisfying", "thrilled", "excited", "enthusiastic",
        "recommend", "recommended", "exceeded", "expectations", "worth", "valuable"
    )

    private val negativeWords = setOf(
        "hate", "hated", "terrible", "awful", "horrible", "dreadful", "worst",
        "bad", "poor", "disappointing", "disappointed", "disappoints", "fail",
        "failed", "failure", "useless", "worthless", "waste", "wasted", "broken",
        "defective", "defect", "unhelpful", "unfriendly", "rude", "nasty",
        "angry", "anger", "frustrated", "frustrating", "frustration", "annoying",
        "annoyed", "irritating", "irritated", "upset", "unhappy", "miserable",
        "sad", "regret", "regretted", "sorry", "trouble", "problem", "issues",
        "issue", "complaint", "complain", "complaining", "never", "avoid",
        "overpriced", "expensive", "cheap", "scam", "fraud", "fake", "lie"
    )

    fun classify(text: String): List<EntityConfidence> {
        val words = text.lowercase()
            .replace(Regex("[^a-z\\s]"), " ")
            .split(Regex("\\s+"))
            .filter { it.isNotEmpty() }

        var positiveScore = 0
        var negativeScore = 0

        for (word in words) {
            if (word in positiveWords) positiveScore++
            if (word in negativeWords) negativeScore++
        }

        val total = positiveScore + negativeScore

        val (positiveConf, negativeConf) = if (total == 0) {
            Pair(0.52f, 0.48f)
        } else {
            val pos = positiveScore.toFloat() / total
            val neg = negativeScore.toFloat() / total
            Pair(pos.coerceIn(0.05f, 0.95f), neg.coerceIn(0.05f, 0.95f))
        }

        return listOf(
            EntityConfidence("positive", positiveConf),
            EntityConfidence("negative", negativeConf)
        ).sortedByDescending { it.confidence }
    }
}

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var languageIdentifier: LanguageIdentifier

    private val examples = listOf(
        "I absolutely love this product! It's amazing and exceeded all my expectations.",
        "This is the worst experience I've ever had. Terrible service and poor quality.",
        "The weather today is partly cloudy with a chance of rain in the afternoon.",
        "Just had the most wonderful dinner with my family. Feeling grateful and happy!",
        "The package arrived broken and customer support was completely unhelpful."
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initMLKit()
        setupUI()
    }

    private fun initMLKit() {
        languageIdentifier = LanguageIdentification.getClient()
    }

    private fun setupUI() {
        binding.btnRunInference.setOnClickListener {
            val text = binding.etInput.text.toString().trim()
            if (text.isEmpty()) {
                binding.etInput.error = "Please enter some text"
                return@setOnClickListener
            }
            runClassification(text)
        }

        binding.btnClear.setOnClickListener {
            binding.etInput.setText("")
            binding.resultCard.visibility = View.GONE
            binding.tvStatus.text = "Ready"
        }

        setupExampleChips()
    }

    private fun setupExampleChips() {
        val chips = listOf(
            binding.chip1, binding.chip2, binding.chip3, binding.chip4, binding.chip5
        )
        chips.forEachIndexed { index, chip ->
            val shortLabel = if (examples[index].length > 30)
                examples[index].substring(0, 30) + "…"
            else examples[index]
            chip.text = shortLabel
            chip.setOnClickListener {
                binding.etInput.setText(examples[index])
                runClassification(examples[index])
            }
        }
    }

    private fun runClassification(text: String) {
        binding.progressBar.visibility = View.VISIBLE
        binding.btnRunInference.isEnabled = false
        binding.tvStatus.text = "Running inference…"
        binding.resultCard.visibility = View.GONE

        val startTime = System.currentTimeMillis()

        languageIdentifier.identifyLanguage(text)
            .addOnSuccessListener { langCode ->
                val language = getLanguageName(langCode)
                val categories = SentimentClassifier.classify(text)
                val latency = System.currentTimeMillis() - startTime
                runOnUiThread { displayResults(categories, latency, language, text) }
            }
            .addOnFailureListener {
                val categories = SentimentClassifier.classify(text)
                val latency = System.currentTimeMillis() - startTime
                runOnUiThread { displayResults(categories, latency, "Unknown", text) }
            }
    }

    private fun displayResults(
        categories: List<EntityConfidence>,
        latencyMs: Long,
        language: String,
        inputText: String
    ) {
        binding.progressBar.visibility = View.GONE
        binding.btnRunInference.isEnabled = true

        if (categories.isEmpty()) {
            showError("No classification results")
            return
        }

        val topCategory = categories.first()
        val isPositive = topCategory.text.equals("positive", ignoreCase = true)
        val confidencePct = (topCategory.confidence * 100).toInt()

        binding.tvSentimentLabel.text = topCategory.text.uppercase()
        binding.tvSentimentEmoji.text = if (isPositive) "😊" else "😞"

        val color = if (isPositive)
            ContextCompat.getColor(this, R.color.positive_green)
        else
            ContextCompat.getColor(this, R.color.negative_red)

        binding.tvSentimentLabel.setTextColor(color)
        binding.sentimentIndicator.setBackgroundColor(color)

        animateConfidenceBar(confidencePct)
        binding.tvConfidencePct.text = "$confidencePct%"

        val allResults = categories.joinToString("\n") { cat ->
            "${cat.text.replaceFirstChar { it.uppercase() }}: ${(cat.confidence * 100).toInt()}%"
        }
        binding.tvAllCategories.text = allResults

        binding.tvLatency.text = "⚡ ${latencyMs}ms"
        binding.tvLanguage.text = "🌐 $language"
        binding.tvCharCount.text = "📝 ${inputText.length} chars"
        binding.tvModelInfo.text = "🤖 On-device Sentiment Classifier · Rule-based · No network"

        binding.resultCard.visibility = View.VISIBLE
        binding.resultCard.alpha = 0f
        binding.resultCard.animate().alpha(1f).setDuration(300).start()

        binding.tvStatus.text = "Inference complete"
    }

    private fun animateConfidenceBar(targetPct: Int) {
        val animator = ValueAnimator.ofInt(0, targetPct)
        animator.duration = 600
        animator.interpolator = AccelerateDecelerateInterpolator()
        animator.addUpdateListener { anim ->
            binding.confidenceBar.progress = anim.animatedValue as Int
        }
        animator.start()
    }

    private fun showError(message: String) {
        binding.progressBar.visibility = View.GONE
        binding.btnRunInference.isEnabled = true
        binding.tvStatus.text = "Error: $message"
    }

    private fun getLanguageName(code: String): String {
        return when (code) {
            "en" -> "English"; "ru" -> "Russian"; "es" -> "Spanish"
            "fr" -> "French"; "de" -> "German"; "zh" -> "Chinese"
            "ja" -> "Japanese"; "ar" -> "Arabic"; "pt" -> "Portuguese"
            "it" -> "Italian"; "und" -> "Unknown"
            else -> code.uppercase()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        languageIdentifier.close()
    }
}
