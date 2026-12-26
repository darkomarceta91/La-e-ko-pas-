package com.example.game

import com.example.data.AppLanguage
import com.example.data.GameConfig
import com.example.data.GameMode
import com.example.data.GamePhase
import com.example.data.GamePlayer
import com.example.data.GameSession
import com.example.data.PlayerRole
import com.example.data.PlayerSetupEntry
import com.example.data.PlayerValidationResult
import com.example.data.RoleDistribution
import com.example.data.RoundHistoryEntry
import com.example.data.ScoreBreakdown
import com.example.data.ScoringConfig
import com.example.data.SpeakingOrder
import com.example.data.WinnerTeam
import com.example.data.WordPair
import com.example.data.words.QuestionDatabase
import java.util.UUID
import kotlin.random.Random

object GameEngine {
    private fun generateId(): String = UUID.randomUUID().toString()

    private fun buildRotatedCircleSequence(
        aliveIds: List<String>,
        previousStarterId: String?,
    ): List<String> {
        if (aliveIds.size <= 1) return aliveIds
        val prevIndex = if (previousStarterId != null) aliveIds.indexOf(previousStarterId) else -1
        val startIndex = if (prevIndex >= 0) (prevIndex + 1) % aliveIds.size else Random.nextInt(aliveIds.size)
        return List(aliveIds.size) { offset -> aliveIds[(startIndex + offset) % aliveIds.size] }
    }

    private fun normalizeWord(raw: String): String =
        raw.trim()
            .lowercase()
            .replace("č", "c")
            .replace("ć", "c")
            .replace("š", "s")
            .replace("ž", "z")
            .replace("đ", "dj")
            .replace(Regex("\\s+"), " ")

    fun calculateRoleDistribution(config: GameConfig): RoleDistribution {
        val count = config.playerCount.coerceIn(4, 6)
        val mrWhite = if (config.includeMrWhite && count >= 5) 1 else 0
        return if (config.mode == GameMode.CLASSIC_IMPOSTER) {
            RoleDistribution(civilians = count - 1 - mrWhite, imposters = 1, undercover = 0, mrWhite = mrWhite)
        } else {
            RoleDistribution(civilians = count - 1 - mrWhite, imposters = 0, undercover = 1, mrWhite = mrWhite)
        }
    }

    fun validatePlayers(players: List<PlayerSetupEntry>): PlayerValidationResult {
        if (players.size !in 4..6) return PlayerValidationResult.INVALID_COUNT
        if (players.any { it.name.trim().isEmpty() }) return PlayerValidationResult.EMPTY_NAME
        val normalized = players.map { it.name.trim().lowercase() }
        if (normalized.toSet().size != normalized.size) return PlayerValidationResult.DUPLICATE_NAME
        return PlayerValidationResult.VALID
    }

