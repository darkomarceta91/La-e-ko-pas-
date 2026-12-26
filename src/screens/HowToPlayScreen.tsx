import React, { useState } from 'react';
import {
  Ear,
  Eye,
  EyeOff,
  Lightbulb,
  MessageCircle,
  Play,
  Trophy,
  Vote,
} from 'lucide-react';
import { GameMode, ScoringConfig } from '../data/models';
import { AppStrings, fmt, modeTitle } from '../data/translations/strings';
import {
  GoldPrimaryButton,
  LuxuryCard,
  ScreenTopBar,
  SoftPillBadge,
  TableBackdropBox,
} from '../components/CommonComponents';

interface HowToPlayScreenProps {
  strings: AppStrings;
  scoring: ScoringConfig;
  onBack: () => void;
  onPlayNow: () => void;
}

export const HowToPlayScreen: React.FC<HowToPlayScreenProps> = ({
  strings,
  scoring,
  onBack,
  onPlayNow,
}) => {
  const [previewMode, setPreviewMode] = useState<GameMode>(GameMode.CLASSIC_IMPOSTER);

  return (
    <TableBackdropBox>
      <ScreenTopBar
        title={strings.howToPlay}
        onBack={onBack}
        backLabel={strings.back}
      />

      <div className="flex flex-1 flex-col gap-4 px-5 pb-32 pt-2">
        <p className="px-1 text-[14.5px] font-bold text-muted-grey">{strings.howToPlayIntro}</p>

        {/* Interactive Mode Preview */}
        <LuxuryCard className="p-4">
          <div className="grid grid-cols-2 gap-2">
            {[GameMode.CLASSIC_IMPOSTER, GameMode.UNDERCOVER].map((mode) => {
              const selected = previewMode === mode;
              const isClassic = mode === GameMode.CLASSIC_IMPOSTER;
              const accent = isClassic ? '#FF6B6B' : '#5B8DEF';
              const Icon = isClassic ? EyeOff : Eye;
              return (
                <button
                  key={mode}
                  type="button"
                  onClick={() => setPreviewMode(mode)}
                  className="flex cursor-pointer items-center justify-center gap-2 rounded-[14px] border-[1.5px] px-3 py-2.5 text-[13px] font-extrabold transition-all active:scale-95"
                  style={{
                    backgroundColor: selected ? accent : '#F7F7F2',
                    borderColor: selected ? accent : '#E7E6DF',
                    color: selected ? '#FFFFFF' : '#292D32',
                  }}
                >
                  <Icon size={16} strokeWidth={2.4} />
                  <span className="truncate">{modeTitle(strings, mode)}</span>
                </button>
              );
            })}
          </div>
          <div className="mt-3 rounded-[14px] bg-warm-bg px-3.5 py-2.5">
            <div className="text-[11px] font-extrabold uppercase tracking-[0.08em] text-muted-grey">
              {strings.winConditionLabel}
            </div>
            <p className="mt-1 text-[13px] font-semibold leading-snug text-charcoal">
              {previewMode === GameMode.CLASSIC_IMPOSTER
                ? strings.classicWinCond
                : strings.undercoverWinCond}
            </p>
          </div>
        </LuxuryCard>

        {/* Step 1 */}
        <StepCard
          badge={fmt(strings.howToStepBadgeFormat, 1)}
          title={strings.howToStep1Title}
          body={strings.howToStep1Body}
          icon={EyeOff}
          accent="#FF6B6B"
          surface="#FFEFEF"
        >
          <div className="mt-3 flex flex-col gap-1.5 rounded-[14px] bg-warm-bg p-3 text-[12.5px] font-semibold text-charcoal">
            <div>• {strings.howToStep1CivilianLine}</div>
            <div>• {strings.howToStep1ImposterLine}</div>
            <div>• {strings.howToStep1UndercoverLine}</div>
            <div className="pt-1 text-[11.5px] font-bold text-muted-grey">
              {strings.howToStep1SecretNote}
            </div>
          </div>
        </StepCard>

        {/* Step 2 */}
        <StepCard
          badge={fmt(strings.howToStepBadgeFormat, 2)}
          title={strings.howToStep2Title}
          body={strings.howToStep2Body}
          icon={MessageCircle}
          accent="#5B8DEF"
          surface="#EDF3FE"
        >
          <div className="mt-3 flex items-start gap-2 rounded-[14px] border border-yellow-accent/60 bg-yellow-surface p-3 text-[12.5px] font-bold text-charcoal">
            <Lightbulb size={15} className="mt-0.5 shrink-0 text-yellow-dark" />
            <span>{strings.howToStep2Example}</span>
          </div>
        </StepCard>

        {/* Step 3 */}
        <StepCard
          badge={fmt(strings.howToStepBadgeFormat, 3)}
          title={strings.howToStep3Title}
          body={strings.howToStep3Body}
          icon={Ear}
          accent="#2DA87C"
          surface="#E7F9F2"
        >
          <div className="mt-3 flex flex-col gap-1.5 rounded-[14px] bg-warm-bg p-3 text-[12.5px] font-semibold text-charcoal">
            <div>• {strings.howToStep3CivilianLine}</div>
            <div>• {strings.howToStep3ImposterLine}</div>
          </div>
        </StepCard>

        {/* Step 4 */}
        <StepCard
          badge={fmt(strings.howToStepBadgeFormat, 4)}
          title={strings.howToStep4Title}
          body={strings.howToStep4Body}
          icon={Vote}
          accent="#E8A317"
          surface="#FFF7E0"
        />

        {/* Step 5 */}
        <StepCard
          badge={fmt(strings.howToStepBadgeFormat, 5)}
          title={strings.howToStep5Title}
          body={strings.howToStep5Body}
          icon={Trophy}
          accent="#8C6CE5"
          surface="#F3EEFD"
        >
          <div className="mt-3 flex flex-col gap-1.5 rounded-[14px] bg-warm-bg p-3 text-[12.5px] font-semibold text-charcoal">
            <div>• {strings.howToStep5CivilianLine}</div>
            <div>• {strings.howToStep5ImposterLine}</div>
          </div>
        </StepCard>

        {/* Live Scoring Card */}
        <LuxuryCard backgroundColor="#FFF7E0" borderColor="#FFD166" className="p-4">
          <div className="flex items-center gap-2 text-[16px] font-black text-charcoal">
            <Trophy size={18} className="text-yellow-dark" />
            <span>{strings.howToScoringTitle}</span>
          </div>
          <p className="mt-1 text-[12.5px] font-semibold text-muted-grey">
            {strings.howToScoringSubtitle}
          </p>
          <div className="mt-3 flex flex-col gap-2 text-[13px] font-bold text-charcoal">
            <ScoreRow label={strings.scoreCivilianWin} pts={scoring.civilianWinPoints} unit={strings.pointsShort} />
            <ScoreRow label={strings.scoreImposterSurvive} pts={scoring.imposterSurvivePoints} unit={strings.pointsShort} />
            <ScoreRow label={strings.scoreImposterGuess} pts={scoring.imposterGuessWinPoints} unit={strings.pointsShort} />
            <ScoreRow label={strings.scoreUndercoverSurvive} pts={scoring.undercoverSurvivePoints} unit={strings.pointsShort} />
            <ScoreRow label={strings.scoreMrWhiteGuess} pts={scoring.mrWhiteGuessWinPoints} unit={strings.pointsShort} />
          </div>
          <p className="mt-3 text-[11.5px] font-semibold text-muted-grey">
            {strings.howToScoringNote}
          </p>
        </LuxuryCard>
      </div>

      {/* Bottom CTA */}
      <div className="fixed bottom-0 left-0 right-0 z-20 border-t border-soft-border bg-warm-bg/95 px-5 py-3.5 backdrop-blur-sm">
        <div className="mx-auto max-w-[480px]">
          <GoldPrimaryButton
            text={strings.howToPlayNowButton}
            icon={Play}
            color="#2DA87C"
            onClick={onPlayNow}
          />
        </div>
      </div>
    </TableBackdropBox>
  );
};

