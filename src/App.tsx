import React, { useCallback, useEffect, useMemo, useRef, useState } from 'react';
import {
  AppLanguage,
  AppScreen,
  AppSettings,
  CustomWordCategory,
  CustomWordPairItem,
  GameConfig,
  GameHistoryRecord,
  GamePhase,
  GameSession,
  PlayerRole,
  PlayerSetupEntry,
  PlayerStatsRecord,
  PlayerValidationResult,
  WordCategory,
} from './data/models';
import { GameRepository } from './data/storage/gameRepository';
import { stringsFor } from './data/translations/strings';
import { selectWordPair, toWordPairs } from './data/words/wordDatabase';
import { GameEngine } from './game/gameEngine';
import { AudioFeedback } from './utils/audioFeedback';
import { HomeScreen } from './screens/HomeScreen';
import { GameSetupScreen } from './screens/GameSetupScreen';
import { PlayerSetupScreen } from './screens/PlayerSetupScreen';
import { PrivacyShieldOverlay, RoleRevealScreen } from './screens/RoleRevealScreen';
import { GuidedQuestionScreen } from './screens/GuidedQuestionScreen';
import { VotingScreen } from './screens/VotingScreen';
import { GuessWordScreen } from './screens/GuessWordScreen';
import { VictoryScreen } from './screens/VictoryScreen';
import { HowToPlayScreen } from './screens/HowToPlayScreen';
import { StatisticsScreen } from './screens/StatisticsScreen';
import { SettingsScreen } from './screens/SettingsScreen';
import { CustomWordsScreen } from './screens/CustomWordsScreen';

const DEFAULT_PLAYER_NAMES = ['Ana', 'Marko', 'Sofija', 'Luka', 'Milica', 'Viktor'];

function makeDefaultPlayers(count: number): PlayerSetupEntry[] {
  return Array.from({ length: count }, (_, idx) => ({
    id: `p_${idx + 1}`,
    name: DEFAULT_PLAYER_NAMES[idx] ?? `Player ${idx + 1}`,
    avatarIndex: idx % 12,
    colorIndex: idx % 8,
  }));
}

function sanitizeSessionOnResume(session: GameSession): GameSession {
  if (session.phase === GamePhase.ROLE_REVEAL_SHOWN) {
    return { ...session, phase: GamePhase.ROLE_REVEAL_HANDOFF };
  }
  if (session.phase === GamePhase.VOTE_SELECT) {
    return { ...session, phase: GamePhase.VOTE_HANDOFF };
  }
  return session;
}

function makeId(prefix: string): string {
  if (typeof crypto !== 'undefined' && typeof crypto.randomUUID === 'function') {
    return `${prefix}_${crypto.randomUUID()}`;
  }
  return `${prefix}_${Date.now()}_${Math.random().toString(36).slice(2, 8)}`;
}

