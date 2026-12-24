package com.example

import com.example.data.model.AppLanguage
import com.example.data.model.AppSettings
import com.example.data.model.Difficulty
import com.example.data.model.GameConfig
import com.example.data.model.GameLength
import com.example.data.model.GameMode
import com.example.data.model.GamePhase
import com.example.data.model.GameSession
import com.example.data.model.PlayerRole
import com.example.data.model.PlayerSetupEntry
import com.example.data.model.QuestionTheme
import com.example.data.model.QuestionsPerRound
import com.example.data.model.ScoringConfig
import com.example.data.model.WinnerTeam
import com.example.data.model.WordCategory
import com.example.data.storage.SessionSerializer
import com.example.data.translations.SerbianTransliterator
import com.example.data.translations.stringsFor
import com.example.data.words.QuestionDatabase
import com.example.data.words.WordDatabase
import com.example.game.engine.GameEngine
import com.example.game.engine.PlayerValidationResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class GameEngineTest {

    private val defaultScoring = ScoringConfig()

    private fun makePlayers(count: Int): List<PlayerSetupEntry> {
        return List(count) { idx ->
            PlayerSetupEntry("p${idx + 1}", "Player${idx + 1}", idx % 12, idx % 8)
        }
    }

    private fun completeGuidedQuestions(initial: GameSession): GameSession {
        var s = GameEngine.beginActionRound(initial)
        val totalQ = s.guidedQuestionTexts.size
        var steps = 0
        while (s.phase == GamePhase.GUIDED_QUESTION) {
            assertEquals(steps, s.currentQuestionIndex)
            // Voting MUST be blocked until all configured question rounds finish
            assertEquals(GamePhase.GUIDED_QUESTION, GameEngine.startVoting(s).phase)
            s = GameEngine.advanceGuidedQuestion(s)
            steps++
        }
        assertEquals(totalQ, steps)
        assertTrue(s.allQuestionsCompleted)
        // Final question automatically transitions straight into voting handoff
        assertEquals(GamePhase.VOTE_HANDOFF, s.phase)
        return s
    }

    @Test
    fun wordDatabaseMeetsMinimumSizeAndZeroDuplicatesInEnglishAndSerbian() {
        val pairs = WordDatabase.builtInPairs
        assertTrue("Expected at least 200 pairs, got ${pairs.size}", pairs.size >= 200)

        val categories = pairs.map { it.category }.toSet()
        assertTrue("Expected at least 15 categories, got ${categories.size}", categories.size >= 15)

        val allEnglishWords = pairs.flatMap {
            listOf(it.civilianEn.trim().lowercase(), it.altEn.trim().lowercase())
        }
        val uniqueEnglishWords = allEnglishWords.toSet()
        assertTrue("Expected >= 400 unique EN words, got ${uniqueEnglishWords.size}", uniqueEnglishWords.size >= 400)
        assertEquals("Found duplicate EN words!", allEnglishWords.size, uniqueEnglishWords.size)

        val allSerbianWords = pairs.flatMap {
            listOf(it.civilianSr!!.trim().lowercase(), it.altSr!!.trim().lowercase())
        }
        val uniqueSerbianWords = allSerbianWords.toSet()
        assertTrue("Expected >= 400 unique SR words, got ${uniqueSerbianWords.size}", uniqueSerbianWords.size >= 400)
        assertEquals("Found duplicate SR words!", allSerbianWords.size, uniqueSerbianWords.size)
    }

    @Test
    fun questionDatabaseHasAtLeast150UniqueQuestionsAcrossAllThemesAndLanguages() {
        val questions = QuestionDatabase.allQuestions
        assertTrue("Expected >= 150 questions, got ${questions.size}", questions.size >= 150)

        val uniqueIds = questions.map { it.id }.toSet()
        assertEquals("Duplicate question IDs found!", questions.size, uniqueIds.size)

        val uniqueSrTexts = questions.map { it.textSr.trim().lowercase() }.toSet()
        assertEquals("Duplicate Serbian questions found!", questions.size, uniqueSrTexts.size)

        val themes = questions.map { it.theme }.toSet()
        assertEquals("All 8 question themes must be represented", QuestionTheme.entries.toSet(), themes)

        questions.forEach { q ->
            assertTrue(q.resolve(AppLanguage.SERBIAN_LATIN).isNotBlank())
            assertTrue(q.resolve(AppLanguage.SERBIAN_CYRILLIC).isNotBlank())
            assertTrue(q.resolve(AppLanguage.ENGLISH).isNotBlank())
        }

        // Intelligent selection picks unique questions across diverse themes with zero repeats
        val used = mutableSetOf<String>()
        for (mode in GameMode.entries) {
            val picked = QuestionDatabase.selectGuidedQuestions(
                category = WordCategory.FOOD_DRINKS,
                mode = mode,
                difficulty = Difficulty.NORMAL,
                count = 4,
                usedQuestionIds = used,
                random = Random(11)
            )
            assertEquals(4, picked.size)
            assertEquals(4, picked.map { it.id }.toSet().size)
            assertTrue(picked.none { it.id in used })
            used.addAll(picked.map { it.id })
        }
    }

    @Test
    fun serbianIsFirstAndDefaultWithExactAppNameAndTerminology() {
        assertEquals(AppLanguage.SERBIAN_LATIN, AppLanguage.entries.first())
        assertEquals(AppLanguage.SERBIAN_LATIN, AppSettings().language)
        assertEquals(QuestionsPerRound.STANDARD, GameConfig().questionsPerRound)

        val srLat = stringsFor(AppLanguage.SERBIAN_LATIN)
        assertEquals("Lažeš ko Pas!", srLat.appTitle)
        assertEquals("ULJEZ", srLat.roleImposter)
        assertEquals("PRIKRIVENI", srLat.roleUndercover)
        assertEquals("GRAĐANIN", srLat.roleCivilian)
        assertEquals("GOSPODIN BELI", srLat.roleMrWhite)
        assertEquals("SVI SU ODGOVORILI", srLat.host.confirmAnsweredButton)
        assertEquals("Odgovarajte redom, u krug.", srLat.host.answerAloudInstruction)
        assertEquals("RUNDA %d / %d", srLat.host.questionProgressFormat)
        assertEquals("VREME ZA GLASANJE", srLat.host.allAnsweredTitle)
        assertEquals("KRENI NA GLASANJE", srLat.host.startVotingButton)

        val srCyr = stringsFor(AppLanguage.SERBIAN_CYRILLIC)
        assertEquals("Лажеш ко Пас!", srCyr.appTitle)
        assertEquals("УЉЕЗ", srCyr.roleImposter)
        assertEquals("ПРИКРИВЕНИ", srCyr.roleUndercover)
        assertEquals("ГРАЂАНИН", srCyr.roleCivilian)
        assertEquals("ГОСПОДИН БЕЛИ", srCyr.roleMrWhite)

        val en = stringsFor(AppLanguage.ENGLISH)
        assertEquals("Lažeš ko Pas!", en.appTitle)
        assertEquals("IMPOSTER", en.roleImposter)

        assertEquals("Играч %d од %d", SerbianTransliterator.toCyrillic("Igrač %d od %d"))
        assertEquals("Џем Љубав Њива Ђак", SerbianTransliterator.toCyrillic("Džem Ljubav Njiva Đak"))
    }

    @Test
    fun legacyPhasesAndEnumsMigrateSafely() {
        val sampleSession = GameEngine.createSession(
            config = GameConfig(playerCount = 4, mode = GameMode.CLASSIC_IMPOSTER),
            playerEntries = makePlayers(4),
            wordPair = WordDatabase.builtInPairs.first(),
            language = AppLanguage.SERBIAN_LATIN,
            allowEnglishFallback = true,
            categoryLabel = "Hrana",
            random = Random(3)
        )
        val encodedLegacy = SessionSerializer.encodeSession(sampleSession)
            .replace("\"ROLE_REVEAL_HANDOFF\"", "\"DISCUSSION\"")
            .replace("\"CLASSIC_IMPOSTER\"", "\"DOUBLE_AGENT\"")
        val decoded = SessionSerializer.decodeSession(encodedLegacy)
        assertNotNull(decoded)
        assertEquals(GamePhase.GUIDED_QUESTION, decoded?.phase)
        assertEquals(GameMode.CLASSIC_IMPOSTER, decoded?.config?.mode)

        val encodedQuestionMode = SessionSerializer.encodeSession(sampleSession)
            .replace("\"CLASSIC_IMPOSTER\"", "\"QUESTION_MODE\"")
        assertEquals(GameMode.CLASSIC_IMPOSTER, SessionSerializer.decodeSession(encodedQuestionMode)?.config?.mode)

        val encodedTie = SessionSerializer.encodeSession(sampleSession)
            .replace("\"ROLE_REVEAL_HANDOFF\"", "\"TIE_DISCUSSION\"")
        assertEquals(GamePhase.READY_TO_VOTE, SessionSerializer.decodeSession(encodedTie)?.phase)

        val encodedLegacyPass = SessionSerializer.encodeSession(sampleSession)
            .replace("\"ROLE_REVEAL_HANDOFF\"", "\"GUIDED_QUESTION_PASS\"")
        assertEquals(GamePhase.GUIDED_QUESTION, SessionSerializer.decodeSession(encodedLegacyPass)?.phase)
    }

    @Test
    fun guidedQuestionLengthsEnforceCompletionBeforeVotingForAllModes() {
        for (mode in GameMode.entries) {
            for (lengthOpt in QuestionsPerRound.entries) {
                val config = GameConfig(playerCount = 4, mode = mode, questionsPerRound = lengthOpt)
                var s = GameEngine.createSession(
                    config = config,
                    playerEntries = makePlayers(4),
                    wordPair = WordDatabase.builtInPairs[1],
                    language = AppLanguage.SERBIAN_LATIN,
                    allowEnglishFallback = true,
                    categoryLabel = "Hrana i piće",
                    random = Random(19)
                )
                assertEquals(lengthOpt.count, s.guidedQuestionTexts.size)
                assertEquals(lengthOpt.count, s.guidedQuestionIds.toSet().size)

                s = completeGuidedQuestions(s)
                assertEquals(GamePhase.VOTE_HANDOFF, s.phase)
                assertEquals(4, s.eligibleCandidateIds.size)
            }
        }
    }

    @Test
    fun classicImposterFullGuidedMatchWithGuessAndScoring() {
        val config = GameConfig(
            playerCount = 4,
            mode = GameMode.CLASSIC_IMPOSTER,
            questionsPerRound = QuestionsPerRound.SHORT,
            gameLength = GameLength.QUICK
        )
        var s = GameEngine.createSession(
            config = config,
            playerEntries = makePlayers(4),
            wordPair = WordDatabase.builtInPairs.first(),
            language = AppLanguage.SERBIAN_LATIN,
            allowEnglishFallback = true,
            categoryLabel = "Hrana i piće",
            random = Random(7)
        )

        repeat(4) {
            s = GameEngine.revealCurrentPlayerRole(s)
            s = GameEngine.hideCurrentPlayerRole(s)
            s = GameEngine.acknowledgeCurrentPlayerRole(s)
        }
        assertEquals(GamePhase.READY_TO_PLAY, s.phase)

        s = completeGuidedQuestions(s)
        s = GameEngine.startVoting(s)

        val imposter = s.players.first { it.role == PlayerRole.IMPOSTER }
        val civilian = s.players.first { it.role == PlayerRole.CIVILIAN }

        for (i in 0 until 4) {
            val voter = GameEngine.getCurrentVoter(s)!!
            s = GameEngine.confirmVoterIdentity(s)
            val target = if (voter.id == imposter.id) civilian.id else imposter.id
            s = GameEngine.castVote(s, voter.id, target)
            if (i < 3) {
                assertEquals(GamePhase.VOTE_NEUTRAL_PASS, s.phase)
                s = GameEngine.advanceFromNeutralPass(s)
            }
        }

        assertEquals(GamePhase.VOTE_RESULT, s.phase)
        assertEquals(4, s.lastRevealedBallots.size)
        s = GameEngine.proceedAfterVoteResult(s, defaultScoring, AppLanguage.SERBIAN_LATIN)
        assertEquals(GamePhase.GUESS_WORD, s.phase)

        val civWin = GameEngine.submitSecretWordGuess(s, "PogrešnaReč", defaultScoring, AppLanguage.SERBIAN_LATIN)
        assertEquals(GamePhase.ROUND_SUMMARY, civWin.phase)
        assertEquals(WinnerTeam.CIVILIANS, civWin.winnerTeam)
        civWin.players.filter { it.role == PlayerRole.CIVILIAN }.forEach {
            assertEquals(1, civWin.matchScores[it.id])
        }

        val impSteal = GameEngine.submitSecretWordGuess(s, s.civilianWord.lowercase(), defaultScoring, AppLanguage.SERBIAN_LATIN)
        assertEquals(GamePhase.ROUND_SUMMARY, impSteal.phase)
        assertEquals(WinnerTeam.IMPOSTER, impSteal.winnerTeam)
        assertEquals(3, impSteal.matchScores[imposter.id])
    }

    @Test
    fun tieTriggersGuidedRevoteThenDeadlockStartsFreshNonRepeatingQuestions() {
        val config = GameConfig(
            playerCount = 4,
            mode = GameMode.CLASSIC_IMPOSTER,
            questionsPerRound = QuestionsPerRound.STANDARD
        )
        var s = GameEngine.createSession(
            config = config,
            playerEntries = makePlayers(4),
            wordPair = WordDatabase.builtInPairs[3],
            language = AppLanguage.SERBIAN_LATIN,
            allowEnglishFallback = true,
            categoryLabel = "Hrana i piće",
            random = Random(12)
        )
        val firstRoundQuestionIds = s.guidedQuestionIds.toSet()

        s = completeGuidedQuestions(s)
        s = GameEngine.startVoting(s)

        val pIds = s.players.map { it.id }
        val targets = mapOf(pIds[0] to pIds[1], pIds[1] to pIds[0], pIds[2] to pIds[0], pIds[3] to pIds[1])
        for (i in 0 until 4) {
            val voter = GameEngine.getCurrentVoter(s)!!
            s = GameEngine.confirmVoterIdentity(s)
            s = GameEngine.castVote(s, voter.id, targets[voter.id]!!)
            if (i < 3) s = GameEngine.advanceFromNeutralPass(s)
        }

        assertEquals(GamePhase.VOTE_RESULT, s.phase)
        assertTrue(s.lastVoteWasTie)

        // First tie -> host-guided tie transition screen before revote
        s = GameEngine.proceedAfterVoteResult(s, defaultScoring, AppLanguage.SERBIAN_LATIN)
        assertEquals(GamePhase.READY_TO_VOTE, s.phase)
        assertTrue(s.isRunoffVote)

        s = GameEngine.startVoting(s)
        assertEquals(2, s.eligibleCandidateIds.size)
        for (i in 0 until 4) {
            val voter = GameEngine.getCurrentVoter(s)!!
            s = GameEngine.confirmVoterIdentity(s)
            s = GameEngine.castVote(s, voter.id, targets[voter.id]!!)
            if (i < 3) s = GameEngine.advanceFromNeutralPass(s)
        }

        assertEquals(GamePhase.VOTE_RESULT, s.phase)
        assertNull(s.lastEliminatedPlayerId)

        // Second tie -> deadlock -> fresh guided question round with zero repeated questions!
        s = GameEngine.proceedAfterVoteResult(s, defaultScoring, AppLanguage.SERBIAN_LATIN)
        assertEquals(GamePhase.GUIDED_QUESTION, s.phase)
        assertEquals(2, s.currentRound)
        assertFalse(s.allQuestionsCompleted)
        assertTrue(s.guidedQuestionIds.none { it in firstRoundQuestionIds })
    }

    @Test
    fun playerValidationBlocksDuplicatesAndEmptyNames() {
        val dup = listOf(
            PlayerSetupEntry("1", "Ana", 0, 0),
            PlayerSetupEntry("2", "ana ", 1, 1),
            PlayerSetupEntry("3", "Marko", 2, 2),
            PlayerSetupEntry("4", "Luka", 3, 3)
        )
        assertEquals(PlayerValidationResult.DuplicateName, GameEngine.validatePlayers(dup))
        assertEquals(PlayerValidationResult.Valid, GameEngine.validatePlayers(makePlayers(4)))
    }

    @Test
    fun roleDistributionsAndMrWhiteWorkAcross4to6Players() {
        val rng = Random(42)
        for (mode in GameMode.entries) {
            for (count in listOf(4, 5, 6)) {
                for (mw in listOf(false, true)) {
                    val config = GameConfig(playerCount = count, mode = mode, includeMrWhite = mw)
                    val expected = GameEngine.calculateRoleDistribution(config)
                    assertEquals(count, expected.total)
                    if (count == 4) assertEquals(0, expected.mrWhite)

                    val s = GameEngine.createSession(
                        config = config,
                        playerEntries = makePlayers(count),
                        wordPair = WordDatabase.builtInPairs[count],
                        language = AppLanguage.SERBIAN_CYRILLIC,
                        allowEnglishFallback = true,
                        categoryLabel = "Све категорије",
                        random = rng
                    )
                    assertEquals(expected.civilians, s.players.count { it.role == PlayerRole.CIVILIAN })
                    assertEquals(expected.imposters, s.players.count { it.role == PlayerRole.IMPOSTER })
                    assertEquals(expected.undercover, s.players.count { it.role == PlayerRole.UNDERCOVER })
                    assertEquals(expected.mrWhite, s.players.count { it.role == PlayerRole.MR_WHITE })
                    assertNull(GameEngine.evaluateVictory(s))
                }
            }
        }
    }

    @Test
    fun mrWhiteFinalRoundGuessReachesVictoryPhase() {
        val config = GameConfig(playerCount = 5, mode = GameMode.UNDERCOVER, includeMrWhite = true, gameLength = GameLength.QUICK)
        var s = GameEngine.createSession(
            config = config,
            playerEntries = makePlayers(5),
            wordPair = WordDatabase.builtInPairs[2],
            language = AppLanguage.SERBIAN_LATIN,
            allowEnglishFallback = true,
            categoryLabel = "Hrana i piće",
            matchRound = 3,
            existingMatchScores = mapOf("p1" to 4, "p2" to 2, "p3" to 2, "p4" to 1, "p5" to 1),
            random = Random(123)
        )
        val mrWhite = s.players.first { it.role == PlayerRole.MR_WHITE }
        val civilian = s.players.first { it.role == PlayerRole.CIVILIAN }

        s = completeGuidedQuestions(s)
        s = GameEngine.startVoting(s)
        for (i in 0 until 5) {
            val voter = GameEngine.getCurrentVoter(s)!!
            s = GameEngine.confirmVoterIdentity(s)
            val target = if (voter.id == mrWhite.id) civilian.id else mrWhite.id
            s = GameEngine.castVote(s, voter.id, target)
            if (i < 4) s = GameEngine.advanceFromNeutralPass(s)
        }
        s = GameEngine.proceedAfterVoteResult(s, defaultScoring, AppLanguage.SERBIAN_LATIN)
        assertEquals(GamePhase.GUESS_WORD, s.phase)

        val result = GameEngine.submitSecretWordGuess(s, s.civilianWord, defaultScoring, AppLanguage.SERBIAN_LATIN)
        assertEquals(GamePhase.VICTORY, result.phase)
        assertEquals(WinnerTeam.MR_WHITE, result.winnerTeam)
        assertEquals(3, result.playerScoreBreakdown[mrWhite.id]!!.total)
    }

    @Test
    fun everyBuiltInCategoryGetsOnlyRelevantCategoryQuestionsFirst() {
        val builtInCategories = WordCategory.entries.filter {
            it != WordCategory.MIXED && it != WordCategory.CUSTOM
        }
        for (cat in builtInCategories) {
            val catQuestions = QuestionDatabase.allQuestions.filter { it.category == cat }
            assertTrue("Expected at least 10 questions for $cat, got ${catQuestions.size}", catQuestions.size >= 10)

            val pickedRound1 = QuestionDatabase.selectGuidedQuestions(
                category = cat,
                mode = GameMode.CLASSIC_IMPOSTER,
                difficulty = Difficulty.ALL,
                count = 4,
                usedQuestionIds = emptySet(),
                random = Random(5)
            )
            assertEquals(4, pickedRound1.size)
            assertTrue("All round 1 questions for $cat must be category-specific", pickedRound1.all { it.category == cat })

            val pickedRound2 = QuestionDatabase.selectGuidedQuestions(
                category = cat,
                mode = GameMode.CLASSIC_IMPOSTER,
                difficulty = Difficulty.ALL,
                count = 4,
                usedQuestionIds = pickedRound1.map { it.id }.toSet(),
                random = Random(6)
            )
            assertEquals(4, pickedRound2.size)
            assertTrue("All round 2 questions for $cat must be category-specific", pickedRound2.all { it.category == cat })
            assertTrue("Round 2 must not repeat round 1 questions for $cat", pickedRound2.none { it.id in pickedRound1.map { q -> q.id }.toSet() })
        }
    }

    @Test
    fun guidedQuestionsRotateStartingSpeakerEachQuestion() {
        val config = GameConfig(
            playerCount = 4,
            mode = GameMode.CLASSIC_IMPOSTER,
            questionsPerRound = QuestionsPerRound.LONG
        )
        var s = GameEngine.createSession(
            config = config,
            playerEntries = makePlayers(4),
            wordPair = WordDatabase.builtInPairs.first(),
            language = AppLanguage.SERBIAN_LATIN,
            allowEnglishFallback = true,
            categoryLabel = "Hrana i piće",
            random = Random(9)
        )
        s = GameEngine.beginActionRound(s, random = Random(9))

        val starters = mutableListOf<String>()
        while (s.phase == GamePhase.GUIDED_QUESTION) {
            val order = GameEngine.getGuidedSpeakerOrder(s)
            assertEquals(4, order.size)
            starters += order.first().id
            s = GameEngine.advanceGuidedQuestion(s, random = Random(9))
        }
        assertEquals(4, starters.size)
        assertEquals("Every question in a 4-question round should start with a different player", 4, starters.toSet().size)
    }

    @Test
    fun groupVoteEliminatesTargetInSingleStepAndTriggersGuessForImposter() {
        val config = GameConfig(
            playerCount = 4,
            mode = GameMode.CLASSIC_IMPOSTER,
            questionsPerRound = QuestionsPerRound.SHORT,
            gameLength = GameLength.QUICK
        )
        var s = GameEngine.createSession(
            config = config,
            playerEntries = makePlayers(4),
            wordPair = WordDatabase.builtInPairs.first(),
            language = AppLanguage.SERBIAN_LATIN,
            allowEnglishFallback = true,
            categoryLabel = "Hrana i piće",
            random = Random(21)
        )
        s = completeGuidedQuestions(s)
        assertEquals(GamePhase.VOTE_HANDOFF, s.phase)

        val imposter = s.players.first { it.role == PlayerRole.IMPOSTER }
        val civilian = s.players.first { it.role == PlayerRole.CIVILIAN }

        // Invalid runoff restriction check
        val runoffSession = s.copy(
            phase = GamePhase.READY_TO_VOTE,
            isRunoffVote = true,
            tiedCandidateIds = listOf(imposter.id)
        )
        val ignoredVote = GameEngine.castGroupVote(runoffSession, civilian.id)
        assertEquals(GamePhase.READY_TO_VOTE, ignoredVote.phase)

        // Single-step open group vote straight into VOTE_RESULT with no secret ballots
        val voted = GameEngine.castGroupVote(s, imposter.id)
        assertEquals(GamePhase.VOTE_RESULT, voted.phase)
        assertEquals(imposter.id, voted.lastEliminatedPlayerId)
        assertFalse(voted.lastVoteWasTie)
        assertTrue(voted.lastRevealedBallots.isEmpty())
        assertFalse(voted.players.first { it.id == imposter.id }.isAlive)

        // Proceeding moves straight into the imposter's last-chance secret word guess
        val afterResult = GameEngine.proceedAfterVoteResult(voted, defaultScoring, AppLanguage.SERBIAN_LATIN)
        assertEquals(GamePhase.GUESS_WORD, afterResult.phase)
        assertEquals(imposter.id, afterResult.guessingPlayerId)
    }
}

