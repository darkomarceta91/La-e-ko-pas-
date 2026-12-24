package com.example.game.engine

import com.example.data.model.AppLanguage
import com.example.data.model.GameConfig
import com.example.data.model.GameMode
import com.example.data.model.GamePhase
import com.example.data.model.GamePlayer
import com.example.data.model.GameSession
import com.example.data.model.PlayerRole
import com.example.data.model.PlayerSetupEntry
import com.example.data.model.RoleDistribution
import com.example.data.model.RoundHistoryEntry
import com.example.data.model.ScoreBreakdown
import com.example.data.model.ScoringConfig
import com.example.data.model.SpeakingOrder
import com.example.data.model.VoteEntry
import com.example.data.model.WinnerTeam
import com.example.data.model.WordPair
import com.example.data.words.QuestionDatabase
import java.util.UUID
import kotlin.random.Random

object GameEngine {

    fun calculateRoleDistribution(config: GameConfig): RoleDistribution {
        val count = config.playerCount.coerceIn(4, 6)
        // Mr. White replaces one Civilian and is ONLY allowed for 5 or 6 players
        val mrWhite = if (config.includeMrWhite && count >= 5) 1 else 0

        return when (config.mode) {
            GameMode.CLASSIC_IMPOSTER -> {
                RoleDistribution(
                    civilians = count - 1 - mrWhite,
                    imposters = 1,
                    mrWhite = mrWhite
                )
            }
            GameMode.UNDERCOVER -> {
                RoleDistribution(
                    civilians = count - 1 - mrWhite,
                    undercover = 1,
                    mrWhite = mrWhite
                )
            }
        }
    }

    fun isValidConfig(config: GameConfig): Boolean {
        if (config.playerCount !in 4..6) return false
        val dist = calculateRoleDistribution(config)
        return dist.total == config.playerCount && dist.civilians >= 2
    }

    fun validatePlayers(players: List<PlayerSetupEntry>): PlayerValidationResult {
        if (players.size !in 4..6) return PlayerValidationResult.InvalidCount
        if (players.any { it.name.trim().isEmpty() }) return PlayerValidationResult.EmptyName
        val normalized = players.map { it.name.trim().lowercase() }
        if (normalized.distinct().size != normalized.size) return PlayerValidationResult.DuplicateName
        return PlayerValidationResult.Valid
    }