export const App: React.FC = () => {
  const [settings, setSettings] = useState<AppSettings>(() => GameRepository.loadSettings());
  const [config, setConfig] = useState<GameConfig>(() => GameRepository.loadLastConfig());
  const [players, setPlayers] = useState<PlayerSetupEntry[]>(() => {
    const savedConfig = GameRepository.loadLastConfig();
    return makeDefaultPlayers(savedConfig.playerCount);
  });
  const [recentPlayers, setRecentPlayers] = useState<PlayerSetupEntry[]>(() =>
    GameRepository.loadRecentPlayers(),
  );
  const [customCategories, setCustomCategories] = useState<CustomWordCategory[]>(() =>
    GameRepository.loadCustomCategories(),
  );
  const [customPairs, setCustomPairs] = useState<CustomWordPairItem[]>(() =>
    GameRepository.loadCustomPairs(),
  );
  const [stats, setStats] = useState<PlayerStatsRecord[]>(() => GameRepository.loadPlayerStats());
  const [history, setHistory] = useState<GameHistoryRecord[]>(() =>
    GameRepository.loadGameHistory(),
  );

  const initialResume = useMemo(() => {
    const saved = GameRepository.loadActiveSession();
    if (!saved || saved.phase === GamePhase.VICTORY) return null;
    return sanitizeSessionOnResume(saved);
  }, []);

  const [activeSession, setActiveSession] = useState<GameSession | null>(initialResume);
  const [showResumePrompt, setShowResumePrompt] = useState<boolean>(initialResume !== null);
  const [screen, setScreen] = useState<AppScreen>(AppScreen.HOME);
  const [privacyMasked, setPrivacyMasked] = useState<boolean>(false);

  // Track fair non-repeating special role assignments across rounds/rematches
  const previousSpecialRolesRef = useRef<Record<string, PlayerRole>>({});

  const strings = useMemo(() => stringsFor(settings.language), [settings.language]);

  const hasCustomWordPairs = useMemo(
    () => toWordPairs(customCategories, customPairs).length > 0,
    [customCategories, customPairs],
  );

  // Keep player list length synced with config.playerCount
  const syncPlayersLength = useCallback((nextCount: number) => {
    setPlayers((prev) => {
      if (prev.length === nextCount) return prev;
      if (prev.length > nextCount) return prev.slice(0, nextCount);
      const extras = Array.from({ length: nextCount - prev.length }, (_, offset) => {
        const idx = prev.length + offset;
        return {
          id: `p_${idx + 1}_${Date.now().toString(36)}`,
          name: DEFAULT_PLAYER_NAMES[idx] ?? `Player ${idx + 1}`,
          avatarIndex: idx % 12,
          colorIndex: idx % 8,
        };
      });
      return [...prev, ...extras];
    });
  }, []);

  // Persist settings & config
  useEffect(() => {
    GameRepository.saveSettings(settings);
  }, [settings]);

  useEffect(() => {
    GameRepository.saveLastConfig(config);
  }, [config]);

  useEffect(() => {
    GameRepository.saveActiveSession(activeSession);
  }, [activeSession]);

  // Privacy shield on app backgrounding / tab switch
  useEffect(() => {
    const handleVisibility = () => {
      if (document.visibilityState === 'hidden') {
        setActiveSession((curr) => {
          if (!curr) return curr;
          if (
            curr.phase === GamePhase.ROLE_REVEAL_SHOWN ||
            curr.phase === GamePhase.VOTE_SELECT
          ) {
            setPrivacyMasked(true);
            return sanitizeSessionOnResume(curr);
          }
          return curr;
        });
      }
    };
    document.addEventListener('visibilitychange', handleVisibility);
    return () => document.removeEventListener('visibilitychange', handleVisibility);
  }, []);

  // Auto-record stats when final VICTORY phase is reached
  useEffect(() => {
    if (
      activeSession &&
      activeSession.phase === GamePhase.VICTORY &&
      !activeSession.statsRecorded
    ) {
      if (settings.statisticsEnabled) {
        const result = GameRepository.recordCompletedMatch(activeSession);
        setStats(result.stats);
        setHistory(result.history);
      }
      setActiveSession((curr) => (curr ? { ...curr, statsRecorded: true } : curr));
    }
  }, [activeSession, settings.statisticsEnabled]);

  // Update HTML lang attribute to match active language
  useEffect(() => {
    document.documentElement.lang =
      settings.language === AppLanguage.ENGLISH
        ? 'en'
        : settings.language === AppLanguage.SERBIAN_CYRILLIC
          ? 'sr-Cyrl'
          : 'sr-Latn';
  }, [settings.language]);

  const recordSpecialRolesFromSession = (session: GameSession) => {
    const map: Record<string, PlayerRole> = { ...previousSpecialRolesRef.current };
    for (const p of session.players) {
      if (p.role !== PlayerRole.CIVILIAN) {
        map[p.name.trim().toLowerCase()] = p.role;
      }
    }
    previousSpecialRolesRef.current = map;
  };

  const buildNewRoundSession = (params: {
    baseConfig: GameConfig;
    playerEntries: PlayerSetupEntry[];
    previousSession: GameSession | null;
    continueMatch: boolean;
  }): GameSession => {
    const { baseConfig, playerEntries, previousSession, continueMatch } = params;
    const effectiveCategory =
      baseConfig.category === WordCategory.CUSTOM && !hasCustomWordPairs
        ? WordCategory.HOME_EVERYDAY
        : baseConfig.category;
    const finalConfig: GameConfig = { ...baseConfig, category: effectiveCategory };

    const usedWords = new Set(previousSession?.usedWordIds ?? []);
    const usedQuestions = new Set(previousSession?.usedQuestionIds ?? []);

    const pair = selectWordPair(
      finalConfig.category,
      finalConfig.difficulty,
      finalConfig.mixCustomWords,
      customCategories,
      customPairs,
      usedWords,
    );

    const categoryLabel = strings.categories[pair.category] ?? strings.categories[finalConfig.category];

    const newSession = GameEngine.createSession({
      config: finalConfig,
      playerEntries,
      wordPair: pair,
      language: settings.language,
      allowEnglishFallback: settings.englishFallbackForSerbian,
      categoryLabel,
      previousUsedWordIds: usedWords,
      previousUsedQuestionIds: usedQuestions,
      previousSpecialRoles: previousSpecialRolesRef.current,
      existingMatchScores: continueMatch && previousSession ? previousSession.matchScores : null,
      matchRound: continueMatch && previousSession ? previousSession.matchRound + 1 : 1,
      sessionId: continueMatch && previousSession ? previousSession.sessionId : undefined,
      previousStarterPlayerId: previousSession?.speakerSequenceIds[0] ?? null,
    });

    recordSpecialRolesFromSession(newSession);
    return newSession;
  };

  const handleTap = () => AudioFeedback.tap(settings.soundEnabled, settings.vibrationEnabled);

  const handleUpdateConfig = (updater: (c: GameConfig) => GameConfig) => {
    handleTap();
    setConfig((prev) => {
      const next = updater(prev);
      if (next.playerCount !== prev.playerCount) {
        syncPlayersLength(next.playerCount);
      }
      return next;
    });
  };

  const handleUpdatePlayer = (
    index: number,
    updater: (p: PlayerSetupEntry) => PlayerSetupEntry,
  ) => {
    setPlayers((prev) => prev.map((p, i) => (i === index ? updater(p) : p)));
  };

  const handleMovePlayer = (fromIndex: number, toIndex: number) => {
    if (toIndex < 0 || toIndex >= players.length) return;
    handleTap();
    setPlayers((prev) => {
      const next = [...prev];
      const [moved] = next.splice(fromIndex, 1);
      next.splice(toIndex, 0, moved);
      return next;
    });
  };

  const handleStartGame = () => {
    if (GameEngine.validatePlayers(players) !== PlayerValidationResult.VALID) return;
    AudioFeedback.hostCue(settings.soundEnabled, settings.vibrationEnabled);
    GameRepository.saveRecentPlayers(players);
    setRecentPlayers(GameRepository.loadRecentPlayers());
    const session = buildNewRoundSession({
      baseConfig: config,
      playerEntries: players,
      previousSession: null,
      continueMatch: false,
    });
    setActiveSession(session);
    setShowResumePrompt(false);
    setScreen(AppScreen.ACTIVE_GAME);
  };

  const handleNextMatchRound = () => {
    if (!activeSession) return;
    AudioFeedback.hostCue(settings.soundEnabled, settings.vibrationEnabled);
    const entries: PlayerSetupEntry[] = activeSession.players.map((p) => ({
      id: p.id,
      name: p.name,
      avatarIndex: p.avatarIndex,
      colorIndex: p.colorIndex,
    }));
    const nextSession = buildNewRoundSession({
      baseConfig: activeSession.config,
      playerEntries: entries,
      previousSession: activeSession,
      continueMatch: true,
    });
    setActiveSession(nextSession);
  };

  const handlePlayAgain = () => {
    if (!activeSession) return;
    AudioFeedback.hostCue(settings.soundEnabled, settings.vibrationEnabled);
    const entries: PlayerSetupEntry[] = activeSession.players.map((p) => ({
      id: p.id,
      name: p.name,
      avatarIndex: p.avatarIndex,
      colorIndex: p.colorIndex,
    }));
    const nextSession = buildNewRoundSession({
      baseConfig: activeSession.config,
      playerEntries: entries,
      previousSession: activeSession,
      continueMatch: false,
    });
    setActiveSession(nextSession);
  };

  const handleExitToHome = () => {
    handleTap();
    setShowResumePrompt(false);
    setScreen(AppScreen.HOME);
  };

  const handleDiscardSavedGame = () => {
    handleTap();
    setActiveSession(null);
    setShowResumePrompt(false);
  };

  const handleAddCategory = (name: string) => {
    handleTap();
    const newCat: CustomWordCategory = {
      id: makeId('cat'),
      name,
      enabled: true,
      createdAt: Date.now(),
    };
    const next = [...customCategories, newCat];
    setCustomCategories(next);
    GameRepository.saveCustomCategories(next);
  };

  const handleToggleCategory = (categoryId: string, enabled: boolean) => {
    handleTap();
    const next = customCategories.map((c) => (c.id === categoryId ? { ...c, enabled } : c));
    setCustomCategories(next);
    GameRepository.saveCustomCategories(next);
  };

  const handleDeleteCategory = (categoryId: string) => {
    handleTap();
    const nextCats = customCategories.filter((c) => c.id !== categoryId);
    const nextPairs = customPairs.filter((p) => p.categoryId !== categoryId);
    setCustomCategories(nextCats);
    setCustomPairs(nextPairs);
    GameRepository.saveCustomCategories(nextCats);
    GameRepository.saveCustomPairs(nextPairs);
  };

  const handleSavePair = (pair: Omit<CustomWordPairItem, 'id'>, editId?: string) => {
    handleTap();
    const next = editId
      ? customPairs.map((p) => (p.id === editId ? { ...pair, id: editId } : p))
      : [...customPairs, { ...pair, id: makeId('pair') }];
    setCustomPairs(next);
    GameRepository.saveCustomPairs(next);
  };

  const handleDeletePair = (pairId: string) => {
    handleTap();
    const next = customPairs.filter((p) => p.id !== pairId);
    setCustomPairs(next);
    GameRepository.saveCustomPairs(next);
  };

  const handleResetStats = () => {
    handleTap();
    GameRepository.clearAllStatistics();
    setStats([]);
    setHistory([]);
  };

  const renderActiveGame = () => {
    if (!activeSession) {
      return (
        <HomeScreen
          strings={strings}
          hasActiveSession={false}
          showResumePrompt={false}
          animateEnabled={settings.revealAnimationEnabled}
          onNewGame={() => {
            handleTap();
            setScreen(AppScreen.GAME_SETUP);
          }}
          onResumeGame={() => {}}
          onDismissResume={() => {}}
          onDiscardSavedGame={handleDiscardSavedGame}
          onOpenHowToPlay={() => {
            handleTap();
            setScreen(AppScreen.HOW_TO_PLAY);
          }}
          onOpenStatistics={() => {
            handleTap();
            setScreen(AppScreen.STATISTICS);
          }}
          onOpenSettings={() => {
            handleTap();
            setScreen(AppScreen.SETTINGS);
          }}
        />
      );
    }

    switch (activeSession.phase) {
      case GamePhase.ROLE_REVEAL_HANDOFF:
      case GamePhase.ROLE_REVEAL_SHOWN:
      case GamePhase.READY_TO_PLAY:
        return (
          <RoleRevealScreen
            strings={strings}
            session={activeSession}
            animateEnabled={settings.revealAnimationEnabled}
            onExitToHome={handleExitToHome}
            onReveal={() => {
              AudioFeedback.cardReveal(settings.soundEnabled, settings.vibrationEnabled);
              setActiveSession((curr) => (curr ? GameEngine.revealCurrentPlayerRole(curr) : curr));
            }}
            onHide={() => {
              setActiveSession((curr) => (curr ? GameEngine.hideCurrentPlayerRole(curr) : curr));
            }}
            onAcknowledge={() => {
              handleTap();
              setActiveSession((curr) =>
                curr ? GameEngine.acknowledgeCurrentPlayerRole(curr) : curr,
              );
            }}
            onStartRound={() => {
              AudioFeedback.hostCue(settings.soundEnabled, settings.vibrationEnabled);
              setActiveSession((curr) => (curr ? GameEngine.beginActionRound(curr) : curr));
            }}
          />
        );

      case GamePhase.GUIDED_QUESTION:
      case GamePhase.GUIDED_QUESTION_PASS:
      case GamePhase.READY_TO_VOTE:
        return (
          <GuidedQuestionScreen
            strings={strings}
            session={activeSession}
            animateEnabled={settings.revealAnimationEnabled}
            onExitToHome={handleExitToHome}
            onAdvanceQuestion={() => {
              AudioFeedback.hostCue(settings.soundEnabled, settings.vibrationEnabled);
              setActiveSession((curr) => (curr ? GameEngine.advanceGuidedQuestion(curr) : curr));
            }}
            onStartVoting={() => {
              handleTap();
              setActiveSession((curr) => (curr ? GameEngine.startVoting(curr) : curr));
            }}
          />
        );

      case GamePhase.VOTE_HANDOFF:
      case GamePhase.VOTE_SELECT:
      case GamePhase.VOTE_NEUTRAL_PASS:
      case GamePhase.VOTE_RESULT:
        return (
          <VotingScreen
            strings={strings}
            session={activeSession}
            animateEnabled={settings.revealAnimationEnabled}
            onExitToHome={handleExitToHome}
            onGroupVote={(targetId) => {
              AudioFeedback.voteResult(settings.soundEnabled, settings.vibrationEnabled);
              setActiveSession((curr) => (curr ? GameEngine.castGroupVote(curr, targetId) : curr));
            }}
            onProceedAfterResult={() => {
              handleTap();
              setActiveSession((curr) => {
                if (!curr) return curr;
                const next = GameEngine.proceedAfterVoteResult(
                  curr,
                  settings.scoring,
                  settings.language,
                );
                if (
                  next.phase === GamePhase.VICTORY ||
                  next.phase === GamePhase.ROUND_SUMMARY
                ) {
                  AudioFeedback.victory(settings.soundEnabled, settings.vibrationEnabled);
                }
                return next;
              });
            }}
          />
        );

      case GamePhase.GUESS_WORD:
        return (
          <GuessWordScreen
            strings={strings}
            session={activeSession}
            onExitToHome={handleExitToHome}
            onSubmitGuess={(guess) => {
              setActiveSession((curr) => {
                if (!curr) return curr;
                const next = GameEngine.submitSecretWordGuess(
                  curr,
                  guess,
                  settings.scoring,
                  settings.language,
                );
                if (
                  next.phase === GamePhase.VICTORY ||
                  next.phase === GamePhase.ROUND_SUMMARY
                ) {
                  AudioFeedback.victory(settings.soundEnabled, settings.vibrationEnabled);
                } else {
                  AudioFeedback.voteResult(settings.soundEnabled, settings.vibrationEnabled);
                }
                return next;
              });
            }}
          />
        );

      case GamePhase.ROUND_SUMMARY:
      case GamePhase.VICTORY:
        return (
          <VictoryScreen
            strings={strings}
            session={activeSession}
            animateEnabled={settings.revealAnimationEnabled}
            onNextRound={handleNextMatchRound}
            onPlayAgain={handlePlayAgain}
            onBackToHome={() => {
              handleTap();
              if (activeSession.phase === GamePhase.VICTORY) {
                setActiveSession(null);
              }
              setShowResumePrompt(false);
              setScreen(AppScreen.HOME);
            }}
          />
        );
    }
  };

  return (
    <>
      {screen === AppScreen.HOME && (
        <HomeScreen
          strings={strings}
          hasActiveSession={activeSession !== null && activeSession.phase !== GamePhase.VICTORY}
          showResumePrompt={showResumePrompt}
          animateEnabled={settings.revealAnimationEnabled}
          onNewGame={() => {
            handleTap();
            setShowResumePrompt(false);
            setScreen(AppScreen.GAME_SETUP);
          }}
          onResumeGame={() => {
            handleTap();
            setShowResumePrompt(false);
            if (activeSession) {
              setScreen(AppScreen.ACTIVE_GAME);
            }
          }}
          onDismissResume={() => setShowResumePrompt(false)}
          onDiscardSavedGame={handleDiscardSavedGame}
          onOpenHowToPlay={() => {
            handleTap();
            setScreen(AppScreen.HOW_TO_PLAY);
          }}
          onOpenStatistics={() => {
            handleTap();
            setScreen(AppScreen.STATISTICS);
          }}
          onOpenSettings={() => {
            handleTap();
            setScreen(AppScreen.SETTINGS);
          }}
        />
      )}

      {screen === AppScreen.GAME_SETUP && (
        <GameSetupScreen
          strings={strings}
          config={config}
          language={settings.language}
          statisticsEnabled={settings.statisticsEnabled}
          hasCustomWordPairs={hasCustomWordPairs}
          onBack={() => {
            handleTap();
            setScreen(AppScreen.HOME);
          }}
          onUpdateConfig={handleUpdateConfig}
          onChangeLanguage={(lang) => {
            handleTap();
            setSettings((prev) => ({ ...prev, language: lang }));
          }}
          onToggleStats={(enabled) => {
            handleTap();
            setSettings((prev) => ({ ...prev, statisticsEnabled: enabled }));
          }}
          onContinueToPlayers={() => {
            handleTap();
            syncPlayersLength(config.playerCount);
            setScreen(AppScreen.PLAYER_SETUP);
          }}
        />
      )}

      {screen === AppScreen.PLAYER_SETUP && (
        <PlayerSetupScreen
          strings={strings}
          players={players}
          recentPlayers={recentPlayers}
          onBack={() => {
            handleTap();
            setScreen(AppScreen.GAME_SETUP);
          }}
          onUpdatePlayer={handleUpdatePlayer}
          onMovePlayer={handleMovePlayer}
          onStartGame={handleStartGame}
        />
      )}

      {screen === AppScreen.ACTIVE_GAME && renderActiveGame()}

      {screen === AppScreen.HOW_TO_PLAY && (
        <HowToPlayScreen
          strings={strings}
          scoring={settings.scoring}
          onBack={() => {
            handleTap();
            setScreen(AppScreen.HOME);
          }}
          onPlayNow={() => {
            handleTap();
            setScreen(AppScreen.GAME_SETUP);
          }}
        />
      )}

      {screen === AppScreen.STATISTICS && (
        <StatisticsScreen
          strings={strings}
          stats={stats}
          history={history}
          onBack={() => {
            handleTap();
            setScreen(AppScreen.HOME);
          }}
          onResetStats={handleResetStats}
        />
      )}

      {screen === AppScreen.SETTINGS && (
        <SettingsScreen
          strings={strings}
          settings={settings}
          onBack={() => {
            handleTap();
            setScreen(AppScreen.HOME);
          }}
          onOpenCustomWords={() => {
            handleTap();
            setScreen(AppScreen.CUSTOM_WORDS);
          }}
          onUpdateSettings={(updater) => {
            handleTap();
            setSettings(updater);
          }}
        />
      )}

      {screen === AppScreen.CUSTOM_WORDS && (
        <CustomWordsScreen
          strings={strings}
          categories={customCategories}
          pairs={customPairs}
          onBack={() => {
            handleTap();
            setScreen(AppScreen.SETTINGS);
          }}
          onAddCategory={handleAddCategory}
          onToggleCategory={handleToggleCategory}
          onDeleteCategory={handleDeleteCategory}
          onSavePair={handleSavePair}
          onDeletePair={handleDeletePair}
        />
      )}

      {privacyMasked && (
        <PrivacyShieldOverlay
          strings={strings}
          onDismiss={() => {
            handleTap();
            setPrivacyMasked(false);
          }}
        />
      )}
    </>
  );
};

export default App;
