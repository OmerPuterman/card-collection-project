package com.cardcollection.example

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.cardcollection.sdk.CardCollectionSDK
import com.cardcollection.sdk.models.Card
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PricesFragment : Fragment() {

    private lateinit var priceChart: LineChart
    private lateinit var cardsRecyclerView: RecyclerView
    private lateinit var cardsAdapter: CardsAdapter
    private lateinit var loadingProgress: ProgressBar
    private lateinit var cardName: TextView
    private lateinit var currentPrice: TextView
    private lateinit var priceChange: TextView
    private lateinit var priceChangePercent: TextView

    private var selectedCardId: String? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_prices, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Initialize views
        priceChart = view.findViewById(R.id.priceChart)
        cardsRecyclerView = view.findViewById(R.id.cardsRecyclerView)
        loadingProgress = view.findViewById(R.id.loadingProgress)
        cardName = view.findViewById(R.id.cardName)
        currentPrice = view.findViewById(R.id.currentPrice)
        priceChange = view.findViewById(R.id.priceChange)
        priceChangePercent = view.findViewById(R.id.priceChangePercent)

        // Setup chart
        setupChart()

        // Setup RecyclerView
        cardsAdapter = CardsAdapter(emptyList()) { card ->
            onCardClick(card)
        }

        cardsRecyclerView.apply {
            layoutManager = androidx.recyclerview.widget.LinearLayoutManager(requireContext())
            adapter = cardsAdapter
        }

        // Load cards
        loadCards()
    }

    private fun setupChart() {
        priceChart.apply {
            description.isEnabled = false
            setTouchEnabled(true)
            isDragEnabled = true
            setScaleEnabled(true)
            setPinchZoom(true)
            setDrawGridBackground(false)

            // Style
            setBackgroundColor(Color.TRANSPARENT)

            // X Axis
            xAxis.apply {
                position = XAxis.XAxisPosition.BOTTOM
                setDrawGridLines(false)
                textColor = Color.parseColor("#B0B0B0")
            }

            // Y Axis
            axisLeft.apply {
                setDrawGridLines(true)
                gridColor = Color.parseColor("#2C2C2C")
                textColor = Color.parseColor("#B0B0B0")
            }

            axisRight.isEnabled = false
            legend.textColor = Color.parseColor("#B0B0B0")
        }
    }

    private fun loadCards() {
        loadingProgress.visibility = View.VISIBLE

        lifecycleScope.launch {
            CardCollectionSDK.cards().getAllCards()
                .onSuccess { cards ->
                    loadingProgress.visibility = View.GONE
                    cardsAdapter.updateCards(cards)

                    // Auto-select first card with price history
                    if (cards.isNotEmpty()) {
                        onCardClick(cards.first())
                    }
                }
                .onFailure { error ->
                    loadingProgress.visibility = View.GONE
                    Toast.makeText(
                        requireContext(),
                        "Error: ${error.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
        }
    }

    private fun onCardClick(card: Card) {
        selectedCardId = card.id
        cardName.text = card.name

        loadPriceData(card.id, card.name)
    }

    private fun loadPriceData(cardId: String, name: String) {
        lifecycleScope.launch {
            // Load price history
            CardCollectionSDK.prices().getCardPriceHistory(cardId)
                .onSuccess { history ->
                    if (history.isEmpty()) {
                        Toast.makeText(
                            requireContext(),
                            "No price history for this card yet",
                            Toast.LENGTH_SHORT
                        ).show()
                        return@onSuccess
                    }

                    // Update current price
                    val latest = history.maxByOrNull { it.timestamp ?: 0 }
                    currentPrice.text = "$${String.format("%.2f", latest?.price ?: 0.0)}"

                    // Update chart
                    updateChart(history)
                }
                .onFailure {
                    Toast.makeText(
                        requireContext(),
                        "No price data available",
                        Toast.LENGTH_SHORT
                    ).show()
                }

            // Load price change
            CardCollectionSDK.prices().getPriceChange(cardId, daysAgo = 7)
                .onSuccess { change ->
                    val changeValue = change.change
                    val changePercValue = change.changePercent

                    priceChange.text = "${if (changeValue >= 0) "+" else ""}$${String.format("%.2f", changeValue)}"
                    priceChangePercent.text = "${if (changePercValue >= 0) "+" else ""}${String.format("%.1f", changePercValue)}%"

                    val color = if (changeValue >= 0)
                        Color.parseColor("#00E676")
                    else
                        Color.parseColor("#FF1744")

                    priceChange.setTextColor(color)
                    priceChangePercent.setTextColor(color)
                }
                .onFailure {
                    priceChange.text = "$0.00"
                    priceChangePercent.text = "0.0%"
                }
        }
    }

    private fun updateChart(history: List<com.cardcollection.sdk.models.PriceHistory>) {
        val entries = history
            .sortedBy { it.timestamp }
            .mapIndexed { index, price ->
                Entry(index.toFloat(), price.price.toFloat())
            }

        val dataSet = LineDataSet(entries, "Price History").apply {
            color = Color.parseColor("#A4FF00")
            setCircleColor(Color.parseColor("#A4FF00"))
            lineWidth = 2f
            circleRadius = 4f
            setDrawCircleHole(false)
            valueTextSize = 0f
            setDrawFilled(true)
            fillColor = Color.parseColor("#A4FF00")
            fillAlpha = 50
            mode = LineDataSet.Mode.CUBIC_BEZIER
        }

        val lineData = LineData(dataSet)
        priceChart.data = lineData
        priceChart.invalidate()
    }

    companion object {
        fun newInstance() = PricesFragment()
    }
}