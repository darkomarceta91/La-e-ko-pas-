import {
  AppLanguage,
  Difficulty,
  GameLength,
  GameMode,
  PlayerRole,
  QuestionsPerRound,
  WinnerTeam,
  WordCategory,
} from '../models';
import { toCyrillic } from './serbianTransliterator';

export interface HostStrings {
  questionsPerRoundLabel: string;
  questionsShort: string;
  questionsStandard: string;
  questionsLong: string;
  questionProgressFormat: string;
  playerTurnFormat: string;
  answerAloudInstruction: string;
  confirmAnsweredButton: string;
  answerRecordedTitle: string;
  passToNextPlayerFormat: string;
  nextQuestionStartingFormat: string;
  nextPlayerReadyButton: string;
  allAnsweredTitle: string;
  allAnsweredSubtitle: string;
  tieRevoteTitle: string;
  tieRevoteSubtitle: string;
  startVotingButton: string;
  startRevoteButton: string;
  startGuidedQuestionsButton: string;
  noTypingHint: string;
  hostBadge: string;
  firstSpeakerLabel: string;
  circleOrderHint: string;
  answerStyleLabel: string;
  answerStyleShortBadge: string;
  answerStyleImposterHint: string;
  answerStyleUndercoverHint: string;
}

export interface AppStrings {
  host: HostStrings;
  appTitle: string;
  appSubtitle: string;
  versionLabel: string;
  newGame: string;
  resumeGame: string;
  resumePromptTitle: string;
  resumePromptBody: string;
  resumeConfirm: string;
  discardGame: string;
  howToPlay: string;
  statistics: string;
  settings: string;
  customWords: string;
  back: string;
  next: string;
  cancel: string;
  confirm: string;
  save: string;
  delete: string;
  edit: string;
  close: string;
  reset: string;
  continueText: string;
  decreaseLabel: string;
  increaseLabel: string;

  // Setup
  gameSetupTitle: string;
  playersCountLabel: string;
  playersUnit: string;
  gameModeLabel: string;
  modeClassicTitle: string;
  modeClassicDesc: string;
  modeUndercoverTitle: string;
  modeUndercoverDesc: string;
  rolePreviewTitle: string;
  categoryLabel: string;
  difficultyLabel: string;
  timerLabel: string;
  unlimited: string;
  secondsShort: string;
  gameLengthLabel: string;
  lengthQuick: string;
  lengthStandard: string;
  lengthLong: string;
  roundsShortFormat: string;
  mrWhiteToggle: string;
  mrWhiteDesc: string;
  mrWhiteRequiresFive: string;
  mixCustomWordsLabel: string;
  mixCustomWordsDesc: string;
  statsToggleLabel: string;
  languageLabel: string;
  configurePlayers: string;

  // Player Setup
  playerSetupTitle: string;
  playerSetupSubtitle: string;
  playerNameHint: string;
  duplicateNameError: string;
  emptyNameError: string;
  chooseAvatar: string;
  chooseColor: string;
  recentPlayersLabel: string;
  startGame: string;
  seatOrderLabel: string;
  moveUp: string;
  moveDown: string;

  // Roles
  roleCivilian: string;
  roleImposter: string;
  roleUndercover: string;
  roleMrWhite: string;

  // Categories
  categories: Record<WordCategory, string>;

  // Difficulties
  diffEasy: string;
  diffNormal: string;
  diffHard: string;
  diffAll: string;

  // Reveal
  passPhoneTo: string;
  privacyWarning: string;
  privacyMaskTitle: string;
  privacyMaskSubtitle: string;
  privacyMaskButton: string;
  holdToReveal: string;
  releaseAutoHideHint: string;
  swipeUpToReveal: string;
  swipeUpReleaseHint: string;
  peekedReadyBadge: string;
  yourSecretRole: string;
  yourSecretWord: string;
  neutralWordCardLabel: string;
  neutralWordPrompt: string;
  noWordLabel: string;
  youAreImposterBanner: string;
  imposterPrompt: string;
  mrWhitePrompt: string;
  civilianPrompt: string;
  gotItHide: string;
  readyToPlayTitle: string;
  readyToPlaySubtitle: string;
  startClueRound: string;
  startQuestions: string;
  allRolesViewed: string;
  playerProgressFormat: string;

  // Clue & Question rounds
  clueRoundTitle: string;
  clueRoundSubtitle: string;
  questionRoundLabel: string;
  questionInstruction: string;
  nextQuestionButton: string;
  openDiscussionButton: string;
  playerAnsweredNext: string;
  turnProgressFormat: string;

  // Discussion
  roundLabel: string;
  matchRoundFormat: string;
  tieDiscussionBadge: string;
  discussionTitle: string;
  tieDiscussionSubtitle: string;
  speakingNow: string;
  nextSpeaker: string;
  orderSequential: string;
  orderRandom: string;
  pauseTimer: string;
  resumeTimer: string;
  endDiscussion: string;
  timeUpTitle: string;
  unlimitedDiscussion: string;

  // Voting
  votingTitle: string;
  groupVoteSubtitle: string;
  eliminatePlayerFormat: string;
  runoffVotingTitle: string;
  runoffSuffix: string;
  confirmIdentityPrompt: string;
  iAmPlayer: string;
  selectSuspect: string;
  runoffCandidateHint: string;
  cannotVoteSelfHint: string;
  confirmVoteTitle: string;
  confirmVoteMessage: string;
  lockVote: string;
  neutralPassTitle: string;
  neutralPassSubtitle: string;
  neutralPassButton: string;
  voteCountProgress: string;
  votingResultsTitle: string;
  allBallotsLabel: string;
  votedForFormat: string;
  tieOccurredTitle: string;
  tieRunoffMessage: string;
  startTieDiscussion: string;
  tieNoEliminationTitle: string;
  tieNoEliminationMessage: string;
  eliminatedLabel: string;
  revealedRoleLabel: string;
  proceedButton: string;
  continueNextRound: string;
  proceedToGuess: string;
  viewFinalResults: string;

  // Guess Word
  guessWordTitle: string;
  guessWordSubtitle: string;
  guessWordInputHint: string;
  submitGuess: string;
  skipGuess: string;

  // Round Summary & Victory
  roundSummaryTitle: string;
  nextMatchRoundButton: string;
  cumulativeScoreboardTitle: string;
  matchWinnerLabel: string;
  victoryTitle: string;
  civiliansWin: string;
  imposterWins: string;
  undercoverWins: string;
  mrWhiteWins: string;
  secretWordRevealLabel: string;
  altWordRevealLabel: string;
  allRolesTitle: string;
  eliminatedTag: string;
  survivedTag: string;
  votingHistoryTitle: string;
  playAgain: string;
  backToHome: string;
  guessOutcomeCorrect: string;
  guessOutcomeWrong: string;
  tieRoundSummary: string;
  noEliminationSummary: string;
  eliminatedSummary: string;
  pointsShort: string;

