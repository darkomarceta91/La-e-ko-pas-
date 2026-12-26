import {
  AppLanguage,
  GAME_LENGTH_ROUNDS,
  GameConfig,
  GameMode,
  GamePhase,
  GamePlayer,
  GameSession,
  PlayerRole,
  PlayerSetupEntry,
  PlayerValidationResult,
  QUESTIONS_PER_ROUND_COUNT,
  RoleDistribution,
  RoundHistoryEntry,
  ScoreBreakdown,
  ScoringConfig,
  SpeakingOrder,
  VoteEntry,
  WinnerTeam,
  WordPair,
  resolveAltWord,
  resolveCivilianWord,
  resolveQuestionText,
  roleDistributionTotal,
} from '../data/models';
import { selectGuidedQuestions } from '../data/words/questionDatabase';

function generateId(): string {
  if (typeof crypto !== 'undefined' && typeof crypto.randomUUID === 'function') {
    return crypto.randomUUID();
  }
  return `id_${Date.now()}_${Math.random().toString(36).slice(2, 10)}`;
}

function shuffle<T>(arr: T[]): T[] {
  const copy = [...arr];
  for (let i = copy.length - 1; i > 0; i--) {
    const j = Math.floor(Math.random() * (i + 1));
    [copy[i], copy[j]] = [copy[j], copy[i]];
  }
  return copy;
}

function buildRotatedCircleSequence(
  aliveIds: string[],
  previousStarterId: string | null,
): string[] {
  if (aliveIds.length <= 1) return [...aliveIds];
  const prevIndex = previousStarterId ? aliveIds.indexOf(previousStarterId) : -1;
  const startIndex = prevIndex >= 0 ? (prevIndex + 1) % aliveIds.length : Math.floor(Math.random() * aliveIds.length);
  return aliveIds.map((_, offset) => aliveIds[(startIndex + offset) % aliveIds.length]);
}

function normalizeWord(raw: string): string {
  return raw
    .trim()
    .toLowerCase()
    .replace(/č/g, 'c')
    .replace(/ć/g, 'c')
    .replace(/š/g, 's')
    .replace(/ž/g, 'z')
    .replace(/đ/g, 'dj')
    .replace(/\s+/g, ' ');
}

