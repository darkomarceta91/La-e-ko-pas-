package com.example.data

import com.example.data.translations.SerbianTransliterator
import kotlinx.serialization.Serializable

@Serializable
enum class AppLanguage(val code: String, val displayName: String) {
    SERBIAN_LATIN("sr-Latn", "Srpski – latinica"),
    SERBIAN_CYRILLIC("sr-Cyrl", "Српски – ћирилица"),
    ENGLISH("en", "English"),
}

@Serializable
enum class GameMode {
    CLASSIC_IMPOSTER,
    UNDERCOVER,
}

@Serializable
enum class PlayerRole {
    CIVILIAN,
    IMPOSTER,
    UNDERCOVER,
    MR_WHITE,
}

@Serializable
enum class Difficulty {
    EASY,
    NORMAL,
    HARD,
    ALL,
}

@Serializable
enum class WordCategory {
    FOOD_DRINKS,
    ANIMALS,
    SPORTS,
    MOVIES_TV,
    MUSIC,
    TECHNOLOGY,
    JOBS_PROFESSIONS,
    SCHOOL,
    NATURE,
    TRAVEL,
    CITIES_PLACES,
    HOME_EVERYDAY,
    CARS_TRANSPORT,
    FAMOUS_PEOPLE,
    BALKAN,
    MIXED,
    CUSTOM,
}

@Serializable
enum class GameLength(val rounds: Int) {
    QUICK(3),
    STANDARD(5),
    LONG(10),
}

@Serializable
enum class QuestionsPerRound(val count: Int) {
    SHORT(2),
    STANDARD(3),
    LONG(4),
}

@Serializable
enum class QuestionTheme {
    EVERYDAY,
    PREFERENCES,
    HABITS,
    LOCATIONS,
    USES,
    ASSOCIATIONS,
    IMAGINATIVE,
    HYPOTHETICAL,
}

@Serializable
enum class GamePhase {
    ROLE_REVEAL_HANDOFF,
    ROLE_REVEAL_SHOWN,
    READY_TO_PLAY,
    GUIDED_QUESTION,
    GUIDED_QUESTION_PASS,
    READY_TO_VOTE,
    VOTE_HANDOFF,
    VOTE_SELECT,
    VOTE_NEUTRAL_PASS,
    VOTE_RESULT,
    GUESS_WORD,
    ROUND_SUMMARY,
    VICTORY,
}

@Serializable
enum class WinnerTeam {
    CIVILIANS,
    IMPOSTER,
    UNDERCOVER,
    MR_WHITE,
}

@Serializable
enum class SpeakingOrder {
    LIST_ORDER,
    RANDOM,
}

@Serializable
data class ScoringConfig(
    val civilianWinPoints: Int = 1,
    val imposterSurvivePoints: Int = 2,
    val imposterGuessWinPoints: Int = 3,
    val undercoverSurvivePoints: Int = 2,
    val mrWhiteGuessWinPoints: Int = 3,
)

@Serializable
data class AppSettings(
    val language: AppLanguage = AppLanguage.SERBIAN_LATIN,
    val darkModeEnabled: Boolean = true,
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val statisticsEnabled: Boolean = true,
    val englishFallbackForSerbian: Boolean = true,
    val revealAnimationEnabled: Boolean = true,
    val scoring: ScoringConfig = ScoringConfig(),
)

@Serializable
data class GameConfig(
    val playerCount: Int = 4,
    val mode: GameMode = GameMode.CLASSIC_IMPOSTER,
    val category: WordCategory = WordCategory.HOME_EVERYDAY,
    val difficulty: Difficulty = Difficulty.NORMAL,
    val questionsPerRound: QuestionsPerRound = QuestionsPerRound.STANDARD,
    val discussionSeconds: Int = 180,
    val gameLength: GameLength = GameLength.QUICK,
    val includeMrWhite: Boolean = false,
    val mixCustomWords: Boolean = true,
    val enabledCustomCategoryIds: List<String> = emptyList(),
)

@Serializable
data class PlayerSetupEntry(
    val id: String,
    val name: String,
    val avatarIndex: Int,
    val colorIndex: Int,
)

@Serializable
data class WordPair(
    val id: String,
    val category: WordCategory,
    val difficulty: Difficulty,
    val civilianEn: String,
    val altEn: String,
    val civilianSr: String? = null,
    val altSr: String? = null,
    val isCustom: Boolean = false,
    val customCategoryId: String? = null,
) {
    fun resolveCivilianWord(language: AppLanguage): String = when (language) {
        AppLanguage.ENGLISH -> civilianEn
        AppLanguage.SERBIAN_LATIN -> civilianSr?.takeIf { it.isNotBlank() } ?: civilianEn
        AppLanguage.SERBIAN_CYRILLIC -> civilianSr?.takeIf { it.isNotBlank() }
            ?.let(SerbianTransliterator::toCyrillic) ?: civilianEn
    }

    fun resolveAltWord(language: AppLanguage): String = when (language) {
        AppLanguage.ENGLISH -> altEn
        AppLanguage.SERBIAN_LATIN -> altSr?.takeIf { it.isNotBlank() } ?: altEn
        AppLanguage.SERBIAN_CYRILLIC -> altSr?.takeIf { it.isNotBlank() }
            ?.let(SerbianTransliterator::toCyrillic) ?: altEn
    }
}

