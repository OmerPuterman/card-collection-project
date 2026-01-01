package com.cardcollection.example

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
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class HomeFragment : Fragment() {

    private lateinit var cardsRecyclerView: RecyclerView
    private lateinit var cardsAdapter: CardsAdapter
    private lateinit var loadingProgress: ProgressBar
    private lateinit var totalValue: TextView
    private lateinit var totalCards: TextView
    private lateinit var profitLoss: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Initialize views
        cardsRecyclerView = view.findViewById(R.id.cardsRecyclerView)
        loadingProgress = view.findViewById(R.id.loadingProgress)
        totalValue = view.findViewById(R.id.totalValue)
        totalCards = view.findViewById(R.id.totalCards)
        profitLoss = view.findViewById(R.id.profitLoss)

        // Setup RecyclerView with Grid Layout
        cardsAdapter = CardsAdapter(emptyList()) { card ->
            onCardClick(card)
        }

        cardsRecyclerView.apply {
            layoutManager = androidx.recyclerview.widget.LinearLayoutManager(requireContext())// 2 columns
            adapter = cardsAdapter
        }

        // Load data
        loadCards()
        loadCollectionStats()
    }

    private fun loadCards() {
        loadingProgress.visibility = View.VISIBLE

        lifecycleScope.launch {
            try {
                CardCollectionSDK.cards().getAllCards()
                    .onSuccess { cards ->
                        loadingProgress.visibility = View.GONE
                        cardsAdapter.updateCards(cards)
                        Toast.makeText(requireContext(), "✅ Loaded ${cards.size} cards!", Toast.LENGTH_SHORT).show()
                    }
                    .onFailure { error ->
                        loadingProgress.visibility = View.GONE
                        Toast.makeText(requireContext(), "❌ Error: ${error.message}", Toast.LENGTH_LONG).show()
                    }

            } catch (e: Exception) {
                loadingProgress.visibility = View.GONE
                Toast.makeText(requireContext(), "❌ Exception: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun loadCollectionStats() {
        lifecycleScope.launch {
            val userId = "user123"

            CardCollectionSDK.collection().getCollectionStats(userId)
                .onSuccess { stats ->
                    totalValue.text = "$${String.format("%.2f", stats.totalValue)}"
                    totalCards.text = "${stats.totalCards}"

                    val profit = stats.profitLoss
                    profitLoss.text = "$${String.format("%.2f", profit)}"
                    profitLoss.setTextColor(
                        if (profit >= 0)
                            resources.getColor(R.color.profit_green, null)
                        else
                            resources.getColor(R.color.loss_red, null)
                    )
                }
                .onFailure {
                    // If no collection yet, show zeros
                    totalValue.text = "$0.00"
                    totalCards.text = "0"
                    profitLoss.text = "$0.00"
                }
        }
    }

    private fun onCardClick(card: Card) {
        val dialog = CardDetailsDialog(
            context = requireContext(),
            card = card,
            lifecycleOwner = viewLifecycleOwner,
            onAddedToCollection = {
                // Refresh collection stats when card is added
                loadCollectionStats()
            }
        )
        dialog.show()
    }
    companion object {
        fun newInstance() = HomeFragment()
    }
}