    fun createSession(
        config: GameConfig,
        playerEntries: List<PlayerSetupEntry>,
        wordPair: WordPair,
        language: AppLanguage,
        categoryLabel: String,
        previousUsedWordIds: Set<String> = emptySet(),
        previousUsedQuestionIds: Set<String> = emptySet(),
        previousSpecialRoles: Map<String, PlayerRole> = emptyMap(),
        existingMatchScores: Map<String, Int>? = null,
        matchRound: Int = 1,
        sessionId: String = generateId(),
        previousStarterPlayerId: String? = null,
    ): GameSession {
        val dist = calculateRoleDistribution(config)
        val specialRoles = mutableListOf<PlayerRole>().apply {
            repeat(dist.imposters) { add(PlayerRole.IMPOSTER) }
            repeat(dist.undercover) { add(PlayerRole.UNDERCOVER) }
            repeat(dist.mrWhite) { add(PlayerRole.MR_WHITE) }
        }

        val assignedRoles = MutableList(playerEntries.size) { PlayerRole.CIVILIAN }
        val availableIndices = playerEntries.indices.toMutableList()

        for (role in specialRoles.shuffled()) {
            val freshCandidates = availableIndices.filter { idx ->
                val normName = playerEntries[idx].name.trim().lowercase()
                previousSpecialRoles[normName] != role
            }
            val pool = freshCandidates.ifEmpty { availableIndices }
            val chosenIdx = pool[Random.nextInt(pool.size)]
            assignedRoles[chosenIdx] = role
            availableIndices.remove(chosenIdx)
        }

        val civWord = wordPair.resolveCivilianWord(language)
        val altWord = wordPair.resolveAltWord(language)
        val swapPair = config.mode == GameMode.UNDERCOVER && Random.nextBoolean()
        val finalCivWord = if (swapPair) altWord else civWord
        val finalAltWord = if (swapPair) civWord else altWord

        val players = playerEntries.mapIndexed { index, entry ->
            val role = assignedRoles[index]
            val secretWord = when (role) {
                PlayerRole.CIVILIAN -> finalCivWord
                PlayerRole.UNDERCOVER -> finalAltWord
                else -> null
            }
            GamePlayer(
                id = entry.id,
                name = entry.name.trim(),
                avatarIndex = entry.avatarIndex,
                colorIndex = entry.colorIndex,
                seatOrder = index,
                role = role,
                secretWord = secretWord,
            )
        }

        val guidedQuestions = QuestionDatabase.selectGuidedQuestions(
            category = wordPair.category,
            mode = config.mode,
            difficulty = config.difficulty,
            count = config.questionsPerRound.count,
            usedQuestionIds = previousUsedQuestionIds,
        )
        val guidedIds = guidedQuestions.map { it.id }
        val guidedTexts = guidedQuestions.map { it.resolveText(language) }
        val updatedUsedQuestions = (previousUsedQuestionIds + guidedIds).toList()
        val initialMatchScores = existingMatchScores?.toMap() ?: players.associate { it.id to 0 }
        val initialStarterSequence = buildRotatedCircleSequence(players.map { it.id }, previousStarterPlayerId)

        return GameSession(
            sessionId = sessionId,
            createdAtMillis = System.currentTimeMillis(),
            config = config,
            phase = GamePhase.ROLE_REVEAL_HANDOFF,
            currentRound = 1,
            matchRound = matchRound,
            matchTotalRounds = config.gameLength.rounds,
            matchScores = initialMatchScores,
            wordPairId = wordPair.id,
            wordCategory = wordPair.category,
            civilianWord = finalCivWord,
            altWord = finalAltWord,
            categoryName = categoryLabel,
            question1Text = guidedTexts.getOrNull(0),
            question2Text = guidedTexts.getOrNull(1),
            guidedQuestionIds = guidedIds,
            guidedQuestionTexts = guidedTexts,
            currentQuestionIndex = 0,
            allQuestionsCompleted = false,
            usedQuestionIds = updatedUsedQuestions,
            players = players,
            speakerSequenceIds = initialStarterSequence,
            remainingSeconds = config.discussionSeconds,
            usedWordIds = (previousUsedWordIds + wordPair.id).toList(),
        )
    }

    fun revealCurrentPlayerRole(session: GameSession): GameSession =
        if (session.phase == GamePhase.ROLE_REVEAL_HANDOFF) session.copy(phase = GamePhase.ROLE_REVEAL_SHOWN) else session

    fun hideCurrentPlayerRole(session: GameSession): GameSession =
        if (session.phase == GamePhase.ROLE_REVEAL_SHOWN) session.copy(phase = GamePhase.ROLE_REVEAL_HANDOFF) else session

