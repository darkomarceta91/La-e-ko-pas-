package com.example.data.model

enum class AppLanguage(val code: String, val displayName: String) {
    SERBIAN_LATIN("sr-Latn", "Srpski – latinica"),
    SERBIAN_CYRILLIC("sr-Cyrl", "Српски – ћирилица"),
    ENGLISH("en", "English")
}

enum class GameMode {
    CLASSIC_IMPOSTER,
    UNDERCOVER,
    QUESTION_MODE
}

enum class PlayerRole {
    CIVILIAN,
    IMPOSTER,
    UNDERCOVER,
    MR_WHITE
}

enum class Difficulty {
    EASY,
    NORMAL,
    HARD,
    ALL
}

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
    CUSTOM
}

enum class GameLength(val rounds: Int) {
    QUICK(3),
    STANDARD(5),
    LONG(10)
}

enum class QuestionsPerRound(val count: Int) {
    SHORT(2),
    STANDARD(3),
    LONG(4)
}

enum class QuestionTheme {
    EVERYDAY,
    PREFERENCES,
    HABITS,
    LOCATIONS,
    USES,
    ASSOCIATIONS,
    IMAGINATIVE,
    HYPOTHETICAL
}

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
    VICTORY
}

enum class WinnerTeam {
    CIVILIANS,
    IMPOSTER,
    UNDERCOVER,
    MR_WHITE
}

enum class SpeakingOrder {
    LIST_ORDER,
    RANDOM
}

data class ScoringConfig(
    val civilianWinPoints: Int = 1,
    val imposterSurvivePoints: Int = 2,
    val imposterGuessWinPoints: Int = 3,
    val undercoverSurvivePoints: Int = 2,
    val mrWhiteGuessWinPoints: Int = 3
)

data class AppSettings(
    val language: AppLanguage = AppLanguage.SERBIAN_LATIN,
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val statisticsEnabled: Boolean = true,
    val englishFallbackForSerbian: Boolean = true,
    val revealAnimationEnabled: Boolean = true,
    val scoring: ScoringConfig = ScoringConfig()
)

data class GameConfig(
    val playerCount: Int = 4,
    val mode: GameMode = GameMode.CLASSIC_IMPOSTER,
    val category: WordCategory = WordCategory.HOME_EVERYDAY,
    val difficulty: Difficulty = Difficulty.NORMAL,
    val questionsPerRound: QuestionsPerRound = QuestionsPerRound.STANDARD,
    val discussionSeconds: Int = 60, // Kept for optional turn pacing / legacy config compatibility
    val gameLength: GameLength = GameLength.QUICK,
    val includeMrWhite: Boolean = false,
    val mixCustomWords: Boolean = true,
    val enabledCustomCategoryIds: Set<String> = emptySet()
)

data class PlayerSetupEntry(
    val id: String,
    val name: String,
    val avatarIndex: Int, // 0..11
    val colorIndex: Int   // 0..7
)

data class WordPair(
    val id: String,
    val category: WordCategory,
    val difficulty: Difficulty,
    val civilianEn: String,
    val altEn: String,
    val civilianSr: String? = null,
    val altSr: String? = null,
    val isCustom: Boolean = false,
    val customCategoryId: String? = null
) {
    fun resolveCivilian(language: AppLanguage, allowFallback: Boolean = true): String {
        return when (language) {
            AppLanguage.ENGLISH -> civilianEn
            AppLanguage.SERBIAN_LATIN -> {
                if (!civilianSr.isNullOrBlank()) civilianSr
                else if (allowFallback) civilianEn
                else civilianEn
            }
            AppLanguage.SERBIAN_CYRILLIC -> {
                if (!civilianSr.isNullOrBlank()) com.example.data.translations.SerbianTransliterator.toCyrillic(civilianSr)
                else if (allowFallback) civilianEn
                else civilianEn
            }
        }
    }

    fun resolveAlt(language: AppLanguage, allowFallback: Boolean = true): String {
        return when (language) {
            AppLanguage.ENGLISH -> altEn
            AppLanguage.SERBIAN_LATIN -> {
                if (!altSr.isNullOrBlank()) altSr
                else if (allowFallback) altEn
                else altEn
            }
            AppLanguage.SERBIAN_CYRILLIC -> {
                if (!altSr.isNullOrBlank()) com.example.data.translations.SerbianTransliterator.toCyrillic(altSr)
                else if (allowFallback) altEn
                else altEn
            }
        }
    }
}

data class PromptQuestion(
    val id: String,
    val category: WordCategory?, // null = universal question for any category
    val textSr: String,
    val textEn: String,
    val theme: QuestionTheme = QuestionTheme.EVERYDAY,
    val difficulty: Difficulty = Difficulty.NORMAL,
    val worksForUndercover: Boolean = true,
    val worksForImposter: Boolean = true
) {
    fun resolve(language: AppLanguage): String = when (language) {
        AppLanguage.ENGLISH -> textEn
        AppLanguage.SERBIAN_LATIN -> textSr
        AppLanguage.SERBIAN_CYRILLIC -> com.example.data.translations.SerbianTransliterator.toCyrillic(textSr)
    }
}

data class GamePlayer(
    val id: String,
    val name: String,
    val avatarIndex: Int,
    val colorIndex: Int,
    val seatOrder: Int,
    val role: PlayerRole,
    val secretWord: String?, // null for Imposter & Mr. White
    val isAlive: Boolean = true,
    val hasViewedRole: Boolean = false,
    val roundScore: Int = 0
)

data class VoteEntry(
    val voterId: String,
    val targetId: String,
    val round: Int,
    val isRunoff: Boolean
)

data class RoundHistoryEntry(
    val round: Int,
    val isRunoff: Boolean,
    val voteCounts: Map<String, Int>,
    val eliminatedPlayerId: String?,
    val eliminatedRole: PlayerRole?,
    val votes: List<VoteEntry>,
    val wasTie: Boolean
)

data class GameSession(
    val sessionId: String,
    val createdAtMillis: Long,
    val config: GameConfig,
    val phase: GamePhase,
    val currentRound: Int,          // Clue/vote sub-round within the current match round
    val matchRound: Int = 1,        // 1..config.gameLength.rounds
    val matchTotalRounds: Int = 3,
    val matchScores: Map<String, Int> = emptyMap(), // playerId -> cumulative score across match
    val wordPairId: String,
    val wordCategory: WordCategory = WordCategory.HOME_EVERYDAY,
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
    val statsRecorded: Boolean = false
)

data class ScoreBreakdown(
    val winPoints: Int = 0,
    val guessBonusPoints: Int = 0
) {
    val total: Int get() = winPoints + guessBonusPoints
}

data class RoleDistribution(
    val civilians: Int,
    val imposters: Int = 0,
    val undercover: Int = 0,
    val mrWhite: Int = 0
) {
    val total: Int get() = civilians + imposters + undercover + mrWhite
}

data class CustomWordCategory(
    val id: String,
    val name: String,
    val enabled: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

data class CustomWordPairItem(
    val id: String,
    val categoryId: String,
    val wordA: String,
    val wordB: String,
    val difficulty: Difficulty = Difficulty.NORMAL
)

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
    val longestStreak: Int = 0
) {
    val winRatePercent: Int
        get() = if (totalGames == 0) 0 else ((wins * 100f) / totalGames).toInt()
}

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
    val roundsPlayed: Int
)
