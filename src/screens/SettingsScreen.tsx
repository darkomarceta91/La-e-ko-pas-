import React from 'react';
import { BookMarked, ChevronRight, Info, Minus, Plus, ShieldCheck } from 'lucide-react';
import { APP_LANGUAGE_META, APP_LANGUAGE_ORDER, AppSettings, ScoringConfig } from '../data/models';
import { AppStrings } from '../data/translations/strings';
import {
  LuxuryCard,
  ScreenTopBar,
  SectionLabel,
  SelectPill,
  SettingSwitchRow,
  TableBackdropBox,
} from '../components/CommonComponents';

interface SettingsScreenProps {
  strings: AppStrings;
  settings: AppSettings;
  onBack: () => void;
  onOpenCustomWords: () => void;
  onUpdateSettings: (updater: (s: AppSettings) => AppSettings) => void;
}

export const SettingsScreen: React.FC<SettingsScreenProps> = ({
  strings,
  settings,
  onBack,
  onOpenCustomWords,
  onUpdateSettings,
}) => {
  const updateScore = (field: keyof ScoringConfig, delta: number) => {
    onUpdateSettings((prev) => ({
      ...prev,
      scoring: {
        ...prev.scoring,
        [field]: Math.max(0, Math.min(15, prev.scoring[field] + delta)),
      },
    }));
  };

  return (
    <TableBackdropBox>
      <ScreenTopBar
        title={strings.settings}
        onBack={onBack}
        backLabel={strings.back}
      />

      <div className="flex flex-1 flex-col gap-4 px-5 pb-10 pt-2">
        <p className="px-1 text-[13.5px] font-medium text-muted-grey">{strings.settingsSubtitle}</p>

        {/* Custom Words Manager Link */}
        <LuxuryCard
          onClick={onOpenCustomWords}
          backgroundColor="#EDF3FE"
          borderColor="#DCE6FB"
          className="flex items-center justify-between gap-3 p-4"
        >
          <div className="flex min-w-0 items-center gap-3">
            <div className="flex h-11 w-11 shrink-0 items-center justify-center rounded-[14px] bg-blue-accent text-white">
              <BookMarked size={20} strokeWidth={2.3} />
            </div>
            <div className="min-w-0">
              <div className="text-[15.5px] font-black text-charcoal">{strings.customWords}</div>
              <div className="truncate text-[12px] font-semibold text-blue-dark">
                {strings.customWordsSubtitle}
              </div>
            </div>
          </div>
          <ChevronRight size={20} className="shrink-0 text-blue-dark" />
        </LuxuryCard>

        {/* Language */}
        <LuxuryCard className="p-4">
          <SectionLabel text={strings.languageLabel} />
          <div className="mt-3 flex flex-wrap gap-2">
            {APP_LANGUAGE_ORDER.map((lang) => (
              <SelectPill
                key={lang}
                text={APP_LANGUAGE_META[lang].displayName}
                selected={settings.language === lang}
                accentColor="#292D32"
                onClick={() => onUpdateSettings((prev) => ({ ...prev, language: lang }))}
              />
            ))}
          </div>
        </LuxuryCard>

        {/* Preferences */}
        <LuxuryCard className="flex flex-col gap-4 p-4">
          <SettingSwitchRow
            title={strings.soundLabel}
            checked={settings.soundEnabled}
            onChange={(soundEnabled) => onUpdateSettings((prev) => ({ ...prev, soundEnabled }))}
          />
          <div className="h-[1px] bg-soft-border" />
          <SettingSwitchRow
            title={strings.vibrationLabel}
            checked={settings.vibrationEnabled}
            onChange={(vibrationEnabled) =>
              onUpdateSettings((prev) => ({ ...prev, vibrationEnabled }))
            }
          />
          <div className="h-[1px] bg-soft-border" />
          <SettingSwitchRow
            title={strings.revealAnimLabel}
            checked={settings.revealAnimationEnabled}
            onChange={(revealAnimationEnabled) =>
              onUpdateSettings((prev) => ({ ...prev, revealAnimationEnabled }))
            }
          />
          <div className="h-[1px] bg-soft-border" />
          <SettingSwitchRow
            title={strings.statsToggleLabel}
            checked={settings.statisticsEnabled}
            onChange={(statisticsEnabled) =>
              onUpdateSettings((prev) => ({ ...prev, statisticsEnabled }))
            }
          />
          <div className="h-[1px] bg-soft-border" />
          <SettingSwitchRow
            title={strings.englishFallbackLabel}
            description={strings.englishFallbackDesc}
            checked={settings.englishFallbackForSerbian}
            onChange={(englishFallbackForSerbian) =>
              onUpdateSettings((prev) => ({ ...prev, englishFallbackForSerbian }))
            }
          />
        </LuxuryCard>

        {/* Scoring Rules */}
        <LuxuryCard className="p-4">
          <SectionLabel text={strings.scoringConfigTitle} />
          <div className="mt-3 flex flex-col gap-3">
            <ScoreStepper
              label={strings.scoreCivilianWin}
              value={settings.scoring.civilianWinPoints}
              decreaseLabel={strings.decreaseLabel}
              increaseLabel={strings.increaseLabel}
              onDecrease={() => updateScore('civilianWinPoints', -1)}
              onIncrease={() => updateScore('civilianWinPoints', 1)}
            />
            <ScoreStepper
              label={strings.scoreImposterSurvive}
              value={settings.scoring.imposterSurvivePoints}
              decreaseLabel={strings.decreaseLabel}
              increaseLabel={strings.increaseLabel}
              onDecrease={() => updateScore('imposterSurvivePoints', -1)}
              onIncrease={() => updateScore('imposterSurvivePoints', 1)}
            />
            <ScoreStepper
              label={strings.scoreImposterGuess}
              value={settings.scoring.imposterGuessWinPoints}
              decreaseLabel={strings.decreaseLabel}
              increaseLabel={strings.increaseLabel}
              onDecrease={() => updateScore('imposterGuessWinPoints', -1)}
              onIncrease={() => updateScore('imposterGuessWinPoints', 1)}
            />
            <ScoreStepper
              label={strings.scoreUndercoverSurvive}
              value={settings.scoring.undercoverSurvivePoints}
              decreaseLabel={strings.decreaseLabel}
              increaseLabel={strings.increaseLabel}
              onDecrease={() => updateScore('undercoverSurvivePoints', -1)}
              onIncrease={() => updateScore('undercoverSurvivePoints', 1)}
            />
            <ScoreStepper
              label={strings.scoreMrWhiteGuess}
              value={settings.scoring.mrWhiteGuessWinPoints}
              decreaseLabel={strings.decreaseLabel}
              increaseLabel={strings.increaseLabel}
              onDecrease={() => updateScore('mrWhiteGuessWinPoints', -1)}
              onIncrease={() => updateScore('mrWhiteGuessWinPoints', 1)}
            />
          </div>
        </LuxuryCard>

        {/* Privacy Policy & About */}
        <LuxuryCard className="flex flex-col gap-4 p-4">
          <div className="flex items-start gap-3">
            <div className="flex h-9 w-9 shrink-0 items-center justify-center rounded-[12px] bg-mint-surface text-mint-text">
              <ShieldCheck size={18} strokeWidth={2.3} />
            </div>
            <div>
              <div className="text-[14.5px] font-black text-charcoal">
                {strings.privacyPolicyTitle}
              </div>
              <p className="mt-1 text-[12.5px] leading-relaxed text-muted-grey">
                {strings.privacyPolicyBody}
              </p>
            </div>
          </div>

          <div className="h-[1px] bg-soft-border" />

          <div className="flex items-start gap-3">
            <div className="flex h-9 w-9 shrink-0 items-center justify-center rounded-[12px] bg-yellow-surface text-yellow-dark">
              <Info size={18} strokeWidth={2.3} />
            </div>
            <div>
              <div className="text-[14.5px] font-black text-charcoal">{strings.aboutTitle}</div>
              <p className="mt-1 text-[12.5px] leading-relaxed text-muted-grey">
                {strings.aboutBody}
              </p>
            </div>
          </div>
        </LuxuryCard>
      </div>
    </TableBackdropBox>
  );
};

