package ru.istu.lab5flightsearch

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import ru.istu.lab5flightsearch.data.FlightUiItem

class FlightListAdapter(
    private var items: List<FlightUiItem>,
    private val onFavoriteClick: (FlightUiItem) -> Unit,
) : RecyclerView.Adapter<FlightListAdapter.FlightViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FlightViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_flight, parent, false)
        return FlightViewHolder(view)
    }

    override fun onBindViewHolder(holder: FlightViewHolder, position: Int) {
        holder.bind(items[position], onFavoriteClick)
    }

    override fun getItemCount(): Int = items.size

    fun updateData(newItems: List<FlightUiItem>) {
        items = newItems
        notifyDataSetChanged()
    }

    class FlightViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val routeTitle: TextView = itemView.findViewById(R.id.routeTitle)
        private val routeSubtitle: TextView = itemView.findViewById(R.id.routeSubtitle)
        private val favoriteButton: Button = itemView.findViewById(R.id.favoriteButton)

        fun bind(item: FlightUiItem, onFavoriteClick: (FlightUiItem) -> Unit) {
            val context = itemView.context
            routeTitle.text = context.getString(R.string.route_title, item.departureCode, item.destinationCode)
            routeSubtitle.text = item.destinationName ?: context.getString(R.string.favorite_route_only_codes)
            favoriteButton.text = if (item.isFavorite) {
                context.getString(R.string.button_remove_saved)
            } else {
                context.getString(R.string.button_save)
            }
            favoriteButton.setOnClickListener { onFavoriteClick(item) }
        }
    }
}
