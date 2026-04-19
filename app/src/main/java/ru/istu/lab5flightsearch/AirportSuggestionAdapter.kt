package ru.istu.lab5flightsearch

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import ru.istu.lab5flightsearch.data.AirportEntity

class AirportSuggestionAdapter(
    private var items: List<AirportEntity>,
    private val onClick: (AirportEntity) -> Unit,
) : RecyclerView.Adapter<AirportSuggestionAdapter.SuggestionViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SuggestionViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_airport_suggestion, parent, false)
        return SuggestionViewHolder(view)
    }

    override fun onBindViewHolder(holder: SuggestionViewHolder, position: Int) {
        holder.bind(items[position], onClick)
    }

    override fun getItemCount(): Int = items.size

    fun updateData(newItems: List<AirportEntity>) {
        items = newItems
        notifyDataSetChanged()
    }

    class SuggestionViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val codeView: TextView = itemView.findViewById(R.id.suggestionCode)
        private val nameView: TextView = itemView.findViewById(R.id.suggestionName)

        fun bind(item: AirportEntity, onClick: (AirportEntity) -> Unit) {
            codeView.text = item.iataCode
            nameView.text = item.name
            itemView.setOnClickListener { onClick(item) }
        }
    }
}
