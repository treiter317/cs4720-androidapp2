package edu.virginia.cs.helloworld

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import edu.virginia.cs.helloworld.model.Game
import edu.virginia.cs.helloworld.network.NcaaApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class SearchState(
    val isMens: Boolean = true,
    val date: Date = Date()
)

class MainActivityViewModel () : ViewModel() {

    private val _searchState = MutableStateFlow(SearchState())
    val searchState: StateFlow<SearchState> = _searchState.asStateFlow()

    private val _gamesState = MutableStateFlow(emptyList<Game>())
    val gamesState = _gamesState.asStateFlow()

    fun getGameScores(isMens:Boolean, date: Date) {
        viewModelScope.launch {
            val gender = if (isMens) "men" else "women"

            val dateFormat = SimpleDateFormat("yyyy/MM/dd", Locale.getDefault())
            val formattedDate = dateFormat.format(date).split("/")

            val year = formattedDate[0]
            val month = formattedDate[1]
            val day = formattedDate[2]

            try {
                val listResult = NcaaApi.retrofitService.getGameScores(gender, year, month, day)
                Log.d("API_RESULT", "Raw Response: $listResult")
//                _gamesState.value = listResult
            } catch (e: Exception) {
                Log.e("API_EXCEPTION", "Exception: ${e.message}")
                _gamesState.value = emptyList()
            }
        }
    }
}