    fun createSession(
        config: GameConfig,
        playerEntries: List<PlayerSetupEntry>,
        wordPair: WordPair,
        language: AppLanguage,
        allowEnglishFallback: Boolean,
        categoryLabel: String,
        previousUsedWordIds: Set<String> = emptySet(),
        previousUsedQuestionIds: Set<String> = emptySet(),
        previousSpecialRoles: Map<String, PlayerRole> = emptyMap(),
        existingMatchScores: Map<String, Int>? = null,
        matchRound: Int = 1,
        sessionId: String = UUID.randomUUID().toString(),
        previousStarterPlayerId: String? = null,
        random: Random = Random.Default
    ): GameSession {
        require(config.playerCount in 4..6) { "Player count must be 4, 5, or 6." }
        require(playerEntries.size == config.playerCount) { "Player entries must match playerCount." }

        val dist = calculateRoleDistribution(config)
        val specialRoles = buildList {
            repeat(dist.imposters) { add(PlayerRole.IMPOSTER) }
            repeat(dist.undercover) { add(PlayerRole.UNDERCOVER) }
            repeat(dist.mrWhite) { add(PlayerRole.MR_WHITE) }
        }

        // Fairly avoid repeating the exact same special role for the same player consecutively
        val assignedRoles = MutableList(playerEntries.size) { PlayerRole.CIVILIAN }
        val availableIndices = playerEntries.indices.toMutableList()
        specialRoles.shuffled(random).forEach { role ->
            val freshCandidates = availableIndices.filter { idx ->
                val normName = playerEntries[idx].name.trim().lowercase()
                previousSpecialRoles[normName] != role
            }
            val pool = if (freshCandidates.isNotEmpty()) freshCandidates else availableIndices
            val chosenIdx = pool[random.nextInt(pool.size)]
            assignedRoles[chosenIdx] = role
            availableIndices.remove(chosenIdx)
        }

        val civWord = wordPair.resolveCivilian(language, allowEnglishFallback)
        val altWord = wordPair.resolveAlt(language, allowEnglishFallback)
        val swapPair = config.mode == GameMode.UNDERCOVER && random.nextBoolean()
        val finalCivWord = if (swapPair) altWord else civWord
        val finalAltWord = if (swapPair) civWord else altWord

        val players = playerEntries.mapIndexed { index, entry ->
            val role = assignedRoles[index]
            val secretWord = when (role) {
                PlayerRole.CIVILIAN -> finalCivWord
                PlayerRole.UNDERCOVER -> finalAltWord
                PlayerRole.IMPOSTER, PlayerRole.MR_WHITE -> null
            }
            GamePlayer(
                id = entry.id,
                name = entry.name.trim(),
                avatarIndex = entry.avatarIndex,
                colorIndex = entry.colorIndex,
                seatOrder = index,
                role = role,
                secretWord = secretWord,
                isAlive = true,
                hasViewedRole = false
            )
        }

        // Guided host selects non-repeating questions suited to category, mode, and difficulty for EVERY mode
        val guidedQuestions = QuestionDatabase.selectGuidedQuestions(
            category = wordPair.category,
            mode = config.mode,
            difficulty = config.difficulty,
            count = config.questionsPerRound.count,
            usedQuestionIds = previousUsedQuestionIds,
            random = random
        )
        val guidedIds = guidedQuestions.map { it.id }
        val guidedTexts = guidedQuestions.map { it.resolve(language) }
        val updatedUsedQuestions = (previousUsedQuestionIds + guidedIds).toList()

        val initialMatchScores = existingMatchScores ?: players.associate { it.id to 0 }
        val initialStarterSequence = buildRotatedCircleSequence(
            aliveIds = players.map { it.id },
            previousStarterId = previousStarterPlayerId,
            random = random
        )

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
            currentRevealIndex = 0,
            speakingOrder = SpeakingOrder.LIST_ORDER,
            speakerSequenceIds = initialStarterSequence,
            activeSpeakerIndex = 0,
            remainingSeconds = config.discussionSeconds,
            timerRunning = false,
            usedWordIds = (previousUsedWordIds + wordPair.id).toList()
        )
    }

    fun revealCurrentPlayerRole(session: GameSession): GameSession {
        if (session.phase != GamePhase.ROLE_REVEAL_HANDOFF) return session
        return session.copy(phase = GamePhase.ROLE_REVEAL_SHOWN)
    }

    fun hideCurrentPlayerRole(session: GameSession): GameSession {
        if (session.phase != GamePhase.ROLE_REVEAL_SHOWN) return session
        return session.copy(phase = GamePhase.ROLE_REVEAL_HANDOFF)
    }

    fun acknowledgeCurrentPlayerRole(session: GameSession): GameSession {
        if (session.phase != GamePhase.ROLE_REVEAL_SHOWN && session.phase != GamePhase.ROLE_REVEAL_HANDOFF) {
            return session
        }
        val idx = session.currentRevealIndex.coerceIn(0, session.players.lastIndex)
        val updatedPlayers = session.players.mapIndexed { i, p ->
            if (i == idx) p.copy(hasViewedRole = true) else p
        }
        val nextIndex = idx + 1
        return if (nextIndex >= updatedPlayers.size) {
            session.copy(players = updatedPlayers, phase = GamePhase.READY_TO_PLAY)
        } else {
            session.copy(
                players = updatedPlayers,
                currentRevealIndex = nextIndex,
                phase = GamePhase.ROLE_REVEAL_HANDOFF
            )
        }
    }

    /**
     * Begins the structured guided question rounds after all players viewed their secret cards.
     */
    fun beginActionRound(session: GameSession, random: Random = Random.Default): GameSession {
        val aliveIds = session.players.filter { it.isAlive }.map { it.id }
        val existingValid = session.speakerSequenceIds.filter { it in aliveIds }
        val seq = when {
            session.speakingOrder == SpeakingOrder.RANDOM -> aliveIds.shuffled(random)
            existingValid.size == aliveIds.size && aliveIds.isNotEmpty() -> existingValid
            else -> buildRotatedCircleSequence(aliveIds, previousStarterId = null, random = random)
        }
        return session.copy(
            phase = GamePhase.GUIDED_QUESTION,
            speakerSequenceIds = seq,
            activeSpeakerIndex = 0,
            currentQuestionIndex = 0,
            allQuestionsCompleted = false,
            timerRunning = false
        )
    }

    /**
     * Returns the alive players in the exact circular speaking order for the current question.
     * Index 0 is the player who MUST start answering first for this question.
     */
    fun getGuidedSpeakerOrder(session: GameSession): List<GamePlayer> {
        val aliveMap = session.players.filter { it.isAlive }.associateBy { it.id }
        val ordered = session.speakerSequenceIds.mapNotNull { aliveMap[it] }
        return if (ordered.size == aliveMap.size && ordered.isNotEmpty()) {
            ordered
        } else {
            session.players.filter { it.isAlive }
        }
    }

    /**
     * Returns the current player expected to answer verbally in the guided question round.
     */
    fun getCurrentGuidedSpeaker(session: GameSession): GamePlayer? {
        return getGuidedSpeakerOrder(session).getOrNull(session.activeSpeakerIndex)
    }

    /**
     * Advances the shared table question round after everyone answered aloud in turn.
     * Rotates the starting player so a different person answers first on each question.
     * After the final question, transitions into the private voting phase (VOTE_HANDOFF).
     */
    fun advanceGuidedQuestion(session: GameSession, random: Random = Random.Default): GameSession {
        if (session.phase != GamePhase.GUIDED_QUESTION) return session
        val totalQuestions = session.guidedQuestionTexts.size.coerceAtLeast(1)
        val nextQuestionIdx = session.currentQuestionIndex + 1

        return if (nextQuestionIdx < totalQuestions) {
            val aliveIds = session.players.filter { it.isAlive }.map { it.id }
            val previousStarterId = session.speakerSequenceIds.firstOrNull { it in aliveIds }
            val rotatedSeq = buildRotatedCircleSequence(
                aliveIds = aliveIds,
                previousStarterId = previousStarterId,
                random = random
            )
            session.copy(
                currentQuestionIndex = nextQuestionIdx,
                speakerSequenceIds = rotatedSeq,
                activeSpeakerIndex = 0,
                phase = GamePhase.GUIDED_QUESTION,
                timerRunning = false
            )
        } else {
            val alivePlayers = session.players.filter { it.isAlive }
            session.copy(
                allQuestionsCompleted = true,
                phase = GamePhase.VOTE_HANDOFF,
                currentVoterIndex = 0,
                currentVotes = emptyMap(),
                eligibleCandidateIds = alivePlayers.map { it.id },
                isRunoffVote = false,
                tiedCandidateIds = emptyList(),
                timerRunning = false
            )
        }
    }

    fun toggleSpeakingOrder(session: GameSession, order: SpeakingOrder, random: Random = Random.Default): GameSession {
        val aliveIds = session.players.filter { it.isAlive }.map { it.id }
        val seq = if (order == SpeakingOrder.RANDOM) aliveIds.shuffled(random) else aliveIds
        return session.copy(speakingOrder = order, speakerSequenceIds = seq, activeSpeakerIndex = 0)
    }

    /**
     * Starts sequential private voting. Refuses to start before all guided question rounds
     * finish unless this is a host-triggered runoff revote after a tie.
     */
    fun startVoting(session: GameSession): GameSession {
        val canStartRunoff = (session.phase == GamePhase.READY_TO_VOTE && session.isRunoffVote && session.tiedCandidateIds.isNotEmpty()) ||
            (session.phase == GamePhase.VOTE_RESULT && session.lastVoteWasTie && session.tiedCandidateIds.isNotEmpty() && !session.isRunoffVote)
        val canStartNormal = session.allQuestionsCompleted || session.phase == GamePhase.READY_TO_VOTE

        if (!canStartNormal && !canStartRunoff) {
            return session
        }

        val alivePlayers = session.players.filter { it.isAlive }
        val isRunoff = canStartRunoff
        val eligibleCandidates = if (isRunoff) {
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
            isRunoffVote = isRunoff
        )
    }

    fun confirmVoterIdentity(session: GameSession): GameSession {
        if (session.phase != GamePhase.VOTE_HANDOFF) return session
        return session.copy(phase = GamePhase.VOTE_SELECT)
    }

    fun getCurrentVoter(session: GameSession): GamePlayer? {
        val alive = session.players.filter { it.isAlive }
        return alive.getOrNull(session.currentVoterIndex)
    }

    fun getEligibleCandidatesForVoter(session: GameSession, voterId: String): List<GamePlayer> {
        val pool = session.eligibleCandidateIds.toSet()
        return session.players.filter { p -> p.isAlive && pool.contains(p.id) && p.id != voterId }
    }

    fun castVote(
        session: GameSession,
        voterId: String,
        targetId: String
    ): GameSession {
        if (session.phase != GamePhase.VOTE_SELECT) return session
        val alivePlayers = session.players.filter { it.isAlive }
        val currentVoter = alivePlayers.getOrNull(session.currentVoterIndex) ?: return session
        if (currentVoter.id != voterId) return session
        if (session.currentVotes.containsKey(voterId)) return session
        if (voterId == targetId) return session
        val allowed = getEligibleCandidatesForVoter(session, voterId).map { it.id }.toSet()
        if (!allowed.contains(targetId)) return session

        val updatedVotes = session.currentVotes + (voterId to targetId)
        val nextVoterIndex = session.currentVoterIndex + 1

        return if (nextVoterIndex < alivePlayers.size) {
            session.copy(
                currentVotes = updatedVotes,
                currentVoterIndex = nextVoterIndex,
                phase = GamePhase.VOTE_NEUTRAL_PASS
            )
        } else {
            resolveVotes(session.copy(currentVotes = updatedVotes))
        }
    }

    /**
     * Records a single group consensus vote eliminating [targetId] directly without
     * secret one-by-one phone passing.
     */
    fun castGroupVote(
        session: GameSession,
        targetId: String
    ): GameSession {
        val validPhases = setOf(GamePhase.VOTE_HANDOFF, GamePhase.VOTE_SELECT, GamePhase.READY_TO_VOTE)
        if (session.phase !in validPhases) return session
        val alivePlayers = session.players.filter { it.isAlive }
        val target = alivePlayers.find { it.id == targetId } ?: return session
        val isRunoffRestricted = session.isRunoffVote && session.tiedCandidateIds.isNotEmpty()
        if (isRunoffRestricted && target.id !in session.tiedCandidateIds) return session

        val updatedPlayers = session.players.map {
            if (it.id == target.id) it.copy(isAlive = false) else it
        }
        val counts = alivePlayers.associate { it.id to if (it.id == target.id) 1 else 0 }
        val histEntry = RoundHistoryEntry(
            round = session.currentRound,
            isRunoff = session.isRunoffVote,
            voteCounts = counts,
            eliminatedPlayerId = target.id,
            eliminatedRole = target.role,
            votes = emptyList(),
            wasTie = false
        )
        return session.copy(
            players = updatedPlayers,
            phase = GamePhase.VOTE_RESULT,
            lastVoteCounts = counts,
            lastRevealedBallots = emptyMap(),
            lastVoteWasTie = false,
            lastEliminatedPlayerId = target.id,
            tiedCandidateIds = emptyList(),
            currentVotes = emptyMap(),
            history = session.history + histEntry
        )
    }

    fun advanceFromNeutralPass(session: GameSession): GameSession {
        if (session.phase != GamePhase.VOTE_NEUTRAL_PASS) return session
        return session.copy(phase = GamePhase.VOTE_HANDOFF)
    }

    fun resolveVotes(session: GameSession): GameSession {
        val counts = mutableMapOf<String, Int>()
        session.eligibleCandidateIds.forEach { counts[it] = 0 }
        session.currentVotes.values.forEach { targetId ->
            counts[targetId] = (counts[targetId] ?: 0) + 1
        }
        val maxVotes = counts.values.maxOrNull() ?: 0
        val topIds = counts.filterValues { it == maxVotes && maxVotes > 0 }.keys.toList()
        val voteEntries = session.currentVotes.map { (v, t) ->
            VoteEntry(voterId = v, targetId = t, round = session.currentRound, isRunoff = session.isRunoffVote)
        }

        return if (topIds.size > 1) {
            val histEntry = RoundHistoryEntry(
                round = session.currentRound,
                isRunoff = session.isRunoffVote,
                voteCounts = counts.toMap(),
                eliminatedPlayerId = null,
                eliminatedRole = null,
                votes = voteEntries,
                wasTie = true
            )
            if (!session.isRunoffVote) {
                session.copy(
                    phase = GamePhase.VOTE_RESULT,
                    lastVoteCounts = counts.toMap(),
                    lastRevealedBallots = session.currentVotes,
                    lastVoteWasTie = true,
                    lastEliminatedPlayerId = null,
                    tiedCandidateIds = topIds,
                    history = session.history + histEntry
                )
            } else {
                // Second tie -> deadlock, nobody eliminated
                session.copy(
                    phase = GamePhase.VOTE_RESULT,
                    lastVoteCounts = counts.toMap(),
                    lastRevealedBallots = session.currentVotes,
                    lastVoteWasTie = true,
                    lastEliminatedPlayerId = null,
                    tiedCandidateIds = emptyList(),
                    isRunoffVote = true,
                    history = session.history + histEntry
                )
            }
        } else {
            val eliminatedId = topIds.firstOrNull()
            val eliminatedPlayer = session.players.find { it.id == eliminatedId }
            val updatedPlayers = session.players.map {
                if (it.id == eliminatedId) it.copy(isAlive = false) else it
            }
            val histEntry = RoundHistoryEntry(
                round = session.currentRound,
                isRunoff = session.isRunoffVote,
                voteCounts = counts.toMap(),
                eliminatedPlayerId = eliminatedId,
                eliminatedRole = eliminatedPlayer?.role,
                votes = voteEntries,
                wasTie = false
            )
            session.copy(
                players = updatedPlayers,
                phase = GamePhase.VOTE_RESULT,
                lastVoteCounts = counts.toMap(),
                lastRevealedBallots = session.currentVotes,
                lastVoteWasTie = false,
                lastEliminatedPlayerId = eliminatedId,
                tiedCandidateIds = emptyList(),
                history = session.history + histEntry
            )
        }
    }

    fun proceedAfterVoteResult(
        session: GameSession,
        scoring: ScoringConfig,
        language: AppLanguage = AppLanguage.SERBIAN_LATIN,
        random: Random = Random.Default
    ): GameSession {
        if (session.lastVoteWasTie) {
            return if (session.tiedCandidateIds.isNotEmpty() && !session.isRunoffVote) {
                // Host-guided tie transition straight into the secret revote
                session.copy(
                    phase = GamePhase.READY_TO_VOTE,
                    isRunoffVote = true,
                    timerRunning = false
                )
            } else {
                advanceToNextGuidedRound(session, language, random)
            }
        }

        val eliminated = session.players.find { it.id == session.lastEliminatedPlayerId }
        if (eliminated != null && (eliminated.role == PlayerRole.IMPOSTER || eliminated.role == PlayerRole.MR_WHITE)) {
            return session.copy(
                phase = GamePhase.GUESS_WORD,
                guessingPlayerId = eliminated.id,
                lastGuessText = null,
                lastGuessCorrect = null
            )
        }

        val winner = evaluateVictory(session)
        return if (winner != null) {
            finalizeRoundOutcome(session, winner, scoring, wonByGuess = false, successfulGuesserId = null)
        } else {
            advanceToNextGuidedRound(session, language, random)
        }
    }

    fun submitSecretWordGuess(
        session: GameSession,
        guess: String,
        scoring: ScoringConfig,
        language: AppLanguage = AppLanguage.SERBIAN_LATIN,
        random: Random = Random.Default
    ): GameSession {
        if (session.phase != GamePhase.GUESS_WORD) return session
        val guesser = session.players.find { it.id == session.guessingPlayerId } ?: return session
        val trimmed = guess.trim()
        val isCorrect = trimmed.isNotEmpty() &&
            normalizeWord(trimmed) == normalizeWord(session.civilianWord)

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
            advanceToNextGuidedRound(updated, language, random)
        }
    }

    fun evaluateVictory(session: GameSession): WinnerTeam? {
        if (session.players.all { it.isAlive }) return null

        val alive = session.players.filter { it.isAlive }
        val aliveCivilians = alive.count { it.role == PlayerRole.CIVILIAN }
        val aliveImposters = alive.count { it.role == PlayerRole.IMPOSTER }
        val aliveUndercover = alive.count { it.role == PlayerRole.UNDERCOVER }

        return when (session.config.mode) {
            GameMode.CLASSIC_IMPOSTER -> {
                when {
                    aliveImposters == 0 -> WinnerTeam.CIVILIANS
                    aliveImposters >= aliveCivilians -> WinnerTeam.IMPOSTER
                    else -> null
                }
            }
            GameMode.UNDERCOVER -> {
                when {
                    aliveUndercover == 0 -> WinnerTeam.CIVILIANS
                    aliveUndercover >= aliveCivilians -> WinnerTeam.UNDERCOVER
                    else -> null
                }
            }
        }
    }

    private fun finalizeRoundOutcome(
        session: GameSession,
        winnerTeam: WinnerTeam,
        scoring: ScoringConfig,
        wonByGuess: Boolean,
        successfulGuesserId: String?
    ): GameSession {
        val winnerIds = when (winnerTeam) {
            WinnerTeam.CIVILIANS -> session.players.filter { it.role == PlayerRole.CIVILIAN }.map { it.id }
            WinnerTeam.IMPOSTER -> session.players.filter { it.role == PlayerRole.IMPOSTER }.map { it.id }
            WinnerTeam.UNDERCOVER -> session.players.filter { it.role == PlayerRole.UNDERCOVER }.map { it.id }
            WinnerTeam.MR_WHITE -> {
                if (successfulGuesserId != null) listOf(successfulGuesserId)
                else session.players.filter { it.role == PlayerRole.MR_WHITE }.map { it.id }
            }
        }.toSet()

        val breakdowns = session.players.associate { player ->
            val winPts = when (winnerTeam) {
                WinnerTeam.CIVILIANS -> if (player.role == PlayerRole.CIVILIAN) scoring.civilianWinPoints else 0
                WinnerTeam.IMPOSTER -> if (player.role == PlayerRole.IMPOSTER && !wonByGuess) scoring.imposterSurvivePoints else 0
                WinnerTeam.UNDERCOVER -> if (player.role == PlayerRole.UNDERCOVER) scoring.undercoverSurvivePoints else 0
                WinnerTeam.MR_WHITE -> 0
            }
            val guessPts = if (wonByGuess && player.id == successfulGuesserId) {
                if (player.role == PlayerRole.IMPOSTER) scoring.imposterGuessWinPoints
                else scoring.mrWhiteGuessWinPoints
            } else 0
            player.id to ScoreBreakdown(winPoints = winPts, guessBonusPoints = guessPts)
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
            winnerPlayerIds = winnerIds.toList(),
            playerScoreBreakdown = breakdowns,
            matchScores = updatedMatchScores,
            timerRunning = false
        )
    }

    private fun advanceToNextGuidedRound(
        session: GameSession,
        language: AppLanguage,
        random: Random
    ): GameSession {
        val aliveIds = session.players.filter { it.isAlive }.map { it.id }
        val previousStarterId = session.speakerSequenceIds.firstOrNull { it in aliveIds }
            ?: session.speakerSequenceIds.firstOrNull()
        val seq = if (session.speakingOrder == SpeakingOrder.RANDOM) {
            aliveIds.shuffled(random)
        } else {
            buildRotatedCircleSequence(
                aliveIds = aliveIds,
                previousStarterId = previousStarterId,
                random = random
            )
        }

        val nextQuestions = QuestionDatabase.selectGuidedQuestions(
            category = session.wordCategory,
            mode = session.config.mode,
            difficulty = session.config.difficulty,
            count = session.config.questionsPerRound.count,
            usedQuestionIds = session.usedQuestionIds.toSet(),
            random = random
        )
        val nextIds = nextQuestions.map { it.id }
        val nextTexts = nextQuestions.map { it.resolve(language) }

        return session.copy(
            phase = GamePhase.GUIDED_QUESTION,
            currentRound = session.currentRound + 1,
            question1Text = nextTexts.getOrNull(0),
            question2Text = nextTexts.getOrNull(1),
            guidedQuestionIds = nextIds,
            guidedQuestionTexts = nextTexts,
            currentQuestionIndex = 0,
            allQuestionsCompleted = false,
            usedQuestionIds = (session.usedQuestionIds + nextIds).toList(),
            speakerSequenceIds = seq,
            activeSpeakerIndex = 0,
            remainingSeconds = session.config.discussionSeconds,
            timerRunning = false,
            currentVoterIndex = 0,
            currentVotes = emptyMap(),
            eligibleCandidateIds = emptyList(),
            tiedCandidateIds = emptyList(),
            isRunoffVote = false,
            lastVoteWasTie = false,
            guessingPlayerId = null
        )
    }

    /**
     * Rotates the table circle so that the next alive player after [previousStarterId] starts first.
     * If there is no previous starter, picks a random starting position in the circle.
     */
    private fun buildRotatedCircleSequence(
        aliveIds: List<String>,
        previousStarterId: String?,
        random: Random
    ): List<String> {
        if (aliveIds.size <= 1) return aliveIds
        val prevIndex = if (previousStarterId != null) aliveIds.indexOf(previousStarterId) else -1
        val startIndex = if (prevIndex >= 0) {
            (prevIndex + 1) % aliveIds.size
        } else {
            random.nextInt(aliveIds.size)
        }
        return List(aliveIds.size) { offset -> aliveIds[(startIndex + offset) % aliveIds.size] }
    }

    private fun normalizeWord(raw: String): String {
        return raw.trim()
            .lowercase()
            .replace("č", "c")
            .replace("ć", "c")
            .replace("š", "s")
            .replace("ž", "z")
            .replace("đ", "dj")
            .replace(Regex("\\s+"), " ")
    }
}

sealed interface PlayerValidationResult {
    data object Valid : PlayerValidationResult
    data object InvalidCount : PlayerValidationResult
    data object EmptyName : PlayerValidationResult
    data object DuplicateName : PlayerValidationResult
}
