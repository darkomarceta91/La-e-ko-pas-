let audioCtx: AudioContext | null = null;

function getAudioContext(): AudioContext | null {
  if (typeof window === 'undefined') return null;
  if (!audioCtx) {
    const Ctx = window.AudioContext || (window as unknown as { webkitAudioContext?: typeof AudioContext }).webkitAudioContext;
    if (Ctx) {
      try {
        audioCtx = new Ctx();
      } catch {
        return null;
      }
    }
  }
  if (audioCtx && audioCtx.state === 'suspended') {
    audioCtx.resume().catch(() => {});
  }
  return audioCtx;
}

function playTone(freq: number, durationMs: number, volume = 0.08, type: OscillatorType = 'sine'): void {
  const ctx = getAudioContext();
  if (!ctx) return;
  try {
    const osc = ctx.createOscillator();
    const gain = ctx.createGain();
    osc.type = type;
    osc.frequency.setValueAtTime(freq, ctx.currentTime);
    gain.gain.setValueAtTime(volume, ctx.currentTime);
    gain.gain.exponentialRampToValueAtTime(0.001, ctx.currentTime + durationMs / 1000);
    osc.connect(gain);
    gain.connect(ctx.destination);
    osc.start();
    osc.stop(ctx.currentTime + durationMs / 1000 + 0.02);
  } catch {
    // Ignore audio errors
  }
}

function vibrate(durationMs: number): void {
  try {
    if (typeof navigator !== 'undefined' && typeof navigator.vibrate === 'function') {
      navigator.vibrate(durationMs);
    }
  } catch {
    // Ignore
  }
}

export const AudioFeedback = {
  tap(sound: boolean, haptics: boolean): void {
    if (sound) playTone(520, 45, 0.04, 'triangle');
    if (haptics) vibrate(15);
  },

  cardReveal(sound: boolean, haptics: boolean): void {
    if (sound) playTone(660, 95, 0.06, 'sine');
    if (haptics) vibrate(35);
  },

  timerEnded(sound: boolean, haptics: boolean): void {
    if (sound) {
      playTone(880, 120, 0.08, 'triangle');
      setTimeout(() => playTone(660, 180, 0.08, 'triangle'), 140);
    }
    if (haptics) vibrate(150);
  },

  voteResult(sound: boolean, haptics: boolean): void {
    if (sound) playTone(440, 150, 0.07, 'sine');
    if (haptics) vibrate(65);
  },

  victory(sound: boolean, haptics: boolean): void {
    if (sound) {
      playTone(523.25, 110, 0.08, 'triangle');
      setTimeout(() => playTone(659.25, 110, 0.08, 'triangle'), 120);
      setTimeout(() => playTone(783.99, 260, 0.09, 'triangle'), 240);
    }
    if (haptics) vibrate(110);
  },

  hostCue(sound: boolean, haptics: boolean): void {
    if (sound) playTone(587.33, 75, 0.05, 'sine');
    if (haptics) vibrate(30);
  },
};