  // Custom Words
  customWordsSubtitle: string;
  addCategory: string;
  categoryNameHint: string;
  addWordPair: string;
  wordAHint: string;
  wordBHint: string;
  previewPair: string;
  validationSameWords: string;
  validationEmptyWords: string;
  validationEmptyCategory: string;
  noCustomCategories: string;
  noPairsInCategory: string;
  pairCountFormat: string;

  // Stats
  statsSubtitle: string;
  totalGamesLabel: string;
  topPlayerLabel: string;
  bestStreakLabel: string;
  winRateLabel: string;
  winsLabel: string;
  lossesLabel: string;
  leaderboardTitle: string;
  matchHistoryTitle: string;
  resetStatsButton: string;
  resetStatsConfirmTitle: string;
  resetStatsConfirmBody: string;
  noStatsYet: string;
  roleCountsFormat: string;
  streakShortLabel: string;

  // Settings
  settingsSubtitle: string;
  soundLabel: string;
  vibrationLabel: string;
  revealAnimLabel: string;
  englishFallbackLabel: string;
  englishFallbackDesc: string;
  scoringConfigTitle: string;
  scoreCivilianWin: string;
  scoreImposterSurvive: string;
  scoreImposterGuess: string;
  scoreUndercoverSurvive: string;
  scoreMrWhiteGuess: string;
  privacyPolicyTitle: string;
  privacyPolicyBody: string;
  aboutTitle: string;
  aboutBody: string;

  // How To Play
  howToPlayIntro: string;
  howToStepBadgeFormat: string;
  howToStep1Title: string;
  howToStep1Body: string;
  howToStep2Title: string;
  howToStep2Body: string;
  howToStep3Title: string;
  howToStep3Body: string;
  howToStep4Title: string;
  howToStep4Body: string;
  howToStep5Title: string;
  howToStep5Body: string;
  howToStep2Example: string;
  howToStep1CivilianLine: string;
  howToStep1ImposterLine: string;
  howToStep1UndercoverLine: string;
  howToStep1SecretNote: string;
  howToStep3CivilianLine: string;
  howToStep3ImposterLine: string;
  howToStep5CivilianLine: string;
  howToStep5ImposterLine: string;
  howToScoringTitle: string;
  howToScoringSubtitle: string;
  howToScoringNote: string;
  howToPlayNowButton: string;
  offlineBadge: string;
  winConditionLabel: string;
  classicWinCond: string;
  undercoverWinCond: string;
}

export function fmt(template: string, ...args: (string | number)[]): string {
  let idx = 0;
  return template.replace(/%[sd]/g, () => String(args[idx++] ?? ''));
}

export function questionsOptionLabel(s: AppStrings, option: QuestionsPerRound): string {
  switch (option) {
    case QuestionsPerRound.SHORT:
      return s.host.questionsShort;
    case QuestionsPerRound.STANDARD:
      return s.host.questionsStandard;
    case QuestionsPerRound.LONG:
      return s.host.questionsLong;
  }
}

export function modeTitle(s: AppStrings, mode: GameMode): string {
  return mode === GameMode.CLASSIC_IMPOSTER ? s.modeClassicTitle : s.modeUndercoverTitle;
}

export function modeDescription(s: AppStrings, mode: GameMode): string {
  return mode === GameMode.CLASSIC_IMPOSTER ? s.modeClassicDesc : s.modeUndercoverDesc;
}

export function roleTitle(s: AppStrings, role: PlayerRole): string {
  switch (role) {
    case PlayerRole.CIVILIAN:
      return s.roleCivilian;
    case PlayerRole.IMPOSTER:
      return s.roleImposter;
    case PlayerRole.UNDERCOVER:
      return s.roleUndercover;
    case PlayerRole.MR_WHITE:
      return s.roleMrWhite;
  }
}

export function rolePrompt(s: AppStrings, role: PlayerRole): string {
  switch (role) {
    case PlayerRole.CIVILIAN:
      return s.civilianPrompt;
    case PlayerRole.IMPOSTER:
      return s.imposterPrompt;
    case PlayerRole.UNDERCOVER:
      return s.neutralWordPrompt;
    case PlayerRole.MR_WHITE:
      return s.mrWhitePrompt;
  }
}

export function lengthTitle(s: AppStrings, length: GameLength): string {
  switch (length) {
    case GameLength.QUICK:
      return s.lengthQuick;
    case GameLength.STANDARD:
      return s.lengthStandard;
    case GameLength.LONG:
      return s.lengthLong;
  }
}

export function difficultyTitle(s: AppStrings, diff: Difficulty): string {
  switch (diff) {
    case Difficulty.EASY:
      return s.diffEasy;
    case Difficulty.NORMAL:
      return s.diffNormal;
    case Difficulty.HARD:
      return s.diffHard;
    case Difficulty.ALL:
      return s.diffAll;
  }
}

export function winnerTitle(s: AppStrings, team: WinnerTeam): string {
  switch (team) {
    case WinnerTeam.CIVILIANS:
      return s.civiliansWin;
    case WinnerTeam.IMPOSTER:
      return s.imposterWins;
    case WinnerTeam.UNDERCOVER:
      return s.undercoverWins;
    case WinnerTeam.MR_WHITE:
      return s.mrWhiteWins;
  }
}

const EnglishHostStrings: HostStrings = {
  questionsPerRoundLabel: 'QUESTIONS PER ROUND',
  questionsShort: 'Short (2)',
  questionsStandard: 'Standard (3)',
  questionsLong: 'Long (4)',
  questionProgressFormat: 'ROUND %d / %d',
  playerTurnFormat: '%s, your turn.',
  answerAloudInstruction: 'Answer in turns around the table.',
  confirmAnsweredButton: 'EVERYONE ANSWERED',
  answerRecordedTitle: 'DONE',
  passToNextPlayerFormat: 'Pass the phone to %s.',
  nextQuestionStartingFormat: 'Next question up!',
  nextPlayerReadyButton: 'SHOW QUESTION',
  allAnsweredTitle: 'TIME TO VOTE',
  allAnsweredSubtitle: 'All questions are done! Discuss as a group and vote out one suspect.',
  tieRevoteTitle: 'TIE — REVOTE',
  tieRevoteSubtitle: "It's a tie! Agree as a group on one of the tied players.",
  startVotingButton: 'START GROUP VOTE',
  startRevoteButton: 'START REVOTE',
  startGuidedQuestionsButton: 'START QUESTIONS',
  noTypingHint: 'No typing needed — keep the phone on the table and talk out loud.',
  hostBadge: 'QUESTIONS',
  firstSpeakerLabel: 'FIRST TO ANSWER',
  circleOrderHint: 'Then go in order around the circle',
  answerStyleLabel: 'HOW TO ANSWER',
  answerStyleShortBadge: '1 word or a short sentence',
  answerStyleImposterHint: "Keep it brief — no long explanations! Don't say the secret word; the Imposter is listening.",
  answerStyleUndercoverHint: "Keep it brief — no long explanations! Don't say your secret word directly.",
};

