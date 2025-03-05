package edu.virginia.cs.helloworld.model

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface GameDAO {

    @Query("Select * FROM games WHERE date = :selectedDate AND isMens = :isMens")
    fun getAllOnDate(selectedDate: String, isMens: Boolean): Flow<List<Game>>

    @Upsert
    suspend fun addGames(games: List<Game>)
}