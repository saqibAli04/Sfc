package com.example.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

// ==========================================
// ROOM ENTITIES
// ==========================================

@Entity(tableName = "match_predictions")
data class MatchPrediction(
    @PrimaryKey val matchId: Int,
    val homeTeam: String,
    val homeFlag: String,
    val awayTeam: String,
    val awayFlag: String,
    val kickoffDate: String,
    val stadium: String,
    val predictedChoice: String = "", // "HOME", "DRAW", "AWAY", ""
    val isPredicted: Boolean = false,
    val matchStatus: String = "Upcoming", // "Upcoming", "Live", "Finished"
    val actualOutcome: String = "" // "HOME", "DRAW", "AWAY", ""
)

@Entity(tableName = "leaderboard_members")
data class LeaderboardMember(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val predictionPoints: Int,
    val triviaPoints: Int,
    val rank: Int
)

@Entity(tableName = "trivia_questions")
data class TriviaQuestion(
    @PrimaryKey val id: Int,
    val question: String,
    val optionA: String,
    val optionB: String,
    val optionC: String,
    val optionD: String,
    val correctAnswer: String, // "A", "B", "C", "D"
    val explanation: String,
    val userSelectedAnswer: String = "", // "A", "B", "C", "D", ""
    val isAnswered: Boolean = false,
    val isCorrectlyAnswered: Boolean = false
)

@Entity(tableName = "standings_teams")
data class StandingsTeam(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val groupName: String, // "Group A", "Group B", "Group D"
    val teamName: String,
    val flag: String,
    val played: Int,
    val won: Int,
    val drawn: Int,
    val lost: Int,
    val goalsFor: Int,
    val goalsAgainst: Int,
    val points: Int
)

// ==========================================
// DATA ACCESS OBJECT (DAO)
// ==========================================

@Dao
interface WorldCupDao {
    // Match predictions
    @Query("SELECT * FROM match_predictions ORDER BY matchId ASC")
    fun getAllPredictionsFlow(): Flow<List<MatchPrediction>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPrediction(prediction: MatchPrediction)

    @Update
    suspend fun updatePrediction(prediction: MatchPrediction)

    @Query("SELECT COUNT(*) FROM match_predictions")
    suspend fun getPredictionsCount(): Int

    // Leaderboard members
    @Query("SELECT * FROM leaderboard_members ORDER BY (predictionPoints + triviaPoints) DESC, name ASC")
    fun getLeaderboardFlow(): Flow<List<LeaderboardMember>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLeaderboardMember(member: LeaderboardMember)

    @Query("DELETE FROM leaderboard_members")
    suspend fun clearLeaderboard()

    @Query("SELECT COUNT(*) FROM leaderboard_members")
    suspend fun getLeaderboardCount(): Int

    @Query("DELETE FROM leaderboard_members WHERE id = :memberId")
    suspend fun deleteLeaderboardMember(memberId: Int)

    // Trivia Questions
    @Query("SELECT * FROM trivia_questions ORDER BY id ASC")
    fun getAllTriviaFlow(): Flow<List<TriviaQuestion>>

    @Update
    suspend fun updateTriviaQuestion(question: TriviaQuestion)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTriviaQuestion(question: TriviaQuestion)

    @Query("SELECT COUNT(*) FROM trivia_questions")
    suspend fun getTriviaCount(): Int

    // Standings Teams
    @Query("SELECT * FROM standings_teams ORDER BY groupName ASC, points DESC, (goalsFor - goalsAgainst) DESC, teamName ASC")
    fun getAllStandingsFlow(): Flow<List<StandingsTeam>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStandingsTeam(team: StandingsTeam)

    @Update
    suspend fun updateStandingsTeam(team: StandingsTeam)

    @Query("SELECT COUNT(*) FROM standings_teams")
    suspend fun getStandingsCount(): Int
}

// ==========================================
// ROOM DATABASE
// ==========================================