interface StepCardProps {
  badge: string;
  title: string;
  body: string;
  icon: React.ComponentType<{ size?: number; strokeWidth?: number; color?: string }>;
  accent: string;
  surface: string;
  children?: React.ReactNode;
}

const StepCard: React.FC<StepCardProps> = ({
  badge,
  title,
  body,
  icon: Icon,
  accent,
  surface,
  children,
}) => (
  <LuxuryCard className="p-4">
    <div className="flex items-start gap-3">
      <div
        className="flex h-11 w-11 shrink-0 items-center justify-center rounded-[14px]"
        style={{ backgroundColor: surface }}
      >
        <Icon size={20} color={accent} strokeWidth={2.3} />
      </div>
      <div className="min-w-0 flex-1">
        <SoftPillBadge text={badge} backgroundColor={surface} textColor={accent} />
        <h3 className="mt-1.5 text-[16.5px] font-black text-charcoal">{title}</h3>
        <p className="mt-1 text-[13px] font-medium leading-relaxed text-muted-grey">{body}</p>
      </div>
    </div>
    {children}
  </LuxuryCard>
);

const ScoreRow: React.FC<{ label: string; pts: number; unit: string }> = ({ label, pts, unit }) => (
  <div className="flex items-center justify-between rounded-[12px] bg-white px-3 py-2">
    <span className="min-w-0 pr-2 text-charcoal">{label}</span>
    <span className="shrink-0 font-black text-yellow-dark">
      +{pts} {unit}
    </span>
  </div>
);
