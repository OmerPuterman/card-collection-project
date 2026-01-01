package com.cardcollection.example

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.cardcollection.sdk.models.Card

class CardsAdapter(
    private var cards: List<Card>,
    private val onCardClick: (Card) -> Unit
) : RecyclerView.Adapter<CardsAdapter.CardViewHolder>() {

    inner class CardViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val cardImage: ImageView = view.findViewById(R.id.cardImage)
        val cardName: TextView = view.findViewById(R.id.cardName)
        val cardType: TextView = view.findViewById(R.id.cardType)
        val cardPrice: TextView = view.findViewById(R.id.cardPrice)
        val cardSet: TextView = view.findViewById(R.id.cardSet)

        fun bind(card: Card) {
            cardName.text = card.name
            cardType.text = "${card.cardType} • ${card.rarity}"
            cardPrice.text = "$${String.format("%.2f", card.currentPrice ?: 0.0)}"
            cardSet.text = card.number ?: "N/A"

            // Load card image with Glide
            if (!card.imageUrl.isNullOrEmpty()) {
                Glide.with(itemView.context)
                    .load(card.imageUrl)
                    .placeholder(R.drawable.ic_launcher_background)
                    .error(R.drawable.ic_launcher_background)
                    .into(cardImage)
            } else {
                // Placeholder for cards without images
                cardImage.setImageResource(R.drawable.ic_launcher_background)
            }

            itemView.setOnClickListener {
                onCardClick(card)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CardViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.card_item, parent, false)
        return CardViewHolder(view)
    }

    override fun onBindViewHolder(holder: CardViewHolder, position: Int) {
        holder.bind(cards[position])
    }

    override fun getItemCount() = cards.size

    fun updateCards(newCards: List<Card>) {
        cards = newCards
        notifyDataSetChanged()
    }
}