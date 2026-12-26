import React from 'react';
import {
  ArrowRight,
  Crown,
  Home,
  RotateCcw,
  Trophy,
} from 'lucide-react';
import {
  GameMode,
  GamePhase,
  GameSession,
  PlayerRole,
  WinnerTeam,
  scoreBreakdownTotal,
} from '../data/models';
import { AppStrings, fmt, roleTitle, winnerTitle } from '../data/translations/strings';
import {
  GoldPrimaryButton,
  LuxuryCard,
  LuxurySecondaryButton,
  PlayerAvatarBadge,
  ScreenTopBar,
  SectionLabel,
  SoftPillBadge,
  TableBackdropBox,
} from '../components/CommonComponents';

interface VictoryScreenProps {
  strings: AppStrings;
  session: GameSession;
  animateEnabled: boolean;
  onNextRound: () => void;
  onPlayAgain: () => void;
  onBackToHome: () => void;
}

export const VictoryScreen: React.FC<VictoryScreenProps> = ({
  strings,
  session,
  animateEnabled,
  onNextRound,
  onPlayAgain,
  onBackToHome,
}) => {
  const isFinalVictory = session.phase === GamePhase.VICTORY;
  const winnerTeam = session.winnerTeam ?? WinnerTeam.CIVILIANS;

  const sortedByMatchScore = [...session.players].sort(
    (a, b) => (session.matchScores[b.id] ?? 0) - (session.matchScores[a.id] ?? 0),
  );
  const topScore = sortedByMatchScore.length > 0 ? session.matchScores[sortedByMatchScore[0].id] ?? 0 : 0;
  const champions = sortedByMatchScore.filter((p) => (session.matchScores[p.id] ?? 0) === topScore);

  const heroColor =
    winnerTeam === WinnerTeam.CIVILIANS
      ? '#2DA87C'
      : winnerTeam === WinnerTeam.IMPOSTER
        ? '#FF6B6B'
        : winnerTeam === WinnerTeam.UNDERCOVER
          ? '#5B8DEF'
          : '#E8A317';

  const heroBg =
    winnerTeam === WinnerTeam.CIVILIANS
      ? '#E7F9F2'
      : winnerTeam === WinnerTeam.IMPOSTER
        ? '#FFEFEF'
        : winnerTeam === WinnerTeam.UNDERCOVER
          ? '#EDF3FE'
          : '#FFF7E0';

  const guesser = session.players.find((p) => p.id === session.guessingPlayerId);

  return (
    <TableBackdropBox>
      <ScreenTopBar
        title={isFinalVictory ? strings.victoryTitle : strings.roundSummaryTitle}
        onBack={onBackToHome}
        backLabel={strings.back}
        trailing={
          <SoftPillBadge
            text={fmt(strings.matchRoundFormat, session.matchRound, session.matchTotalRounds)}
            backgroundColor="#EDF3FE"
            textColor="#3A6FD4"
          />
        }
      />

      <div className="flex flex-1 flex-col gap-4 px-5 pb-10 pt-2">
        {/* Trophy Hero Card */}
        <LuxuryCard
          backgroundColor={heroBg}
          borderColor={heroColor}
          borderWidth={2}
          cornerRadius={28}
          className={`flex flex-col items-center p-6 text-center ${
            animateEnabled ? 'animate-scale-pop-in' : ''
          }`}
        >
          <div
            className="flex h-20 w-20 items-center justify-center rounded-[24px] border-4 border-white text-white shadow-lg"
            style={{ backgroundColor: heroColor }}
          >
            <Trophy size={40} strokeWidth={2.2} />
          </div>

          <h2 className="mt-4 text-[26px] font-black tracking-tight text-charcoal">
            {winnerTitle(strings, winnerTeam)}
          </h2>

          {isFinalVictory && champions.length > 0 && (
            <div className="mt-3">
              <SoftPillBadge
                text={`${strings.matchWinnerLabel}: ${champions.map((c) => c.name).join(', ')}`}
                backgroundColor="#FFFFFF"
                textColor="#B37D00"
                icon={Crown}
              />
            </div>
          )}

          {guesser && session.lastGuessCorrect !== null && (
            <p className="mt-3 rounded-[14px] bg-white/80 px-3.5 py-2 text-[12.5px] font-bold text-charcoal">
              {session.lastGuessCorrect
                ? fmt(strings.guessOutcomeCorrect, guesser.name, session.civilianWord)
                : fmt(
                    strings.guessOutcomeWrong,
                    guesser.name,
                    session.lastGuessText || '—',
                  )}
            </p>
          )}
        </LuxuryCard>

        {/* Secret Word Reveal */}
        <LuxuryCard className="p-4">
          <div className="grid grid-cols-1 gap-3 sm:grid-cols-2">
            <div className="rounded-[16px] bg-mint-surface px-4 py-3 text-center">
              <div className="text-[10.5px] font-extrabold uppercase tracking-[0.09em] text-mint-text">
                {strings.secretWordRevealLabel}
              </div>
              <div className="mt-1 text-[22px] font-black text-charcoal">
                {session.civilianWord}
              </div>
            </div>

            {session.config.mode === GameMode.UNDERCOVER && (
              <div className="rounded-[16px] bg-blue-surface px-4 py-3 text-center">
                <div className="text-[10.5px] font-extrabold uppercase tracking-[0.09em] text-blue-dark">
                  {strings.altWordRevealLabel}
                </div>
                <div className="mt-1 text-[22px] font-black text-charcoal">
                  {session.altWord}
                </div>
              </div>
            )}
          </div>
        </LuxuryCard>

        {/* All Roles & Round Points */}
        <div className="flex flex-col gap-2">
          <SectionLabel text={strings.allRolesTitle} className="px-1" />
          {session.players.map((p) => {
            const pts = scoreBreakdownTotal(session.playerScoreBreakdown[p.id]);
            const roleColor =
              p.role === PlayerRole.IMPOSTER
                ? '#E05252'
                : p.role === PlayerRole.MR_WHITE
                  ? '#B37D00'
                  : p.role === PlayerRole.UNDERCOVER
                    ? '#3A6FD4'
                    : '#1F7E5B';
            const roleBg =
              p.role === PlayerRole.IMPOSTER
                ? '#FFEFEF'
                : p.role === PlayerRole.MR_WHITE
                  ? '#FFF7E0'
                  : p.role === PlayerRole.UNDERCOVER
                    ? '#EDF3FE'
                    : '#E7F9F2';

            return (
              <LuxuryCard key={p.id} className="flex items-center justify-between gap-3 p-3.5">
                <div className="flex min-w-0 items-center gap-3">
                  <PlayerAvatarBadge
                    avatarIndex={p.avatarIndex}
                    colorIndex={p.colorIndex}
                    size={42}
                    animatePulse={false}
                    dimmed={!p.isAlive}
                  />
                  <div className="min-w-0">
                    <div className="flex items-center gap-2">
                      <span className="truncate text-[15px] font-extrabold text-charcoal">
                        {p.name}
                      </span>
                      <span className="rounded-full bg-soft-neutral px-2 py-0.5 text-[10px] font-bold text-muted-grey">
                        {p.isAlive ? strings.survivedTag : strings.eliminatedTag}
                      </span>
                    </div>
                    <div className="mt-1 flex flex-wrap items-center gap-1.5">
                      <span
                        className="rounded-full px-2.5 py-0.5 text-[11px] font-extrabold"
                        style={{ backgroundColor: roleBg, color: roleColor }}
                      >
                        {roleTitle(strings, p.role)}
                      </span>
                      {p.secretWord && (
                        <span className="text-[11.5px] font-semibold text-muted-grey">
                          • {p.secretWord}
                        </span>
                      )}
                    </div>
                  </div>
                </div>

                <div className="shrink-0 text-right">
                  <span
                    className="rounded-full px-2.5 py-1 text-[13px] font-black"
                    style={{
                      backgroundColor: pts > 0 ? '#E7F9F2' : '#F0EFE9',
                      color: pts > 0 ? '#1F7E5B' : '#777F87',
                    }}
                  >
                    +{pts} {strings.pointsShort}
                  </span>
                </div>
              </LuxuryCard>
            );
          })}
        </div>

        {/* Cumulative Scoreboard */}
        <LuxuryCard className="p-4">
          <SectionLabel text={strings.cumulativeScoreboardTitle} />
          <div className="mt-3 flex flex-col gap-2">
            {sortedByMatchScore.map((p, idx) => {
              const total = session.matchScores[p.id] ?? 0;
              const isLeader = total === topScore && topScore > 0;
              return (
                <div
                  key={p.id}
                  className="flex items-center justify-between rounded-[14px] px-3 py-2.5"
                  style={{
                    backgroundColor: isLeader ? '#FFF7E0' : '#F7F7F2',
                  }}
                >
                  <div className="flex items-center gap-2.5">
                    <span className="w-5 text-[13px] font-black text-muted-grey">
                      {idx + 1}.
                    </span>
                    <PlayerAvatarBadge
                      avatarIndex={p.avatarIndex}
                      colorIndex={p.colorIndex}
                      size={30}
                      animatePulse={false}
                    />
                    <span className="text-[14.5px] font-extrabold text-charcoal">{p.name}</span>
                  </div>
                  <span className="text-[15px] font-black text-charcoal">
                    {total} {strings.pointsShort}
                  </span>
                </div>
              );
            })}
          </div>
        </LuxuryCard>

        {/* Voting History */}
        {session.history.length > 0 && (
          <LuxuryCard className="p-4">
            <SectionLabel text={strings.votingHistoryTitle} />
            <div className="mt-2.5 flex flex-col gap-2">
              {session.history.map((entry, idx) => {
                const elim = session.players.find((p) => p.id === entry.eliminatedPlayerId);
                let text: string;
                if (entry.wasTie && entry.isRunoff) {
                  text = fmt(strings.noEliminationSummary, entry.round);
                } else if (entry.wasTie) {
                  text = fmt(strings.tieRoundSummary, entry.round);
                } else if (elim && entry.eliminatedRole) {
                  text = fmt(
                    strings.eliminatedSummary,
                    entry.round,
                    elim.name,
                    roleTitle(strings, entry.eliminatedRole),
                  );
                } else {
                  text = fmt(strings.noEliminationSummary, entry.round);
                }

                return (
                  <div
                    key={`${entry.round}-${idx}`}
                    className="rounded-[12px] bg-warm-bg px-3 py-2 text-[12.5px] font-bold text-charcoal/85"
                  >
                    {text}
                    {entry.isRunoff && !entry.wasTie && (
                      <span className="ml-1.5 text-[11px] font-extrabold text-yellow-dark">
                        ({strings.runoffSuffix})
                      </span>
                    )}
                  </div>
                );
              })}
            </div>
          </LuxuryCard>
        )}

        {/* Bottom Actions */}
        <div className="flex flex-col gap-2.5 pt-2">
          {isFinalVictory ? (
            <GoldPrimaryButton
              text={strings.playAgain}
              icon={RotateCcw}
              color="#FF6B6B"
              onClick={onPlayAgain}
              height={58}
            />
          ) : (
            <GoldPrimaryButton
              text={strings.nextMatchRoundButton}
              icon={ArrowRight}
              color="#2DA87C"
              onClick={onNextRound}
              height={58}
            />
          )}
          <LuxurySecondaryButton
            text={strings.backToHome}
            icon={Home}
            onClick={onBackToHome}
            height={52}
          />
        </div>
      </div>
    </TableBackdropBox>
  );
};