    fun acknowledgeCurrentPlayerRole(session: GameSession): GameSession {
        if (session.phase != GamePhase.ROLE_REVEAL_SHOWN && session.phase != GamePhase.ROLE_REVEAL_HANDOFF) {
            return session
        }
        val idx = session.currentRevealIndex.coerceIn(0, (session.players.size - 1).coerceAtLeast(0))
        val updatedPlayers = session.players.mapIndexed { i, p ->
            if (i == idx) p.copy(hasViewedRole = true) else p
        }
        val nextIndex = idx + 1
        return if (nextIndex >= updatedPlayers.size) {
            session.copy(players = updatedPlayers, phase = GamePhase.READY_TO_PLAY)
        } else {
            session.copy(players = updatedPlayers, currentRevealIndex = nextIndex, phase = GamePhase.ROLE_REVEAL_HANDOFF)
        }
    }

    fun beginActionRound(session: GameSession): GameSession {
        val aliveIds = session.players.filter { it.isAlive }.map { it.id }
        val existingValid = session.speakerSequenceIds.filter { it in aliveIds }
        val seq = when {
            session.speakingOrder == SpeakingOrder.RANDOM -> aliveIds.shuffled()
            existingValid.size == aliveIds.size && aliveIds.isNotEmpty() -> existingValid
            else -> buildRotatedCircleSequence(aliveIds, null)
        }
        val duration = session.config.discussionSeconds.coerceAtLeast(30)
        return session.copy(
            phase = GamePhase.GUIDED_QUESTION,
            speakerSequenceIds = seq,
            activeSpeakerIndex = 0,
            currentQuestionIndex = 0,
            allQuestionsCompleted = false,
            remainingSeconds = duration,
            timerRunning = true,
        )
    }

    fun getGuidedSpeakerOrder(session: GameSession): List<GamePlayer> {
        val alivePlayers = session.players.filter { it.isAlive }
        val aliveMap = alivePlayers.associateBy { it.id }
        val ordered = session.speakerSequenceIds.mapNotNull { aliveMap[it] }
        return if (ordered.size == alivePlayers.size && alivePlayers.isNotEmpty()) ordered else alivePlayers
    }

    fun stopDiscussionAndStartVoting(session: GameSession): GameSession {
        val alivePlayers = session.players.filter { it.isAlive }
        return session.copy(
            allQuestionsCompleted = true,
            phase = GamePhase.VOTE_HANDOFF,
            currentVoterIndex = 0,
            currentVotes = emptyMap(),
            eligibleCandidateIds = alivePlayers.map { it.id },
            isRunoffVote = false,
            tiedCandidateIds = emptyList(),
            timerRunning = false,
            remainingSeconds = 0,
        )
    }

    fun startVoting(session: GameSession): GameSession {
        val canStartRunoff =
            (session.phase == GamePhase.READY_TO_VOTE && session.isRunoffVote && session.tiedCandidateIds.isNotEmpty()) ||
                (session.phase == GamePhase.VOTE_RESULT && session.lastVoteWasTie && session.tiedCandidateIds.isNotEmpty() && !session.isRunoffVote)
        val alivePlayers = session.players.filter { it.isAlive }
        val eligibleCandidates = if (canStartRunoff) {
            session.tiedCandidateIds.filter { cid -> alivePlayers.any { it.id == cid } }
        } else {
            alivePlayers.map { it.id }
        }
        return session.copy(
            phase = GamePhase.VOTE_HANDOFF,
            timerRunning = false,
            currentVoterIndex = 0,
            currentVotes = emptyMap(),
            eligibleCandidateIds = eligibleCandidates,
            isRunoffVote = canStartRunoff,
        )
    }

    fun getCurrentVoter(session: GameSession): GamePlayer? {
        val alivePlayers = session.players.filter { it.isAlive }
        return alivePlayers.getOrNull(session.currentVoterIndex)
    }

    fun openVoterBallot(session: GameSession): GameSession {
        if (session.phase != GamePhase.VOTE_HANDOFF) return session
        return session.copy(phase = GamePhase.VOTE_SELECT)
    }

