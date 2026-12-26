import React, { useEffect, useRef, useState } from 'react';
import {
  Check,
  ChevronUp,
  EyeOff,
  Lock,
  MessageCircle,
  ShieldAlert,
  Sparkles,
  UserX,
} from 'lucide-react';
import { GameMode, GamePhase, GamePlayer, GameSession, PlayerRole } from '../data/models';
import { AppStrings, fmt, rolePrompt, roleTitle } from '../data/translations/strings';
import {
  GoldPrimaryButton,
  LuxuryCard,
  PLAYER_COLORS,
  PlayerAvatarBadge,
  ScreenTopBar,
  SoftPillBadge,
  TableBackdropBox,
  hexToRgba,
} from '../components/CommonComponents';

interface RoleRevealScreenProps {
  strings: AppStrings;
  session: GameSession;
  animateEnabled: boolean;
  onExitToHome: () => void;
  onReveal: () => void;
  onHide: () => void;
  onAcknowledge: () => void;
  onStartRound: () => void;
}

const MAX_LIFT_PX = 250;
const PEEK_THRESHOLD = 0.25;

export const RoleRevealScreen: React.FC<RoleRevealScreenProps> = ({
  strings,
  session,
  animateEnabled,
  onExitToHome,
  onReveal,
  onHide,
  onAcknowledge,
  onStartRound,
}) => {
  const isReady = session.phase === GamePhase.READY_TO_PLAY;
  const player = session.players[Math.min(session.currentRevealIndex, session.players.length - 1)];
  const [liftPx, setLiftPx] = useState(0);
  const [isDragging, setIsDragging] = useState(false);
  const [hasPeeked, setHasPeeked] = useState(false);
  const dragStartYRef = useRef<number | null>(null);
  const hasTriggeredRevealRef = useRef(false);

  // Reset peek state whenever switching to a new player
  useEffect(() => {
    setLiftPx(0);
    setIsDragging(false);
    setHasPeeked(false);
    dragStartYRef.current = null;
    hasTriggeredRevealRef.current = false;
  }, [session.currentRevealIndex, session.sessionId, session.matchRound]);

  if (isReady) {
    return (
      <TableBackdropBox>
        <ScreenTopBar
          title={strings.readyToPlayTitle}
          onBack={onExitToHome}
          backLabel={strings.back}
        />
        <ReadyToPlayContent
          strings={strings}
          session={session}
          animateEnabled={animateEnabled}
          onStartRound={onStartRound}
        />
      </TableBackdropBox>
    );
  }

  const playerAccent = PLAYER_COLORS[player.colorIndex % PLAYER_COLORS.length];

  const handlePointerDown = (e: React.PointerEvent<HTMLDivElement>) => {
    e.currentTarget.setPointerCapture(e.pointerId);
    dragStartYRef.current = e.clientY;
    setIsDragging(true);
  };

  const handlePointerMove = (e: React.PointerEvent<HTMLDivElement>) => {
    if (dragStartYRef.current === null) return;
    const deltaUp = dragStartYRef.current - e.clientY;
    const clamped = Math.max(0, Math.min(MAX_LIFT_PX, deltaUp));
    setLiftPx(clamped);

    if (clamped >= MAX_LIFT_PX * PEEK_THRESHOLD && !hasTriggeredRevealRef.current) {
      hasTriggeredRevealRef.current = true;
      setHasPeeked(true);
      onReveal();
    }
  };

  const handlePointerEnd = () => {
    dragStartYRef.current = null;
    setIsDragging(false);
    setLiftPx(0);
    if (hasTriggeredRevealRef.current) {
      onHide();
    }
  };

  const progressText = fmt(
    strings.playerProgressFormat,
    session.currentRevealIndex + 1,
    session.players.length,
  );

  return (
    <TableBackdropBox>
      <ScreenTopBar
        title={progressText}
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

      <div className="flex flex-1 flex-col px-5 pb-6 pt-1">
        {/* Progress Avatar Strip */}
        <div className="no-scrollbar flex items-center justify-center gap-2.5 overflow-x-auto py-1">
          {session.players.map((p, idx) => {
            const isCurrent = idx === session.currentRevealIndex;
            const isDone = p.hasViewedRole || idx < session.currentRevealIndex;
            return (
              <div key={p.id} className="relative flex flex-col items-center">
                <PlayerAvatarBadge
                  avatarIndex={p.avatarIndex}
                  colorIndex={p.colorIndex}
                  size={isCurrent ? 44 : 36}
                  highlighted={isCurrent}
                  dimmed={!isCurrent && !isDone}
                  animatePulse={animateEnabled}
                />
                {isDone && (
                  <span className="absolute -bottom-0.5 -right-0.5 flex h-4 w-4 items-center justify-center rounded-full border-2 border-warm-bg bg-mint-text text-white">
                    <Check size={9} strokeWidth={3.5} />
                  </span>
                )}
              </div>
            );
          })}
        </div>

        {/* Privacy Warning Pill */}
        <div className="mt-3 flex justify-center">
          <SoftPillBadge
            text={strings.privacyWarning}
            backgroundColor="#FFF7E0"
            textColor="#B37D00"
            icon={ShieldAlert}
          />
        </div>

        {/* Interactive Swipe-Up Curtain Card */}
        <div className="relative my-5 flex min-h-[370px] flex-1 flex-col justify-center">
          <div className="relative h-[370px] w-full overflow-hidden rounded-[28px] border-[1.5px] border-soft-border bg-card-white shadow-[0_10px_28px_rgba(41,45,50,0.08)]">
            {/* Under-card: secret role / word */}
            <div className="absolute inset-0 flex flex-col items-center justify-center p-6 text-center">
              <SecretRoleUnderCard
                strings={strings}
                mode={session.config.mode}
                player={player}
                categoryName={session.categoryName}
              />
            </div>

            {/* Draggable Top Curtain Cover */}
            <div
              onPointerDown={handlePointerDown}
              onPointerMove={handlePointerMove}
              onPointerUp={handlePointerEnd}
              onPointerCancel={handlePointerEnd}
              role="button"
              tabIndex={0}
              aria-label={strings.swipeUpToReveal}
              className="absolute inset-0 flex cursor-grab select-none flex-col items-center justify-between p-6 text-center active:cursor-grabbing"
              style={{
                touchAction: 'none',
                transform: `translateY(-${liftPx}px)`,
                transition: isDragging
                  ? 'none'
                  : animateEnabled
                    ? 'transform 0.34s cubic-bezier(0.22, 1, 0.36, 1)'
                    : 'none',
                backgroundColor: '#FFFFFF',
                borderBottom: `3px solid ${playerAccent}`,
                boxShadow: liftPx > 4 ? '0 18px 36px rgba(41,45,50,0.18)' : 'none',
              }}
            >
              <div className="flex flex-col items-center pt-1">
                <div
                  className="text-[12px] font-extrabold uppercase tracking-[0.12em]"
                  style={{ color: playerAccent }}
                >
                  {strings.passPhoneTo}
                </div>
                <div className="mt-4">
                  <PlayerAvatarBadge
                    avatarIndex={player.avatarIndex}
                    colorIndex={player.colorIndex}
                    size={86}
                    highlighted
                    animatePulse={animateEnabled}
                  />
                </div>
                <div className="mt-4 text-[30px] font-black tracking-tight text-charcoal">
                  {player.name}
                </div>
              </div>

              {/* Swipe-up handle prompt */}
              <div className="flex flex-col items-center pb-1">
                <div
                  className={`flex flex-col items-center ${
                    animateEnabled && !isDragging ? 'animate-gentle-bounce-up' : ''
                  }`}
                >
                  <ChevronUp size={26} color={playerAccent} strokeWidth={2.8} />
                  <ChevronUp size={26} color={playerAccent} strokeWidth={2.8} className="-mt-4 opacity-50" />
                </div>

                {hasPeeked ? (
                  <SoftPillBadge
                    text={strings.peekedReadyBadge}
                    backgroundColor="#E7F9F2"
                    textColor="#1F7E5B"
                    icon={Check}
                    className="mt-2"
                  />
                ) : (
                  <div
                    className="mt-2 rounded-full px-4 py-1.5 text-[12px] font-extrabold uppercase tracking-[0.06em]"
                    style={{
                      backgroundColor: hexToRgba(playerAccent, 0.13),
                      color: playerAccent,
                    }}
                  >
                    {strings.swipeUpToReveal}
                  </div>
                )}

                <p className="mt-2 text-[12px] font-medium text-muted-grey">
                  {strings.swipeUpReleaseHint}
                </p>

                <div className="mt-3 h-1.5 w-14 rounded-full bg-soft-border" />
              </div>
            </div>
          </div>
        </div>

        {/* Bottom Seen CTA */}
        <GoldPrimaryButton
          text={strings.gotItHide}
          icon={Check}
          color="#2DA87C"
          enabled={hasPeeked}
          onClick={onAcknowledge}
          height={56}
        />
      </div>
    </TableBackdropBox>
  );
};

