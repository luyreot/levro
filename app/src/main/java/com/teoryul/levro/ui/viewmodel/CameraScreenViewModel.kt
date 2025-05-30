package com.teoryul.levro.ui.viewmodel

import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.ViewModel
import com.google.mlkit.vision.text.Text
import com.teoryul.levro.domain.model.PriceCandidate
import com.teoryul.levro.extensions.clearSafe
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class CameraScreenViewModel : ViewModel(), DefaultLifecycleObserver {

    private val _topPrices = MutableStateFlow<List<PriceCandidate>>(emptyList())
    val topPrices: StateFlow<List<PriceCandidate>> = _topPrices

    private val priceMap = mutableMapOf<String, PriceCandidate>()
    private val matchedPrices = mutableListOf<String>()
    private val processedIndexes = mutableSetOf<Int>()

    /**
     * ^ and $ – ensure full line match
     * \d+ – one or more digits
     * ([.,]\d+)? – optional group: separator (dot or comma) followed by digits
     * This excludes strings like .99, 99., 12..99, or 1,2,3
     */
    private val priceRegex = Regex("""^\d+([.,]\d+)?$""")

    /**
     * Match decimal numbers (like 12.99 or 0,49)
     * Match whole numbers (like 12, 239), no leading 0
     */
    private val embeddedPriceRegex = Regex("""\d+[.,]\d{2}|\b[1-9]\d*\b""")

    /**
     * ^ - Anchors the regex to the start of the string
     * \d+ - One or more digits (0–9) — this is the part before the decimal
     * [.,] - A single character, either a dot . or comma ,
     * \d{2} - Exactly two digits after the separator
     * $ - Anchors the regex to the end of the string
     */
    private val exactDecimalPriceRegex = Regex("""^\d+[.,]\d{2}$""")

    /**
     * ^ - Anchors match to the start of the string
     * \d+ - At least one digit before the separator
     * [.,] - One separator, either a dot . or a comma ,
     * \d{3,} - Three or more digits after the separator
     * $ - Anchors match to the end of the string
     */
    private val extraDigitsAfterSeparatorPriceRegex = Regex("""^\d+[.,]\d{3,}${'$'}""")

    /**
     * ^ - Anchors to the start of the string
     * [1-9] - First digit must be between 1 and 9 (no leading zero)
     * \d* - Followed by zero or more digits 0–9
     * $ - Anchors to the end of the string
     */
    private val wholeNumberPriceRegex = Regex("""^[1-9]\d*${'$'}""")

    /**
     * ^ - Anchors the match to the start of the string
     * [1-9] - The first digit must be 1–9 → prevents leading zeros like 012
     * \d{2,} - At least 2 more digits after the first one (i.e., total ≥ 3 digits)
     * $ - Anchors the match to the end of the string
     */
    private val validWholeThreeDigitNumberRegex = Regex("""^[1-9]\d{2,}$""")

    /**
     * ^ - Anchors the match to the start of the string
     * (\d+[.,]) - Capture group 1: One or more digits, followed by either a dot or comma separator
     * (\d{2}) - Capture group 2: Exactly 2 digits after the separator
     * \d+ - One or more additional digits after those 2 — these are considered extra digits
     * (no $ anchor) - The regex does not enforce that the match ends here — more text after is allowed
     */
    private val trimExcessDecimalsRegex = Regex("""^(\d+[.,])(\d{2})\d+""")

    /**
     * ^ - Anchors match to the start of the string
     * 0 - First character must be the digit 0
     * \d{2,} - At least two more digits (0–9)
     * $ - Anchors match to the end of the string
     */
    private val startingWithZeroRegex = Regex("""^0\d{2,}$""")

    /**
     * ^ - Start of string
     * \d+ - One or more digits before the dot (mandatory)
     * (\.\d{2})? - Optional: dot followed by exactly 2 digits
     * $ - End of string
     */
    private val finalPriceRegex = Regex("""^\d+(\.\d{2})?$""")

    fun resetPrices() {
        _topPrices.value = emptyList()
        priceMap.clearSafe()
    }

    /**
     * todo
     * - handle 25 лв.
     * - handle €12,78
     */
    fun handleRecognizedText(text: Text) {
        matchedPrices.clearSafe()

        for (block in text.textBlocks) {
            for (line in block.lines) {
                val lineText = line.text
                if (priceRegex.matches(lineText)) {
                    matchedPrices.add(lineText)
                } else {
                    val match = embeddedPriceRegex.find(lineText)
                    if (match != null) {
                        matchedPrices.add(match.value)
                    }
                }
            }
        }

        processedIndexes.clearSafe()

        if (matchedPrices.size == 2 &&
            !hasSeparator(matchedPrices[0]) &&
            !hasSeparator(matchedPrices[1])
        ) {
            val combined = "${matchedPrices[0]}.${matchedPrices[1]}"
            addPriceCandidate(combined, 3)
        }

        matchedPrices.forEachIndexed { index, price ->
            if (exactDecimalPriceRegex.matches(price)) {
                addPriceCandidate(price, 5)
                processedIndexes.add(index)
            }
        }

        if (processedIndexes.size == matchedPrices.size) return

        matchedPrices.forEachIndexed { index, price ->
            if (processedIndexes.contains(index)) return@forEachIndexed
            if (extraDigitsAfterSeparatorPriceRegex.matches(price)) {
                addPriceCandidate(trimExcessDecimals(price), 2)
                processedIndexes.add(index)
            }
        }

        if (processedIndexes.size == matchedPrices.size) return

        matchedPrices.forEachIndexed { index, price ->
            if (processedIndexes.contains(index)) return@forEachIndexed
            if (wholeNumberPriceRegex.matches(price)) {
                addPriceCandidate(price, 1)
                convertWholeNumberToDecimalPrice(price)?.let {
                    addPriceCandidate(it, 3)
                }
                processedIndexes.add(index)
            }
        }

        if (processedIndexes.size == matchedPrices.size) return

        matchedPrices.forEachIndexed { index, price ->
            if (processedIndexes.contains(index)) return@forEachIndexed
            if (isStartingWithZero(price)) {
                val refactored = insertDotAfterLeadingZero(price)
                addPriceCandidate(refactored, 5)
                processedIndexes.add(index)
            }
        }
    }

    // todo add limit to the confidence
    private fun addPriceCandidate(price: String, confidenceIncrease: Int = 1) {
        val normalizedPrice = normalizePrice(price)

        if (!isValidFinalPrice(normalizedPrice)) return

        val candidate = priceMap[normalizedPrice]
        if (candidate != null) {
            candidate.confidence += confidenceIncrease
        } else {
            priceMap[normalizedPrice] = PriceCandidate(
                price = normalizedPrice,
                confidence = confidenceIncrease
            )
        }

        updateTopPrices()
    }

    private fun updateTopPrices() {
        val sorted = priceMap.values
            .sortedByDescending { it.confidence } // todo optimize data structure??
            .take(5)

        _topPrices.value = sorted
    }

    /**
     * Normalize comma to dot and remove whitespace.
     * Check if final price text is valid.
     */
    private fun normalizePrice(price: String): String {
        return price.trim().replace(",", ".")
    }

    private fun trimExcessDecimals(text: String): String {
        return text.replace(trimExcessDecimalsRegex, "$1$2")
    }

    private fun convertWholeNumberToDecimalPrice(text: String): String? {
        // Ensure it's a valid whole number with at least 3 digits
        if (!validWholeThreeDigitNumberRegex.matches(text)) return null

        val beforeDecimal = text.dropLast(2)
        val afterDecimal = text.takeLast(2)
        return "$beforeDecimal.$afterDecimal"
    }

    private fun isValidFinalPrice(text: String): Boolean {
        return finalPriceRegex.matches(text)
    }

    private fun isStartingWithZero(text: String): Boolean {
        return startingWithZeroRegex.matches(text.trim())
    }

    private fun insertDotAfterLeadingZero(text: String): String {
        return "0." + text.drop(1)
    }

    private fun hasSeparator(text: String): Boolean {
        return text.contains(".") || text.contains(",")
    }
}