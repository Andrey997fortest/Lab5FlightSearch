package ru.istu.lab5flightsearch

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.istu.lab5flightsearch.data.FlightSearchRepository

class FlightSearchViewModel(
    private val repository: FlightSearchRepository,
    private val userPreferencesRepository: UserPreferencesRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(FlightSearchUiState())
    val uiState: StateFlow<FlightSearchUiState> = _uiState.asStateFlow()

    private var suggestionsJob: Job? = null
    private var contentJob: Job? = null

    init {
        restoreSavedSearch()
    }

    fun onSearchTextChanged(text: String) {
        val normalized = text.trimStart()
        _uiState.update { it.copy(searchText = normalized) }
        if (normalized.isBlank()) {
            suggestionsJob?.cancel()
            viewModelScope.launch { userPreferencesRepository.saveLastSearchCode("") }
            observeFavorites()
        } else {
            observeSuggestions(normalized)
        }
    }

    fun onSearchSubmitted() {
        val query = uiState.value.searchText.trim()
        if (query.isBlank()) {
            observeFavorites()
            return
        }
        viewModelScope.launch {
            val airport = repository.findBestAirport(query)
            if (airport == null) {
                _uiState.update {
                    it.copy(
                        suggestions = emptyList(),
                        flights = emptyList(),
                        screenMode = ScreenMode.RESULTS,
                        emptyMessageResId = R.string.empty_search_results,
                        selectedAirportCode = null,
                    )
                }
            } else {
                selectAirport(airport.iataCode, persist = true)
            }
        }
    }

    fun onSuggestionClicked(iataCode: String) {
        viewModelScope.launch {
            selectAirport(iataCode, persist = true)
        }
    }

    fun onFavoriteClicked(departureCode: String, destinationCode: String, isFavorite: Boolean) {
        viewModelScope.launch {
            if (isFavorite) {
                repository.removeFavorite(departureCode, destinationCode)
            } else {
                repository.addFavorite(departureCode, destinationCode)
            }
        }
    }

    private fun restoreSavedSearch() {
        viewModelScope.launch {
            val savedCode = userPreferencesRepository.lastSearchCode.first()
            if (savedCode.isBlank()) {
                observeFavorites()
            } else {
                selectAirport(savedCode, persist = false)
            }
        }
    }

    private fun observeFavorites() {
        contentJob?.cancel()
        _uiState.update {
            it.copy(
                selectedAirportCode = null,
                screenMode = ScreenMode.FAVORITES,
                suggestions = emptyList(),
                emptyMessageResId = R.string.empty_favorites,
            )
        }
        contentJob = viewModelScope.launch {
            repository.observeFavoriteFlights().collectLatest { favorites ->
                _uiState.update {
                    it.copy(
                        flights = favorites,
                        screenMode = ScreenMode.FAVORITES,
                        emptyMessageResId = R.string.empty_favorites,
                    )
                }
            }
        }
    }

    private fun observeSuggestions(query: String) {
        suggestionsJob?.cancel()
        suggestionsJob = viewModelScope.launch {
            repository.searchAirports(query).collectLatest { airports ->
                _uiState.update { state ->
                    if (state.selectedAirportCode != null && state.selectedAirportCode.equals(query, ignoreCase = true)) {
                        state.copy(suggestions = emptyList())
                    } else {
                        state.copy(suggestions = airports)
                    }
                }
            }
        }
    }

    private suspend fun selectAirport(iataCode: String, persist: Boolean) {
        val airport = repository.getAirportByCode(iataCode) ?: repository.findBestAirport(iataCode)
        val normalizedCode = airport?.iataCode ?: iataCode.uppercase()
        _uiState.update {
            it.copy(
                searchText = normalizedCode,
                selectedAirportCode = normalizedCode,
                suggestions = emptyList(),
                emptyMessageResId = R.string.empty_search_results,
            )
        }
        if (persist) {
            userPreferencesRepository.saveLastSearchCode(normalizedCode)
        }
        contentJob?.cancel()
        contentJob = viewModelScope.launch {
            repository.observeFlightsFrom(normalizedCode).collectLatest { flights ->
                _uiState.update {
                    it.copy(
                        flights = flights,
                        screenMode = ScreenMode.RESULTS,
                        emptyMessageResId = R.string.empty_search_results,
                        selectedAirportCode = normalizedCode,
                    )
                }
            }
        }
    }

    class Factory(
        private val repository: FlightSearchRepository,
        private val preferencesRepository: UserPreferencesRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(FlightSearchViewModel::class.java)) {
                return FlightSearchViewModel(repository, preferencesRepository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