@Database(
    entities = [
        MatchPrediction::class,
        LeaderboardMember::class,
        TriviaQuestion::class,
        StandingsTeam::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract val worldCupDao: WorldCupDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "soomrafc_worldcup_db"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

// ==========================================
// REPOSITORY PATTERN
// ==========================================

class WorldCupRepository(private val dao: WorldCupDao) {

    val predictionsFlow: Flow<List<MatchPrediction>> = dao.getAllPredictionsFlow()
    val leaderboardFlow: Flow<List<LeaderboardMember>> = dao.getLeaderboardFlow()
    val triviaFlow: Flow<List<TriviaQuestion>> = dao.getAllTriviaFlow()
    val standingsFlow: Flow<List<StandingsTeam>> = dao.getAllStandingsFlow()

    // Prepopulate database with default realistic data if they are empty
    suspend fun prepopulateIfEmpty() {
        // 1. Prepopulate predictions (June 11 & June 12 key host nation fixtures)
        if (dao.getPredictionsCount() == 0) {
            val defaults = listOf(
                MatchPrediction(
                    matchId = 1,
                    homeTeam = "Mexico",
                    homeFlag = "🇲🇽",
                    awayTeam = "FIFA Wildcard",
                    awayFlag = "🌍",
                    kickoffDate = "Thursday, June 11, 2026",
                    stadium = "Estadio Azteca (Mexico City)",
                    matchStatus = "Upcoming"
                ),
                MatchPrediction(
                    matchId = 2,
                    homeTeam = "Canada",
                    homeFlag = "🇨🇦",
                    awayTeam = "FIFA Playoff Winner",
                    awayFlag = "🌍",
                    kickoffDate = "Friday, June 12, 2026",
                    stadium = "BMO Field (Toronto)",
                    matchStatus = "Upcoming"
                ),
                MatchPrediction(
                    matchId = 3,
                    homeTeam = "USA",
                    homeFlag = "🇺🇸",
                    awayTeam = "FIFA Qualifier",
                    awayFlag = "🌍",
                    kickoffDate = "Friday, June 12, 2026",
                    stadium = "SoFi Stadium (Los Angeles)",
                    matchStatus = "Upcoming"
                )
            )
            defaults.forEach { dao.insertPrediction(it) }
        }

        // 2. Prepopulate Leaderboard tracking correctness counts
        if (dao.getLeaderboardCount() == 0) {
            val defaultLeaderboard = listOf(
                LeaderboardMember(name = "Saqib (Admin)", predictionPoints = 24, triviaPoints = 12, rank = 1),
                LeaderboardMember(name = "Salman", predictionPoints = 21, triviaPoints = 9, rank = 2),
                LeaderboardMember(name = "Ali", predictionPoints = 19, triviaPoints = 10, rank = 3),
                LeaderboardMember(name = "Zain", predictionPoints = 18, triviaPoints = 8, rank = 4),
                LeaderboardMember(name = "Bilal", predictionPoints = 16, triviaPoints = 7, rank = 5),
                LeaderboardMember(name = "Hamza", predictionPoints = 14, triviaPoints = 6, rank = 6),
                LeaderboardMember(name = "Fahad", predictionPoints = 12, triviaPoints = 5, rank = 7)
            )
            defaultLeaderboard.forEach { dao.insertLeaderboardMember(it) }
        }

        // 3. Prepopulate high-IQ Trivia Questions
        if (dao.getTriviaCount() == 0) {
            val defaultTrivia = listOf(
                TriviaQuestion(
                    id = 1,
                    question = "Only one country has successfully qualified for every single FIFA World Cup tournament since its inception in 1930. Which nation holds this flawless record?",
                    optionA = "Germany 🇩🇪",
                    optionB = "Italy 🇮🇹",
                    optionC = "Brazil 🏆🇧🇷",
                    optionD = "Argentina 🇦🇷",
                    correctAnswer = "C",
                    explanation = "Brazil is the supreme king of consistency, having qualified for all 22 FIFA World Cups up to 2026!"
                ),
                TriviaQuestion(
                    id = 2,
                    question = "Which iconic stadium is officially locked-in to host the grand opening match of the 2026 World Cup on June 11, 2026?",
                    optionA = "Estadio Azteca 🇲🇽",
                    optionB = "SoFi Stadium 🇺🇸",
                    optionC = "BMO Field 🇨🇦",
                    optionD = "MetLife Stadium 🇺🇸",
                    correctAnswer = "A",
                    explanation = "Located in Mexico City, the legendary Estadio Azteca will kick off the tournament on June 11th, making historical history!"
                ),
                TriviaQuestion(
                    id = 3,
                    question = "Which co-hosts are debuting on June 12, 2026, in massive double-header home turf fixtures?",
                    optionA = "Mexico & USA",
                    optionB = "Canada & USA 🇨🇦🇺🇸",
                    optionC = "Mexico & Canada",
                    optionD = "All three co-hosts together",
                    correctAnswer = "B",
                    explanation = "On Day 2 (June 12), Canada steps out in Toronto and the USA debuts in Los Angeles!"
                ),
                TriviaQuestion(
                    id = 4,
                    question = "In World Cup lore, which goalscoring sensation holds the record for most World Cup goals scored in tournament history?",
                    optionA = "Ronaldo (R9) 🇧🇷",
                    optionB = "Pelé 🇧🇷",
                    optionC = "Miroslav Klose 🇩🇪",
                    optionD = "Lionel Messi 🇦🇷",
                    correctAnswer = "C",
                    explanation = "Germany's Miroslav Klose has scored a record 16 goals across 4 distinct World Cup tournaments!"
                ),
                TriviaQuestion(
                    id = 5,
                    question = "What is the unique maximum capacity city selection of co-hosts for the 2026 tournament?",
                    optionA = "3 Co-Host Nations 🇲🇽🇨🇦🇺🇸",
                    optionB = "2 Co-Host Nations",
                    optionC = "4 Co-Host Nations",
                    optionD = "1 Host Nation",
                    correctAnswer = "A",
                    explanation = "The 2026 tournament is the first ever to be jointly hosted by three nations: Mexico, Canada, and the United States!"
                )
            )
            defaultTrivia.forEach { dao.insertTriviaQuestion(it) }
        }

        // 4. Prepopulate Standings tables for Group A, B, and D hosts with non-zero placeholder data
        if (dao.getStandingsCount() == 0) {
            val teams = listOf(
                // Group A
                StandingsTeam(groupName = "Group A", teamName = "Mexico", flag = "🇲🇽", played = 2, won = 1, drawn = 1, lost = 0, goalsFor = 3, goalsAgainst = 1, points = 4),
                StandingsTeam(groupName = "Group A", teamName = "Ecuador", flag = "🇪🇨", played = 2, won = 1, drawn = 0, lost = 1, goalsFor = 2, goalsAgainst = 2, points = 3),
                StandingsTeam(groupName = "Group A", teamName = "Cameroon", flag = "🇨🇲", played = 2, won = 0, drawn = 2, lost = 0, goalsFor = 2, goalsAgainst = 2, points = 2),
                StandingsTeam(groupName = "Group A", teamName = "FIFA Wildcard", flag = "🌍", played = 2, won = 0, drawn = 1, lost = 1, goalsFor = 1, goalsAgainst = 3, points = 1),

                // Group B
                StandingsTeam(groupName = "Group B", teamName = "Canada", flag = "🇨🇦", played = 2, won = 2, drawn = 0, lost = 0, goalsFor = 4, goalsAgainst = 0, points = 6),
                StandingsTeam(groupName = "Group B", teamName = "Belgium", flag = "🇧🇪", played = 2, won = 1, drawn = 0, lost = 1, goalsFor = 3, goalsAgainst = 2, points = 3),
                StandingsTeam(groupName = "Group B", teamName = "Japan", flag = "🇯🇵", played = 2, won = 0, drawn = 1, lost = 1, goalsFor = 1, goalsAgainst = 3, points = 1),
                StandingsTeam(groupName = "Group B", teamName = "FIFA Playoff", flag = "🌍", played = 2, won = 0, drawn = 1, lost = 1, goalsFor = 0, goalsAgainst = 3, points = 1),

                // Group D
                StandingsTeam(groupName = "Group D", teamName = "USA", flag = "🇺🇸", played = 2, won = 1, drawn = 1, lost = 0, goalsFor = 3, goalsAgainst = 2, points = 4),
                StandingsTeam(groupName = "Group D", teamName = "England", flag = "🏴󠁧󠁢󠁥󠁮󠁧󠁿", played = 2, won = 1, drawn = 1, lost = 0, goalsFor = 2, goalsAgainst = 1, points = 4),
                StandingsTeam(groupName = "Group D", teamName = "Ghana", flag = "🇬🇭", played = 2, won = 0, drawn = 1, lost = 1, goalsFor = 1, goalsAgainst = 2, points = 1),
                StandingsTeam(groupName = "Group D", teamName = "FIFA Qualifier", flag = "🌍", played = 2, won = 0, drawn = 1, lost = 1, goalsFor = 1, goalsAgainst = 2, points = 1)
            )
            teams.forEach { dao.insertStandingsTeam(it) }
        }
    }

    // Predictions methods
    suspend fun savePrediction(matchId: Int, choice: String) {
        val list = predictionsFlow.first()
        val found = list.find { it.matchId == matchId }
        if (found != null) {
            dao.updatePrediction(found.copy(predictedChoice = choice, isPredicted = true))
        }
    }

    // Leaderboard methods
    suspend fun addLeaderboardMember(name: String, predictionPoints: Int, triviaPoints: Int = 0) {
        val current = leaderboardFlow.first()
        val newMember = LeaderboardMember(name = name, predictionPoints = predictionPoints, triviaPoints = triviaPoints, rank = current.size + 1)
        dao.insertLeaderboardMember(newMember)
        recalculateRanks()
    }

    suspend fun updateLeaderboardGuesses(memberId: Int, predictionPoints: Int) {
        val current = leaderboardFlow.first()
        val found = current.find { it.id == memberId }
        if (found != null) {
            dao.insertLeaderboardMember(found.copy(predictionPoints = predictionPoints))
            recalculateRanks()
        }
    }

    suspend fun updateLeaderboardTrivia(memberId: Int, triviaPoints: Int) {
        val current = leaderboardFlow.first()
        val found = current.find { it.id == memberId }
        if (found != null) {
            dao.insertLeaderboardMember(found.copy(triviaPoints = triviaPoints))
            recalculateRanks()
        }
    }

    suspend fun deleteMember(memberId: Int) {
        dao.deleteLeaderboardMember(memberId)
        recalculateRanks()
    }

    private suspend fun recalculateRanks() {
        val updated = leaderboardFlow.first().sortedByDescending { it.predictionPoints + it.triviaPoints }
        updated.forEachIndexed { index, member ->
            dao.insertLeaderboardMember(member.copy(rank = index + 1))
        }
    }

    // Trivia updates
    suspend fun answerTrivia(id: Int, optionSelected: String) {
        val list = triviaFlow.first()
        val question = list.find { it.id == id }
        if (question != null) {
            val isCorrect = question.correctAnswer.trim().equals(optionSelected.trim(), ignoreCase = true)
            dao.updateTriviaQuestion(
                question.copy(
                    userSelectedAnswer = optionSelected,
                    isAnswered = true,
                    isCorrectlyAnswered = isCorrect
                )
            )
        }
    }

    suspend fun resetTrivia() {
        val list = triviaFlow.first()
        for (q in list) {
            dao.updateTriviaQuestion(
                q.copy(
                    userSelectedAnswer = "",
                    isAnswered = false,
                    isCorrectlyAnswered = false
                )
            )
        }
    }

    // Standings updates (interactive)
    suspend fun updateTeamPoints(teamId: Int, wins: Int, draws: Int, losses: Int, gf: Int, ga: Int) {
        val list = standingsFlow.first()
        val team = list.find { it.id == teamId }
        if (team != null) {
            val played = wins + draws + losses
            val points = (wins * 3) + draws
            dao.updateStandingsTeam(
                team.copy(
                    played = played,
                    won = wins,
                    drawn = draws,
                    lost = losses,
                    goalsFor = gf,
                    goalsAgainst = ga,
                    points = points
                )
            )
        }
    }
}
