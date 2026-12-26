import React, { useState } from 'react';
import { ArrowRight, Scale, UserX, Vote } from 'lucide-react';
import { GamePhase, GamePlayer, GameSession, PlayerRole } from '../data/models';
import { AppStrings, fmt, roleTitle } from '../data/translations/strings';
import {
  GoldPrimaryButton,
  LuxuryCard,
  LuxuryConfirmDialog,
  PLAYER_COLORS,
  PlayerAvatarBadge,
  ScreenTopBar,
  SoftPillBadge,
  TableBackdropBox,
  hexToRgba,
} from '../components/CommonComponents';

interface VotingScreenProps {
  strings: AppStrings;
  session: GameSession;
  animateEnabled: boolean;
  onExitToHome: () => void;
  onGroupVote: (targetId: string) => void;
  onProceedAfterResult: () => void;
}

export const VotingScreen: React.FC<VotingScreenProps> = ({
  strings,
  session,
  animateEnabled,
  onExitToHome,
  onGroupVote,
  onProceedAfterResult,
}) => {
  const [confirmTarget, setConfirmTarget] = useState<GamePlayer | null>(null);

  if (session.phase === GamePhase.VOTE_RESULT) {
    const eliminated = session.players.find((p) => p.id === session.lastEliminatedPlayerId) ?? null;
    const isFirstTie =
      session.lastVoteWasTie && session.tiedCandidateIds.length > 0 && !session.isRunoffVote;
    const isDeadlock = session.lastVoteWasTie && !isFirstTie;
    const ballots = Object.entries(session.lastRevealedBallots);
    const canGuess =
      eliminated !== null &&
      (eliminated.role === PlayerRole.IMPOSTER || eliminated.role === PlayerRole.MR_WHITE);

    const buttonText = isFirstTie
      ? strings.startTieDiscussion
      : isDeadlock
        ? strings.continueNextRound
        : canGuess
          ? strings.proceedToGuess
          : strings.proceedButton;

    return (
      <TableBackdropBox>
        <ScreenTopBar
          title={strings.votingResultsTitle}
          onBack={onExitToHome}
          backLabel={strings.back}
        />

        <div className="flex flex-1 flex-col justify-between px-5 pb-8 pt-4">
          <div
            className={`flex flex-col items-center gap-4 text-center ${
              animateEnabled ? 'animate-scale-pop-in' : ''
            }`}
          >
            {session.lastVoteWasTie ? (
              <LuxuryCard
                backgroundColor="#FFF7E0"
                borderColor="#FFD166"
                borderWidth={2}
                cornerRadius={28}
                className="flex flex-col items-center p-7 text-center"
              >
                <div className="flex h-20 w-20 items-center justify-center rounded-full bg-yellow-accent text-charcoal">
                  <Scale size={38} strokeWidth={2.3} />
                </div>
                <h2 className="mt-5 text-[26px] font-black tracking-tight text-charcoal">
                  {isFirstTie ? strings.tieOccurredTitle : strings.tieNoEliminationTitle}
                </h2>
                <p className="mt-2.5 text-[14px] font-semibold leading-relaxed text-charcoal/80">
                  {isFirstTie ? strings.tieRunoffMessage : strings.tieNoEliminationMessage}
                </p>
              </LuxuryCard>
            ) : eliminated ? (
              <LuxuryCard
                borderColor={
                  eliminated.role === PlayerRole.IMPOSTER
                    ? '#FF6B6B'
                    : eliminated.role === PlayerRole.MR_WHITE
                      ? '#FFD166'
                      : eliminated.role === PlayerRole.UNDERCOVER
                        ? '#5B8DEF'
                        : '#73D6B0'
                }
                borderWidth={2}
                cornerRadius={28}
                className="flex flex-col items-center p-7 text-center"
              >
                <SoftPillBadge
                  text={strings.eliminatedLabel}
                  backgroundColor="#FFEFEF"
                  textColor="#E05252"
                  icon={UserX}
                />
                <div className="mt-4">
                  <PlayerAvatarBadge
                    avatarIndex={eliminated.avatarIndex}
                    colorIndex={eliminated.colorIndex}
                    size={84}
                    highlighted
                    animatePulse={false}
                  />
                </div>
                <h2 className="mt-4 text-[30px] font-black tracking-tight text-charcoal">
                  {eliminated.name}
                </h2>
                <div className="mt-4 rounded-[16px] bg-warm-bg px-5 py-3">
                  <div className="text-[11px] font-extrabold uppercase tracking-[0.09em] text-muted-grey">
                    {strings.revealedRoleLabel}
                  </div>
                  <div
                    className="mt-1 text-[22px] font-black"
                    style={{
                      color:
                        eliminated.role === PlayerRole.IMPOSTER
                          ? '#E05252'
                          : eliminated.role === PlayerRole.MR_WHITE
                            ? '#B37D00'
                            : eliminated.role === PlayerRole.UNDERCOVER
                              ? '#3A6FD4'
                              : '#1F7E5B',
                    }}
                  >
                    {roleTitle(strings, eliminated.role)}
                  </div>
                </div>
              </LuxuryCard>
            ) : null}

            {/* Optional legacy revealed ballots breakdown */}
            {ballots.length > 0 && (
              <LuxuryCard className="p-4 text-left">
                <div className="text-[11px] font-extrabold uppercase tracking-[0.09em] text-muted-grey">
                  {strings.allBallotsLabel}
                </div>
                <div className="mt-2.5 flex flex-col gap-2">
                  {ballots.map(([voterId, targetId]) => {
                    const voter = session.players.find((p) => p.id === voterId);
                    const target = session.players.find((p) => p.id === targetId);
                    if (!voter || !target) return null;
                    return (
                      <div
                        key={voterId}
                        className="flex items-center justify-between rounded-[12px] bg-warm-bg px-3 py-2 text-[13px] font-bold text-charcoal"
                      >
                        <span>{fmt(strings.votedForFormat, voter.name, target.name)}</span>
                      </div>
                    );
                  })}
                </div>
              </LuxuryCard>
            )}
          </div>

          <div className="pt-6">
            <GoldPrimaryButton
              text={buttonText}
              icon={ArrowRight}
              color={canGuess ? '#E8A317' : '#FF6B6B'}
              onClick={onProceedAfterResult}
              height={58}
            />
          </div>
        </div>
      </TableBackdropBox>
    );
  }

  // Open Group Voting Grid
  const alivePlayers = session.players.filter((p) => p.isAlive);
  const isRunoff = session.isRunoffVote && session.tiedCandidateIds.length > 0;
  const candidates = isRunoff
    ? alivePlayers.filter((p) => session.tiedCandidateIds.includes(p.id))
    : alivePlayers;

  return (
    <TableBackdropBox>
      <ScreenTopBar
        title={isRunoff ? strings.runoffVotingTitle : strings.votingTitle}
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

      <div className="flex flex-1 flex-col gap-4 px-5 pb-8 pt-2">
        <LuxuryCard
          backgroundColor={isRunoff ? '#FFF7E0' : '#FFEFEF'}
          borderColor={isRunoff ? '#FFD166' : '#FF6B6B55'}
          className="p-4 text-center"
        >
          <div className="flex items-center justify-center gap-2 text-[12px] font-extrabold uppercase tracking-[0.08em]" style={{ color: isRunoff ? '#B37D00' : '#E05252' }}>
            <Vote size={16} strokeWidth={2.5} />
            <span>{isRunoff ? strings.runoffCandidateHint : strings.selectSuspect}</span>
          </div>
          <p className="mt-1.5 text-[13.5px] font-semibold leading-snug text-charcoal/85">
            {strings.groupVoteSubtitle}
          </p>
        </LuxuryCard>

        <div className="grid grid-cols-2 gap-3">
          {candidates.map((candidate) => {
            const accent = PLAYER_COLORS[candidate.colorIndex % PLAYER_COLORS.length];
            return (
              <button
                key={candidate.id}
                type="button"
                onClick={() => setConfirmTarget(candidate)}
                className="flex cursor-pointer flex-col items-center justify-center gap-3 rounded-[24px] border-[1.8px] border-soft-border bg-card-white px-3 py-6 shadow-[0_4px_14px_rgba(41,45,50,0.05)] transition-all hover:border-coral active:scale-95"
              >
                <PlayerAvatarBadge
                  avatarIndex={candidate.avatarIndex}
                  colorIndex={candidate.colorIndex}
                  size={66}
                  animatePulse={false}
                />
                <div className="w-full truncate text-center text-[17px] font-black text-charcoal">
                  {candidate.name}
                </div>
                <span
                  className="rounded-full px-3 py-1 text-[11px] font-extrabold uppercase tracking-[0.04em]"
                  style={{
                    backgroundColor: hexToRgba(accent, 0.13),
                    color: accent,
                  }}
                >
                  {fmt(strings.eliminatePlayerFormat, candidate.name)}
                </span>
              </button>
            );
          })}
        </div>
      </div>

      <LuxuryConfirmDialog
        open={confirmTarget !== null}
        title={strings.confirmVoteTitle}
        body={confirmTarget ? fmt(strings.confirmVoteMessage, confirmTarget.name) : ''}
        confirmText={strings.lockVote}
        cancelText={strings.cancel}
        destructive
        onConfirm={() => {
          if (confirmTarget) {
            const targetId = confirmTarget.id;
            setConfirmTarget(null);
            onGroupVote(targetId);
          }
        }}
        onCancel={() => setConfirmTarget(null)}
      />
    </TableBackdropBox>
  );
};
