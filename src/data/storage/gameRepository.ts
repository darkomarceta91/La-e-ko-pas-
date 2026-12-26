import {
  AppSettings,
  CustomWordCategory,
  CustomWordPairItem,
  DEFAULT_APP_SETTINGS,
  DEFAULT_GAME_CONFIG,
  GameConfig,
  GameHistoryRecord,
  GameSession,
  PlayerRole,
  PlayerSetupEntry,
  PlayerStatsRecord,
} from '../models';

const KEY_SETTINGS = 'lazes_app_settings';
const KEY_GAME_CONFIG = 'lazes_last_game_config';
const KEY_ACTIVE_SESSION = 'lazes_active_game_session';
const KEY_STATS = 'lazes_player_stats';
const KEY_HISTORY = 'lazes_game_history';
const KEY_CUSTOM_CATS = 'lazes_custom_categories';
const KEY_CUSTOM_PAIRS = 'lazes_custom_pairs';
const KEY_RECENT_PLAYERS = 'lazes_recent_players';

function readJson<T>(key: string, fallback: T): T {
  try {
    const raw = window.localStorage.getItem(key);
    if (!raw) return fallback;
    return JSON.parse(raw) as T;
  } catch {
    return fallback;
  }
}

function writeJson<T>(key: string, value: T): void {
  try {
    window.localStorage.setItem(key, JSON.stringify(value));
  } catch {
    // Ignore storage quota errors cleanly
  }
}

function removeKey(key: string): void {
  try {
    window.localStorage.removeItem(key);
  } catch {
    // Ignore
  }
}

