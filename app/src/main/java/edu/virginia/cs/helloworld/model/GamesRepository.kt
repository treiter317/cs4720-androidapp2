package edu.virginia.cs.helloworld.model

import android.util.Log
import edu.virginia.cs.helloworld.network.NcaaApi
import kotlinx.coroutines.flow.Flow
import java.util.Date

class GamesRepository (
    private val localGamesSource: GameDAO
) {
    fun getAllOnDate(date:String, isMens:Boolean): Flow<List<Game>> {
        return localGamesSource.getAllOnDate(date, isMens)
    }

    suspend fun refreshGames(isMens: Boolean, year: String, month: String, day: String) {
        try {
            val gender = if (isMens) "men" else "women"

            val response = NcaaApi.retrofitService.getGameScores(gender, year, month, day)
            val gamesList: List<Game> = response.games.map { apiGameItemToDatabaseGame(it.game, isMens) }

            localGamesSource.addGames(gamesList)
        } catch (e: Exception) {
            // Handle offline here
            Log.e("GamesRepository", "Failed to fetch games from API: ${e.message}")
        }
    }

    private fun apiGameItemToDatabaseGame(gameItem: GameItem, isMens: Boolean): Game {
        return Game(
            gameID = gameItem.gameID,
            isMens = isMens,
            awayName = gameItem.awayTeam.name.shortName,
            awayScore = gameItem.awayTeam.score,
            awayWinner = gameItem.awayTeam.winner,
            homeName = gameItem.homeTeam.name.shortName,
            homeScore = gameItem.homeTeam.score,
            homeWinner = gameItem.homeTeam.winner,
            time = gameItem.time,
            gameState = gameItem.gameState,
            date = gameItem.date,
            currentPeriod = gameItem.currentPeriod,
            timeRemaining = gameItem.timeRemaining
        )
    }
}