export const EnglishStrings: AppStrings = {
  host: EnglishHostStrings,
  appTitle: 'Lažeš ko Pas!',
  appSubtitle: 'PARTY GAME FOR FRIENDS',
  versionLabel: 'v1.0.0  •  OFFLINE',
  newGame: 'NEW GAME',
  resumeGame: 'RESUME GAME',
  resumePromptTitle: 'Interrupted Match Found',
  resumePromptBody: 'A match is saved in progress. Secret roles remain hidden until each player confirms privately.',
  resumeConfirm: 'RESUME',
  discardGame: 'DISCARD',
  howToPlay: 'HOW TO PLAY',
  statistics: 'STATISTICS',
  settings: 'SETTINGS',
  customWords: 'CUSTOM WORDS',
  back: 'Back',
  next: 'NEXT',
  cancel: 'CANCEL',
  confirm: 'CONFIRM',
  save: 'SAVE',
  delete: 'DELETE',
  edit: 'EDIT',
  close: 'CLOSE',
  reset: 'RESET',
  continueText: 'CONTINUE',
  decreaseLabel: 'Decrease',
  increaseLabel: 'Increase',

  gameSetupTitle: 'TABLE SETUP',
  playersCountLabel: 'PLAYERS',
  playersUnit: 'Players',
  gameModeLabel: 'GAME MODE',
  modeClassicTitle: 'Classic Imposter',
  modeClassicDesc: 'Civilians share the secret word. One Imposter gets no word and must bluff through guided questions.',
  modeUndercoverTitle: 'Undercover',
  modeUndercoverDesc: 'Civilians get Word A; Undercover secretly gets a similar Word B without knowing they differ.',
  rolePreviewTitle: 'ROLE DISTRIBUTION',
  categoryLabel: 'WORD CATEGORY',
  difficultyLabel: 'DIFFICULTY',
  timerLabel: 'DISCUSSION TIMER',
  unlimited: 'Unlimited',
  secondsShort: 's',
  gameLengthLabel: 'MATCH LENGTH',
  lengthQuick: 'Quick (3)',
  lengthStandard: 'Standard (5)',
  lengthLong: 'Long (10)',
  roundsShortFormat: '%d rounds',
  mrWhiteToggle: 'Include Mr. White',
  mrWhiteDesc: 'Replaces one Civilian with a blank-word wildcard who can win by guessing the secret word.',
  mrWhiteRequiresFive: 'Mr. White is available for 5 or 6 players only.',
  mixCustomWordsLabel: 'Mix Custom Words',
  mixCustomWordsDesc: 'Include enabled custom categories alongside the built-in deck.',
  statsToggleLabel: 'Track Player Statistics',
  languageLabel: 'LANGUAGE',
  configurePlayers: 'SEAT PLAYERS',

  playerSetupTitle: 'SEAT PLAYERS',
  playerSetupSubtitle: 'Customize names, emblems, colors, and turn order around the table.',
  playerNameHint: 'Player name',
  duplicateNameError: 'Each player needs a unique name.',
  emptyNameError: 'All players must have a name.',
  chooseAvatar: 'Emblem',
  chooseColor: 'Token Color',
  recentPlayersLabel: 'RECENT PLAYERS',
  startGame: 'DEAL ROLES',
  seatOrderLabel: 'Seat %d',
  moveUp: 'Move earlier',
  moveDown: 'Move later',

  roleCivilian: 'CIVILIAN',
  roleImposter: 'IMPOSTER',
  roleUndercover: 'UNDERCOVER',
  roleMrWhite: 'MR. WHITE',

  categories: {
    [WordCategory.FOOD_DRINKS]: 'Food & Drinks',
    [WordCategory.ANIMALS]: 'Animals',
    [WordCategory.SPORTS]: 'Sports',
    [WordCategory.MOVIES_TV]: 'Movies & TV',
    [WordCategory.MUSIC]: 'Music',
    [WordCategory.TECHNOLOGY]: 'Technology',
    [WordCategory.JOBS_PROFESSIONS]: 'Jobs & Professions',
    [WordCategory.SCHOOL]: 'School',
    [WordCategory.NATURE]: 'Nature',
    [WordCategory.TRAVEL]: 'Travel',
    [WordCategory.CITIES_PLACES]: 'Cities & Places',
    [WordCategory.HOME_EVERYDAY]: 'Home & Everyday',
    [WordCategory.CARS_TRANSPORT]: 'Cars & Transport',
    [WordCategory.FAMOUS_PEOPLE]: 'Famous People',
    [WordCategory.BALKAN]: 'Balkan',
    [WordCategory.MIXED]: 'All Categories',
    [WordCategory.CUSTOM]: 'Custom Only',
  },

  diffEasy: 'Easy',
  diffNormal: 'Normal',
  diffHard: 'Hard',
  diffAll: 'Mixed',

  passPhoneTo: 'PASS THE PHONE TO',
  privacyWarning: 'MAKE SURE ONLY YOU CAN SEE THE SCREEN',
  privacyMaskTitle: 'PRIVACY SHIELD ACTIVE',
  privacyMaskSubtitle: 'The screen was hidden while the app was in the background. Confirm you are alone before revealing.',
  privacyMaskButton: 'I AM ALONE — SHOW SCREEN',
  holdToReveal: 'PRESS & HOLD TO REVEAL',
  releaseAutoHideHint: 'Release to hide immediately',
  swipeUpToReveal: 'SWIPE UP TO REVEAL',
  swipeUpReleaseHint: 'Lift your finger to cover again',
  peekedReadyBadge: 'SEEN — READY TO PASS',
  yourSecretRole: 'YOUR SECRET ROLE',
  yourSecretWord: 'YOUR SECRET WORD',
  neutralWordCardLabel: 'SECRET WORD',
  neutralWordPrompt: 'Give a short, natural clue describing your word without saying it directly. Stay sharp!',
  noWordLabel: 'NO WORD',
  youAreImposterBanner: 'YOU ARE THE IMPOSTER!',
  imposterPrompt: 'You do not know the secret word. Listen carefully, blend in with short answers, and do not get caught!',
  mrWhitePrompt: 'You have no word at all. If eliminated, you get one shot to guess the secret word and win individually.',
  civilianPrompt: 'Describe the secret word with one concise clue without saying the word itself.',
  gotItHide: 'SEEN — PASS TO NEXT PLAYER',
  readyToPlayTitle: 'ALL ROLES DEALT',
  readyToPlaySubtitle: 'Everyone has viewed their card privately. Place the phone at the center of the table to begin.',
  startClueRound: 'START CLUE ROUND',
  startQuestions: 'START QUESTION 1',
  allRolesViewed: 'All players ready',
  playerProgressFormat: 'Player %d of %d',

  clueRoundTitle: 'CLUE ROUND',
  clueRoundSubtitle: 'Each player gives one short verbal clue in order. Do not say the secret word itself.',
  questionRoundLabel: 'QUESTION %d OF 2',
  questionInstruction: 'Each player answers the question out loud in order. Imposter must improvise.',
  nextQuestionButton: 'SHOW QUESTION 2',
  openDiscussionButton: 'START DISCUSSION',
  playerAnsweredNext: 'NEXT PLAYER',
  turnProgressFormat: 'Turn %d of %d',

  roundLabel: 'ROUND %d',
  matchRoundFormat: 'MATCH %d / %d',
  tieDiscussionBadge: 'TIE REVOTE',
  discussionTitle: 'DISCUSSION',
  tieDiscussionSubtitle: 'Vote tied! Briefly debate the tied players before the secret revote.',
  speakingNow: 'SPEAKING',
  nextSpeaker: 'NEXT SPEAKER',
  orderSequential: 'Seat Order',
  orderRandom: 'Random Order',
  pauseTimer: 'PAUSE',
  resumeTimer: 'RESUME',
  endDiscussion: 'OPEN VOTING',
  timeUpTitle: 'TIME IS UP',
  unlimitedDiscussion: 'OPEN FLOOR',

  votingTitle: 'GROUP VOTE',
  groupVoteSubtitle: 'Discuss openly and agree on ONE player you suspect is the Imposter.',
  eliminatePlayerFormat: 'VOTE OUT %s',
  runoffVotingTitle: 'REVOTE',
  runoffSuffix: 'Revote',
  confirmIdentityPrompt: 'Confirm your identity to cast your private ballot.',
  iAmPlayer: 'I AM %s',
  selectSuspect: 'Choose one player to eliminate',
  runoffCandidateHint: 'Vote only between the tied candidates.',
  cannotVoteSelfHint: 'You cannot vote for yourself.',
  confirmVoteTitle: 'Confirm Group Vote?',
  confirmVoteMessage: 'Everyone agreed to eliminate %s?',
  lockVote: 'ELIMINATE PLAYER',
  neutralPassTitle: 'VOTE RECORDED',
  neutralPassSubtitle: 'Your selection is hidden. Pass the phone to the next player now.',
  neutralPassButton: 'HAND TO NEXT VOTER',
  voteCountProgress: 'Ballot %d of %d',
  votingResultsTitle: 'VOTE RESULTS',
  allBallotsLabel: 'REVEALED BALLOTS',
  votedForFormat: '%s  →  %s',
  tieOccurredTitle: 'VOTE TIED',
  tieRunoffMessage: 'A tie occurred. One secret revote will be held between the tied candidates.',
  startTieDiscussion: 'START REVOTE',
  tieNoEliminationTitle: 'DEADLOCK — NO ELIMINATION',
  tieNoEliminationMessage: 'The revote ended in a tie. Nobody is eliminated — returning for another round.',
  eliminatedLabel: 'ELIMINATED',
  revealedRoleLabel: 'REVEALED ROLE',
  proceedButton: 'PROCEED',
  continueNextRound: 'ANOTHER ROUND',
  proceedToGuess: 'FINAL GUESS',
  viewFinalResults: 'VIEW RESULTS',

  guessWordTitle: 'ONE LAST CHANCE',
  guessWordSubtitle: '%s was eliminated. Guess the exact secret word to steal victory.',
  guessWordInputHint: 'Enter secret word',
  submitGuess: 'SUBMIT GUESS',
  skipGuess: 'FORFEIT GUESS',

  roundSummaryTitle: 'ROUND COMPLETE',
  nextMatchRoundButton: 'NEXT ROUND',
  cumulativeScoreboardTitle: 'SCOREBOARD',
  matchWinnerLabel: 'MATCH CHAMPION',
  victoryTitle: 'MATCH COMPLETE',
  civiliansWin: 'CIVILIANS VICTORY',
  imposterWins: 'IMPOSTER VICTORY',
  undercoverWins: 'UNDERCOVER VICTORY',
  mrWhiteWins: 'MR. WHITE VICTORY',
  secretWordRevealLabel: 'SECRET WORD',
  altWordRevealLabel: 'UNDERCOVER WORD',
  allRolesTitle: 'ROUND REVEAL',
  eliminatedTag: 'OUT',
  survivedTag: 'ALIVE',
  votingHistoryTitle: 'BALLOT HISTORY',
  playAgain: 'REMATCH (SAME PLAYERS)',
  backToHome: 'BACK TO HOME',
  guessOutcomeCorrect: 'Guessed "%s" — Victory stolen!',
  guessOutcomeWrong: 'Guessed "%s" — Incorrect.',
  tieRoundSummary: 'Tie revote triggered',
  noEliminationSummary: 'Deadlock: nobody eliminated',
  eliminatedSummary: '%s eliminated',
  pointsShort: 'pts',

  customWordsSubtitle: 'Create offline word packs and blend them into any match.',
  addCategory: 'New Category',
  categoryNameHint: 'Category name',
  addWordPair: 'Add Word Pair',
  wordAHint: 'Main word (Word A)',
  wordBHint: 'Undercover word (Word B)',
  previewPair: 'Preview',
  validationSameWords: 'Both words must be different.',
  validationEmptyWords: 'Enter both Word A and Word B.',
  validationEmptyCategory: 'Enter a category name.',
  noCustomCategories: 'No custom categories yet. Create one to add your own inside jokes and themes.',
  noPairsInCategory: 'No word pairs yet in this category.',
  pairCountFormat: '%d pairs',

  statsSubtitle: 'Local player records stored exclusively on this device.',
  totalGamesLabel: 'MATCHES',
  topPlayerLabel: 'TOP PLAYER',
  bestStreakLabel: 'BEST STREAK',
  winRateLabel: 'WIN RATE',
  winsLabel: 'Wins',
  lossesLabel: 'Losses',
  leaderboardTitle: 'PLAYER STANDINGS',
  matchHistoryTitle: 'RECENT MATCHES',
  resetStatsButton: 'RESET STATISTICS',
  resetStatsConfirmTitle: 'Clear All Statistics?',
  resetStatsConfirmBody: 'This permanently removes all saved player standings and match history from this device.',
  noStatsYet: 'Finish your first match to populate the leaderboard.',
  roleCountsFormat: 'IMP %d • UND %d • MW %d',
  streakShortLabel: 'Streak',

  settingsSubtitle: 'Preferences, scoring rules, and local privacy details.',
  soundLabel: 'Sound Effects',
  vibrationLabel: 'Haptic Vibration',
  revealAnimLabel: 'Card Reveal Animation',
  englishFallbackLabel: 'English Word Fallback',
  englishFallbackDesc: 'Use English word pairs if a Serbian translation is unavailable.',
  scoringConfigTitle: 'SCORING RULES',
  scoreCivilianWin: 'Civilian Team Victory',
  scoreImposterSurvive: 'Imposter Victory (Surviving)',
  scoreImposterGuess: 'Imposter Victory (Word Guess)',
  scoreUndercoverSurvive: 'Undercover Victory (Surviving)',
  scoreMrWhiteGuess: 'Mr. White Victory (Word Guess)',
  privacyPolicyTitle: 'Privacy Policy',
  privacyPolicyBody: 'Lažeš ko Pas! works 100% offline. No account is required, no analytics or ads are embedded, and no data is transmitted over the internet. Player names, custom words, statistics, settings, and interrupted game state are stored exclusively on your device.',
  aboutTitle: 'About Lažeš ko Pas!',
  aboutBody: 'Version 1.0.0 — A guided single-device social deduction party game crafted for 4 to 6 players around one table.',

  howToPlayIntro: "Find out who's lying or bluff your way out of trouble.",
  howToStepBadgeFormat: 'STEP %s',
  howToStep1Title: '1. Get Your Role',
  howToStep1Body: 'Pass the phone around and swipe the cover card UP to peek privately. Let go to hide it immediately, then tap Next Player.',
  howToStep2Title: '2. Give Clues',
  howToStep2Body: 'Keep the phone on the table. Starting from the highlighted player (rotates each question), answer aloud with 1 word or a short sentence.',
  howToStep3Title: '3. Pay Attention',
  howToStep3Body: "Listen closely to everyone's answers and spot who sounds uncertain or vague.",
  howToStep4Title: '4. Group Vote',
  howToStep4Body: 'Discuss openly as a group and agree together on ONE player to eliminate.',
  howToStep5Title: '5. Winning',
  howToStep5Body: 'If the Imposter or Mr. White is eliminated, they get one last chance to guess the secret word and steal the win!',
  howToStep2Example: 'Example: If the secret word is "Banana", clues could be "yellow" or "monkey".',
  howToStep1CivilianLine: 'Civilian: shares the secret word with other Civilians.',
  howToStep1ImposterLine: 'Imposter: has NO word and sees a clear "YOU ARE THE IMPOSTER!" alert.',
  howToStep1UndercoverLine: 'Undercover mode: gets a similar Word B without knowing it differs.',
  howToStep1SecretNote: 'Roles are secret. No one knows who is who!',
  howToStep3CivilianLine: 'Civilians: give real, short clues without saying the secret word.',
  howToStep3ImposterLine: 'Imposter: listen carefully, blend in, and avoid detection.',
  howToStep5CivilianLine: 'Civilians win → They eliminate the Imposter (and they miss the guess).',
  howToStep5ImposterLine: 'Imposter wins → Survives the vote or guesses the secret word.',
  howToScoringTitle: 'Score to Win!',
  howToScoringSubtitle: 'Points add up every round to decide the table champion.',
  howToScoringNote: 'Bonus points are editable anytime in Settings.',
  howToPlayNowButton: 'PLAY NOW',
  offlineBadge: '100% OFFLINE • ONE PHONE',
  winConditionLabel: 'Victory Condition',
  classicWinCond: 'Civilians eliminate the Imposter (who misses the guess). Imposter wins by surviving or guessing the secret word.',
  undercoverWinCond: 'Civilians eliminate Undercover. Undercover wins when equal to or outnumbering Civilians. Mr. White wins by guessing the word.',
};