export const GameEngine = {
  calculateRoleDistribution(config: GameConfig): RoleDistribution {
    const count = Math.min(6, Math.max(4, config.playerCount));
    const mrWhite = config.includeMrWhite && count >= 5 ? 1 : 0;
    if (config.mode === GameMode.CLASSIC_IMPOSTER) {
      return {
        civilians: count - 1 - mrWhite,
        imposters: 1,
        undercover: 0,
        mrWhite,
      };
    }
    return {
      civilians: count - 1 - mrWhite,
      imposters: 0,
      undercover: 1,
      mrWhite,
    };
  },

  isValidConfig(config: GameConfig): boolean {
    if (config.playerCount < 4 || config.playerCount > 6) return false;
    const dist = this.calculateRoleDistribution(config);
    return roleDistributionTotal(dist) === config.playerCount && dist.civilians >= 2;
  },

  validatePlayers(players: PlayerSetupEntry[]): PlayerValidationResult {
    if (players.length < 4 || players.length > 6) return PlayerValidationResult.INVALID_COUNT;
    if (players.some((p) => p.name.trim().length === 0)) return PlayerValidationResult.EMPTY_NAME;
    const normalized = players.map((p) => p.name.trim().toLowerCase());
    if (new Set(normalized).size !== normalized.length) return PlayerValidationResult.DUPLICATE_NAME;
    return PlayerValidationResult.VALID;
  },

  createSession(params: {
    config: GameConfig;
    playerEntries: PlayerSetupEntry[];
    wordPair: WordPair;
    language: AppLanguage;
    allowEnglishFallback: boolean;
    categoryLabel: string;
    previousUsedWordIds?: Set<string>;
    previousUsedQuestionIds?: Set<string>;
    previousSpecialRoles?: Record<string, PlayerRole>;
    existingMatchScores?: Record<string, number> | null;
    matchRound?: number;
    sessionId?: string;
    previousStarterPlayerId?: string | null;
  }): GameSession {
    const {
      config,
      playerEntries,
      wordPair,
      language,
      allowEnglishFallback,
      categoryLabel,
      previousUsedWordIds = new Set<string>(),
      previousUsedQuestionIds = new Set<string>(),
      previousSpecialRoles = {},
      existingMatchScores = null,
      matchRound = 1,
      sessionId = generateId(),
      previousStarterPlayerId = null,
    } = params;

    const dist = this.calculateRoleDistribution(config);
    const specialRoles: PlayerRole[] = [];
    for (let i = 0; i < dist.imposters; i++) specialRoles.push(PlayerRole.IMPOSTER);
    for (let i = 0; i < dist.undercover; i++) specialRoles.push(PlayerRole.UNDERCOVER);
    for (let i = 0; i < dist.mrWhite; i++) specialRoles.push(PlayerRole.MR_WHITE);

    const assignedRoles: PlayerRole[] = playerEntries.map(() => PlayerRole.CIVILIAN);
    const availableIndices = playerEntries.map((_, i) => i);

    for (const role of shuffle(specialRoles)) {
      const freshCandidates = availableIndices.filter((idx) => {
        const normName = playerEntries[idx].name.trim().toLowerCase();
        return previousSpecialRoles[normName] !== role;
      });
      const pool = freshCandidates.length > 0 ? freshCandidates : availableIndices;
      const chosenIdx = pool[Math.floor(Math.random() * pool.length)];
      assignedRoles[chosenIdx] = role;
      const removeAt = availableIndices.indexOf(chosenIdx);
      if (removeAt >= 0) availableIndices.splice(removeAt, 1);
    }

    const civWord = resolveCivilianWord(wordPair, language, allowEnglishFallback);
    const altWord = resolveAltWord(wordPair, language, allowEnglishFallback);
    const swapPair = config.mode === GameMode.UNDERCOVER && Math.random() < 0.5;
    const finalCivWord = swapPair ? altWord : civWord;
    const finalAltWord = swapPair ? civWord : altWord;

    const players: GamePlayer[] = playerEntries.map((entry, index) => {
      const role = assignedRoles[index];
      const secretWord =
        role === PlayerRole.CIVILIAN
          ? finalCivWord
          : role === PlayerRole.UNDERCOVER
            ? finalAltWord
            : null;
      return {
        id: entry.id,
        name: entry.name.trim(),
        avatarIndex: entry.avatarIndex,
        colorIndex: entry.colorIndex,
        seatOrder: index,
        role,
        secretWord,
        isAlive: true,
        hasViewedRole: false,
        roundScore: 0,
      };
    });

    const guidedQuestions = selectGuidedQuestions(
      wordPair.category,
      config.mode,
      config.difficulty,
      QUESTIONS_PER_ROUND_COUNT[config.questionsPerRound],
      previousUsedQuestionIds,
    );
    const guidedIds = guidedQuestions.map((q) => q.id);
    const guidedTexts = guidedQuestions.map((q) => resolveQuestionText(q, language));
    const updatedUsedQuestions = Array.from(new Set([...previousUsedQuestionIds, ...guidedIds]));

    const initialMatchScores: Record<string, number> = existingMatchScores
      ? { ...existingMatchScores }
      : Object.fromEntries(players.map((p) => [p.id, 0]));

    const initialStarterSequence = buildRotatedCircleSequence(
      players.map((p) => p.id),
      previousStarterPlayerId,
    );

    return {
      sessionId,
      createdAtMillis: Date.now(),
      config,
      phase: GamePhase.ROLE_REVEAL_HANDOFF,
      currentRound: 1,
      matchRound,
      matchTotalRounds: GAME_LENGTH_ROUNDS[config.gameLength],
      matchScores: initialMatchScores,
      wordPairId: wordPair.id,
      wordCategory: wordPair.category,
      civilianWord: finalCivWord,
      altWord: finalAltWord,
      categoryName: categoryLabel,
      question1Text: guidedTexts[0] ?? null,
      question2Text: guidedTexts[1] ?? null,
      guidedQuestionIds: guidedIds,
      guidedQuestionTexts: guidedTexts,
      currentQuestionIndex: 0,
      allQuestionsCompleted: false,
      usedQuestionIds: updatedUsedQuestions,
      players,
      currentRevealIndex: 0,
      speakingOrder: SpeakingOrder.LIST_ORDER,
      speakerSequenceIds: initialStarterSequence,
      activeSpeakerIndex: 0,
      remainingSeconds: config.discussionSeconds,
      timerRunning: false,
      currentVoterIndex: 0,
      currentVotes: {},
      eligibleCandidateIds: [],
      tiedCandidateIds: [],
      isRunoffVote: false,
      lastEliminatedPlayerId: null,
      lastVoteCounts: {},
      lastRevealedBallots: {},
      lastVoteWasTie: false,
      guessingPlayerId: null,
      lastGuessText: null,
      lastGuessCorrect: null,
      winnerTeam: null,
      winnerPlayerIds: [],
      playerScoreBreakdown: {},
      history: [],
      usedWordIds: Array.from(new Set([...previousUsedWordIds, wordPair.id])),
      statsRecorded: false,
    };
  },

  revealCurrentPlayerRole(session: GameSession): GameSession {
    if (session.phase !== GamePhase.ROLE_REVEAL_HANDOFF) return session;
    return { ...session, phase: GamePhase.ROLE_REVEAL_SHOWN };
  },

  hideCurrentPlayerRole(session: GameSession): GameSession {
    if (session.phase !== GamePhase.ROLE_REVEAL_SHOWN) return session;
    return { ...session, phase: GamePhase.ROLE_REVEAL_HANDOFF };
  },

  acknowledgeCurrentPlayerRole(session: GameSession): GameSession {
    if (session.phase !== GamePhase.ROLE_REVEAL_SHOWN && session.phase !== GamePhase.ROLE_REVEAL_HANDOFF) {
      return session;
    }
    const idx = Math.max(0, Math.min(session.players.length - 1, session.currentRevealIndex));
    const updatedPlayers = session.players.map((p, i) => (i === idx ? { ...p, hasViewedRole: true } : p));
    const nextIndex = idx + 1;
    if (nextIndex >= updatedPlayers.length) {
      return { ...session, players: updatedPlayers, phase: GamePhase.READY_TO_PLAY };
    }
    return {
      ...session,
      players: updatedPlayers,
      currentRevealIndex: nextIndex,
      phase: GamePhase.ROLE_REVEAL_HANDOFF,
    };
  },

  beginActionRound(session: GameSession): GameSession {
    const aliveIds = session.players.filter((p) => p.isAlive).map((p) => p.id);
    const existingValid = session.speakerSequenceIds.filter((id) => aliveIds.includes(id));
    let seq: string[];
    if (session.speakingOrder === SpeakingOrder.RANDOM) {
      seq = shuffle(aliveIds);
    } else if (existingValid.length === aliveIds.length && aliveIds.length > 0) {
      seq = existingValid;
    } else {
      seq = buildRotatedCircleSequence(aliveIds, null);
    }
    return {
      ...session,
      phase: GamePhase.GUIDED_QUESTION,
      speakerSequenceIds: seq,
      activeSpeakerIndex: 0,
      currentQuestionIndex: 0,
      allQuestionsCompleted: false,
      timerRunning: false,
    };
  },

  getGuidedSpeakerOrder(session: GameSession): GamePlayer[] {
    const alivePlayers = session.players.filter((p) => p.isAlive);
    const aliveMap = new Map(alivePlayers.map((p) => [p.id, p]));
    const ordered = session.speakerSequenceIds
      .map((id) => aliveMap.get(id))
      .filter((p): p is GamePlayer => Boolean(p));
    return ordered.length === alivePlayers.length && alivePlayers.length > 0 ? ordered : alivePlayers;
  },

  advanceGuidedQuestion(session: GameSession): GameSession {
    if (session.phase !== GamePhase.GUIDED_QUESTION) return session;
    const totalQuestions = Math.max(1, session.guidedQuestionTexts.length);
    const nextQuestionIdx = session.currentQuestionIndex + 1;

    if (nextQuestionIdx < totalQuestions) {
      const aliveIds = session.players.filter((p) => p.isAlive).map((p) => p.id);
      const previousStarterId = session.speakerSequenceIds.find((id) => aliveIds.includes(id)) ?? null;
      const rotatedSeq = buildRotatedCircleSequence(aliveIds, previousStarterId);
      return {
        ...session,
        currentQuestionIndex: nextQuestionIdx,
        speakerSequenceIds: rotatedSeq,
        activeSpeakerIndex: 0,
        phase: GamePhase.GUIDED_QUESTION,
        timerRunning: false,
      };
    }

    const alivePlayers = session.players.filter((p) => p.isAlive);
    return {
      ...session,
      allQuestionsCompleted: true,
      phase: GamePhase.VOTE_HANDOFF,
      currentVoterIndex: 0,
      currentVotes: {},
      eligibleCandidateIds: alivePlayers.map((p) => p.id),
      isRunoffVote: false,
      tiedCandidateIds: [],
      timerRunning: false,
    };
  },

  startVoting(session: GameSession): GameSession {
    const canStartRunoff =
      (session.phase === GamePhase.READY_TO_VOTE && session.isRunoffVote && session.tiedCandidateIds.length > 0) ||
      (session.phase === GamePhase.VOTE_RESULT && session.lastVoteWasTie && session.tiedCandidateIds.length > 0 && !session.isRunoffVote);
    const canStartNormal = session.allQuestionsCompleted || session.phase === GamePhase.READY_TO_VOTE;
    if (!canStartNormal && !canStartRunoff) return session;

    const alivePlayers = session.players.filter((p) => p.isAlive);
    const isRunoff = canStartRunoff;
    const eligibleCandidates = isRunoff
      ? session.tiedCandidateIds.filter((cid) => alivePlayers.some((p) => p.id === cid))
      : alivePlayers.map((p) => p.id);

    return {
      ...session,
      phase: GamePhase.VOTE_HANDOFF,
      timerRunning: false,
      currentVoterIndex: 0,
      currentVotes: {},
      eligibleCandidateIds: eligibleCandidates,
      isRunoffVote: isRunoff,
    };
  },

  confirmVoterIdentity(session: GameSession): GameSession {
    if (session.phase !== GamePhase.VOTE_HANDOFF) return session;
    return { ...session, phase: GamePhase.VOTE_SELECT };
  },

  castGroupVote(session: GameSession, targetId: string): GameSession {
    const validPhases = new Set<GamePhase>([
      GamePhase.VOTE_HANDOFF,
      GamePhase.VOTE_SELECT,
      GamePhase.READY_TO_VOTE,
    ]);
    if (!validPhases.has(session.phase)) return session;

    const alivePlayers = session.players.filter((p) => p.isAlive);
    const target = alivePlayers.find((p) => p.id === targetId);
    if (!target) return session;

    const isRunoffRestricted = session.isRunoffVote && session.tiedCandidateIds.length > 0;
    if (isRunoffRestricted && !session.tiedCandidateIds.includes(target.id)) return session;

    const updatedPlayers = session.players.map((p) => (p.id === target.id ? { ...p, isAlive: false } : p));
    const counts: Record<string, number> = {};
    for (const p of alivePlayers) {
      counts[p.id] = p.id === target.id ? 1 : 0;
    }

    const histEntry: RoundHistoryEntry = {
      round: session.currentRound,
      isRunoff: session.isRunoffVote,
      voteCounts: counts,
      eliminatedPlayerId: target.id,
      eliminatedRole: target.role,
      votes: [],
      wasTie: false,
    };

    return {
      ...session,
      players: updatedPlayers,
      phase: GamePhase.VOTE_RESULT,
      lastVoteCounts: counts,
      lastRevealedBallots: {},
      lastVoteWasTie: false,
      lastEliminatedPlayerId: target.id,
      tiedCandidateIds: [],
      currentVotes: {},
      history: [...session.history, histEntry],
    };
  },

  advanceFromNeutralPass(session: GameSession): GameSession {
    if (session.phase !== GamePhase.VOTE_NEUTRAL_PASS) return session;
    return { ...session, phase: GamePhase.VOTE_HANDOFF };
  },

  castVote(session: GameSession, voterId: string, targetId: string): GameSession {
    if (session.phase !== GamePhase.VOTE_SELECT) return session;
    const alivePlayers = session.players.filter((p) => p.isAlive);
    const currentVoter = alivePlayers[session.currentVoterIndex];
    if (!currentVoter || currentVoter.id !== voterId) return session;
    if (session.currentVotes[voterId]) return session;
    if (voterId === targetId) return session;
    if (!session.eligibleCandidateIds.includes(targetId)) return session;

    const updatedVotes = { ...session.currentVotes, [voterId]: targetId };
    const nextVoterIndex = session.currentVoterIndex + 1;

    if (nextVoterIndex < alivePlayers.length) {
      return {
        ...session,
        currentVotes: updatedVotes,
        currentVoterIndex: nextVoterIndex,
        phase: GamePhase.VOTE_NEUTRAL_PASS,
      };
    }
    return this.resolveVotes({ ...session, currentVotes: updatedVotes });
  },

  resolveVotes(session: GameSession): GameSession {
    const counts: Record<string, number> = {};
    for (const id of session.eligibleCandidateIds) counts[id] = 0;
    for (const targetId of Object.values(session.currentVotes)) {
      counts[targetId] = (counts[targetId] ?? 0) + 1;
    }
    const maxVotes = Math.max(0, ...Object.values(counts));
    const topIds = Object.entries(counts)
      .filter(([, v]) => v === maxVotes && maxVotes > 0)
      .map(([k]) => k);
    const voteEntries: VoteEntry[] = Object.entries(session.currentVotes).map(([v, t]) => ({
      voterId: v,
      targetId: t,
      round: session.currentRound,
      isRunoff: session.isRunoffVote,
    }));

    if (topIds.length > 1) {
      const histEntry: RoundHistoryEntry = {
        round: session.currentRound,
        isRunoff: session.isRunoffVote,
        voteCounts: counts,
        eliminatedPlayerId: null,
        eliminatedRole: null,
        votes: voteEntries,
        wasTie: true,
      };
      return {
        ...session,
        phase: GamePhase.VOTE_RESULT,
        lastVoteCounts: counts,
        lastRevealedBallots: session.currentVotes,
        lastVoteWasTie: true,
        lastEliminatedPlayerId: null,
        tiedCandidateIds: session.isRunoffVote ? [] : topIds,
        history: [...session.history, histEntry],
      };
    }

    const eliminatedId = topIds[0] ?? null;
    const eliminatedPlayer = session.players.find((p) => p.id === eliminatedId);
    const updatedPlayers = session.players.map((p) => (p.id === eliminatedId ? { ...p, isAlive: false } : p));
    const histEntry: RoundHistoryEntry = {
      round: session.currentRound,
      isRunoff: session.isRunoffVote,
      voteCounts: counts,
      eliminatedPlayerId: eliminatedId,
      eliminatedRole: eliminatedPlayer?.role ?? null,
      votes: voteEntries,
      wasTie: false,
    };
    return {
      ...session,
      players: updatedPlayers,
      phase: GamePhase.VOTE_RESULT,
      lastVoteCounts: counts,
      lastRevealedBallots: session.currentVotes,
      lastVoteWasTie: false,
      lastEliminatedPlayerId: eliminatedId,
      tiedCandidateIds: [],
      history: [...session.history, histEntry],
    };
  },

  proceedAfterVoteResult(
    session: GameSession,
    scoring: ScoringConfig,
    language: AppLanguage = AppLanguage.SERBIAN_LATIN,
  ): GameSession {
    if (session.lastVoteWasTie) {
      if (session.tiedCandidateIds.length > 0 && !session.isRunoffVote) {
        return {
          ...session,
          phase: GamePhase.READY_TO_VOTE,
          isRunoffVote: true,
          timerRunning: false,
        };
      }
      return this.advanceToNextGuidedRound(session, language);
    }

    const eliminated = session.players.find((p) => p.id === session.lastEliminatedPlayerId);
    if (eliminated && (eliminated.role === PlayerRole.IMPOSTER || eliminated.role === PlayerRole.MR_WHITE)) {
      return {
        ...session,
        phase: GamePhase.GUESS_WORD,
        guessingPlayerId: eliminated.id,
        lastGuessText: null,
        lastGuessCorrect: null,
      };
    }

    const winner = this.evaluateVictory(session);
    if (winner) {
      return this.finalizeRoundOutcome(session, winner, scoring, false, null);
    }
    return this.advanceToNextGuidedRound(session, language);
  },

  submitSecretWordGuess(
    session: GameSession,
    guess: string,
    scoring: ScoringConfig,
    language: AppLanguage = AppLanguage.SERBIAN_LATIN,
  ): GameSession {
    if (session.phase !== GamePhase.GUESS_WORD) return session;
    const guesser = session.players.find((p) => p.id === session.guessingPlayerId);
    if (!guesser) return session;

    const trimmed = guess.trim();
    const isCorrect =
      trimmed.length > 0 && normalizeWord(trimmed) === normalizeWord(session.civilianWord);

    const updated: GameSession = {
      ...session,
      lastGuessText: trimmed,
      lastGuessCorrect: isCorrect,
    };

    if (isCorrect) {
      const winnerTeam =
        guesser.role === PlayerRole.IMPOSTER
          ? WinnerTeam.IMPOSTER
          : guesser.role === PlayerRole.MR_WHITE
            ? WinnerTeam.MR_WHITE
            : WinnerTeam.CIVILIANS;
      return this.finalizeRoundOutcome(updated, winnerTeam, scoring, true, guesser.id);
    }

    const winner = this.evaluateVictory(updated);
    if (winner) {
      return this.finalizeRoundOutcome(updated, winner, scoring, false, null);
    }
    return this.advanceToNextGuidedRound(updated, language);
  },

  evaluateVictory(session: GameSession): WinnerTeam | null {
    if (session.players.every((p) => p.isAlive)) return null;

    const alive = session.players.filter((p) => p.isAlive);
    const aliveCivilians = alive.filter((p) => p.role === PlayerRole.CIVILIAN).length;
    const aliveImposters = alive.filter((p) => p.role === PlayerRole.IMPOSTER).length;
    const aliveUndercover = alive.filter((p) => p.role === PlayerRole.UNDERCOVER).length;

    if (session.config.mode === GameMode.CLASSIC_IMPOSTER) {
      if (aliveImposters === 0) return WinnerTeam.CIVILIANS;
      if (aliveImposters >= aliveCivilians) return WinnerTeam.IMPOSTER;
      return null;
    }

    if (aliveUndercover === 0) return WinnerTeam.CIVILIANS;
    if (aliveUndercover >= aliveCivilians) return WinnerTeam.UNDERCOVER;
    return null;
  },

  finalizeRoundOutcome(
    session: GameSession,
    winnerTeam: WinnerTeam,
    scoring: ScoringConfig,
    wonByGuess: boolean,
    successfulGuesserId: string | null,
  ): GameSession {
    let winnerIds: string[];
    switch (winnerTeam) {
      case WinnerTeam.CIVILIANS:
        winnerIds = session.players.filter((p) => p.role === PlayerRole.CIVILIAN).map((p) => p.id);
        break;
      case WinnerTeam.IMPOSTER:
        winnerIds = session.players.filter((p) => p.role === PlayerRole.IMPOSTER).map((p) => p.id);
        break;
      case WinnerTeam.UNDERCOVER:
        winnerIds = session.players.filter((p) => p.role === PlayerRole.UNDERCOVER).map((p) => p.id);
        break;
      case WinnerTeam.MR_WHITE:
        winnerIds = successfulGuesserId
          ? [successfulGuesserId]
          : session.players.filter((p) => p.role === PlayerRole.MR_WHITE).map((p) => p.id);
        break;
    }

    const breakdowns: Record<string, ScoreBreakdown> = {};
    for (const player of session.players) {
      let winPoints = 0;
      if (winnerTeam === WinnerTeam.CIVILIANS && player.role === PlayerRole.CIVILIAN) {
        winPoints = scoring.civilianWinPoints;
      } else if (winnerTeam === WinnerTeam.IMPOSTER && player.role === PlayerRole.IMPOSTER && !wonByGuess) {
        winPoints = scoring.imposterSurvivePoints;
      } else if (winnerTeam === WinnerTeam.UNDERCOVER && player.role === PlayerRole.UNDERCOVER) {
        winPoints = scoring.undercoverSurvivePoints;
      }

      const guessBonusPoints =
        wonByGuess && player.id === successfulGuesserId
          ? player.role === PlayerRole.IMPOSTER
            ? scoring.imposterGuessWinPoints
            : scoring.mrWhiteGuessWinPoints
          : 0;

      breakdowns[player.id] = { winPoints, guessBonusPoints };
    }

    const updatedPlayers = session.players.map((p) => ({
      ...p,
      roundScore: (breakdowns[p.id]?.winPoints ?? 0) + (breakdowns[p.id]?.guessBonusPoints ?? 0),
    }));

    const updatedMatchScores: Record<string, number> = {};
    for (const p of session.players) {
      updatedMatchScores[p.id] =
        (session.matchScores[p.id] ?? 0) +
        ((breakdowns[p.id]?.winPoints ?? 0) + (breakdowns[p.id]?.guessBonusPoints ?? 0));
    }

    const isFinalRound = session.matchRound >= session.matchTotalRounds;
    return {
      ...session,
      players: updatedPlayers,
      phase: isFinalRound ? GamePhase.VICTORY : GamePhase.ROUND_SUMMARY,
      winnerTeam,
      winnerPlayerIds: winnerIds,
      playerScoreBreakdown: breakdowns,
      matchScores: updatedMatchScores,
      timerRunning: false,
    };
  },

  advanceToNextGuidedRound(session: GameSession, language: AppLanguage): GameSession {
    const aliveIds = session.players.filter((p) => p.isAlive).map((p) => p.id);
    const previousStarterId =
      session.speakerSequenceIds.find((id) => aliveIds.includes(id)) ??
      session.speakerSequenceIds[0] ??
      null;
    const seq =
      session.speakingOrder === SpeakingOrder.RANDOM
        ? shuffle(aliveIds)
        : buildRotatedCircleSequence(aliveIds, previousStarterId);

    const nextQuestions = selectGuidedQuestions(
      session.wordCategory,
      session.config.mode,
      session.config.difficulty,
      QUESTIONS_PER_ROUND_COUNT[session.config.questionsPerRound],
      new Set(session.usedQuestionIds),
    );
    const nextIds = nextQuestions.map((q) => q.id);
    const nextTexts = nextQuestions.map((q) => resolveQuestionText(q, language));

    return {
      ...session,
      phase: GamePhase.GUIDED_QUESTION,
      currentRound: session.currentRound + 1,
      question1Text: nextTexts[0] ?? null,
      question2Text: nextTexts[1] ?? null,
      guidedQuestionIds: nextIds,
      guidedQuestionTexts: nextTexts,
      currentQuestionIndex: 0,
      allQuestionsCompleted: false,
      usedQuestionIds: Array.from(new Set([...session.usedQuestionIds, ...nextIds])),
      speakerSequenceIds: seq,
      activeSpeakerIndex: 0,
      remainingSeconds: session.config.discussionSeconds,
      timerRunning: false,
      currentVoterIndex: 0,
      currentVotes: {},
      eligibleCandidateIds: [],
      tiedCandidateIds: [],
      isRunoffVote: false,
      lastVoteWasTie: false,
      guessingPlayerId: null,
    };
  },
};
