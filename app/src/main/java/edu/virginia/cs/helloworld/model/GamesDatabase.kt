package edu.virginia.cs.helloworld.model

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [Game::class],
    version = 1
)
abstract class GamesDatabase: RoomDatabase() {
    abstract fun gameDao(): GameDAO

    companion object {
        @Volatile
        private var instance: GamesDatabase? = null

        fun getDatabase(context: Context): GamesDatabase {
            return instance ?: synchronized(this) {
                Room.databaseBuilder(context, GamesDatabase::class.java, "games.db")
                    .build()
                    .also { instance = it }
            }
        }
    }
}