import React from 'react';
import {
  ArrowRight,
  CheckCircle2,
  Lightbulb,
  Scale,
  Smartphone,
  Vote,
} from 'lucide-react';
import { GameMode, GamePhase, GameSession } from '../data/models';
import { AppStrings, fmt } from '../data/translations/strings';
import { GameEngine } from '../game/gameEngine';
import {
  GoldPrimaryButton,
  LuxuryCard,
  PlayerAvatarBadge,
  ScreenTopBar,
  SoftPillBadge,
  TableBackdropBox,
} from '../components/CommonComponents';

interface GuidedQuestionScreenProps {
  strings: AppStrings;
  session: GameSession;
  animateEnabled: boolean;
  onExitToHome: () => void;
  onAdvanceQuestion: () => void;
  onStartVoting: () => void;
}

const QUESTION_ACCENTS = [
  { main: '#5B8DEF', dark: '#3A6FD4', surface: '#EDF3FE' },
  { main: '#FF6B6B', dark: '#E05252', surface: '#FFEFEF' },
  { main: '#2DA87C', dark: '#1F7E5B', surface: '#E7F9F2' },
];

export const GuidedQuestionScreen: React.FC<GuidedQuestionScreenProps> = ({
  strings,
  session,
  animateEnabled,
  onExitToHome,
  onAdvanceQuestion,
  onStartVoting,
}) => {
  if (session.phase === GamePhase.READY_TO_VOTE) {
    const isRevote = session.isRunoffVote && session.tiedCandidateIds.length > 0;
    const tiedPlayers = session.players.filter((p) => session.tiedCandidateIds.includes(p.id));

    return (
      <TableBackdropBox>
        <ScreenTopBar
          title={strings.votingTitle}
          onBack={onExitToHome}
          backLabel={strings.back}
        />

        <div className="flex flex-1 flex-col items-center justify-between px-5 pb-8 pt-6 text-center">
          <div
            className={`flex flex-1 flex-col items-center justify-center ${
              animateEnabled ? 'animate-scale-pop-in' : ''
            }`}
          >
            <div
              className="flex h-24 w-24 items-center justify-center rounded-[28px] border-4 border-white shadow-[0_10px_24px_rgba(41,45,50,0.16)]"
              style={{ backgroundColor: isRevote ? '#FFD166' : '#5B8DEF' }}
            >
              {isRevote ? (
                <Scale size={42} color="#292D32" strokeWidth={2.3} />
              ) : (
                <CheckCircle2 size={44} color="#FFFFFF" strokeWidth={2.3} />
              )}
            </div>

            <h2 className="mt-6 text-[28px] font-black tracking-tight text-charcoal">
              {isRevote ? strings.host.tieRevoteTitle : strings.host.allAnsweredTitle}
            </h2>

            <p className="mt-2.5 max-w-[320px] text-[14.5px] font-medium leading-relaxed text-muted-grey">
              {isRevote ? strings.host.tieRevoteSubtitle : strings.host.allAnsweredSubtitle}
            </p>

            {isRevote && tiedPlayers.length > 0 && (
              <LuxuryCard
                backgroundColor="#FFF7E0"
                borderColor="#FFD166"
                className="mt-6 flex flex-wrap justify-center gap-2.5 p-4"
              >
                {tiedPlayers.map((p) => (
                  <div
                    key={p.id}
                    className="flex items-center gap-2 rounded-full bg-white py-1.5 pl-1.5 pr-3.5 text-[13.5px] font-extrabold text-charcoal"
                  >
                    <PlayerAvatarBadge
                      avatarIndex={p.avatarIndex}
                      colorIndex={p.colorIndex}
                      size={30}
                      animatePulse={false}
                    />
                    <span>{p.name}</span>
                  </div>
                ))}
              </LuxuryCard>
            )}
          </div>

          <div className="w-full pt-4">
            <GoldPrimaryButton
              text={isRevote ? strings.host.startRevoteButton : strings.host.startVotingButton}
              icon={Vote}
              color={isRevote ? '#E8A317' : '#FF6B6B'}
              onClick={onStartVoting}
              height={58}
            />
          </div>
        </div>
      </TableBackdropBox>
    );
  }

  const totalQuestions = Math.max(1, session.guidedQuestionTexts.length);
  const qIndex = Math.min(session.currentQuestionIndex, totalQuestions - 1);
  const currentQuestion = session.guidedQuestionTexts[qIndex] ?? '';
  const accent = QUESTION_ACCENTS[qIndex % QUESTION_ACCENTS.length];
  const speakerOrder = GameEngine.getGuidedSpeakerOrder(session);
  const firstSpeaker = speakerOrder[0];
  const isLastQuestion = qIndex >= totalQuestions - 1;

  const answerHint =
    session.config.mode === GameMode.UNDERCOVER
      ? strings.host.answerStyleUndercoverHint
      : strings.host.answerStyleImposterHint;

  return (
    <TableBackdropBox>
      <ScreenTopBar
        title={fmt(strings.host.questionProgressFormat, qIndex + 1, totalQuestions)}
        onBack={onExitToHome}
        backLabel={strings.back}
        trailing={
          <SoftPillBadge
            text={fmt(strings.matchRoundFormat, session.matchRound, session.matchTotalRounds)}
            backgroundColor="#EDF3FE"
            textColor="#3A6FD4"
          />
        }
      />

      <div className="flex flex-1 flex-col gap-4 px-5 pb-7 pt-1">
        {/* Progress Pills */}
        <div className="flex items-center gap-2">
          {Array.from({ length: totalQuestions }).map((_, i) => (
            <div
              key={i}
              className="h-2 flex-1 rounded-full transition-colors"
              style={{
                backgroundColor:
                  i <= qIndex ? QUESTION_ACCENTS[i % QUESTION_ACCENTS.length].main : '#E7E6DF',
              }}
            />
          ))}
        </div>

        {/* Main Shared Question Card */}
        <LuxuryCard
          key={`q-${session.currentRound}-${qIndex}`}
          borderColor={accent.main}
          borderWidth={2}
          cornerRadius={28}
          className={`flex flex-col items-center p-6 text-center shadow-[0_8px_24px_rgba(41,45,50,0.06)] ${
            animateEnabled ? 'animate-fade-slide-in' : ''
          }`}
        >
          <SoftPillBadge
            text={strings.host.hostBadge}
            backgroundColor={accent.surface}
            textColor={accent.dark}
          />

          <div
            className="mt-4 text-[12px] font-extrabold uppercase tracking-[0.1em]"
            style={{ color: accent.dark }}
          >
            {fmt(strings.questionRoundLabel, qIndex + 1)}
          </div>

          <h2 className="mt-3 text-[25px] font-black leading-[1.24] tracking-tight text-charcoal">
            “{currentQuestion}”
          </h2>

          {/* Answer Style Yellow Hint Box */}
          <div className="mt-5 w-full rounded-[18px] border border-yellow-accent/65 bg-yellow-surface px-4 py-3 text-left">
            <div className="flex items-center justify-between gap-2">
              <div className="flex items-center gap-1.5 text-[11px] font-extrabold uppercase tracking-[0.07em] text-yellow-dark">
                <Lightbulb size={14} strokeWidth={2.5} />
                <span>{strings.host.answerStyleLabel}</span>
              </div>
              <span className="rounded-full bg-white px-2.5 py-0.5 text-[10.5px] font-extrabold text-yellow-dark">
                {strings.host.answerStyleShortBadge}
              </span>
            </div>
            <p className="mt-1.5 text-[12.5px] font-semibold leading-snug text-charcoal/85">
              {answerHint}
            </p>
          </div>
        </LuxuryCard>

        {/* First Speaker & Circular Order */}
        {firstSpeaker && (
          <LuxuryCard className="p-4">
            <div className="flex items-center justify-between gap-3">
              <div className="flex items-center gap-3">
                <PlayerAvatarBadge
                  avatarIndex={firstSpeaker.avatarIndex}
                  colorIndex={firstSpeaker.colorIndex}
                  size={44}
                  highlighted
                  animatePulse={animateEnabled}
                />
                <div>
                  <div className="text-[10.5px] font-extrabold uppercase tracking-[0.09em] text-muted-grey">
                    {strings.host.firstSpeakerLabel}
                  </div>
                  <div className="text-[18px] font-black leading-tight text-charcoal">
                    {firstSpeaker.name}
                  </div>
                </div>
              </div>
              <span className="text-[11px] font-bold text-muted-grey">
                {strings.host.circleOrderHint}
              </span>
            </div>

            <div className="no-scrollbar mt-3.5 flex items-center gap-1.5 overflow-x-auto border-t border-soft-border pt-3">
              {speakerOrder.map((p, idx) => (
                <React.Fragment key={p.id}>
                  <div
                    className={`flex shrink-0 items-center gap-1.5 rounded-full py-1 pl-1 pr-2.5 text-[12px] font-bold ${
                      idx === 0
                        ? 'border border-charcoal/20 bg-soft-neutral text-charcoal'
                        : 'bg-warm-bg text-muted-grey'
                    }`}
                  >
                    <PlayerAvatarBadge
                      avatarIndex={p.avatarIndex}
                      colorIndex={p.colorIndex}
                      size={22}
                      animatePulse={false}
                    />
                    <span>{p.name}</span>
                  </div>
                  {idx < speakerOrder.length - 1 && (
                    <ArrowRight size={13} className="shrink-0 text-subtle-grey" />
                  )}
                </React.Fragment>
              ))}
            </div>
          </LuxuryCard>
        )}

        {/* Spacer */}
        <div className="flex-1" />

        {/* Table Placement Hint */}
        <div className="flex items-center justify-center gap-2 text-[12.5px] font-semibold text-muted-grey">
          <Smartphone size={15} />
          <span>{strings.host.noTypingHint}</span>
        </div>

        {/* Advance Button */}
        <GoldPrimaryButton
          text={isLastQuestion ? strings.host.startVotingButton : strings.host.confirmAnsweredButton}
          icon={isLastQuestion ? Vote : CheckCircle2}
          color={isLastQuestion ? '#FF6B6B' : accent.main}
          onClick={onAdvanceQuestion}
          height={58}
        />
      </div>
    </TableBackdropBox>
  );
};
