package edu.virginia.cs.helloworld.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.sql.Time
import java.util.Date

@Entity("games")
data class Game (
    @PrimaryKey
    val gameID: String,
    val homeTeam: String,
    val awayTeam: String,
    val date: Date,
    val isMens: Boolean,
    val gameState: String,
    val homeScore: Int?,
    val awayScore: Int?,
    val currentPeriod: Int?,
    val timeRemaining: Time?,
)