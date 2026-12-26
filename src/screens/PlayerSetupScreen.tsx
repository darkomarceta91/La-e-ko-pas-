import React, { useState } from 'react';
import {
  AlertCircle,
  ArrowDown,
  ArrowUp,
  ChevronDown,
  ChevronUp,
  Play,
} from 'lucide-react';
import { PlayerSetupEntry, PlayerValidationResult } from '../data/models';
import { AppStrings } from '../data/translations/strings';
import { GameEngine } from '../game/gameEngine';
import {
  GoldPrimaryButton,
  LuxuryCard,
  PLAYER_AVATAR_ICONS,
  PLAYER_AVATAR_LABELS,
  PLAYER_COLORS,
  PlayerAvatarBadge,
  ScreenTopBar,
  SectionLabel,
  TableBackdropBox,
  hexToRgba,
} from '../components/CommonComponents';

interface PlayerSetupScreenProps {
  strings: AppStrings;
  players: PlayerSetupEntry[];
  recentPlayers: PlayerSetupEntry[];
  onBack: () => void;
  onUpdatePlayer: (index: number, updater: (p: PlayerSetupEntry) => PlayerSetupEntry) => void;
  onMovePlayer: (fromIndex: number, toIndex: number) => void;
  onStartGame: () => void;
}

