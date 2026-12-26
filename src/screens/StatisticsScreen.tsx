import React, { useState } from 'react';
import { BarChart3, Flame, Trash2, Trophy } from 'lucide-react';
import { GameHistoryRecord, PlayerStatsRecord, getWinRatePercent } from '../data/models';
import { AppStrings, fmt, modeTitle, winnerTitle } from '../data/translations/strings';
import {
  LuxuryCard,
  LuxuryConfirmDialog,
  ScreenTopBar,
  SectionLabel,
  SoftPillBadge,
  TableBackdropBox,
} from '../components/CommonComponents';

interface StatisticsScreenProps {
  strings: AppStrings;
  stats: PlayerStatsRecord[];
  history: GameHistoryRecord[];
  onBack: () => void;
  onResetStats: () => void;
}

export const StatisticsScreen: React.FC<StatisticsScreenProps> = ({
  strings,
  stats,
  history,
  onBack,
  onResetStats,
}) => {
  const [confirmResetOpen, setConfirmResetOpen] = useState(false);

  const totalMatches = history.length;
  const topPlayer = stats.length > 0 ? stats[0].playerName : '—';
  const bestStreak = stats.reduce((max, s) => Math.max(max, s.longestStreak), 0);

  return (
    <TableBackdropBox>
      <ScreenTopBar
        title={strings.statistics}
        onBack={onBack}
        backLabel={strings.back}
      />

      <div className="flex flex-1 flex-col gap-4 px-5 pb-10 pt-2">
        <p className="px-1 text-[13.5px] font-medium text-muted-grey">{strings.statsSubtitle}</p>

        {/* 3 KPI Cards */}
        <div className="grid grid-cols-3 gap-2.5">
          <KpiCard
            label={strings.totalGamesLabel}
            value={String(totalMatches)}
            icon={BarChart3}
            color="#3A6FD4"
            bg="#EDF3FE"
          />
          <KpiCard
            label={strings.topPlayerLabel}
            value={topPlayer}
            icon={Trophy}
            color="#B37D00"
            bg="#FFF7E0"
          />
          <KpiCard
            label={strings.bestStreakLabel}
            value={String(bestStreak)}
            icon={Flame}
            color="#E05252"
            bg="#FFEFEF"
          />
        </div>

        {stats.length === 0 && history.length === 0 ? (
          <LuxuryCard className="flex flex-col items-center justify-center p-8 text-center">
            <div className="flex h-14 w-14 items-center justify-center rounded-[18px] bg-soft-neutral text-subtle-grey">
              <BarChart3 size={28} />
            </div>
            <p className="mt-4 max-w-[260px] text-[14px] font-semibold text-muted-grey">
              {strings.noStatsYet}
            </p>
          </LuxuryCard>
        ) : (
          <>
            {/* Leaderboard */}
            {stats.length > 0 && (
              <div className="flex flex-col gap-2.5">
                <SectionLabel text={strings.leaderboardTitle} className="px-1" />
                {stats.map((record, idx) => (
                  <LuxuryCard key={record.normalizedName} className="p-4">
                    <div className="flex items-center justify-between gap-2">
                      <div className="flex min-w-0 items-center gap-2.5">
                        <span
                          className="flex h-7 w-7 shrink-0 items-center justify-center rounded-full text-[12px] font-black"
                          style={{
                            backgroundColor: idx === 0 ? '#FFD166' : '#F0EFE9',
                            color: idx === 0 ? '#292D32' : '#777F87',
                          }}
                        >
                          {idx + 1}
                        </span>
                        <span className="truncate text-[16px] font-black text-charcoal">
                          {record.playerName}
                        </span>
                      </div>
                      <SoftPillBadge
                        text={`${record.totalScore} ${strings.pointsShort}`}
                        backgroundColor="#E7F9F2"
                        textColor="#1F7E5B"
                      />
                    </div>

                    <div className="mt-3 grid grid-cols-4 gap-2 rounded-[14px] bg-warm-bg p-2.5 text-center">
                      <MiniStat label={strings.winsLabel} value={String(record.wins)} />
                      <MiniStat label={strings.lossesLabel} value={String(record.losses)} />
                      <MiniStat label={strings.winRateLabel} value={`${getWinRatePercent(record)}%`} />
                      <MiniStat label={strings.streakShortLabel} value={String(record.currentStreak)} />
                    </div>

                    <div className="mt-2.5 text-[11.5px] font-bold text-muted-grey">
                      {fmt(
                        strings.roleCountsFormat,
                        record.timesImposter,
                        record.timesUndercover,
                        record.timesMrWhite,
                      )}
                    </div>
                  </LuxuryCard>
                ))}
              </div>
            )}

            {/* Match History */}
            {history.length > 0 && (
              <div className="flex flex-col gap-2.5">
                <SectionLabel text={strings.matchHistoryTitle} className="px-1" />
                {history.slice(0, 15).map((item) => (
                  <LuxuryCard key={item.sessionId} className="p-3.5">
                    <div className="flex items-center justify-between gap-2">
                      <span className="text-[14px] font-extrabold text-charcoal">
                        {winnerTitle(strings, item.winnerTeam)}
                      </span>
                      <SoftPillBadge
                        text={modeTitle(strings, item.mode)}
                        backgroundColor="#EDF3FE"
                        textColor="#3A6FD4"
                      />
                    </div>
                    <div className="mt-1.5 text-[12.5px] font-semibold text-muted-grey">
                      {item.civilianWord}
                      {item.altWord && item.altWord !== item.civilianWord && item.mode === 'UNDERCOVER'
                        ? ` / ${item.altWord}`
                        : ''}
                      {' • '}
                      {item.winnerNames}
                    </div>
                    <div className="mt-1 text-[11px] font-medium text-subtle-grey">
                      {new Date(item.playedAtMillis).toLocaleDateString()} • {item.playerCount} {strings.playersUnit}
                    </div>
                  </LuxuryCard>
                ))}
              </div>
            )}

            {/* Reset Statistics */}
            <div className="pt-2">
              <button
                type="button"
                onClick={() => setConfirmResetOpen(true)}
                className="flex h-[50px] w-full cursor-pointer items-center justify-center gap-2 rounded-[18px] border-[1.5px] border-coral bg-coral-surface text-[14px] font-extrabold text-coral-dark transition-transform active:scale-[0.98]"
              >
                <Trash2 size={17} />
                <span>{strings.resetStatsButton}</span>
              </button>
            </div>
          </>
        )}
      </div>

      <LuxuryConfirmDialog
        open={confirmResetOpen}
        title={strings.resetStatsConfirmTitle}
        body={strings.resetStatsConfirmBody}
        confirmText={strings.delete}
        cancelText={strings.cancel}
        destructive
        onConfirm={() => {
          setConfirmResetOpen(false);
          onResetStats();
        }}
        onCancel={() => setConfirmResetOpen(false)}
      />
    </TableBackdropBox>
  );
};

const KpiCard: React.FC<{
  label: string;
  value: string;
  icon: React.ComponentType<{ size?: number; color?: string; strokeWidth?: number }>;
  color: string;
  bg: string;
}> = ({ label, value, icon: Icon, color, bg }) => (
  <LuxuryCard className="flex flex-col items-center p-3 text-center">
    <div
      className="flex h-8 w-8 items-center justify-center rounded-[10px]"
      style={{ backgroundColor: bg }}
    >
      <Icon size={16} color={color} strokeWidth={2.4} />
    </div>
    <div className="mt-2 w-full truncate text-[16px] font-black text-charcoal">{value}</div>
    <div className="mt-0.5 line-clamp-2 text-[10px] font-extrabold uppercase tracking-wider text-muted-grey">
      {label}
    </div>
  </LuxuryCard>
);

const MiniStat: React.FC<{ label: string; value: string }> = ({ label, value }) => (
  <div className="flex flex-col items-center">
    <span className="text-[14px] font-black text-charcoal">{value}</span>
    <span className="text-[10px] font-bold text-muted-grey">{label}</span>
  </div>
);