    fun castSecretVote(session: GameSession, targetId: String): GameSession {
        if (session.phase != GamePhase.VOTE_SELECT) return session
        val alivePlayers = session.players.filter { it.isAlive }
        val voter = alivePlayers.getOrNull(session.currentVoterIndex) ?: return session
        if (targetId == voter.id) return session
        val eligible = if (session.isRunoffVote && session.tiedCandidateIds.isNotEmpty()) {
            alivePlayers.filter { it.id in session.tiedCandidateIds }
        } else {
            alivePlayers
        }
        if (eligible.none { it.id == targetId }) return session

        val updatedVotes = session.currentVotes + (voter.id to targetId)
        val isLastVoter = session.currentVoterIndex + 1 >= alivePlayers.size

        if (!isLastVoter) {
            return session.copy(
                currentVotes = updatedVotes,
                phase = GamePhase.VOTE_NEUTRAL_PASS,
            )
        }

        // All alive players voted — tally secret ballots
        val counts = mutableMapOf<String, Int>()
        eligible.forEach { counts[it.id] = 0 }
        updatedVotes.values.forEach { votedId ->
            counts[votedId] = (counts[votedId] ?: 0) + 1
        }
        val maxVotes = counts.values.maxOrNull() ?: 0
        val topIds = counts.filterValues { it == maxVotes && maxVotes > 0 }.keys.toList()
        val voteEntries = updatedVotes.map { (vId, tId) ->
            com.example.data.VoteEntry(
                voterId = vId,
                targetId = tId,
                round = session.currentRound,
                isRunoff = session.isRunoffVote,
            )
        }

        if (topIds.size != 1) {
            // Tie occurred!
            val histEntry = RoundHistoryEntry(
                round = session.currentRound,
                isRunoff = session.isRunoffVote,
                voteCounts = counts,
                eliminatedPlayerId = null,
                eliminatedRole = null,
                votes = voteEntries,
                wasTie = true,
            )
            return session.copy(
                phase = GamePhase.VOTE_RESULT,
                currentVotes = emptyMap(),
                lastVoteCounts = counts,
                lastRevealedBallots = updatedVotes,
                lastVoteWasTie = true,
                lastEliminatedPlayerId = null,
                tiedCandidateIds = if (session.isRunoffVote) emptyList() else topIds,
                history = session.history + histEntry,
            )
        }

        val eliminatedId = topIds.first()
        val target = session.players.firstOrNull { it.id == eliminatedId } ?: return session
        val updatedPlayers = session.players.map { if (it.id == target.id) it.copy(isAlive = false) else it }
        val histEntry = RoundHistoryEntry(
            round = session.currentRound,
            isRunoff = session.isRunoffVote,
            voteCounts = counts,
            eliminatedPlayerId = target.id,
            eliminatedRole = target.role,
            votes = voteEntries,
            wasTie = false,
        )
        return session.copy(
            players = updatedPlayers,
            phase = GamePhase.VOTE_RESULT,
            currentVotes = emptyMap(),
            lastVoteCounts = counts,
            lastRevealedBallots = updatedVotes,
            lastVoteWasTie = false,
            lastEliminatedPlayerId = target.id,
            tiedCandidateIds = emptyList(),
            history = session.history + histEntry,
        )
    }

    fun advanceToNextVoter(session: GameSession): GameSession {
        if (session.phase != GamePhase.VOTE_NEUTRAL_PASS) return session
        val alivePlayers = session.players.filter { it.isAlive }
        val nextIdx = (session.currentVoterIndex + 1).coerceAtMost((alivePlayers.size - 1).coerceAtLeast(0))
        return session.copy(
            currentVoterIndex = nextIdx,
            phase = GamePhase.VOTE_HANDOFF,
        )
    }

