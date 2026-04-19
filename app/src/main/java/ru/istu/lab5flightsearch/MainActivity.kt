package ru.istu.lab5flightsearch

import android.os.Bundle
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.addTextChangedListener
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch
import ru.istu.lab5flightsearch.data.FlightSearchDatabase
import ru.istu.lab5flightsearch.data.OfflineFlightSearchRepository

class MainActivity : AppCompatActivity() {

    private lateinit var searchEditText: EditText
    private lateinit var suggestionsRecyclerView: RecyclerView
    private lateinit var flightsRecyclerView: RecyclerView
    private lateinit var emptyStateTextView: TextView
    private lateinit var searchButton: MaterialButton

    private lateinit var suggestionAdapter: AirportSuggestionAdapter
    private lateinit var flightAdapter: FlightListAdapter

    private val viewModel: FlightSearchViewModel by viewModels {
        val database = FlightSearchDatabase.getDatabase(applicationContext)
        val repository = OfflineFlightSearchRepository(
            airportDao = database.airportDao(),
            favoriteDao = database.favoriteDao(),
        )
        FlightSearchViewModel.Factory(
            repository = repository,
            preferencesRepository = UserPreferencesRepository(applicationContext),
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        searchEditText = findViewById(R.id.searchEditText)
        suggestionsRecyclerView = findViewById(R.id.suggestionsRecyclerView)
        flightsRecyclerView = findViewById(R.id.flightsRecyclerView)
        emptyStateTextView = findViewById(R.id.emptyStateTextView)
        searchButton = findViewById(R.id.searchButton)

        suggestionAdapter = AirportSuggestionAdapter(emptyList()) { airport ->
            viewModel.onSuggestionClicked(airport.iataCode)
        }
        flightAdapter = FlightListAdapter(emptyList()) { item ->
            viewModel.onFavoriteClicked(item.departureCode, item.destinationCode, item.isFavorite)
        }

        suggestionsRecyclerView.layoutManager = LinearLayoutManager(this)
        suggestionsRecyclerView.adapter = suggestionAdapter
        flightsRecyclerView.layoutManager = LinearLayoutManager(this)
        flightsRecyclerView.adapter = flightAdapter

        searchEditText.addTextChangedListener {
            viewModel.onSearchTextChanged(it?.toString().orEmpty())
        }
        searchButton.setOnClickListener { viewModel.onSearchSubmitted() }
        searchEditText.setOnEditorActionListener { _, actionId, event ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH || event?.keyCode == KeyEvent.KEYCODE_ENTER) {
                viewModel.onSearchSubmitted()
                true
            } else {
                false
            }
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    if (searchEditText.text.toString() != state.searchText) {
                        searchEditText.setText(state.searchText)
                        searchEditText.setSelection(state.searchText.length)
                    }
                    suggestionAdapter.updateData(state.suggestions)
                    flightAdapter.updateData(state.flights)
                    suggestionsRecyclerView.visibility = if (state.suggestions.isEmpty()) View.GONE else View.VISIBLE
                    emptyStateTextView.visibility = if (state.flights.isEmpty()) View.VISIBLE else View.GONE
                    emptyStateTextView.setText(state.emptyMessageResId)
                }
            }
        }
    }
}
