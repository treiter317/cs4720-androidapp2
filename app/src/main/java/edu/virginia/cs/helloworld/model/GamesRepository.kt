package edu.virginia.cs.helloworld.model

import kotlinx.coroutines.flow.Flow
import java.util.Date

class GamesRepository (
    private val localGamesSource: GameDAO
) {
    fun getAllOnDate(date:Date, isMens:Boolean): Flow<List<Game>> {
        return localGamesSource.getAllOnDate(date, isMens)
    }
}