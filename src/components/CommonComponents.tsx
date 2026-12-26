import React, { useEffect } from 'react';
import {
  ArrowLeft,
  Compass,
  Dices,
  Flame,
  Heart,
  KeyRound,
  PawPrint,
  Puzzle,
  Rocket,
  Smile,
  Sparkles,
  Sun,
  Zap,
  type LucideIcon,
} from 'lucide-react';

export const PLAYER_COLORS: string[] = [
  '#FF6B6B',
  '#5B8DEF',
  '#2DA87C',
  '#E8A317',
  '#8C6CE5',
  '#FF8F5C',
  '#33A6B8',
  '#D9649A',
];

export const PLAYER_AVATAR_ICONS: LucideIcon[] = [
  PawPrint,
  Smile,
  Sun,
  Rocket,
  Heart,
  Compass,
  Zap,
  Sparkles,
  Dices,
  KeyRound,
  Puzzle,
  Flame,
];

export const PLAYER_AVATAR_LABELS: string[] = [
  'Dog',
  'Smile',
  'Sun',
  'Rocket',
  'Heart',
  'Compass',
  'Bolt',
  'Star',
  'Dice',
  'Key',
  'Puzzle',
  'Flame',
];

export function hexToRgba(hex: string, alpha: number): string {
  const clean = hex.replace('#', '');
  const r = parseInt(clean.slice(0, 2), 16);
  const g = parseInt(clean.slice(2, 4), 16);
  const b = parseInt(clean.slice(4, 6), 16);
  return `rgba(${r}, ${g}, ${b}, ${alpha})`;
}

interface TableBackdropBoxProps {
  children: React.ReactNode;
  showBlobs?: boolean;
  className?: string;
}

export const TableBackdropBox: React.FC<TableBackdropBoxProps> = ({
  children,
  showBlobs = true,
  className = '',
}) => {
  return (
    <div
      className={`relative min-h-screen w-full overflow-x-hidden bg-warm-bg text-charcoal ${className}`}
    >
      {showBlobs && (
        <div className="pointer-events-none fixed inset-0 overflow-hidden" aria-hidden="true">
          <div
            className="absolute rounded-full"
            style={{
              width: '320px',
              height: '320px',
              right: '-96px',
              top: '-64px',
              backgroundColor: 'rgba(255, 209, 102, 0.14)',
            }}
          />
          <div
            className="absolute rounded-full"
            style={{
              width: '260px',
              height: '260px',
              left: '-96px',
              top: '18%',
              backgroundColor: 'rgba(115, 214, 176, 0.13)',
            }}
          />
          <div
            className="absolute rounded-full"
            style={{
              width: '290px',
              height: '290px',
              right: '-72px',
              bottom: '8%',
              backgroundColor: 'rgba(91, 141, 239, 0.08)',
            }}
          />
          <div
            className="absolute rounded-full"
            style={{
              width: '210px',
              height: '210px',
              left: '-60px',
              bottom: '-48px',
              backgroundColor: 'rgba(255, 107, 107, 0.08)',
            }}
          />
        </div>
      )}
      <div className="relative z-10 mx-auto flex min-h-screen w-full max-w-[520px] flex-col">
        {children}
      </div>
    </div>
  );
};

interface LuxuryCardProps {
  children: React.ReactNode;
  className?: string;
  backgroundColor?: string;
  borderColor?: string;
  borderWidth?: number;
  cornerRadius?: number;
  onClick?: () => void;
}

export const LuxuryCard: React.FC<LuxuryCardProps> = ({
  children,
  className = '',
  backgroundColor = '#FFFFFF',
  borderColor = '#E7E6DF',
  borderWidth = 1.5,
  cornerRadius = 22,
  onClick,
}) => {
  const Tag = onClick ? 'button' : 'div';
  return (
    <Tag
      type={onClick ? 'button' : undefined}
      onClick={onClick}
      className={`block w-full text-left shadow-[0_2px_10px_rgba(41,45,50,0.04)] ${
        onClick ? 'cursor-pointer transition-transform active:scale-[0.99]' : ''
      } ${className}`}
      style={{
        backgroundColor,
        borderColor,
        borderWidth: `${borderWidth}px`,
        borderStyle: 'solid',
        borderRadius: `${cornerRadius}px`,
      }}
    >
      {children}
    </Tag>
  );
};

interface GoldPrimaryButtonProps {
  text: string;
  onClick: () => void;
  enabled?: boolean;
  icon?: LucideIcon;
  color?: string;
  height?: number;
  className?: string;
}