interface SecretRoleUnderCardProps {
  strings: AppStrings;
  mode: GameMode;
  player: GamePlayer;
  categoryName: string;
}

const SecretRoleUnderCard: React.FC<SecretRoleUnderCardProps> = ({
  strings,
  mode,
  player,
  categoryName,
}) => {
  // CRITICAL: In Undercover mode, Civilian & Undercover MUST see the exact same neutral card
  // with NO role name revealed so neither knows whether they hold Word A or Word B.
  const isNeutralWordCard =
    mode === GameMode.UNDERCOVER &&
    (player.role === PlayerRole.CIVILIAN || player.role === PlayerRole.UNDERCOVER);

  if (isNeutralWordCard) {
    return (
      <div className="flex h-full w-full flex-col items-center justify-center rounded-[20px] border-[1.5px] border-blue-accent/25 bg-blue-surface px-5 py-6">
        <SoftPillBadge
          text={categoryName}
          backgroundColor="#FFFFFF"
          textColor="#3A6FD4"
        />
        <div className="mt-4 text-[11.5px] font-extrabold uppercase tracking-[0.12em] text-blue-dark">
          {strings.neutralWordCardLabel}
        </div>
        <div className="mt-2 text-[34px] font-black leading-tight tracking-tight text-charcoal">
          {player.secretWord}
        </div>
        <p className="mt-4 max-w-[260px] text-[13px] font-semibold leading-snug text-muted-grey">
          {strings.neutralWordPrompt}
        </p>
      </div>
    );
  }

  if (player.role === PlayerRole.IMPOSTER) {
    return (
      <div className="flex h-full w-full flex-col items-center justify-center rounded-[20px] border-2 border-coral bg-coral-surface px-5 py-6">
        <div className="flex h-14 w-14 items-center justify-center rounded-full bg-coral text-white shadow-md">
          <UserX size={28} strokeWidth={2.4} />
        </div>
        <div className="mt-4 rounded-full bg-coral px-4 py-1 text-[12px] font-black uppercase tracking-[0.08em] text-white">
          {strings.youAreImposterBanner}
        </div>
        <div className="mt-4 text-[28px] font-black tracking-tight text-coral-dark">
          {strings.noWordLabel}
        </div>
        <p className="mt-3 max-w-[260px] text-[13px] font-semibold leading-snug text-charcoal/80">
          {strings.imposterPrompt}
        </p>
      </div>
    );
  }

  if (player.role === PlayerRole.MR_WHITE) {
    return (
      <div className="flex h-full w-full flex-col items-center justify-center rounded-[20px] border-2 border-yellow-accent bg-yellow-surface px-5 py-6">
        <SoftPillBadge
          text={strings.yourSecretRole}
          backgroundColor="#FFFFFF"
          textColor="#B37D00"
        />
        <div className="mt-3 text-[28px] font-black tracking-tight text-yellow-dark">
          {roleTitle(strings, player.role)}
        </div>
        <div className="mt-2 rounded-full bg-white px-4 py-1.5 text-[16px] font-black text-charcoal">
          {strings.noWordLabel}
        </div>
        <p className="mt-4 max-w-[260px] text-[13px] font-semibold leading-snug text-charcoal/80">
          {rolePrompt(strings, player.role)}
        </p>
      </div>
    );
  }

  // Classic Civilian card
  return (
    <div className="flex h-full w-full flex-col items-center justify-center rounded-[20px] border-[1.5px] border-mint/45 bg-mint-surface px-5 py-6">
      <SoftPillBadge
        text={categoryName}
        backgroundColor="#FFFFFF"
        textColor="#1F7E5B"
      />
      <div className="mt-3 text-[11.5px] font-extrabold uppercase tracking-[0.12em] text-mint-text">
        {roleTitle(strings, player.role)} • {strings.yourSecretWord}
      </div>
      <div className="mt-2 text-[34px] font-black leading-tight tracking-tight text-charcoal">
        {player.secretWord}
      </div>
      <p className="mt-4 max-w-[260px] text-[13px] font-semibold leading-snug text-charcoal/80">
        {strings.civilianPrompt}
      </p>
    </div>
  );
};