const SerbianLatinHostStrings: HostStrings = {
  questionsPerRoundLabel: 'BROJ PITANJA PO RUNDI',
  questionsShort: 'Kratka (2)',
  questionsStandard: 'Standardna (3)',
  questionsLong: 'Duga (4)',
  questionProgressFormat: 'RUNDA %d / %d',
  playerTurnFormat: '%s, na redu si.',
  answerAloudInstruction: 'Odgovarajte redom, u krug.',
  confirmAnsweredButton: 'SVI SU ODGOVORILI',
  answerRecordedTitle: 'GOTOVO',
  passToNextPlayerFormat: 'Predaj telefon igraču %s.',
  nextQuestionStartingFormat: 'Stiže sledeće pitanje!',
  nextPlayerReadyButton: 'PRIKAŽI PITANJE',
  allAnsweredTitle: 'VREME ZA GLASANJE',
  allAnsweredSubtitle: 'Sva pitanja su gotova! Dogovorite se kao grupa i izaberite koga izbacujete.',
  tieRevoteTitle: 'IZJEDNAČENO — PONOVO!',
  tieRevoteSubtitle: 'Dogovorite se kao grupa između izjednačenih igrača.',
  startVotingButton: 'KRENI NA GLASANJE',
  startRevoteButton: 'PONOVNO GLASANJE',
  startGuidedQuestionsButton: 'ZAPOČNI PITANJA',
  noTypingHint: 'Spustite telefon na sto — odgovarajte naglas, bez kucanja.',
  hostBadge: 'PITANJA',
  firstSpeakerLabel: 'PRVI ODGOVARA',
  circleOrderHint: 'Zatim redom u krug oko stola',
  answerStyleLabel: 'KAKO SE ODGOVARA',
  answerStyleShortBadge: '1 reč ili kratka rečenica',
  answerStyleImposterHint: 'Odgovori kratko — bez opširnog objašnjavanja! Ne izgovaraj tajnu reč, Uljez sluša.',
  answerStyleUndercoverHint: 'Odgovori kratko — bez opširnog objašnjavanja! Ne izgovaraj svoju reč direktno.',
};