export const PlayerSetupScreen: React.FC<PlayerSetupScreenProps> = ({
  strings,
  players,
  recentPlayers,
  onBack,
  onUpdatePlayer,
  onMovePlayer,
  onStartGame,
}) => {
  const [expandedIndex, setExpandedIndex] = useState<number | null>(0);
  const validation = GameEngine.validatePlayers(players);

  const errorMessage =
    validation === PlayerValidationResult.EMPTY_NAME
      ? strings.emptyNameError
      : validation === PlayerValidationResult.DUPLICATE_NAME
        ? strings.duplicateNameError
        : null;

  return (
    <TableBackdropBox>
      <ScreenTopBar
        title={strings.playerSetupTitle}
        onBack={onBack}
        backLabel={strings.back}
      />

      <div className="flex flex-1 flex-col gap-4 px-5 pb-32 pt-2">
        <p className="px-1 text-[13.5px] font-medium leading-snug text-muted-grey">
          {strings.playerSetupSubtitle}
        </p>

        {errorMessage && (
          <div className="flex items-center gap-2.5 rounded-[16px] border border-coral/35 bg-coral-surface px-4 py-3 text-[13px] font-bold text-coral-dark">
            <AlertCircle size={18} className="shrink-0" />
            <span>{errorMessage}</span>
          </div>
        )}

        {/* Recent Players quick fill */}
        {recentPlayers.length > 0 && (
          <div>
            <SectionLabel text={strings.recentPlayersLabel} className="px-1" />
            <div className="no-scrollbar mt-2 flex gap-2 overflow-x-auto pb-1">
              {recentPlayers.map((recent) => (
                <button
                  key={recent.id}
                  type="button"
                  onClick={() => {
                    const targetIdx = expandedIndex !== null ? expandedIndex : 0;
                    onUpdatePlayer(targetIdx, (prev) => ({
                      ...prev,
                      name: recent.name,
                      avatarIndex: recent.avatarIndex,
                      colorIndex: recent.colorIndex,
                    }));
                  }}
                  className="flex shrink-0 cursor-pointer items-center gap-2 rounded-full border-[1.5px] border-soft-border bg-card-white py-1.5 pl-1.5 pr-3 text-[12.5px] font-bold text-charcoal transition-transform active:scale-95"
                >
                  <PlayerAvatarBadge
                    avatarIndex={recent.avatarIndex}
                    colorIndex={recent.colorIndex}
                    size={26}
                    animatePulse={false}
                  />
                  <span>{recent.name}</span>
                </button>
              ))}
            </div>
          </div>
        )}

        {/* Player Cards */}
        <div className="flex flex-col gap-3">
          {players.map((player, index) => {
            const isExpanded = expandedIndex === index;
            const accent = PLAYER_COLORS[player.colorIndex % PLAYER_COLORS.length];
            return (
              <LuxuryCard
                key={player.id}
                borderColor={isExpanded ? accent : '#E7E6DF'}
                borderWidth={isExpanded ? 2 : 1.5}
                className="overflow-hidden p-3.5"
              >
                <div className="flex items-center gap-3">
                  <button
                    type="button"
                    onClick={() => setExpandedIndex(isExpanded ? null : index)}
                    className="cursor-pointer transition-transform active:scale-95"
                    aria-label={strings.chooseAvatar}
                  >
                    <PlayerAvatarBadge
                      avatarIndex={player.avatarIndex}
                      colorIndex={player.colorIndex}
                      size={48}
                      highlighted={isExpanded}
                      animatePulse={false}
                    />
                  </button>

                  <div className="min-w-0 flex-1">
                    <div className="mb-1 flex items-center gap-2">
                      <span
                        className="rounded-full px-2 py-0.5 text-[10px] font-black uppercase tracking-wider"
                        style={{ backgroundColor: hexToRgba(accent, 0.14), color: accent }}
                      >
                        {strings.seatOrderLabel} {index + 1}
                      </span>
                    </div>
                    <input
                      type="text"
                      maxLength={18}
                      value={player.name}
                      onFocus={() => setExpandedIndex(index)}
                      onChange={(e) =>
                        onUpdatePlayer(index, (prev) => ({
                          ...prev,
                          name: e.target.value.slice(0, 18),
                        }))
                      }
                      placeholder={strings.playerNameHint}
                      className="w-full rounded-[12px] border border-soft-border bg-warm-bg px-3 py-2 text-[15px] font-bold text-charcoal outline-none transition-colors focus:border-blue-accent"
                    />
                  </div>

                  {/* Seat Reorder + Expand */}
                  <div className="flex shrink-0 flex-col items-center gap-1">
                    <div className="flex items-center gap-1">
                      <button
                        type="button"
                        disabled={index === 0}
                        onClick={() => onMovePlayer(index, index - 1)}
                        aria-label={strings.moveUp}
                        className="flex h-7 w-7 cursor-pointer items-center justify-center rounded-[8px] border border-soft-border bg-warm-bg text-charcoal disabled:cursor-not-allowed disabled:opacity-30"
                      >
                        <ArrowUp size={14} strokeWidth={2.5} />
                      </button>
                      <button
                        type="button"
                        disabled={index === players.length - 1}
                        onClick={() => onMovePlayer(index, index + 1)}
                        aria-label={strings.moveDown}
                        className="flex h-7 w-7 cursor-pointer items-center justify-center rounded-[8px] border border-soft-border bg-warm-bg text-charcoal disabled:cursor-not-allowed disabled:opacity-30"
                      >
                        <ArrowDown size={14} strokeWidth={2.5} />
                      </button>
                    </div>
                    <button
                      type="button"
                      onClick={() => setExpandedIndex(isExpanded ? null : index)}
                      className="flex h-7 w-full cursor-pointer items-center justify-center rounded-[8px] bg-soft-neutral/70 text-muted-grey"
                    >
                      {isExpanded ? <ChevronUp size={15} /> : <ChevronDown size={15} />}
                    </button>
                  </div>
                </div>

                {/* Expanded Avatar & Color Pickers */}
                {isExpanded && (
                  <div className="mt-4 border-t border-soft-border pt-3.5">
                    <SectionLabel text={strings.chooseAvatar} />
                    <div className="mt-2 grid grid-cols-6 gap-2">
                      {PLAYER_AVATAR_ICONS.map((Icon, avatarIdx) => {
                        const chosen = player.avatarIndex === avatarIdx;
                        return (
                          <button
                            key={PLAYER_AVATAR_LABELS[avatarIdx]}
                            type="button"
                            aria-label={PLAYER_AVATAR_LABELS[avatarIdx]}
                            onClick={() =>
                              onUpdatePlayer(index, (prev) => ({
                                ...prev,
                                avatarIndex: avatarIdx,
                              }))
                            }
                            className="flex h-11 cursor-pointer items-center justify-center rounded-[12px] border-[1.5px] transition-all active:scale-95"
                            style={{
                              backgroundColor: chosen ? hexToRgba(accent, 0.16) : '#F7F7F2',
                              borderColor: chosen ? accent : '#E7E6DF',
                              color: chosen ? accent : '#777F87',
                            }}
                          >
                            <Icon size={20} strokeWidth={2.2} />
                          </button>
                        );
                      })}
                    </div>

                    <SectionLabel text={strings.chooseColor} className="mt-4" />
                    <div className="mt-2 flex flex-wrap gap-2.5">
                      {PLAYER_COLORS.map((hex, colorIdx) => {
                        const chosen = player.colorIndex === colorIdx;
                        return (
                          <button
                            key={hex}
                            type="button"
                            aria-label={hex}
                            onClick={() =>
                              onUpdatePlayer(index, (prev) => ({
                                ...prev,
                                colorIndex: colorIdx,
                              }))
                            }
                            className="h-9 w-9 cursor-pointer rounded-full transition-transform active:scale-90"
                            style={{
                              backgroundColor: hex,
                              border: chosen ? '3px solid #292D32' : '2px solid #FFFFFF',
                              boxShadow: chosen
                                ? `0 0 0 2px ${hexToRgba(hex, 0.45)}`
                                : '0 1px 4px rgba(41,45,50,0.14)',
                            }}
                          />
                        );
                      })}
                    </div>
                  </div>
                )}
              </LuxuryCard>
            );
          })}
        </div>
      </div>

      {/* Bottom Start CTA */}
      <div className="fixed bottom-0 left-0 right-0 z-20 border-t border-soft-border bg-warm-bg/95 px-5 py-3.5 backdrop-blur-sm">
        <div className="mx-auto max-w-[480px]">
          <GoldPrimaryButton
            text={strings.startGame}
            icon={Play}
            color="#FF6B6B"
            enabled={validation === PlayerValidationResult.VALID}
            onClick={onStartGame}
          />
        </div>
      </div>
    </TableBackdropBox>
  );
};