export const GoldPrimaryButton: React.FC<GoldPrimaryButtonProps> = ({
  text,
  onClick,
  enabled = true,
  icon: Icon,
  color = '#FF6B6B',
  height = 56,
  className = '',
}) => {
  return (
    <button
      type="button"
      onClick={onClick}
      disabled={!enabled}
      className={`flex w-full items-center justify-center gap-2.5 rounded-[18px] px-5 font-extrabold tracking-[0.04em] text-white transition-all ${
        enabled
          ? 'cursor-pointer shadow-[0_4px_14px_rgba(41,45,50,0.12)] active:scale-[0.98] hover:brightness-[0.98]'
          : 'cursor-not-allowed opacity-60'
      } ${className}`}
      style={{
        height: `${height}px`,
        backgroundColor: enabled ? color : '#EBEAE3',
        color: enabled ? '#FFFFFF' : '#9AA1A8',
      }}
    >
      {Icon && <Icon size={20} strokeWidth={2.4} />}
      <span className="truncate text-[15px]">{text}</span>
    </button>
  );
};

interface LuxurySecondaryButtonProps {
  text: string;
  onClick: () => void;
  enabled?: boolean;
  icon?: LucideIcon;
  accentColor?: string;
  height?: number;
  className?: string;
}

export const LuxurySecondaryButton: React.FC<LuxurySecondaryButtonProps> = ({
  text,
  onClick,
  enabled = true,
  icon: Icon,
  accentColor = '#292D32',
  height = 52,
  className = '',
}) => {
  return (
    <button
      type="button"
      onClick={onClick}
      disabled={!enabled}
      className={`flex w-full items-center justify-center gap-2 rounded-[18px] border-[1.5px] px-5 font-bold transition-all ${
        enabled
          ? 'cursor-pointer bg-card-white active:scale-[0.98] hover:bg-soft-neutral/60'
          : 'cursor-not-allowed bg-soft-neutral opacity-60'
      } ${className}`}
      style={{
        height: `${height}px`,
        borderColor: enabled ? '#E7E6DF' : '#E7E6DF',
        color: enabled ? accentColor : '#9AA1A8',
      }}
    >
      {Icon && <Icon size={18} strokeWidth={2.2} />}
      <span className="truncate text-[14px]">{text}</span>
    </button>
  );
};

interface ScreenTopBarProps {
  title: string;
  onBack: () => void;
  backLabel?: string;
  trailing?: React.ReactNode;
}

export const ScreenTopBar: React.FC<ScreenTopBarProps> = ({
  title,
  onBack,
  backLabel = 'Back',
  trailing,
}) => {
  return (
    <header className="flex h-16 w-full shrink-0 items-center gap-3 px-4 pt-2">
      <button
        type="button"
        onClick={onBack}
        aria-label={backLabel}
        className="flex h-11 w-11 shrink-0 cursor-pointer items-center justify-center rounded-[14px] border-[1.5px] border-soft-border bg-card-white text-charcoal shadow-[0_2px_6px_rgba(41,45,50,0.04)] transition-transform active:scale-95"
      >
        <ArrowLeft size={20} strokeWidth={2.3} />
      </button>
      <h1 className="min-w-0 flex-1 truncate text-[19px] font-extrabold tracking-tight text-charcoal">
        {title}
      </h1>
      {trailing && <div className="shrink-0">{trailing}</div>}
    </header>
  );
};

interface PlayerAvatarBadgeProps {
  avatarIndex: number;
  colorIndex: number;
  size?: number;
  highlighted?: boolean;
  dimmed?: boolean;
  animatePulse?: boolean;
}

export const PlayerAvatarBadge: React.FC<PlayerAvatarBadgeProps> = ({
  avatarIndex,
  colorIndex,
  size = 52,
  highlighted = false,
  dimmed = false,
  animatePulse = true,
}) => {
  const safeColor = PLAYER_COLORS[((colorIndex % PLAYER_COLORS.length) + PLAYER_COLORS.length) % PLAYER_COLORS.length];
  const Icon =
    PLAYER_AVATAR_ICONS[((avatarIndex % PLAYER_AVATAR_ICONS.length) + PLAYER_AVATAR_ICONS.length) % PLAYER_AVATAR_ICONS.length];

  return (
    <div
      className="relative flex shrink-0 items-center justify-center"
      style={{ width: `${size}px`, height: `${size}px`, opacity: dimmed ? 0.38 : 1 }}
    >
      {highlighted && (
        <div
          className={`pointer-events-none absolute -inset-1 rounded-full ${animatePulse ? 'animate-glow-pulse' : ''}`}
          style={{ backgroundColor: hexToRgba(safeColor, 0.25) }}
        />
      )}
      <div
        className="relative flex h-full w-full items-center justify-center rounded-full shadow-[0_2px_6px_rgba(41,45,50,0.06)]"
        style={{
          backgroundColor: hexToRgba(safeColor, 0.14),
          border: `${highlighted ? 2.8 : 1.8}px solid ${safeColor}`,
        }}
      >
        <Icon size={Math.round(size * 0.46)} color={safeColor} strokeWidth={2.2} />
      </div>
    </div>
  );
};

export const GoldDivider: React.FC<{ className?: string }> = ({ className = '' }) => (
  <div className={`h-[1.5px] w-full bg-soft-border ${className}`} />
);

export const SectionLabel: React.FC<{ text: string; className?: string }> = ({
  text,
  className = '',
}) => (
  <div className={`text-[11px] font-extrabold uppercase tracking-[0.09em] text-muted-grey ${className}`}>
    {text}
  </div>
);

