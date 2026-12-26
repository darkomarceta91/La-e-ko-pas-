import React from 'react';
import { ArrowRight, Check, Eye, EyeOff, Users } from 'lucide-react';
import {
  APP_LANGUAGE_META,
  APP_LANGUAGE_ORDER,
  AppLanguage,
  Difficulty,
  GAME_LENGTH_ORDER,
  GAME_LENGTH_ROUNDS,
  GAME_MODE_ORDER,
  GameConfig,
  GameLength,
  GameMode,
  QUESTIONS_PER_ROUND_ORDER,
  QuestionsPerRound,
  WordCategory,
} from '../data/models';
import {
  AppStrings,
  difficultyTitle,
  fmt,
  lengthTitle,
  modeDescription,
  modeTitle,
  questionsOptionLabel,
} from '../data/translations/strings';
import { selectableCategories } from '../data/words/wordDatabase';
import { GameEngine } from '../game/gameEngine';
import {
  GoldPrimaryButton,
  LuxuryCard,
  ScreenTopBar,
  SectionLabel,
  SelectPill,
  SettingSwitchRow,
  TableBackdropBox,
} from '../components/CommonComponents';

interface GameSetupScreenProps {
  strings: AppStrings;
  config: GameConfig;
  language: AppLanguage;
  statisticsEnabled: boolean;
  hasCustomWordPairs: boolean;
  onBack: () => void;
  onUpdateConfig: (updater: (c: GameConfig) => GameConfig) => void;
  onChangeLanguage: (lang: AppLanguage) => void;
  onToggleStats: (enabled: boolean) => void;
  onContinueToPlayers: () => void;
}

const DIFFICULTIES: Difficulty[] = [
  Difficulty.EASY,
  Difficulty.NORMAL,
  Difficulty.HARD,
  Difficulty.ALL,
];

