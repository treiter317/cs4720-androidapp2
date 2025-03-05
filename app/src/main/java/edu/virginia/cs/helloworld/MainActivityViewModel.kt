package edu.virginia.cs.helloworld

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import edu.virginia.cs.helloworld.model.Game
import edu.virginia.cs.helloworld.model.GamesRepository
import kotlinx.coroutines.Dispatchers.IO
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class SearchState(
    val isMens: Boolean = true,
    val date: Date = Date(),
    val isLoading: Boolean = false
)

class MainActivityViewModel (
    private val gamesRepository: GamesRepository,
    ) : ViewModel() {

    private val _searchState = MutableStateFlow(SearchState())
    val searchState: StateFlow<SearchState> = _searchState.asStateFlow()

    private val _gamesState = MutableStateFlow(emptyList<Game>())
    val gamesState = _gamesState.asStateFlow()

    init {
        viewModelScope.launch(IO) {
            searchState.collectLatest { state ->
                val formattedDate = formatDateToString(state.date)
                gamesRepository.getAllOnDate(formattedDate, state.isMens).collectLatest { gameList ->
                    _gamesState.tryEmit(gameList)
                }
            }
        }
    }

    fun getGameScores(isMens:Boolean, date: Date) {
        viewModelScope.launch {
            val formattedDateList = formatDateToString(date).split("-")

            val month = formattedDateList[0]
            val day = formattedDateList[1]
            val year = formattedDateList[2]

            _searchState.value = _searchState.value.copy(isLoading = true)
            try {
                gamesRepository.refreshGames(isMens, year, month, day)
            } catch (e: Exception) {
                Log.d("API_Failure", "${e.message}")
            } finally {
                _searchState.value = _searchState.value.copy(isLoading = false)
            }
        }
    }

    fun toggleGender() {
        _searchState.value = _searchState.value.copy(isMens = !_searchState.value.isMens)
        getGameScores(_searchState.value.isMens, _searchState.value.date)
    }

    fun updateDate(newDate: Date) {
        _searchState.value = _searchState.value.copy(date = newDate)
        getGameScores(_searchState.value.isMens, _searchState.value.date)
    }

    private fun formatDateToString(date: Date): String {
        val dateFormat = SimpleDateFormat("MM-dd-yyyy", Locale.getDefault())
        dateFormat.timeZone = TimeZone.getTimeZone("UTC")
        return dateFormat.format(date)
    }

}