interface ReadyToPlayContentProps {
  strings: AppStrings;
  session: GameSession;
  animateEnabled: boolean;
  onStartRound: () => void;
}

const ReadyToPlayContent: React.FC<ReadyToPlayContentProps> = ({
  strings,
  session,
  animateEnabled,
  onStartRound,
}) => (
  <div className="flex flex-1 flex-col items-center justify-between px-5 pb-8 pt-6 text-center">
    <div
      className={`flex flex-1 flex-col items-center justify-center ${
        animateEnabled ? 'animate-scale-pop-in' : ''
      }`}
    >
      <div className="flex h-24 w-24 items-center justify-center rounded-[28px] border-4 border-white bg-mint shadow-[0_10px_24px_rgba(45,168,124,0.28)]">
        <Sparkles size={44} color="#FFFFFF" strokeWidth={2.2} />
      </div>

      <div className="mt-5">
        <SoftPillBadge
          text={strings.allRolesViewed}
          backgroundColor="#E7F9F2"
          textColor="#1F7E5B"
          icon={Check}
        />
      </div>

      <h2 className="mt-4 text-[30px] font-black tracking-tight text-charcoal">
        {strings.readyToPlayTitle}
      </h2>

      <p className="mt-2.5 max-w-[320px] text-[14.5px] font-medium leading-relaxed text-muted-grey">
        {strings.readyToPlaySubtitle}
      </p>

      <LuxuryCard className="mt-6 flex flex-wrap justify-center gap-2 p-4">
        {session.players.map((p) => (
          <div
            key={p.id}
            className="flex items-center gap-2 rounded-full bg-warm-bg py-1.5 pl-1.5 pr-3 text-[12.5px] font-bold text-charcoal"
          >
            <PlayerAvatarBadge
              avatarIndex={p.avatarIndex}
              colorIndex={p.colorIndex}
              size={28}
              animatePulse={false}
            />
            <span>{p.name}</span>
          </div>
        ))}
      </LuxuryCard>
    </div>

    <div className="w-full pt-4">
      <GoldPrimaryButton
        text={strings.host.startGuidedQuestionsButton}
        icon={MessageCircle}
        color="#5B8DEF"
        onClick={onStartRound}
        height={58}
      />
    </div>
  </div>
);

interface PrivacyShieldOverlayProps {
  strings: AppStrings;
  onDismiss: () => void;
}

export const PrivacyShieldOverlay: React.FC<PrivacyShieldOverlayProps> = ({
  strings,
  onDismiss,
}) => (
  <div className="fixed inset-0 z-[100] flex flex-col items-center justify-center bg-charcoal px-6 text-center text-white">
    <div className="flex h-20 w-20 items-center justify-center rounded-[24px] bg-coral/20 text-coral">
      <Lock size={38} strokeWidth={2.2} />
    </div>
    <h2 className="mt-6 text-[24px] font-black tracking-tight">{strings.privacyMaskTitle}</h2>
    <p className="mt-2.5 max-w-[300px] text-[14px] leading-relaxed text-white/75">
      {strings.privacyMaskSubtitle}
    </p>
    <div className="mt-8 w-full max-w-[300px]">
      <GoldPrimaryButton
        text={strings.privacyMaskButton}
        icon={EyeOff}
        color="#FF6B6B"
        onClick={onDismiss}
      />
    </div>
  </div>
);
