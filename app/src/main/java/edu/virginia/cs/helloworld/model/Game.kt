package edu.virginia.cs.helloworld.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "games")
data class Game(
    @PrimaryKey val gameID: String,
    val isMens: Boolean = true,
    val awayName: String,
    val awayScore: String,
    val awayWinner: Boolean,
    val homeName: String,
    val homeScore: String,
    val homeWinner: Boolean,
    val time: String,
    val gameState: String,
    val date: String,
    val currentPeriod: String,
    val timeRemaining: String
)
