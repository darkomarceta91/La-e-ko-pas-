import React, { useState } from 'react';
import { Send, SkipForward, Sparkles } from 'lucide-react';
import { GameSession } from '../data/models';
import { AppStrings, fmt, roleTitle } from '../data/translations/strings';
import {
  GoldPrimaryButton,
  LuxuryCard,
  LuxurySecondaryButton,
  PlayerAvatarBadge,
  ScreenTopBar,
  SoftPillBadge,
  TableBackdropBox,
} from '../components/CommonComponents';

interface GuessWordScreenProps {
  strings: AppStrings;
  session: GameSession;
  onExitToHome: () => void;
  onSubmitGuess: (guess: string) => void;
}

export const GuessWordScreen: React.FC<GuessWordScreenProps> = ({
  strings,
  session,
  onExitToHome,
  onSubmitGuess,
}) => {
  const [guess, setGuess] = useState('');
  const guesser =
    session.players.find((p) => p.id === session.guessingPlayerId) ??
    session.players.find((p) => p.id === session.lastEliminatedPlayerId);

  if (!guesser) return null;

  return (
    <TableBackdropBox>
      <ScreenTopBar
        title={strings.guessWordTitle}
        onBack={onExitToHome}
        backLabel={strings.back}
      />

      <div className="flex flex-1 flex-col justify-between px-5 pb-8 pt-4">
        <div className="flex flex-col items-center gap-4 text-center">
          <LuxuryCard
            backgroundColor="#FFF7E0"
            borderColor="#FFD166"
            borderWidth={2}
            cornerRadius={28}
            className="flex flex-col items-center p-6 text-center"
          >
            <SoftPillBadge
              text={roleTitle(strings, guesser.role)}
              backgroundColor="#FFFFFF"
              textColor="#B37D00"
              icon={Sparkles}
            />
            <div className="mt-4">
              <PlayerAvatarBadge
                avatarIndex={guesser.avatarIndex}
                colorIndex={guesser.colorIndex}
                size={80}
                highlighted
                animatePulse
              />
            </div>
            <h2 className="mt-3 text-[26px] font-black tracking-tight text-charcoal">
              {guesser.name}
            </h2>
            <p className="mt-2 max-w-[290px] text-[14px] font-semibold leading-snug text-charcoal/80">
              {fmt(strings.guessWordSubtitle, guesser.name)}
            </p>
          </LuxuryCard>

          <LuxuryCard className="p-4 text-left">
            <input
              type="text"
              maxLength={40}
              value={guess}
              onChange={(e) => setGuess(e.target.value.slice(0, 40))}
              onKeyDown={(e) => {
                if (e.key === 'Enter' && guess.trim().length > 0) {
                  onSubmitGuess(guess);
                }
              }}
              placeholder={strings.guessWordInputHint}
              autoFocus
              className="w-full rounded-[16px] border-[1.5px] border-soft-border bg-warm-bg px-4 py-3.5 text-center text-[18px] font-extrabold text-charcoal outline-none transition-colors focus:border-blue-accent"
            />
          </LuxuryCard>
        </div>

        <div className="flex flex-col gap-3 pt-6">
          <GoldPrimaryButton
            text={strings.submitGuess}
            icon={Send}
            color="#2DA87C"
            enabled={guess.trim().length > 0}
            onClick={() => onSubmitGuess(guess)}
            height={56}
          />
          <LuxurySecondaryButton
            text={strings.skipGuess}
            icon={SkipForward}
            accentColor="#777F87"
            onClick={() => onSubmitGuess('')}
            height={50}
          />
        </div>
      </div>
    </TableBackdropBox>
  );
};
