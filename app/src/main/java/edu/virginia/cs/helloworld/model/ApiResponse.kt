package edu.virginia.cs.helloworld.model

import com.google.gson.annotations.SerializedName


data class ApiResponse(
    @SerializedName(value = "games") val games: List<GameWrapper>
)

data class GameWrapper(
    @SerializedName(value = "game") val game: GameItem
)

data class GameItem (
    @SerializedName(value = "gameID") val gameID: String,

    @SerializedName(value = "away") val awayTeam: Team,
    @SerializedName(value = "home") val homeTeam: Team,

    @SerializedName(value = "startTime") val time:String,
    @SerializedName(value = "gameState") val gameState: String,
    @SerializedName(value = "startDate") val date: String,
    @SerializedName(value = "currentPeriod") val currentPeriod: String,
    @SerializedName(value = "contestClock") val timeRemaining: String
)

data class Team(
    @SerializedName(value = "score") val score: String,
    @SerializedName(value = "names") val name: TeamNames,
    @SerializedName(value = "winner") val winner: Boolean
)

data class TeamNames(
    @SerializedName(value = "short") val shortName: String
)
