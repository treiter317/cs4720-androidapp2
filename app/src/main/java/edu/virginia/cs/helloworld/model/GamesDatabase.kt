package edu.virginia.cs.helloworld.model

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [Game::class],
    version = 1
)
abstract class GamesDatabase: RoomDatabase() {
    abstract fun gameDao(): GameDAO
}