export const SerbianLatinStrings: AppStrings = {
  host: SerbianLatinHostStrings,
  appTitle: 'Lažeš ko Pas!',
  appSubtitle: 'DRUŠTVENA IGRA ZA EKIPU',
  versionLabel: 'v1.0.0  •  OFFLINE',
  newGame: 'NOVA IGRA',
  resumeGame: 'NASTAVI IGRU',
  resumePromptTitle: 'Pronađena prekinuta partija',
  resumePromptBody: 'Partija je sačuvana u toku. Tajne uloge ostaju skrivene dok ih svaki igrač privatno ne potvrdi.',
  resumeConfirm: 'NASTAVI',
  discardGame: 'ODBACI',
  howToPlay: 'KAKO SE IGRA',
  statistics: 'STATISTIKA',
  settings: 'PODEŠAVANJA',
  customWords: 'MOJE REČI',
  back: 'Nazad',
  next: 'DALJE',
  cancel: 'OTKAŽI',
  confirm: 'POTVRDI',
  save: 'SAČUVAJ',
  delete: 'OBRIŠI',
  edit: 'IZMENI',
  close: 'ZATVORI',
  reset: 'RESETUJ',
  continueText: 'NASTAVI',
  decreaseLabel: 'Smanji',
  increaseLabel: 'Povećaj',

  gameSetupTitle: 'PODEŠAVANJE STOLA',
  playersCountLabel: 'BROJ IGRAČA',
  playersUnit: 'igrača',
  gameModeLabel: 'REŽIM IGRE',
  modeClassicTitle: 'Klasični – Uljez',
  modeClassicDesc: 'Građani dele istu tajnu reč. Uljez nema reč i mora da blefira kroz vođena pitanja.',
  modeUndercoverTitle: 'Prikriveni',
  modeUndercoverDesc: 'Građani dobijaju Reč A, a Prikriveni tajno dobija sličnu Reč B – bez znanja da se razlikuju.',
  rolePreviewTitle: 'RASPODELA ULOGA',
  categoryLabel: 'KATEGORIJA REČI',
  difficultyLabel: 'TEŽINA',
  timerLabel: 'TAJMER DISKUSIJE',
  unlimited: 'Neograničeno',
  secondsShort: 's',
  gameLengthLabel: 'DUŽINA PARTIJE',
  lengthQuick: 'Brza (3)',
  lengthStandard: 'Standardna (5)',
  lengthLong: 'Duga (10)',
  roundsShortFormat: '%d rundi',
  mrWhiteToggle: 'Uključi Gospodina Belog',
  mrWhiteDesc: 'Zamenjuje jednog Građanina igračem bez reči koji može pobediti ako pogodi tajnu reč.',
  mrWhiteRequiresFive: 'Gospodin Beli je dostupan isključivo za 5 ili 6 igrača.',
  mixCustomWordsLabel: 'Mešaj moje reči',
  mixCustomWordsDesc: 'Uključi aktivne prilagođene kategorije zajedno sa ugrađenim rečima.',
  statsToggleLabel: 'Prati statistiku igrača',
  languageLabel: 'JEZIK',
  configurePlayers: 'RASPOREDI IGRAČE',

  playerSetupTitle: 'IGRAČI ZA STOLOM',
  playerSetupSubtitle: 'Unesite imena, izaberite simbole, boje i redosled sedenja.',
  playerNameHint: 'Ime igrača',
  duplicateNameError: 'Svaki igrač mora imati jedinstveno ime.',
  emptyNameError: 'Svi igrači moraju imati ime.',
  chooseAvatar: 'Simbol',
  chooseColor: 'Boja žetona',
  recentPlayersLabel: 'NEDAVNI IGRAČI',
  startGame: 'PODELI ULOGE',
  seatOrderLabel: 'Mesto %d',
  moveUp: 'Pomeri ranije',
  moveDown: 'Pomeri kasnije',

  roleCivilian: 'GRAĐANIN',
  roleImposter: 'ULJEZ',
  roleUndercover: 'PRIKRIVENI',
  roleMrWhite: 'GOSPODIN BELI',

  categories: {
    [WordCategory.FOOD_DRINKS]: 'Hrana i piće',
    [WordCategory.ANIMALS]: 'Životinje',
    [WordCategory.SPORTS]: 'Sport',
    [WordCategory.MOVIES_TV]: 'Filmovi i serije',
    [WordCategory.MUSIC]: 'Muzika',
    [WordCategory.TECHNOLOGY]: 'Tehnologija',
    [WordCategory.JOBS_PROFESSIONS]: 'Zanimanja',
    [WordCategory.SCHOOL]: 'Škola',
    [WordCategory.NATURE]: 'Priroda',
    [WordCategory.TRAVEL]: 'Putovanja',
    [WordCategory.CITIES_PLACES]: 'Gradovi i mesta',
    [WordCategory.HOME_EVERYDAY]: 'Kuća i svakodnevni život',
    [WordCategory.CARS_TRANSPORT]: 'Automobili i prevoz',
    [WordCategory.FAMOUS_PEOPLE]: 'Poznate ličnosti',
    [WordCategory.BALKAN]: 'Balkan',
    [WordCategory.MIXED]: 'Sve kategorije',
    [WordCategory.CUSTOM]: 'Samo moje reči',
  },

  diffEasy: 'Lako',
  diffNormal: 'Srednje',
  diffHard: 'Teško',
  diffAll: 'Mešovito',

  passPhoneTo: 'PREDAJ TELEFON IGRAČU',
  privacyWarning: 'UVERI SE DA SAMO TI VIDIŠ EKRAN',
  privacyMaskTitle: 'ZAŠTITA PRIVATNOSTI',
  privacyMaskSubtitle: 'Ekran je sakriven jer je aplikacija bila u pozadini. Potvrdite da ste sami pre otkrivanja.',
  privacyMaskButton: 'SAM SAM — PRIKAŽI EKRAN',
  holdToReveal: 'DRŽI DA OTKRIJEŠ',
  releaseAutoHideHint: 'Pusti prst da se odmah sakrije',
  swipeUpToReveal: 'PREVUCI NA GORE',
  swipeUpReleaseHint: 'Pusti prst da se karta odmah vrati',
  peekedReadyBadge: 'VIĐENO — MOŽEŠ DALJE',
  yourSecretRole: 'TVOJA TAJNA ULOGA',
  yourSecretWord: 'TVOJA TAJNA REČ',
  neutralWordCardLabel: 'TAJNA REČ',
  neutralWordPrompt: 'Daj kratak i prirodan trag o svojoj reči bez njenog izgovaranja. Pažljivo slušaj druge!',
  noWordLabel: 'NEMAŠ REČ',
  youAreImposterBanner: 'TI SI ULJEZ!',
  imposterPrompt: 'Nemaš tajnu reč! Pažljivo slušaj druge, odgovaraj uverljivo i ne odaj se!',
  mrWhitePrompt: 'Nemaš reč. Ako budeš eliminisan, dobijaš jednu šansu da pogodiš tajnu reč i sam pobediš.',
  civilianPrompt: 'Opiši tajnu reč kratkim tragom bez direktnog izgovaranja.',
  gotItHide: 'VIĐENO — PREDAJ SLEDEĆEM',
  readyToPlayTitle: 'SVE ULOGE PODELJENE',
  readyToPlaySubtitle: 'Svi igrači su privatno videli svoju kartu. Spustite telefon na sredinu stola da počnete.',
  startClueRound: 'ZAPOČNI KRUG TRAGOVA',
  startQuestions: 'PRIKAŽI 1. PITANJE',
  allRolesViewed: 'Svi igrači su spremni',
  playerProgressFormat: 'Igrač %d od %d',

  clueRoundTitle: 'KRUG TRAGOVA',
  clueRoundSubtitle: 'Svaki igrač redom daje jedan kratak trag. Zabranjeno je izgovoriti samu tajnu reč.',
  questionRoundLabel: 'PITANJE %d OD 2',
  questionInstruction: 'Svaki igrač redom odgovara naglas na isto pitanje. Uljez mora da improvizuje.',
  nextQuestionButton: 'PRIKAŽI 2. PITANJE',
  openDiscussionButton: 'ZAPOČNI DISKUSIJU',
  playerAnsweredNext: 'SLEDEĆI IGRAČ',
  turnProgressFormat: 'Na redu %d od %d',

  roundLabel: 'RUNDA %d',
  matchRoundFormat: 'PARTIJA %d / %d',
  tieDiscussionBadge: 'PONOVNO GLASANJE',
  discussionTitle: 'DISKUSIJA',
  tieDiscussionSubtitle: 'Izjednačenje! Kratko raspravite izjednačene igrače pre ponovnog glasanja.',
  speakingNow: 'GOVORI',
  nextSpeaker: 'SLEDEĆI GOVORNIK',
  orderSequential: 'Po redu',
  orderRandom: 'Nasumično',
  pauseTimer: 'PAUZA',
  resumeTimer: 'NASTAVI',
  endDiscussion: 'OTVORI GLASANJE',
  timeUpTitle: 'VREME JE ISTEKLO',
  unlimitedDiscussion: 'OTVORENA DISKUSIJA',

  votingTitle: 'GRUPNO GLASANJE',
  groupVoteSubtitle: 'Dogovorite se naglas i kao grupa izaberite JEDNOG igrača za kog sumnjate da je Uljez.',
  eliminatePlayerFormat: 'IZBACI: %s',
  runoffVotingTitle: 'PONOVNO GLASANJE',
  runoffSuffix: 'Ponovljeno',
  confirmIdentityPrompt: 'Potvrdi svoj identitet pre nego što tajno glasaš.',
  iAmPlayer: 'JA SAM %s',
  selectSuspect: 'Izaberi jednog igrača za eliminaciju',
  runoffCandidateHint: 'Birajte samo između izjednačenih kandidata.',
  cannotVoteSelfHint: 'Ne možeš glasati za sebe.',
  confirmVoteTitle: 'Potvrditi grupni glas?',
  confirmVoteMessage: 'Cela grupa je odlučila da izbaci igrača %s?',
  lockVote: 'IZBACI IGRAČA',
  neutralPassTitle: 'GLAS JE ZABELEŽEN',
  neutralPassSubtitle: 'Tvoj izbor je skriven. Sada predaj telefon sledećem igraču.',
  neutralPassButton: 'PREDAJ SLEDEĆEM GLASAČU',
  voteCountProgress: 'Glas %d od %d',
  votingResultsTitle: 'REZULTATI GLASANJA',
  allBallotsLabel: 'OTKRIVENI GLASOVI',
  votedForFormat: '%s  →  %s',
  tieOccurredTitle: 'IZJEDNAČENO',
  tieRunoffMessage: 'Došlo je do izjednačenja. Sledi jedno tajno ponovno glasanje između izjednačenih igrača.',
  startTieDiscussion: 'PONOVNO GLASANJE',
  tieNoEliminationTitle: 'NEMA ELIMINACIJE',
  tieNoEliminationMessage: 'Ponovno glasanje je takođe izjednačeno. Niko nije eliminisan — sledi novi krug.',
  eliminatedLabel: 'ELIMINISAN',
  revealedRoleLabel: 'OTKRIVENA ULOGA',
  proceedButton: 'NASTAVI',
  continueNextRound: 'NOVI KRUG',
  proceedToGuess: 'ZAVRŠNO POGAĐANJE',
  viewFinalResults: 'PRIKAŽI REZULTATE',

  guessWordTitle: 'POSLEDNJA ŠANSA',
  guessWordSubtitle: '%s je eliminisan. Pogodi tačnu tajnu reč da ukradeš pobedu.',
  guessWordInputHint: 'Unesi tajnu reč',
  submitGuess: 'POŠALJI ODGOVOR',
  skipGuess: 'ODUSTANI',

  roundSummaryTitle: 'KRAJ RUNDE',
  nextMatchRoundButton: 'SLEDEĆA RUNDA',
  cumulativeScoreboardTitle: 'TABELA POENA',
  matchWinnerLabel: 'POBEDNIK PARTIJE',
  victoryTitle: 'KRAJ PARTIJE',
  civiliansWin: 'POBEDA GRAĐANA',
  imposterWins: 'POBEDA ULJEZA',
  undercoverWins: 'POBEDA PRIKRIVENOG',
  mrWhiteWins: 'POBEDA GOSPODINA BELOG',
  secretWordRevealLabel: 'TAJNA REČ',
  altWordRevealLabel: 'REČ PRIKRIVENOG',
  allRolesTitle: 'OTKRIVANJE ULOGA',
  eliminatedTag: 'IZBAČEN',
  survivedTag: 'U IGRI',
  votingHistoryTitle: 'ISTORIJA GLASANJA',
  playAgain: 'REVANŠ (ISTI IGRAČI)',
  backToHome: 'POČETNA',
  guessOutcomeCorrect: 'Pogodio "%s" — pobeda ukradena!',
  guessOutcomeWrong: 'Pokušaj "%s" — netačno.',
  tieRoundSummary: 'Izjednačenje — ponovno glasanje',
  noEliminationSummary: 'Bez eliminacije',
  eliminatedSummary: '%s eliminisan',
  pointsShort: 'poena',

  customWordsSubtitle: 'Kreiraj sopstvene kategorije i uključi ih u bilo koju partiju.',
  addCategory: 'Nova kategorija',
  categoryNameHint: 'Naziv kategorije',
  addWordPair: 'Dodaj par reči',
  wordAHint: 'Glavna reč (Reč A)',
  wordBHint: 'Reč Prikrivenog (Reč B)',
  previewPair: 'Pregled',
  validationSameWords: 'Obe reči moraju biti različite.',
  validationEmptyWords: 'Unesite obe reči.',
  validationEmptyCategory: 'Unesite naziv kategorije.',
  noCustomCategories: 'Još nema prilagođenih kategorija.',
  noPairsInCategory: 'Nema parova reči u ovoj kategoriji.',
  pairCountFormat: '%d parova',

  statsSubtitle: 'Lokalni rezultati sačuvani isključivo na ovom uređaju.',
  totalGamesLabel: 'PARTIJE',
  topPlayerLabel: 'NAJBOLJI IGRAČ',
  bestStreakLabel: 'NAJDUŽI NIZ',
  winRateLabel: 'USPEŠNOST',
  winsLabel: 'Pobede',
  lossesLabel: 'Porazi',
  leaderboardTitle: 'RANG LISTA',
  matchHistoryTitle: 'NEDAVNE PARTIJE',
  resetStatsButton: 'RESETUJ STATISTIKU',
  resetStatsConfirmTitle: 'Obrisati svu statistiku?',
  resetStatsConfirmBody: 'Ova radnja trajno briše sve rezultate i istoriju partija sa uređaja.',
  noStatsYet: 'Završite prvu partiju da se prikaže rang lista.',
  roleCountsFormat: 'ULJ %d • PRK %d • GB %d',
  streakShortLabel: 'Niz',

  settingsSubtitle: 'Podešavanja, pravila bodovanja i privatnost.',
  soundLabel: 'Zvučni efekti',
  vibrationLabel: 'Vibracija',
  revealAnimLabel: 'Animacija otkrivanja karte',
  englishFallbackLabel: 'Engleske reči kao zamena',
  englishFallbackDesc: 'Koristi engleski par ako srpski prevod nedostaje.',
  scoringConfigTitle: 'PRAVILA BODOVANJA',
  scoreCivilianWin: 'Pobeda tima Građana',
  scoreImposterSurvive: 'Uljez (pobeda preživljavanjem)',
  scoreImposterGuess: 'Uljez (pogodio tajnu reč)',
  scoreUndercoverSurvive: 'Prikriveni (pobeda preživljavanjem)',
  scoreMrWhiteGuess: 'Gospodin Beli (pogodio tajnu reč)',
  privacyPolicyTitle: 'Politika privatnosti',
  privacyPolicyBody: 'Lažeš ko Pas! radi 100% offline. Nije potreban nalog, nema reklama ni analitike, i nijedan podatak se ne šalje putem interneta. Imena, reči, statistika, podešavanja i aktivna partija čuvaju se isključivo lokalno na vašem uređaju.',
  aboutTitle: 'O igri Lažeš ko Pas!',
  aboutBody: 'Verzija 1.0.0 — Vođena društvena igra blefiranja i dedukcije za 4 do 6 igrača na jednom telefonu.',

  howToPlayIntro: 'Otkrij ko laže ili se izvuci blefom!',
  howToStepBadgeFormat: 'KORAK %s',
  howToStep1Title: '1. Dobij svoju ulogu',
  howToStep1Body: 'Predajte telefon redom. Prevucite gornju karticu PRSTOM NA GORE kao zavesu da vidite ulogu i reč. Čim pustite prst, kartica se vraća i sakriva reč — zatim kliknite „Viđeno“.',
  howToStep2Title: '2. Dajte tragove',
  howToStep2Body: 'Spustite telefon na sto. Kreće označeni igrač (svako pitanje počinje drugi) i redom u krug svi odgovaraju sa 1 rečju ili kratkom rečenicom.',
  howToStep3Title: '3. Obrati pažnju',
  howToStep3Body: 'Pažljivo slušajte tuđe odgovore i tražite ko deluje nesigurno ili previše opšte.',
  howToStep4Title: '4. Grupno glasanje',
  howToStep4Body: 'Nema tajnog glasanja! Raspravljajte otvoreno i kao grupa zajedno izglasajte JEDNOG igrača kog izbacujete.',
  howToStep5Title: '5. Pobeda',
  howToStep5Body: 'Ako izbacite Uljeza ili Gospodina Belog, dobija još jednu poslednju šansu da pogodi tajnu reč i ukrade pobedu!',
  howToStep2Example: 'Primer: Ako je reč „Banana“, odgovor može biti „žuto“ ili „majmun“.',
  howToStep1CivilianLine: 'Građani: svi dele istu tajnu reč.',
  howToStep1ImposterLine: 'Uljez: NEMA reč i dobija jasnu crvenu kartu „TI SI ULJEZ!“.',
  howToStep1UndercoverLine: 'Prikriveni: dobija sličnu Reč B (ne zna da se razlikuje).',
  howToStep1SecretNote: 'Uloge su tajne. Niko ne zna ko je ko!',
  howToStep3CivilianLine: 'Građani: dajte prave, kratke tragove bez izgovaranja tajne reči.',
  howToStep3ImposterLine: 'Uljez: pažljivo slušaj, uklopi se i ne odaj se!',
  howToStep5CivilianLine: 'Građani pobeđuju → izbace Uljeza (i on ne pogodi reč).',
  howToStep5ImposterLine: 'Uljez pobeđuje → preživi glasanje ili pogodi tajnu reč.',
  howToScoringTitle: 'Bodovi za pobedu!',
  howToScoringSubtitle: 'Poeni se sabiraju iz runde u rundu dok ne dobijete šampiona.',
  howToScoringNote: 'Broj poena možete menjati u Podešavanjima.',
  howToPlayNowButton: 'IGRAJ ODMAH',
  offlineBadge: '100% OFFLINE • JEDAN TELEFON',
  winConditionLabel: 'Uslov pobede',
  classicWinCond: 'Građani eliminišu Uljeza (ako ne pogodi tajnu reč). Uljez pobeđuje ako preživi ili pogodi tajnu reč.',
  undercoverWinCond: 'Građani eliminišu Prikrivenog. Prikriveni pobeđuje kada izjednači ili nadmaši Građane. Gospodin Beli pobeđuje pogađanjem reči.',
};