export const GameSetupScreen: React.FC<GameSetupScreenProps> = ({
  strings,
  config,
  language,
  statisticsEnabled,
  hasCustomWordPairs,
  onBack,
  onUpdateConfig,
  onChangeLanguage,
  onToggleStats,
  onContinueToPlayers,
}) => {
  const dist = GameEngine.calculateRoleDistribution(config);
  const categories = selectableCategories.filter(
    (cat) => cat !== WordCategory.CUSTOM || hasCustomWordPairs,
  );
  const mrWhiteAllowed = config.playerCount >= 5;

  return (
    <TableBackdropBox>
      <ScreenTopBar
        title={strings.gameSetupTitle}
        onBack={onBack}
        backLabel={strings.back}
      />

      <div className="flex flex-1 flex-col gap-5 px-5 pb-32 pt-3">
        {/* Player Count */}
        <LuxuryCard className="p-4">
          <SectionLabel text={strings.playersCountLabel} />
          <div className="mt-3 grid grid-cols-3 gap-2.5">
            {[4, 5, 6].map((count) => {
              const selected = config.playerCount === count;
              return (
                <button
                  key={count}
                  type="button"
                  onClick={() =>
                    onUpdateConfig((prev) => ({
                      ...prev,
                      playerCount: count,
                      includeMrWhite: count < 5 ? false : prev.includeMrWhite,
                    }))
                  }
                  className="flex cursor-pointer flex-col items-center justify-center rounded-[16px] border-[1.5px] py-3 transition-all active:scale-95"
                  style={{
                    backgroundColor: selected ? '#FF6B6B' : '#F7F7F2',
                    borderColor: selected ? '#FF6B6B' : '#E7E6DF',
                    color: selected ? '#FFFFFF' : '#292D32',
                  }}
                >
                  <span className="text-[24px] font-black leading-none">{count}</span>
                  <span
                    className="mt-1 text-[11px] font-bold"
                    style={{ color: selected ? 'rgba(255,255,255,0.9)' : '#777F87' }}
                  >
                    {strings.playersUnit}
                  </span>
                </button>
              );
            })}
          </div>
        </LuxuryCard>

        {/* Game Mode */}
        <div className="flex flex-col gap-2.5">
          <SectionLabel text={strings.gameModeLabel} className="px-1" />
          {GAME_MODE_ORDER.map((mode) => {
            const selected = config.mode === mode;
            const isClassic = mode === GameMode.CLASSIC_IMPOSTER;
            const accent = isClassic ? '#FF6B6B' : '#5B8DEF';
            const surface = isClassic ? '#FFEFEF' : '#EDF3FE';
            const ModeIcon = isClassic ? EyeOff : Eye;
            return (
              <LuxuryCard
                key={mode}
                onClick={() => onUpdateConfig((prev) => ({ ...prev, mode }))}
                backgroundColor={selected ? surface : '#FFFFFF'}
                borderColor={selected ? accent : '#E7E6DF'}
                borderWidth={selected ? 2 : 1.5}
                className="p-4"
              >
                <div className="flex items-start gap-3.5">
                  <div
                    className="flex h-11 w-11 shrink-0 items-center justify-center rounded-[14px]"
                    style={{
                      backgroundColor: selected ? accent : '#F0EFE9',
                      color: selected ? '#FFFFFF' : '#777F87',
                    }}
                  >
                    <ModeIcon size={20} strokeWidth={2.3} />
                  </div>
                  <div className="min-w-0 flex-1">
                    <div className="flex items-center justify-between gap-2">
                      <span className="text-[16px] font-extrabold text-charcoal">
                        {modeTitle(strings, mode)}
                      </span>
                      {selected && (
                        <span
                          className="flex h-6 w-6 shrink-0 items-center justify-center rounded-full text-white"
                          style={{ backgroundColor: accent }}
                        >
                          <Check size={14} strokeWidth={3} />
                        </span>
                      )}
                    </div>
                    <p className="mt-1 text-[12.5px] leading-snug text-muted-grey">
                      {modeDescription(strings, mode)}
                    </p>
                  </div>
                </div>
              </LuxuryCard>
            );
          })}
        </div>

        {/* Role Preview */}
        <LuxuryCard backgroundColor="#EDF3FE" borderColor="#DCE6FB" className="p-4">
          <div className="flex items-center gap-2">
            <Users size={16} color="#3A6FD4" strokeWidth={2.4} />
            <span className="text-[11px] font-extrabold uppercase tracking-[0.09em] text-blue-dark">
              {strings.rolePreviewTitle}
            </span>
          </div>
          <div className="mt-3 flex flex-wrap gap-2">
            <RoleChip count={dist.civilians} label={strings.roleCivilian} bg="#FFFFFF" color="#1F7E5B" />
            {dist.imposters > 0 && (
              <RoleChip count={dist.imposters} label={strings.roleImposter} bg="#FFEFEF" color="#E05252" />
            )}
            {dist.undercover > 0 && (
              <RoleChip count={dist.undercover} label={strings.roleUndercover} bg="#FFFFFF" color="#3A6FD4" />
            )}
            {dist.mrWhite > 0 && (
              <RoleChip count={dist.mrWhite} label={strings.roleMrWhite} bg="#FFF7E0" color="#B37D00" />
            )}
          </div>
        </LuxuryCard>

        {/* Category */}
        <LuxuryCard className="p-4">
          <SectionLabel text={strings.categoryLabel} />
          <div className="no-scrollbar -mx-1 mt-3 flex gap-2 overflow-x-auto px-1 pb-1">
            {categories.map((cat) => (
              <SelectPill
                key={cat}
                text={strings.categories[cat]}
                selected={config.category === cat}
                accentColor="#FF6B6B"
                onClick={() => onUpdateConfig((prev) => ({ ...prev, category: cat }))}
              />
            ))}
          </div>
        </LuxuryCard>

        {/* Difficulty */}
        <LuxuryCard className="p-4">
          <SectionLabel text={strings.difficultyLabel} />
          <div className="mt-3 grid grid-cols-2 gap-2 sm:grid-cols-4">
            {DIFFICULTIES.map((diff) => (
              <SelectPill
                key={diff}
                text={difficultyTitle(strings, diff)}
                selected={config.difficulty === diff}
                accentColor="#5B8DEF"
                className="w-full text-center"
                onClick={() => onUpdateConfig((prev) => ({ ...prev, difficulty: diff }))}
              />
            ))}
          </div>
        </LuxuryCard>

        {/* Questions per Round */}
        <LuxuryCard className="p-4">
          <SectionLabel text={strings.host.questionsPerRoundLabel} />
          <div className="mt-3 grid grid-cols-3 gap-2">
            {QUESTIONS_PER_ROUND_ORDER.map((qpr: QuestionsPerRound) => (
              <SelectPill
                key={qpr}
                text={questionsOptionLabel(strings, qpr)}
                selected={config.questionsPerRound === qpr}
                accentColor="#2DA87C"
                className="w-full px-2 text-center text-[12px]"
                onClick={() => onUpdateConfig((prev) => ({ ...prev, questionsPerRound: qpr }))}
              />
            ))}
          </div>
        </LuxuryCard>

        {/* Match Length */}
        <LuxuryCard className="p-4">
          <SectionLabel text={strings.gameLengthLabel} />
          <div className="mt-3 grid grid-cols-3 gap-2">
            {GAME_LENGTH_ORDER.map((len: GameLength) => {
              const selected = config.gameLength === len;
              return (
                <button
                  key={len}
                  type="button"
                  onClick={() => onUpdateConfig((prev) => ({ ...prev, gameLength: len }))}
                  className="flex cursor-pointer flex-col items-center justify-center rounded-[14px] border-[1.5px] px-2 py-2.5 transition-all active:scale-95"
                  style={{
                    backgroundColor: selected ? '#FFD166' : '#FFFFFF',
                    borderColor: selected ? '#FFD166' : '#E7E6DF',
                    color: selected ? '#292D32' : '#292D32',
                  }}
                >
                  <span className="text-[13px] font-extrabold">{lengthTitle(strings, len)}</span>
                  <span
                    className="mt-0.5 text-[11px] font-bold"
                    style={{ color: selected ? '#6E4E00' : '#777F87' }}
                  >
                    {fmt(strings.roundsShortFormat, GAME_LENGTH_ROUNDS[len])}
                  </span>
                </button>
              );
            })}
          </div>
        </LuxuryCard>

        {/* Language */}
        <LuxuryCard className="p-4">
          <SectionLabel text={strings.languageLabel} />
          <div className="mt-3 flex flex-wrap gap-2">
            {APP_LANGUAGE_ORDER.map((lang) => (
              <SelectPill
                key={lang}
                text={APP_LANGUAGE_META[lang].displayName}
                selected={language === lang}
                accentColor="#292D32"
                onClick={() => onChangeLanguage(lang)}
              />
            ))}
          </div>
        </LuxuryCard>

        {/* Switches */}
        <LuxuryCard className="flex flex-col gap-4 p-4">
          <SettingSwitchRow
            title={strings.mrWhiteToggle}
            description={mrWhiteAllowed ? strings.mrWhiteDesc : strings.mrWhiteRequiresFive}
            checked={mrWhiteAllowed && config.includeMrWhite}
            enabled={mrWhiteAllowed}
            accentColor="#E8A317"
            onChange={(checked) =>
              onUpdateConfig((prev) => ({ ...prev, includeMrWhite: mrWhiteAllowed && checked }))
            }
          />
          <div className="h-[1px] bg-soft-border" />
          <SettingSwitchRow
            title={strings.mixCustomWordsLabel}
            description={strings.mixCustomWordsDesc}
            checked={config.mixCustomWords}
            accentColor="#5B8DEF"
            onChange={(checked) => onUpdateConfig((prev) => ({ ...prev, mixCustomWords: checked }))}
          />
          <div className="h-[1px] bg-soft-border" />
          <SettingSwitchRow
            title={strings.statsToggleLabel}
            checked={statisticsEnabled}
            accentColor="#2DA87C"
            onChange={onToggleStats}
          />
        </LuxuryCard>
      </div>

      {/* Fixed bottom CTA */}
      <div className="fixed bottom-0 left-0 right-0 z-20 border-t border-soft-border bg-warm-bg/95 px-5 py-3.5 backdrop-blur-sm">
        <div className="mx-auto max-w-[480px]">
          <GoldPrimaryButton
            text={strings.configurePlayers}
            icon={ArrowRight}
            color="#FF6B6B"
            onClick={onContinueToPlayers}
          />
        </div>
      </div>
    </TableBackdropBox>
  );
};

const RoleChip: React.FC<{ count: number; label: string; bg: string; color: string }> = ({
  count,
  label,
  bg,
  color,
}) => (
  <span
    className="inline-flex items-center gap-1.5 rounded-full px-3 py-1.5 text-[12.5px] font-extrabold shadow-[0_1px_3px_rgba(41,45,50,0.05)]"
    style={{ backgroundColor: bg, color }}
  >
    <span className="font-black">{count}×</span>
    <span>{label}</span>
  </span>
);
