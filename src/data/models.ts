import { toCyrillic } from './translations/serbianTransliterator';

export enum AppLanguage {
  SERBIAN_LATIN = 'SERBIAN_LATIN',
  SERBIAN_CYRILLIC = 'SERBIAN_CYRILLIC',
  ENGLISH = 'ENGLISH',
}

export const APP_LANGUAGE_META: Record<AppLanguage, { code: string; displayName: string }> = {
  [AppLanguage.SERBIAN_LATIN]: { code: 'sr-Latn', displayName: 'Srpski – latinica' },
  [AppLanguage.SERBIAN_CYRILLIC]: { code: 'sr-Cyrl', displayName: 'Српски – ћирилица' },
  [AppLanguage.ENGLISH]: { code: 'en', displayName: 'English' },
};

export const APP_LANGUAGE_ORDER: AppLanguage[] = [
  AppLanguage.SERBIAN_LATIN,
  AppLanguage.SERBIAN_CYRILLIC,
  AppLanguage.ENGLISH,
];

export enum GameMode {
  CLASSIC_IMPOSTER = 'CLASSIC_IMPOSTER',
  UNDERCOVER = 'UNDERCOVER',
}

export const GAME_MODE_ORDER: GameMode[] = [
  GameMode.CLASSIC_IMPOSTER,
  GameMode.UNDERCOVER,
];

export enum PlayerRole {
  CIVILIAN = 'CIVILIAN',
  IMPOSTER = 'IMPOSTER',
  UNDERCOVER = 'UNDERCOVER',
  MR_WHITE = 'MR_WHITE',
}

export enum Difficulty {
  EASY = 'EASY',
  NORMAL = 'NORMAL',
  HARD = 'HARD',
  ALL = 'ALL',
}

export enum WordCategory {
  FOOD_DRINKS = 'FOOD_DRINKS',
  ANIMALS = 'ANIMALS',
  SPORTS = 'SPORTS',
  MOVIES_TV = 'MOVIES_TV',
  MUSIC = 'MUSIC',
  TECHNOLOGY = 'TECHNOLOGY',
  JOBS_PROFESSIONS = 'JOBS_PROFESSIONS',
  SCHOOL = 'SCHOOL',
  NATURE = 'NATURE',
  TRAVEL = 'TRAVEL',
  CITIES_PLACES = 'CITIES_PLACES',
  HOME_EVERYDAY = 'HOME_EVERYDAY',
  CARS_TRANSPORT = 'CARS_TRANSPORT',
  FAMOUS_PEOPLE = 'FAMOUS_PEOPLE',
  BALKAN = 'BALKAN',
  MIXED = 'MIXED',
  CUSTOM = 'CUSTOM',
}

export enum GameLength {
  QUICK = 'QUICK',
  STANDARD = 'STANDARD',
  LONG = 'LONG',
}

export const GAME_LENGTH_ROUNDS: Record<GameLength, number> = {
  [GameLength.QUICK]: 3,
  [GameLength.STANDARD]: 5,
  [GameLength.LONG]: 10,
};

export const GAME_LENGTH_ORDER: GameLength[] = [
  GameLength.QUICK,
  GameLength.STANDARD,
  GameLength.LONG,
];

export enum QuestionsPerRound {
  SHORT = 'SHORT',
  STANDARD = 'STANDARD',
  LONG = 'LONG',
}

export const QUESTIONS_PER_ROUND_COUNT: Record<QuestionsPerRound, number> = {
  [QuestionsPerRound.SHORT]: 2,
  [QuestionsPerRound.STANDARD]: 3,
  [QuestionsPerRound.LONG]: 4,
};

export const QUESTIONS_PER_ROUND_ORDER: QuestionsPerRound[] = [
  QuestionsPerRound.SHORT,
  QuestionsPerRound.STANDARD,
  QuestionsPerRound.LONG,
];

export enum QuestionTheme {
  EVERYDAY = 'EVERYDAY',
  PREFERENCES = 'PREFERENCES',
  HABITS = 'HABITS',
  LOCATIONS = 'LOCATIONS',
  USES = 'USES',
  ASSOCIATIONS = 'ASSOCIATIONS',
  IMAGINATIVE = 'IMAGINATIVE',
  HYPOTHETICAL = 'HYPOTHETICAL',
}

export enum GamePhase {
  ROLE_REVEAL_HANDOFF = 'ROLE_REVEAL_HANDOFF',
  ROLE_REVEAL_SHOWN = 'ROLE_REVEAL_SHOWN',
  READY_TO_PLAY = 'READY_TO_PLAY',
  GUIDED_QUESTION = 'GUIDED_QUESTION',
  GUIDED_QUESTION_PASS = 'GUIDED_QUESTION_PASS',
  READY_TO_VOTE = 'READY_TO_VOTE',
  VOTE_HANDOFF = 'VOTE_HANDOFF',
  VOTE_SELECT = 'VOTE_SELECT',
  VOTE_NEUTRAL_PASS = 'VOTE_NEUTRAL_PASS',
  VOTE_RESULT = 'VOTE_RESULT',
  GUESS_WORD = 'GUESS_WORD',
  ROUND_SUMMARY = 'ROUND_SUMMARY',
  VICTORY = 'VICTORY',
}