data class PromptQuestion(
    val id: String,
    val category: WordCategory?,
    val textSr: String,
    val textEn: String,
    val theme: QuestionTheme,
    val difficulty: Difficulty,
    val worksForUndercover: Boolean = true,
    val worksForImposter: Boolean = true,
) {
    fun resolveText(language: AppLanguage): String = when (language) {
        AppLanguage.ENGLISH -> textEn
        AppLanguage.SERBIAN_LATIN -> textSr
        AppLanguage.SERBIAN_CYRILLIC -> SerbianTransliterator.toCyrillic(textSr)
    }
}

@Serializable
data class GamePlayer(
    val id: String,
    val name: String,
    val avatarIndex: Int,
    val colorIndex: Int,
    val seatOrder: Int,
    val role: PlayerRole,
    val secretWord: String? = null,
    val isAlive: Boolean = true,
    val hasViewedRole: Boolean = false,
    val roundScore: Int = 0,
)

@Serializable
data class VoteEntry(
    val voterId: String,
    val targetId: String,
    val round: Int,
    val isRunoff: Boolean,
)

@Serializable
data class RoundHistoryEntry(
    val round: Int,
    val isRunoff: Boolean,
    val voteCounts: Map<String, Int> = emptyMap(),
    val eliminatedPlayerId: String? = null,
    val eliminatedRole: PlayerRole? = null,
    val votes: List<VoteEntry> = emptyList(),
    val wasTie: Boolean = false,
)

@Serializable
data class ScoreBreakdown(
    val winPoints: Int = 0,
    val guessBonusPoints: Int = 0,
) {
    val total: Int get() = winPoints + guessBonusPoints
}

@Serializable
data class GameSession(
    val sessionId: String,
    val createdAtMillis: Long,
    val config: GameConfig,
    val phase: GamePhase,
    val currentRound: Int,
    val matchRound: Int,
    val matchTotalRounds: Int,
    val matchScores: Map<String, Int>,
    val wordPairId: String,
    val wordCategory: WordCategory,
    val civilianWord: String,
    val altWord: String,
    val categoryName: String,
    val question1Text: String? = null,
    val question2Text: String? = null,
    val guidedQuestionIds: List<String> = emptyList(),
    val guidedQuestionTexts: List<String> = emptyList(),
    val currentQuestionIndex: Int = 0,
    val allQuestionsCompleted: Boolean = false,
    val usedQuestionIds: List<String> = emptyList(),
    val players: List<GamePlayer>,
    val currentRevealIndex: Int = 0,
    val speakingOrder: SpeakingOrder = SpeakingOrder.LIST_ORDER,
    val speakerSequenceIds: List<String> = emptyList(),
    val activeSpeakerIndex: Int = 0,
    val remainingSeconds: Int = 60,
    val timerRunning: Boolean = false,
    val currentVoterIndex: Int = 0,
    val currentVotes: Map<String, String> = emptyMap(),
    val eligibleCandidateIds: List<String> = emptyList(),
    val tiedCandidateIds: List<String> = emptyList(),
    val isRunoffVote: Boolean = false,
    val lastEliminatedPlayerId: String? = null,
    val lastVoteCounts: Map<String, Int> = emptyMap(),
    val lastRevealedBallots: Map<String, String> = emptyMap(),
    val lastVoteWasTie: Boolean = false,
    val guessingPlayerId: String? = null,
    val lastGuessText: String? = null,
    val lastGuessCorrect: Boolean? = null,
    val winnerTeam: WinnerTeam? = null,
    val winnerPlayerIds: List<String> = emptyList(),
    val playerScoreBreakdown: Map<String, ScoreBreakdown> = emptyMap(),
    val history: List<RoundHistoryEntry> = emptyList(),
    val usedWordIds: List<String> = emptyList(),
    val statsRecorded: Boolean = false,
)

data class RoleDistribution(
    val civilians: Int,
    val imposters: Int,
    val undercover: Int,
    val mrWhite: Int,
) {
    val total: Int get() = civilians + imposters + undercover + mrWhite
}

@Serializable
data class CustomWordCategory(
    val id: String,
    val name: String,
    val enabled: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
)

@Serializable
data class CustomWordPairItem(
    val id: String,
    val categoryId: String,
    val wordA: String,
    val wordB: String,
    val difficulty: Difficulty = Difficulty.NORMAL,
)

@Serializable
data class PlayerStatsRecord(
    val playerName: String,
    val normalizedName: String,
    val totalGames: Int = 0,
    val wins: Int = 0,
    val losses: Int = 0,
    val totalScore: Int = 0,
    val timesImposter: Int = 0,
    val timesUndercover: Int = 0,
    val timesMrWhite: Int = 0,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
) {
    val winRatePercent: Int
        get() = if (totalGames == 0) 0 else (wins * 100) / totalGames
}

@Serializable
data class GameHistoryRecord(
    val sessionId: String,
    val playedAtMillis: Long,
    val mode: GameMode,
    val playerCount: Int,
    val winnerTeam: WinnerTeam,
    val civilianWord: String,
    val altWord: String,
    val winnerNames: String,
    val allPlayerNames: String,
    val roundsPlayed: Int,
)

enum class AppScreen {
    HOME,
    GAME_SETUP,
    PLAYER_SETUP,
    ACTIVE_GAME,
    HOW_TO_PLAY,
    STATISTICS,
    SETTINGS,
    CUSTOM_WORDS,
}

enum class PlayerValidationResult {
    VALID,
    INVALID_COUNT,
    EMPTY_NAME,
    DUPLICATE_NAME,
}