    fun proceedAfterVoteResult(
        session: GameSession,
        scoring: ScoringConfig,
        language: AppLanguage = AppLanguage.SERBIAN_LATIN,
    ): GameSession {
        if (session.lastVoteWasTie) {
            return if (session.tiedCandidateIds.isNotEmpty() && !session.isRunoffVote) {
                session.copy(
                    phase = GamePhase.VOTE_HANDOFF,
                    isRunoffVote = true,
                    currentVoterIndex = 0,
                    currentVotes = emptyMap(),
                    eligibleCandidateIds = session.tiedCandidateIds,
                    timerRunning = false,
                )
            } else {
                advanceToNextGuidedRound(session, language)
            }
        }

        val eliminated = session.players.firstOrNull { it.id == session.lastEliminatedPlayerId }
        if (eliminated != null && (eliminated.role == PlayerRole.IMPOSTER || eliminated.role == PlayerRole.MR_WHITE)) {
            return session.copy(
                phase = GamePhase.GUESS_WORD,
                guessingPlayerId = eliminated.id,
                lastGuessText = null,
                lastGuessCorrect = null,
            )
        }

        val winner = evaluateVictory(session)
        return if (winner != null) {
            finalizeRoundOutcome(session, winner, scoring, wonByGuess = false, successfulGuesserId = null)
        } else {
            advanceToNextGuidedRound(session, language)
        }
    }

    fun submitSecretWordGuess(
        session: GameSession,
        guess: String,
        scoring: ScoringConfig,
        language: AppLanguage = AppLanguage.SERBIAN_LATIN,
    ): GameSession {
        if (session.phase != GamePhase.GUESS_WORD) return session
        val guesser = session.players.firstOrNull { it.id == session.guessingPlayerId } ?: return session

        val trimmed = guess.trim()
        val isCorrect = trimmed.isNotEmpty() && normalizeWord(trimmed) == normalizeWord(session.civilianWord)
        val updated = session.copy(lastGuessText = trimmed, lastGuessCorrect = isCorrect)

        if (isCorrect) {
            val winnerTeam = when (guesser.role) {
                PlayerRole.IMPOSTER -> WinnerTeam.IMPOSTER
                PlayerRole.MR_WHITE -> WinnerTeam.MR_WHITE
                else -> WinnerTeam.CIVILIANS
            }
            return finalizeRoundOutcome(updated, winnerTeam, scoring, wonByGuess = true, successfulGuesserId = guesser.id)
        }

        val winner = evaluateVictory(updated)
        return if (winner != null) {
            finalizeRoundOutcome(updated, winner, scoring, wonByGuess = false, successfulGuesserId = null)
        } else {
            advanceToNextGuidedRound(updated, language)
        }
    }

    fun evaluateVictory(session: GameSession): WinnerTeam? {
        if (session.players.all { it.isAlive }) return null
        val alive = session.players.filter { it.isAlive }
        val aliveCivilians = alive.count { it.role == PlayerRole.CIVILIAN }
        val aliveImposters = alive.count { it.role == PlayerRole.IMPOSTER }
        val aliveUndercover = alive.count { it.role == PlayerRole.UNDERCOVER }

        return if (session.config.mode == GameMode.CLASSIC_IMPOSTER) {
            when {
                aliveImposters == 0 -> WinnerTeam.CIVILIANS
                aliveImposters >= aliveCivilians -> WinnerTeam.IMPOSTER
                else -> null
            }
        } else {
            when {
                aliveUndercover == 0 -> WinnerTeam.CIVILIANS
                aliveUndercover >= aliveCivilians -> WinnerTeam.UNDERCOVER
                else -> null
            }
        }
    }