interface SoftPillBadgeProps {
  text: string;
  backgroundColor?: string;
  textColor?: string;
  icon?: LucideIcon;
  className?: string;
}

export const SoftPillBadge: React.FC<SoftPillBadgeProps> = ({
  text,
  backgroundColor = '#EDF3FE',
  textColor = '#3A6FD4',
  icon: Icon,
  className = '',
}) => (
  <span
    className={`inline-flex items-center gap-1.5 rounded-full px-3 py-1 text-[11px] font-extrabold tracking-[0.04em] ${className}`}
    style={{ backgroundColor, color: textColor }}
  >
    {Icon && <Icon size={13} strokeWidth={2.4} />}
    <span>{text}</span>
  </span>
);

interface LuxuryConfirmDialogProps {
  open: boolean;
  title: string;
  body: string;
  confirmText: string;
  cancelText: string;
  onConfirm: () => void;
  onCancel: () => void;
  destructive?: boolean;
}

export const LuxuryConfirmDialog: React.FC<LuxuryConfirmDialogProps> = ({
  open,
  title,
  body,
  confirmText,
  cancelText,
  onConfirm,
  onCancel,
  destructive = false,
}) => {
  useEffect(() => {
    if (!open) return;
    const onKeyDown = (e: KeyboardEvent) => {
      if (e.key === 'Escape') onCancel();
    };
    window.addEventListener('keydown', onKeyDown);
    return () => window.removeEventListener('keydown', onKeyDown);
  }, [open, onCancel]);

  if (!open) return null;

  return (
    <div
      className="fixed inset-0 z-50 flex items-center justify-center bg-charcoal/45 p-5 backdrop-blur-[2px]"
      onClick={onCancel}
      role="dialog"
      aria-modal="true"
    >
      <div
        className="w-full max-w-[380px] rounded-[26px] border-[1.5px] border-soft-border bg-card-white p-6 shadow-xl animate-scale-pop-in"
        onClick={(e) => e.stopPropagation()}
      >
        <h2 className="text-[20px] font-extrabold text-charcoal">{title}</h2>
        <p className="mt-2.5 text-[14px] leading-relaxed text-muted-grey">{body}</p>
        <div className="mt-6 flex flex-col gap-2.5">
          <GoldPrimaryButton
            text={confirmText}
            onClick={onConfirm}
            color={destructive ? '#E05252' : '#FF6B6B'}
            height={50}
          />
          <LuxurySecondaryButton text={cancelText} onClick={onCancel} height={48} />
        </div>
      </div>
    </div>
  );
};

interface SelectPillProps {
  text: string;
  selected: boolean;
  onClick: () => void;
  accentColor?: string;
  className?: string;
}

export const SelectPill: React.FC<SelectPillProps> = ({
  text,
  selected,
  onClick,
  accentColor = '#5B8DEF',
  className = '',
}) => (
  <button
    type="button"
    onClick={onClick}
    className={`cursor-pointer rounded-full border-[1.5px] px-4 py-2 text-[13px] font-bold transition-all active:scale-95 whitespace-nowrap ${className}`}
    style={{
      backgroundColor: selected ? accentColor : '#FFFFFF',
      borderColor: selected ? accentColor : '#E7E6DF',
      color: selected ? '#FFFFFF' : '#292D32',
    }}
  >
    {text}
  </button>
);

interface SettingSwitchRowProps {
  title: string;
  description?: string;
  checked: boolean;
  onChange: (checked: boolean) => void;
  enabled?: boolean;
  accentColor?: string;
}

export const SettingSwitchRow: React.FC<SettingSwitchRowProps> = ({
  title,
  description,
  checked,
  onChange,
  enabled = true,
  accentColor = '#2DA87C',
}) => (
  <div
    className={`flex w-full items-center justify-between gap-4 py-1 ${
      enabled ? '' : 'opacity-50'
    }`}
  >
    <div className="min-w-0 flex-1">
      <div className="text-[15px] font-bold text-charcoal">{title}</div>
      {description && (
        <div className="mt-0.5 text-[12px] leading-snug text-muted-grey">{description}</div>
      )}
    </div>
    <button
      type="button"
      role="switch"
      aria-checked={checked}
      aria-label={title}
      disabled={!enabled}
      onClick={() => enabled && onChange(!checked)}
      className={`relative h-[30px] w-[52px] shrink-0 rounded-full transition-colors ${
        enabled ? 'cursor-pointer' : 'cursor-not-allowed'
      }`}
      style={{
        backgroundColor: checked && enabled ? accentColor : '#EBEAE3',
      }}
    >
      <span
        className="absolute top-[3px] h-[24px] w-[24px] rounded-full bg-white shadow-[0_1px_4px_rgba(41,45,50,0.2)] transition-transform"
        style={{
          left: '3px',
          transform: checked ? 'translateX(22px)' : 'translateX(0px)',
        }}
      />
    </button>
  </div>
);