function transliterateObject<T>(obj: T): T {
  if (typeof obj === 'string') {
    return toCyrillic(obj) as unknown as T;
  }
  if (Array.isArray(obj)) {
    return obj.map(transliterateObject) as unknown as T;
  }
  if (obj && typeof obj === 'object') {
    const out: Record<string, unknown> = {};
    for (const [k, v] of Object.entries(obj)) {
      out[k] = transliterateObject(v);
    }
    return out as T;
  }
  return obj;
}

export const SerbianCyrillicStrings: AppStrings = {
  ...transliterateObject(SerbianLatinStrings),
  appTitle: 'Лажеш ко Пас!',
  versionLabel: 'v1.0.0  •  ОФЛАЈН',
  secondsShort: 'с',
  roleCountsFormat: 'УЉ %d • ПРК %d • ГБ %d',
  privacyPolicyBody: 'Лажеш ко Пас! ради 100% офлајн. Није потребан налог, нема реклама ни аналитике, и nijedan podatak се не шаље путем интернета. Имена, речи, статистика, подешавања и активна партија чувају се искључиво локално на vašem uređaju.',
  aboutTitle: 'О игри Лажеш ко Пас!',
  offlineBadge: '100% ОФЛАЈН • ЈЕДАН ТЕЛЕФОН',
};

// Ensure exact Cyrillic on overridden strings
SerbianCyrillicStrings.privacyPolicyBody = 'Лажеш ко Пас! ради 100% офлајн. Није потребан налог, нема реклама ни аналитике, и ниједан податак се не шаље путем интернета. Имена, речи, статистика, подешавања и активна партија чувају се искључиво локално на вашем уређају.';

export function stringsFor(language: AppLanguage): AppStrings {
  switch (language) {
    case AppLanguage.SERBIAN_LATIN:
      return SerbianLatinStrings;
    case AppLanguage.SERBIAN_CYRILLIC:
      return SerbianCyrillicStrings;
    case AppLanguage.ENGLISH:
      return EnglishStrings;
  }
}