    fun finalizeRoundOutcome(
        session: GameSession,
        winnerTeam: WinnerTeam,
        scoring: ScoringConfig,
        wonByGuess: Boolean,
        successfulGuesserId: String?,
    ): GameSession {
        val winnerIds = when (winnerTeam) {
            WinnerTeam.CIVILIANS -> session.players.filter { it.role == PlayerRole.CIVILIAN }.map { it.id }
            WinnerTeam.IMPOSTER -> session.players.filter { it.role == PlayerRole.IMPOSTER }.map { it.id }
            WinnerTeam.UNDERCOVER -> session.players.filter { it.role == PlayerRole.UNDERCOVER }.map { it.id }
            WinnerTeam.MR_WHITE -> if (successfulGuesserId != null) {
                listOf(successfulGuesserId)
            } else {
                session.players.filter { it.role == PlayerRole.MR_WHITE }.map { it.id }
            }
        }

        val breakdowns = session.players.associate { player ->
            val winPoints = when {
                winnerTeam == WinnerTeam.CIVILIANS && player.role == PlayerRole.CIVILIAN -> scoring.civilianWinPoints
                winnerTeam == WinnerTeam.IMPOSTER && player.role == PlayerRole.IMPOSTER && !wonByGuess -> scoring.imposterSurvivePoints
                winnerTeam == WinnerTeam.UNDERCOVER && player.role == PlayerRole.UNDERCOVER -> scoring.undercoverSurvivePoints
                else -> 0
            }
            val guessBonusPoints = if (wonByGuess && player.id == successfulGuesserId) {
                if (player.role == PlayerRole.IMPOSTER) scoring.imposterGuessWinPoints else scoring.mrWhiteGuessWinPoints
            } else 0
            player.id to ScoreBreakdown(winPoints, guessBonusPoints)
        }

        val updatedPlayers = session.players.map { p ->
            p.copy(roundScore = breakdowns[p.id]?.total ?: 0)
        }
        val updatedMatchScores = session.players.associate { p ->
            p.id to ((session.matchScores[p.id] ?: 0) + (breakdowns[p.id]?.total ?: 0))
        }
        val isFinalRound = session.matchRound >= session.matchTotalRounds

        return session.copy(
            players = updatedPlayers,
            phase = if (isFinalRound) GamePhase.VICTORY else GamePhase.ROUND_SUMMARY,
            winnerTeam = winnerTeam,
            winnerPlayerIds = winnerIds,
            playerScoreBreakdown = breakdowns,
            matchScores = updatedMatchScores,
            timerRunning = false,
        )
    }

    fun advanceToNextGuidedRound(session: GameSession, language: AppLanguage): GameSession {
        val aliveIds = session.players.filter { it.isAlive }.map { it.id }
        val previousStarterId =
            session.speakerSequenceIds.firstOrNull { it in aliveIds } ?: session.speakerSequenceIds.firstOrNull()
        val seq = if (session.speakingOrder == SpeakingOrder.RANDOM) {
            aliveIds.shuffled()
        } else {
            buildRotatedCircleSequence(aliveIds, previousStarterId)
        }
        val nextQuestions = QuestionDatabase.selectGuidedQuestions(
            category = session.wordCategory,
            mode = session.config.mode,
            difficulty = session.config.difficulty,
            count = session.config.questionsPerRound.count,
            usedQuestionIds = session.usedQuestionIds.toSet(),
        )
        val nextIds = nextQuestions.map { it.id }
        val nextTexts = nextQuestions.map { it.resolveText(language) }

        return session.copy(
            phase = GamePhase.GUIDED_QUESTION,
            currentRound = session.currentRound + 1,
            question1Text = nextTexts.getOrNull(0),
            question2Text = nextTexts.getOrNull(1),
            guidedQuestionIds = nextIds,
            guidedQuestionTexts = nextTexts,
            currentQuestionIndex = 0,
            allQuestionsCompleted = false,
            usedQuestionIds = (session.usedQuestionIds + nextIds).distinct(),
            speakerSequenceIds = seq,
            activeSpeakerIndex = 0,
            remainingSeconds = session.config.discussionSeconds.coerceAtLeast(30),
            timerRunning = true,
            currentVoterIndex = 0,
            currentVotes = emptyMap(),
            eligibleCandidateIds = emptyList(),
            tiedCandidateIds = emptyList(),
            isRunoffVote = false,
            lastVoteWasTie = false,
            guessingPlayerId = null,
        )
    }
}