const ScoreStepper: React.FC<{
  label: string;
  value: number;
  decreaseLabel: string;
  increaseLabel: string;
  onDecrease: () => void;
  onIncrease: () => void;
}> = ({ label, value, decreaseLabel, increaseLabel, onDecrease, onIncrease }) => (
  <div className="flex items-center justify-between gap-3">
    <span className="min-w-0 flex-1 text-[13.5px] font-bold text-charcoal">{label}</span>
    <div className="flex shrink-0 items-center gap-2 rounded-full border border-soft-border bg-warm-bg p-1">
      <button
        type="button"
        aria-label={decreaseLabel}
        disabled={value <= 0}
        onClick={onDecrease}
        className="flex h-8 w-8 cursor-pointer items-center justify-center rounded-full bg-white text-charcoal shadow-sm disabled:cursor-not-allowed disabled:opacity-40"
      >
        <Minus size={14} strokeWidth={2.6} />
      </button>
      <span className="w-6 text-center text-[14.5px] font-black text-charcoal">{value}</span>
      <button
        type="button"
        aria-label={increaseLabel}
        disabled={value >= 15}
        onClick={onIncrease}
        className="flex h-8 w-8 cursor-pointer items-center justify-center rounded-full bg-white text-charcoal shadow-sm disabled:cursor-not-allowed disabled:opacity-40"
      >
        <Plus size={14} strokeWidth={2.6} />
      </button>
    </div>
  </div>
);