export enum WinnerTeam {
  CIVILIANS = 'CIVILIANS',
  IMPOSTER = 'IMPOSTER',
  UNDERCOVER = 'UNDERCOVER',
  MR_WHITE = 'MR_WHITE',
}

export enum SpeakingOrder {
  LIST_ORDER = 'LIST_ORDER',
  RANDOM = 'RANDOM',
}

export interface ScoringConfig {
  civilianWinPoints: number;
  imposterSurvivePoints: number;
  imposterGuessWinPoints: number;
  undercoverSurvivePoints: number;
  mrWhiteGuessWinPoints: number;
}

export const DEFAULT_SCORING_CONFIG: ScoringConfig = {
  civilianWinPoints: 1,
  imposterSurvivePoints: 2,
  imposterGuessWinPoints: 3,
  undercoverSurvivePoints: 2,
  mrWhiteGuessWinPoints: 3,
};

export interface AppSettings {
  language: AppLanguage;
  soundEnabled: boolean;
  vibrationEnabled: boolean;
  statisticsEnabled: boolean;
  englishFallbackForSerbian: boolean;
  revealAnimationEnabled: boolean;
  scoring: ScoringConfig;
}

export const DEFAULT_APP_SETTINGS: AppSettings = {
  language: AppLanguage.SERBIAN_LATIN,
  soundEnabled: true,
  vibrationEnabled: true,
  statisticsEnabled: true,
  englishFallbackForSerbian: true,
  revealAnimationEnabled: true,
  scoring: { ...DEFAULT_SCORING_CONFIG },
};

export interface GameConfig {
  playerCount: number;
  mode: GameMode;
  category: WordCategory;
  difficulty: Difficulty;
  questionsPerRound: QuestionsPerRound;
  discussionSeconds: number;
  gameLength: GameLength;
  includeMrWhite: boolean;
  mixCustomWords: boolean;
  enabledCustomCategoryIds: string[];
}

export const DEFAULT_GAME_CONFIG: GameConfig = {
  playerCount: 4,
  mode: GameMode.CLASSIC_IMPOSTER,
  category: WordCategory.HOME_EVERYDAY,
  difficulty: Difficulty.NORMAL,
  questionsPerRound: QuestionsPerRound.STANDARD,
  discussionSeconds: 60,
  gameLength: GameLength.QUICK,
  includeMrWhite: false,
  mixCustomWords: true,
  enabledCustomCategoryIds: [],
};

export interface PlayerSetupEntry {
  id: string;
  name: string;
  avatarIndex: number; // 0..11
  colorIndex: number;  // 0..7
}

export interface WordPair {
  id: string;
  category: WordCategory;
  difficulty: Difficulty;
  civilianEn: string;
  altEn: string;
  civilianSr?: string | null;
  altSr?: string | null;
  isCustom?: boolean;
  customCategoryId?: string | null;
}

export function resolveCivilianWord(pair: WordPair, language: AppLanguage, _allowFallback = true): string {
  switch (language) {
    case AppLanguage.ENGLISH:
      return pair.civilianEn;
    case AppLanguage.SERBIAN_LATIN:
      return pair.civilianSr && pair.civilianSr.trim().length > 0 ? pair.civilianSr : pair.civilianEn;
    case AppLanguage.SERBIAN_CYRILLIC:
      return pair.civilianSr && pair.civilianSr.trim().length > 0
        ? toCyrillic(pair.civilianSr)
        : pair.civilianEn;
  }
}

export function resolveAltWord(pair: WordPair, language: AppLanguage, _allowFallback = true): string {
  switch (language) {
    case AppLanguage.ENGLISH:
      return pair.altEn;
    case AppLanguage.SERBIAN_LATIN:
      return pair.altSr && pair.altSr.trim().length > 0 ? pair.altSr : pair.altEn;
    case AppLanguage.SERBIAN_CYRILLIC:
      return pair.altSr && pair.altSr.trim().length > 0
        ? toCyrillic(pair.altSr)
        : pair.altEn;
  }
}

export interface PromptQuestion {
  id: string;
  category: WordCategory | null; // null = universal
  textSr: string;
  textEn: string;
  theme: QuestionTheme;
  difficulty: Difficulty;
  worksForUndercover: boolean;
  worksForImposter: boolean;
}

