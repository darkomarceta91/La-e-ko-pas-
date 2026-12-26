import React from 'react';
import { BarChart3, BookOpen, Play, RotateCcw, Settings, WifiOff, type LucideIcon } from 'lucide-react';
import { AppStrings } from '../data/translations/strings';
import {
  GoldPrimaryButton,
  LuxuryConfirmDialog,
  LuxurySecondaryButton,
  SoftPillBadge,
  TableBackdropBox,
} from '../components/CommonComponents';

interface HomeScreenProps {
  strings: AppStrings;
  hasActiveSession: boolean;
  showResumePrompt: boolean;
  animateEnabled: boolean;
  onNewGame: () => void;
  onResumeGame: () => void;
  onDismissResume: () => void;
  onDiscardSavedGame: () => void;
  onOpenHowToPlay: () => void;
  onOpenStatistics: () => void;
  onOpenSettings: () => void;
}

export const HomeScreen: React.FC<HomeScreenProps> = ({
  strings,
  hasActiveSession,
  showResumePrompt,
  animateEnabled,
  onNewGame,
  onResumeGame,
  onDismissResume,
  onDiscardSavedGame,
  onOpenHowToPlay,
  onOpenStatistics,
  onOpenSettings,
}) => {
  return (
    <TableBackdropBox>
      <div className="flex min-h-screen flex-col px-6 pb-8 pt-6">
        {/* Offline Badge */}
        <div className="flex justify-center pt-1">
          <SoftPillBadge
            text={strings.offlineBadge}
            backgroundColor="#E7F9F2"
            textColor="#1F7E5B"
            icon={WifiOff}
          />
        </div>

        {/* Center Hero */}
        <div
          className={`flex flex-1 flex-col items-center justify-center py-8 text-center ${
            animateEnabled ? 'animate-hero-enter' : ''
          }`}
        >
          <div
            className="flex h-[132px] w-[132px] items-center justify-center overflow-hidden rounded-[32px] border-4 border-white shadow-[0_14px_30px_rgba(255,98,91,0.28)]"
            style={{ backgroundColor: '#FF625B' }}
          >
            <img
              src="/assets/ic_liars_table_icon.png"
              alt={strings.appTitle}
              className="h-full w-full object-cover"
            />
          </div>

          <h1 className="mt-7 text-[36px] font-black leading-[1.08] tracking-tight text-charcoal">
            {strings.appTitle}
          </h1>

          <div className="mt-3.5 max-w-[340px] rounded-full border border-soft-border bg-card-white px-4 py-2 text-[13.5px] font-semibold leading-snug text-muted-grey shadow-[0_2px_6px_rgba(41,45,50,0.03)]">
            {strings.appSubtitle}
          </div>
        </div>

        {/* Actions */}
        <div
          className={`flex flex-col gap-3 ${
            animateEnabled ? 'animate-fade-slide-in' : ''
          }`}
        >
          {hasActiveSession && (
            <LuxurySecondaryButton
              text={strings.resumeGame}
              icon={RotateCcw}
              accentColor="#3A6FD4"
              onClick={onResumeGame}
              height={54}
            />
          )}

          <GoldPrimaryButton
            text={strings.newGame}
            icon={Play}
            color="#FF6B6B"
            onClick={onNewGame}
            height={58}
          />

          <div className="mt-1 grid grid-cols-3 gap-2.5">
            <UtilityTile
              label={strings.howToPlay}
              icon={BookOpen}
              iconBg="#EDF3FE"
              iconColor="#3A6FD4"
              onClick={onOpenHowToPlay}
            />
            <UtilityTile
              label={strings.statistics}
              icon={BarChart3}
              iconBg="#FFF7E0"
              iconColor="#B37D00"
              onClick={onOpenStatistics}
            />
            <UtilityTile
              label={strings.settings}
              icon={Settings}
              iconBg="#E7F9F2"
              iconColor="#1F7E5B"
              onClick={onOpenSettings}
            />
          </div>

          <div className="pt-2 text-center text-[11px] font-bold tracking-[0.08em] text-subtle-grey">
            {strings.versionLabel}
          </div>
        </div>
      </div>

      <LuxuryConfirmDialog
        open={showResumePrompt}
        title={strings.resumePromptTitle}
        body={strings.resumePromptBody}
        confirmText={strings.resumeConfirm}
        cancelText={strings.discardGame}
        onConfirm={() => {
          onDismissResume();
          onResumeGame();
        }}
        onCancel={onDiscardSavedGame}
      />
    </TableBackdropBox>
  );
};

interface UtilityTileProps {
  label: string;
  icon: LucideIcon;
  iconBg: string;
  iconColor: string;
  onClick: () => void;
}

const UtilityTile: React.FC<UtilityTileProps> = ({
  label,
  icon: Icon,
  iconBg,
  iconColor,
  onClick,
}) => (
  <button
    type="button"
    onClick={onClick}
    className="flex min-h-[82px] cursor-pointer flex-col items-center justify-center gap-2 rounded-[20px] border-[1.5px] border-soft-border bg-card-white px-2 py-3 shadow-[0_2px_8px_rgba(41,45,50,0.03)] transition-transform active:scale-95 hover:bg-soft-neutral/40"
  >
    <div
      className="flex h-9 w-9 items-center justify-center rounded-[12px]"
      style={{ backgroundColor: iconBg }}
    >
      <Icon size={18} color={iconColor} strokeWidth={2.3} />
    </div>
    <span className="line-clamp-2 text-center text-[11.5px] font-extrabold leading-tight text-charcoal">
      {label}
    </span>
  </button>
);