export const GameRepository = {
  loadSettings(): AppSettings {
    const saved = readJson<Partial<AppSettings> | null>(KEY_SETTINGS, null);
    if (!saved) return { ...DEFAULT_APP_SETTINGS, scoring: { ...DEFAULT_APP_SETTINGS.scoring } };
    return {
      ...DEFAULT_APP_SETTINGS,
      ...saved,
      scoring: {
        ...DEFAULT_APP_SETTINGS.scoring,
        ...(saved.scoring ?? {}),
      },
    };
  },

  saveSettings(settings: AppSettings): void {
    writeJson(KEY_SETTINGS, settings);
  },

  loadLastConfig(): GameConfig {
    const saved = readJson<Partial<GameConfig> | null>(KEY_GAME_CONFIG, null);
    if (!saved) return { ...DEFAULT_GAME_CONFIG };
    return { ...DEFAULT_GAME_CONFIG, ...saved };
  },

  saveLastConfig(config: GameConfig): void {
    writeJson(KEY_GAME_CONFIG, config);
  },

  loadActiveSession(): GameSession | null {
    return readJson<GameSession | null>(KEY_ACTIVE_SESSION, null);
  },

  saveActiveSession(session: GameSession | null): void {
    if (!session) {
      removeKey(KEY_ACTIVE_SESSION);
    } else {
      writeJson(KEY_ACTIVE_SESSION, session);
    }
  },

  loadPlayerStats(): PlayerStatsRecord[] {
    const list = readJson<PlayerStatsRecord[]>(KEY_STATS, []);
    return [...list].sort((a, b) => b.totalScore - a.totalScore || b.wins - a.wins);
  },

  savePlayerStats(stats: PlayerStatsRecord[]): void {
    writeJson(KEY_STATS, stats);
  },

  loadGameHistory(): GameHistoryRecord[] {
    const list = readJson<GameHistoryRecord[]>(KEY_HISTORY, []);
    return [...list].sort((a, b) => b.playedAtMillis - a.playedAtMillis);
  },

  saveGameHistory(history: GameHistoryRecord[]): void {
    writeJson(KEY_HISTORY, history);
  },

  loadCustomCategories(): CustomWordCategory[] {
    return readJson<CustomWordCategory[]>(KEY_CUSTOM_CATS, []);
  },

  saveCustomCategories(categories: CustomWordCategory[]): void {
    writeJson(KEY_CUSTOM_CATS, categories);
  },

  loadCustomPairs(): CustomWordPairItem[] {
    return readJson<CustomWordPairItem[]>(KEY_CUSTOM_PAIRS, []);
  },

  saveCustomPairs(pairs: CustomWordPairItem[]): void {
    writeJson(KEY_CUSTOM_PAIRS, pairs);
  },

  loadRecentPlayers(): PlayerSetupEntry[] {
    return readJson<PlayerSetupEntry[]>(KEY_RECENT_PLAYERS, []);
  },

  saveRecentPlayers(players: PlayerSetupEntry[]): void {
    const existing = this.loadRecentPlayers();
    const map = new Map<string, PlayerSetupEntry & { lastUsed: number }>();
    existing.forEach((p, idx) => {
      map.set(p.name.trim().toLowerCase(), { ...p, lastUsed: idx });
    });
    const now = Date.now();
    players.forEach((p, idx) => {
      const norm = p.name.trim().toLowerCase();
      map.set(norm, {
        id: `recent_${norm}`,
        name: p.name.trim(),
        avatarIndex: p.avatarIndex,
        colorIndex: p.colorIndex,
        lastUsed: now + idx,
      });
    });
    const merged = Array.from(map.values())
      .sort((a, b) => b.lastUsed - a.lastUsed)
      .slice(0, 12)
      .map(({ lastUsed: _ignored, ...entry }) => entry);
    writeJson(KEY_RECENT_PLAYERS, merged);
  },

  recordCompletedMatch(session: GameSession): {
    stats: PlayerStatsRecord[];
    history: GameHistoryRecord[];
  } {
    const winnerTeam = session.winnerTeam;
    if (!winnerTeam) {
      return { stats: this.loadPlayerStats(), history: this.loadGameHistory() };
    }

    const scoreValues = Object.values(session.matchScores);
    const maxScore = scoreValues.length > 0 ? Math.max(...scoreValues) : 0;
    const winnerSet = new Set<string>(
      session.matchTotalRounds > 1 && scoreValues.length > 0
        ? Object.entries(session.matchScores)
            .filter(([, s]) => s === maxScore)
            .map(([id]) => id)
        : session.winnerPlayerIds,
    );

    const prevStats = this.loadPlayerStats();
    const statsMap = new Map(prevStats.map((r) => [r.normalizedName, r]));

    for (const player of session.players) {
      const norm = player.name.trim().toLowerCase();
      const prev = statsMap.get(norm);
      const won = winnerSet.has(player.id);
      const scoreGained =
        session.matchScores[player.id] ??
        (session.playerScoreBreakdown[player.id]
          ? session.playerScoreBreakdown[player.id].winPoints +
            session.playerScoreBreakdown[player.id].guessBonusPoints
          : player.roundScore);
      const newCurrentStreak = won ? (prev?.currentStreak ?? 0) + 1 : 0;
      const newLongestStreak = Math.max(prev?.longestStreak ?? 0, newCurrentStreak);

      statsMap.set(norm, {
        normalizedName: norm,
        playerName: player.name.trim(),
        totalGames: (prev?.totalGames ?? 0) + 1,
        wins: (prev?.wins ?? 0) + (won ? 1 : 0),
        losses: (prev?.losses ?? 0) + (won ? 0 : 1),
        totalScore: (prev?.totalScore ?? 0) + scoreGained,
        timesImposter: (prev?.timesImposter ?? 0) + (player.role === PlayerRole.IMPOSTER ? 1 : 0),
        timesUndercover: (prev?.timesUndercover ?? 0) + (player.role === PlayerRole.UNDERCOVER ? 1 : 0),
        timesMrWhite: (prev?.timesMrWhite ?? 0) + (player.role === PlayerRole.MR_WHITE ? 1 : 0),
        currentStreak: newCurrentStreak,
        longestStreak: newLongestStreak,
      });
    }

    const updatedStats = Array.from(statsMap.values()).sort(
      (a, b) => b.totalScore - a.totalScore || b.wins - a.wins,
    );
    this.savePlayerStats(updatedStats);

    const winnerNames = session.players
      .filter((p) => winnerSet.has(p.id))
      .map((p) => p.name)
      .join(', ');
    const allPlayerNames = session.players.map((p) => p.name).join(', ');
    const newRecord: GameHistoryRecord = {
      sessionId: session.sessionId,
      playedAtMillis: Date.now(),
      mode: session.config.mode,
      playerCount: session.players.length,
      winnerTeam,
      civilianWord: session.civilianWord,
      altWord: session.altWord,
      winnerNames,
      allPlayerNames,
      roundsPlayed: session.currentRound,
    };

    const prevHistory = this.loadGameHistory();
    const updatedHistory = [newRecord, ...prevHistory.filter((h) => h.sessionId !== session.sessionId)];
    this.saveGameHistory(updatedHistory);

    return { stats: updatedStats, history: updatedHistory };
  },

  clearAllStatistics(): void {
    removeKey(KEY_STATS);
    removeKey(KEY_HISTORY);
  },
};
