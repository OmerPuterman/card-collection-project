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

class CollectionFragment : Fragment() {

    private lateinit var collectionRecyclerView: RecyclerView
    private lateinit var cardsAdapter: CardsAdapter
    private lateinit var loadingProgress: ProgressBar
    private lateinit var emptyText: TextView
    private lateinit var collectionValue: TextView
    private lateinit var totalOwned: TextView
    private lateinit var profitLoss: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_collection, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Initialize views
        collectionRecyclerView = view.findViewById(R.id.collectionRecyclerView)
        loadingProgress = view.findViewById(R.id.loadingProgress)
        emptyText = view.findViewById(R.id.emptyText)
        collectionValue = view.findViewById(R.id.collectionValue)
        totalOwned = view.findViewById(R.id.totalOwned)
        profitLoss = view.findViewById(R.id.profitLoss)

        // Setup RecyclerView
        cardsAdapter = CardsAdapter(emptyList()) { card ->
            onCardClick(card)
        }

        collectionRecyclerView.apply {
            layoutManager = androidx.recyclerview.widget.LinearLayoutManager(requireContext())
            adapter = cardsAdapter
        }

        // Load data
        loadCollection()
        loadStats()
    }

    private fun loadCollection() {
        loadingProgress.visibility = View.VISIBLE
        emptyText.visibility = View.GONE

        lifecycleScope.launch {
            val userId = "user123"

            CardCollectionSDK.collection().getUserCollection(userId)
                .onSuccess { items ->
                    loadingProgress.visibility = View.GONE

                    if (items.isEmpty()) {
                        emptyText.visibility = View.VISIBLE
                        collectionRecyclerView.visibility = View.GONE
                    } else {
                        emptyText.visibility = View.GONE
                        collectionRecyclerView.visibility = View.VISIBLE

                        // Extract cards from collection items
                        val cards = items.mapNotNull { it.card }
                        cardsAdapter.updateCards(cards)

                        Toast.makeText(
                            requireContext(),
                            "✅ ${items.size} cards in collection",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
                .onFailure { error ->
                    loadingProgress.visibility = View.GONE
                    emptyText.visibility = View.VISIBLE
                    emptyText.text = "No cards in collection yet!\n\nBrowse cards to add."
                }
        }
    }

    private fun loadStats() {
        lifecycleScope.launch {
            val userId = "user123"

            CardCollectionSDK.collection().getCollectionStats(userId)
                .onSuccess { stats ->
                    collectionValue.text = "$${String.format("%.2f", stats.totalValue)}"
                    totalOwned.text = "${stats.totalCards}"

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
                    collectionValue.text = "$0.00"
                    totalOwned.text = "0"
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
                // Refresh collection when card is added
                loadCollection()
                loadStats()
            }
        )
        dialog.show()
    }

    companion object {
        fun newInstance() = CollectionFragment()
    }
}