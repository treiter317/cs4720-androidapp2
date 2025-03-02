package edu.virginia.cs.helloworld.model

import androidx.room.Dao
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import java.util.Date

@Dao
interface GameDAO {

    @Query("Select * FROM games WHERE date = :selectedDate AND isMens = :isMens")
    fun getAllOnDate(selectedDate: Date, isMens: Boolean): Flow<List<Game>>

}