export function resolveQuestionText(q: PromptQuestion, language: AppLanguage): string {
  switch (language) {
    case AppLanguage.ENGLISH:
      return q.textEn;
    case AppLanguage.SERBIAN_LATIN:
      return q.textSr;
    case AppLanguage.SERBIAN_CYRILLIC:
      return toCyrillic(q.textSr);
  }
}

export interface GamePlayer {
  id: string;
  name: string;
  avatarIndex: number;
  colorIndex: number;
  seatOrder: number;
  role: PlayerRole;
  secretWord: string | null;
  isAlive: boolean;
  hasViewedRole: boolean;
  roundScore: number;
}

export interface VoteEntry {
  voterId: string;
  targetId: string;
  round: number;
  isRunoff: boolean;
}

export interface RoundHistoryEntry {
  round: number;
  isRunoff: boolean;
  voteCounts: Record<string, number>;
  eliminatedPlayerId: string | null;
  eliminatedRole: PlayerRole | null;
  votes: VoteEntry[];
  wasTie: boolean;
}

export interface ScoreBreakdown {
  winPoints: number;
  guessBonusPoints: number;
}

export function scoreBreakdownTotal(b: ScoreBreakdown | undefined): number {
  if (!b) return 0;
  return b.winPoints + b.guessBonusPoints;
}

export interface GameSession {
  sessionId: string;
  createdAtMillis: number;
  config: GameConfig;
  phase: GamePhase;
  currentRound: number;
  matchRound: number;
  matchTotalRounds: number;
  matchScores: Record<string, number>;
  wordPairId: string;
  wordCategory: WordCategory;
  civilianWord: string;
  altWord: string;
  categoryName: string;
  question1Text: string | null;
  question2Text: string | null;
  guidedQuestionIds: string[];
  guidedQuestionTexts: string[];
  currentQuestionIndex: number;
  allQuestionsCompleted: boolean;
  usedQuestionIds: string[];
  players: GamePlayer[];
  currentRevealIndex: number;
  speakingOrder: SpeakingOrder;
  speakerSequenceIds: string[];
  activeSpeakerIndex: number;
  remainingSeconds: number;
  timerRunning: boolean;
  currentVoterIndex: number;
  currentVotes: Record<string, string>;
  eligibleCandidateIds: string[];
  tiedCandidateIds: string[];
  isRunoffVote: boolean;
  lastEliminatedPlayerId: string | null;
  lastVoteCounts: Record<string, number>;
  lastRevealedBallots: Record<string, string>;
  lastVoteWasTie: boolean;
  guessingPlayerId: string | null;
  lastGuessText: string | null;
  lastGuessCorrect: boolean | null;
  winnerTeam: WinnerTeam | null;
  winnerPlayerIds: string[];
  playerScoreBreakdown: Record<string, ScoreBreakdown>;
  history: RoundHistoryEntry[];
  usedWordIds: string[];
  statsRecorded: boolean;
}

export interface RoleDistribution {
  civilians: number;
  imposters: number;
  undercover: number;
  mrWhite: number;
}

export function roleDistributionTotal(d: RoleDistribution): number {
  return d.civilians + d.imposters + d.undercover + d.mrWhite;
}

export interface CustomWordCategory {
  id: string;
  name: string;
  enabled: boolean;
  createdAt: number;
}

export interface CustomWordPairItem {
  id: string;
  categoryId: string;
  wordA: string;
  wordB: string;
  difficulty: Difficulty;
}

export interface PlayerStatsRecord {
  playerName: string;
  normalizedName: string;
  totalGames: number;
  wins: number;
  losses: number;
  totalScore: number;
  timesImposter: number;
  timesUndercover: number;
  timesMrWhite: number;
  currentStreak: number;
  longestStreak: number;
}

export function getWinRatePercent(r: PlayerStatsRecord): number {
  return r.totalGames === 0 ? 0 : Math.floor((r.wins * 100) / r.totalGames);
}

export interface GameHistoryRecord {
  sessionId: string;
  playedAtMillis: number;
  mode: GameMode;
  playerCount: number;
  winnerTeam: WinnerTeam;
  civilianWord: string;
  altWord: string;
  winnerNames: string;
  allPlayerNames: string;
  roundsPlayed: number;
}

export enum AppScreen {
  HOME = 'HOME',
  GAME_SETUP = 'GAME_SETUP',
  PLAYER_SETUP = 'PLAYER_SETUP',
  ACTIVE_GAME = 'ACTIVE_GAME',
  HOW_TO_PLAY = 'HOW_TO_PLAY',
  STATISTICS = 'STATISTICS',
  SETTINGS = 'SETTINGS',
  CUSTOM_WORDS = 'CUSTOM_WORDS',
}

export enum PlayerValidationResult {
  VALID = 'VALID',
  INVALID_COUNT = 'INVALID_COUNT',
  EMPTY_NAME = 'EMPTY_NAME',
  DUPLICATE_NAME = 'DUPLICATE_NAME',
}
