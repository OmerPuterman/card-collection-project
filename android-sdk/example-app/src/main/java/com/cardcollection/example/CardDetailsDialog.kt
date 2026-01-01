package com.cardcollection.example

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.view.Window
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.cardcollection.sdk.CardCollectionSDK
import com.cardcollection.sdk.models.Card
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch

class CardDetailsDialog(
    context: Context,
    private val card: Card,
    private val lifecycleOwner: LifecycleOwner,
    private val onAddedToCollection: () -> Unit
) : Dialog(context) {

    private lateinit var cardImage: ImageView
    private lateinit var cardName: TextView
    private lateinit var cardInfo: TextView
    private lateinit var currentPrice: TextView
    private lateinit var priceChange: TextView
    private lateinit var priceChart: LineChart
    private lateinit var btnAddToCollection: MaterialButton
    private lateinit var btnClose: ImageButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        setContentView(R.layout.dialog_card_details)

        // Make dialog full width
        window?.setLayout(
            (context.resources.displayMetrics.widthPixels * 0.95).toInt(),
            android.view.ViewGroup.LayoutParams.WRAP_CONTENT
        )
        window?.setBackgroundDrawableResource(android.R.color.transparent)

        initViews()
        setupData()
        loadPriceData()
    }

    private fun initViews() {
        cardImage = findViewById(R.id.cardImage)
        cardName = findViewById(R.id.cardName)
        cardInfo = findViewById(R.id.cardInfo)
        currentPrice = findViewById(R.id.currentPrice)
        priceChange = findViewById(R.id.priceChange)
        priceChart = findViewById(R.id.priceChart)
        btnAddToCollection = findViewById(R.id.btnAddToCollection)
        btnClose = findViewById(R.id.btnClose)

        btnClose.setOnClickListener { dismiss() }
        btnAddToCollection.setOnClickListener { addToCollection() }

        setupChart()
    }

    private fun setupData() {
        cardName.text = card.name
        cardInfo.text = "${card.cardType} • ${card.rarity}"
        currentPrice.text = "$${String.format("%.2f", card.currentPrice ?: 0.0)}"

        // Load image
        if (!card.imageUrl.isNullOrEmpty()) {
            Glide.with(context)
                .load(card.imageUrl)
                .placeholder(R.drawable.ic_launcher_background)
                .error(R.drawable.ic_launcher_background)
                .into(cardImage)
        }
    }

    private fun setupChart() {
        priceChart.apply {
            description.isEnabled = false
            setTouchEnabled(true)
            isDragEnabled = true
            setScaleEnabled(true)
            setPinchZoom(true)
            setDrawGridBackground(false)
            setBackgroundColor(Color.TRANSPARENT)

            xAxis.apply {
                position = XAxis.XAxisPosition.BOTTOM
                setDrawGridLines(false)
                textColor = Color.parseColor("#B0B0B0")
            }

            axisLeft.apply {
                setDrawGridLines(true)
                gridColor = Color.parseColor("#2C2C2C")
                textColor = Color.parseColor("#B0B0B0")
            }

            axisRight.isEnabled = false
            legend.textColor = Color.parseColor("#B0B0B0")
        }
    }

    private fun loadPriceData() {
        lifecycleOwner.lifecycleScope.launch {
            // Load price history
            CardCollectionSDK.prices().getCardPriceHistory(card.id)
                .onSuccess { history ->
                    if (history.isNotEmpty()) {
                        updateChart(history)
                    }
                }

            // Load price change
            CardCollectionSDK.prices().getPriceChange(card.id, daysAgo = 7)
                .onSuccess { change ->
                    val changeValue = change.change
                    val changePercent = change.changePercent

                    priceChange.text = "${if (changeValue >= 0) "+" else ""}$${String.format("%.2f", changeValue)} " +
                            "(${if (changePercent >= 0) "+" else ""}${String.format("%.1f", changePercent)}%) 7d"

                    val color = if (changeValue >= 0)
                        Color.parseColor("#00E676")
                    else
                        Color.parseColor("#FF1744")

                    priceChange.setTextColor(color)
                }
                .onFailure {
                    priceChange.text = "No change data"
                    priceChange.setTextColor(Color.parseColor("#B0B0B0"))
                }
        }
    }

    private fun updateChart(history: List<com.cardcollection.sdk.models.PriceHistory>) {
        val entries = history
            .sortedBy { it.timestamp }
            .mapIndexed { index, price ->
                Entry(index.toFloat(), price.price.toFloat())
            }

        val dataSet = LineDataSet(entries, "Price").apply {
            color = Color.parseColor("#A4FF00")
            setCircleColor(Color.parseColor("#A4FF00"))
            lineWidth = 2f
            circleRadius = 3f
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

    private fun addToCollection() {
        lifecycleOwner.lifecycleScope.launch {
            val userId = "user123"

            CardCollectionSDK.collection().addToCollection(
                userId = userId,
                cardId = card.id,
                quantity = 1,
                condition = "Near Mint",
                purchasePrice = card.currentPrice
            ).onSuccess {
                Toast.makeText(context, "✅ Added ${card.name} to collection!", Toast.LENGTH_SHORT).show()
                onAddedToCollection()
                dismiss()
            }.onFailure { error ->
                Toast.makeText(context, "❌ Error: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
}