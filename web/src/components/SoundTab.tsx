import { useState } from 'react';
import {
  Bird,
  Bookmark,
  CloudRain,
  Droplets,
  Flame,
  Mountain,
  Pause,
  Play,
  Save,
  Shield,
  ShieldCheck,
  SlidersHorizontal,
  Sparkles,
  Timer,
  Trees,
  Volume2,
  Waves,
  Wind
} from 'lucide-react';
import {
  NOISE_PROFILES,
  NoiseProfileId,
  SLEEP_TIMER_OPTIONS,
  SoundPreset
} from '../data/clinicalContent';

interface SoundTabProps {
  isPlaying: boolean;
  profileId: NoiseProfileId;
  volume: number;
  cutoffHz: number;
  gentleModulation: boolean;
  sleepTimerMinutes: number;
  remainingSeconds: number;
  isFadingOut: boolean;
  presets: SoundPreset[];
  onTogglePlay: () => void;
  onSelectProfile: (id: NoiseProfileId) => void;
  onVolumeChange: (v: number) => void;
  onCutoffChange: (hz: number) => void;
  onToggleModulation: (val: boolean) => void;
  onSelectTimer: (min: number) => void;
  onLoadPreset: (preset: SoundPreset) => void;
  onSavePreset: (slotIndex: number, name: string) => void;
}

const formatSeconds = (total: number) => {
  const safe = Math.max(0, Math.floor(total));
  const m = String(Math.floor(safe / 60)).padStart(2, '0');
  const s = String(safe % 60).padStart(2, '0');
  return `${m}:${s}`;
};

export function SoundTab({
  isPlaying,
  profileId,
  volume,
  cutoffHz,
  gentleModulation,
  sleepTimerMinutes,
  remainingSeconds,
  isFadingOut,
  presets,
  onTogglePlay,
  onSelectProfile,
  onVolumeChange,
  onCutoffChange,
  onToggleModulation,
  onSelectTimer,
  onLoadPreset,
  onSavePreset
}: SoundTabProps) {
  const [editingSlot, setEditingSlot] = useState<SoundPreset | null>(null);
  const [draftName, setDraftName] = useState('');

  const activeProfile = NOISE_PROFILES.find((p) => p.id === profileId) ?? NOISE_PROFILES[1];
  const isInMixingPoint = volume >= 0.25 && volume <= 0.55;
  const isHighVolume = volume > 0.65;
  const volumeAccent = isHighVolume ? '#EBB562' : isInMixingPoint ? '#63D0A1' : '#5ED0C7';

  return (
    <div className="space-y-4">
      {/* Hero Sound Synthesizer Card */}
      <div
        className="relative overflow-hidden rounded-3xl border bg-night-elevated p-5"
        style={{
          borderColor: isPlaying ? `${activeProfile.accentHex}70` : '#1C2936'
        }}
      >
        <img
          src="/sound-hero.jpg"
          alt=""
          className="pointer-events-none absolute inset-0 h-full w-full object-cover transition-opacity duration-500"
          style={{ opacity: isPlaying ? 0.45 : 0.22 }}
        />
        <div className="pointer-events-none absolute inset-0 bg-gradient-to-b from-night-base/40 to-night-base/90" />

        <div className="relative z-10 flex flex-col items-center">
          <div className="flex w-full items-center justify-between gap-2">
            <div>
              <h2 className="font-display text-xl font-semibold text-[#EDF4F6]">Terapia Sonora</h2>
              <p className="text-xs font-medium" style={{ color: activeProfile.accentHex }}>
                {activeProfile.category === 'clinical'
                  ? `Ruído ${activeProfile.label} · ${activeProfile.slopeLabel}`
                  : `${activeProfile.label} · Ambiente natural`}
              </p>
            </div>
            <div className="flex items-center gap-1.5 rounded-full border border-night-subtle bg-night-base/75 px-3 py-1.5 text-[11px] font-mono text-safezone">
              <ShieldCheck className="h-3.5 w-3.5" />
              <span>Trava ativa</span>
            </div>
          </div>

          {/* Animated Wave Bars */}
          <div className="my-5 flex h-16 w-full items-center justify-center gap-1.5" aria-hidden="true">
            {Array.from({ length: 18 }).map((_, i) => {
              const baseHeight = 20 + Math.sin((i / 17) * Math.PI) * 58;
              return (
                <span
                  key={i}
                  className="w-1.5 rounded-full transition-all duration-300"
                  style={{
                    height: isPlaying
                      ? `${Math.max(18, baseHeight * (0.35 + volume * 0.65))}%`
                      : '16%',
                    backgroundColor: activeProfile.accentHex,
                    opacity: isPlaying ? 0.8 : 0.28,
                    animation: isPlaying ? `pulse ${1.2 + (i % 4) * 0.25}s ease-in-out ${i * 0.08}s infinite alternate` : 'none'
                  }}
                />
              );
            })}
          </div>

          <button
            type="button"
            onClick={onTogglePlay}
            aria-label={isPlaying ? 'Pausar terapia sonora' : 'Reproduzir terapia sonora'}
            className="flex h-20 w-20 items-center justify-center rounded-full shadow-lg transition transform active:scale-95 hover:brightness-105"
            style={{
              backgroundColor: isPlaying ? activeProfile.accentHex : '#5ED0C7',
              color: '#042022'
            }}
          >
            {isPlaying ? <Pause className="h-9 w-9 fill-current" /> : <Play className="h-9 w-9 fill-current ml-1" />}
          </button>

          <p className={`mt-3 text-xs font-medium ${isFadingOut ? 'text-amberwarn' : 'text-[#9EB0BE]'}`}>
            {isFadingOut
              ? `Reduzindo volume suavemente (${formatSeconds(remainingSeconds)})`
              : isPlaying && sleepTimerMinutes > 0
              ? `Tocando · desliga em ${formatSeconds(remainingSeconds)}`
              : isPlaying
              ? 'Reprodução contínua suave (Web Audio API)'
              : 'Toque para iniciar síntese acústica'}
          </p>
        </div>
      </div>

      {/* Clinical Spectral Profiles */}
      <section className="space-y-2.5">
        <div className="flex items-center gap-2 text-sm font-display font-semibold text-[#EDF4F6]">
          <Waves className="h-4 w-4 text-tealcalm" />
          <span>Perfil Espectral Clínico</span>
        </div>
        <div className="grid grid-cols-3 gap-2.5">
          {NOISE_PROFILES.filter((p) => p.category === 'clinical').map((p) => {
            const selected = p.id === profileId;
            return (
              <button
                key={p.id}
                type="button"
                onClick={() => onSelectProfile(p.id)}
                className="flex flex-col items-center rounded-2xl border p-3 text-center transition min-h-[92px]"
                style={{
                  backgroundColor: selected ? `${p.accentHex}22` : '#182330',
                  borderColor: selected ? p.accentHex : '#1C2936'
                }}
              >
                <span
                  className="h-2.5 w-2.5 rounded-full"
                  style={{ backgroundColor: p.accentHex, opacity: selected ? 1 : 0.55 }}
                />
                <span
                  className="mt-1.5 font-display text-sm font-semibold"
                  style={{ color: selected ? p.accentHex : '#EDF4F6' }}
                >
                  {p.label}
                </span>
                <span className="font-mono text-[11px] text-[#9EB0BE]">{p.slopeLabel}</span>
                <span className="mt-0.5 text-[11px] text-[#9EB0BE] leading-tight">{p.shortDesc}</span>
              </button>
            );
          })}
        </div>
      </section>

      {/* Nature Soundscapes 3x3 Grid */}
      <section className="space-y-2.5">
        <div className="flex items-center gap-2 text-sm font-display font-semibold text-[#EDF4F6]">
          <Trees className="h-4 w-4 text-tealcalm" />
          <span>Ambientes Naturais</span>
        </div>
        <div className="grid grid-cols-3 gap-2.5">
          {NOISE_PROFILES.filter((p) => p.category === 'nature').map((p) => {
            const selected = p.id === profileId;
            const Icon = getNatureIcon(p.id);
            return (
              <button
                key={p.id}
                type="button"
                onClick={() => onSelectProfile(p.id)}
                className="flex flex-col items-center justify-center rounded-2xl border p-3 text-center transition min-h-[90px]"
                style={{
                  backgroundColor: selected ? `${p.accentHex}22` : '#182330',
                  borderColor: selected ? p.accentHex : '#1C2936'
                }}
              >
                <Icon className="h-5 w-5" style={{ color: selected ? p.accentHex : '#9EB0BE' }} />
                <span
                  className="mt-1.5 font-display text-xs font-semibold"
                  style={{ color: selected ? p.accentHex : '#EDF4F6' }}
                >
                  {p.label}
                </span>
                <span className="mt-0.5 text-[10px] text-[#9EB0BE] leading-tight truncate max-w-full">
                  {p.shortDesc}
                </span>
              </button>
            );
          })}
        </div>
        <p className="px-1 text-xs text-[#9EB0BE] leading-relaxed">{activeProfile.clinicalNote}</p>
      </section>

      {/* Volume & Mixing Point Safety Meter */}
      <section className="rounded-3xl border border-night-subtle bg-night-elevated p-4 space-y-3">
        <div className="flex items-center justify-between">
          <div className="flex items-center gap-2 text-sm font-display font-semibold">
            <Volume2 className="h-4 w-4" style={{ color: volumeAccent }} />
            <span>Volume Seguro</span>
          </div>
          <span className="font-mono text-xs font-semibold" style={{ color: volumeAccent }}>
            {Math.round(volume * 100)}%
          </span>
        </div>

        {/* Visual Mixing Point Scale */}
        <div className="space-y-1">
          <div className="relative h-2.5 w-full overflow-hidden rounded-full bg-night-subtle flex">
            <div className="h-full bg-tealcalm/45" style={{ width: '25%' }} />
            <div className="h-full bg-safezone/85" style={{ width: '30%' }} />
            <div className="h-full bg-night-highest" style={{ width: '10%' }} />
            <div className="h-full bg-amberwarn/60" style={{ width: '35%' }} />
            <div
              className="absolute top-1/2 h-3.5 w-3.5 -translate-x-1/2 -translate-y-1/2 rounded-full bg-white shadow"
              style={{ left: `${Math.max(2, Math.min(98, volume * 100))}%` }}
            />
          </div>
          <div className="flex justify-between text-[11px]">
            <span className="text-[#9EB0BE]">Suave</span>
            <span className="font-medium text-safezone">Ponto de Mistura (25–55%)</span>
            <span className="text-amberwarn">Alto</span>
          </div>
        </div>

        <input
          type="range"
          min={0}
          max={1}
          step={0.01}
          value={volume}
          onChange={(e) => onVolumeChange(parseFloat(e.target.value))}
          aria-label="Volume seguro da terapia sonora"
          className="calma-slider"
          style={{ '--slider-accent': volumeAccent } as React.CSSProperties}
        />

        <div
          className={`flex items-start gap-2 rounded-xl p-2.5 text-xs ${
            isHighVolume ? 'bg-amberwarn-container text-[#EDF4F6]' : 'bg-tealcalm-container/60 text-[#EDF4F6]'
          }`}
        >
          <Shield className={`h-4 w-4 shrink-0 mt-0.5 ${isHighVolume ? 'text-amberwarn' : 'text-safezone'}`} />
          <p className="leading-relaxed">
            {isHighVolume
              ? 'Volume elevado — prefira ficar no Ponto de Mistura para evitar fadiga auditiva.'
              : 'Ajuste até o som externo suavizar o contraste do zumbido, sem cobrir totalmente a voz humana nem causar desconforto.'}
          </p>
        </div>
      </section>

      {/* Low-Pass Filter & Anti-Fatigue Modulation */}
      <section className="rounded-3xl border border-night-subtle bg-night-elevated p-4 space-y-3">
        <div className="flex items-center gap-2 text-sm font-display font-semibold">
          <SlidersHorizontal className="h-4 w-4 text-tealcalm" />
          <span>Ajuste de Timbre e Conforto</span>
        </div>

        <div className="flex items-center justify-between text-xs">
          <span className="text-[#EDF4F6]">Filtro Passa-Baixa (suavizar agudos)</span>
          <span className="font-mono text-tealcalm">{Math.round(cutoffHz)} Hz</span>
        </div>
        <input
          type="range"
          min={500}
          max={8000}
          step={50}
          value={cutoffHz}
          onChange={(e) => onCutoffChange(parseFloat(e.target.value))}
          aria-label="Filtro passa-baixa"
          className="calma-slider"
        />
        <div className="flex justify-between text-[11px] text-[#9EB0BE]">
          <span>500 Hz · Grave</span>
          <span>8.000 Hz · Aberto</span>
        </div>

        <label className="flex cursor-pointer items-center justify-between gap-3 pt-1">
          <div>
            <p className="text-xs font-semibold text-[#EDF4F6]">Modulação suave (Notch / anti-fadiga)</p>
            <p className="text-[11px] text-[#9EB0BE]">
              Variação orgânica lenta para reduzir cansaço auditivo em escuta prolongada.
            </p>
          </div>
          <button
            type="button"
            role="switch"
            aria-checked={gentleModulation}
            onClick={() => onToggleModulation(!gentleModulation)}
            className={`relative h-8 w-14 shrink-0 rounded-full transition ${
              gentleModulation ? 'bg-tealcalm' : 'bg-night-highest'
            }`}
          >
            <span
              className={`absolute top-1 h-6 w-6 rounded-full transition-transform ${
                gentleModulation ? 'translate-x-7 bg-[#042022]' : 'translate-x-1 bg-[#9EB0BE]'
              }`}
            />
          </button>
        </label>
      </section>

      {/* Sleep Timer */}
      <section className="rounded-3xl border border-night-subtle bg-night-elevated p-4 space-y-3">
        <div className="flex items-center gap-2 text-sm font-display font-semibold">
          <Timer className="h-4 w-4 text-tealcalm" />
          <span>Timer de Sono (fade-out gradual nos últimos 30 s)</span>
        </div>
        <div className="flex flex-wrap gap-2">
          {SLEEP_TIMER_OPTIONS.map((opt) => {
            const selected = opt.minutes === sleepTimerMinutes;
            return (
              <button
                key={opt.minutes}
                type="button"
                onClick={() => onSelectTimer(opt.minutes)}
                className={`h-11 rounded-xl border px-4 text-xs font-medium transition ${
                  selected
                    ? 'border-tealcalm bg-tealcalm-container text-tealcalm'
                    : 'border-night-outline bg-night-surface text-[#9EB0BE] hover:text-white'
                }`}
              >
                {opt.label}
              </button>
            );
          })}
        </div>
      </section>

      {/* Saved Presets */}
      <section className="space-y-2.5">
        <div className="flex items-center gap-2 text-sm font-display font-semibold">
          <Bookmark className="h-4 w-4 text-tealcalm" />
          <span>Meus Presets Favoritos</span>
        </div>
        <div className="space-y-2">
          {presets.map((preset) => {
            const p = NOISE_PROFILES.find((item) => item.id === preset.profileId) ?? NOISE_PROFILES[1];
            return (
              <div
                key={preset.slotIndex}
                className="flex items-center justify-between rounded-2xl border border-night-subtle bg-night-elevated pl-4 pr-1.5 py-2.5"
              >
                <button
                  type="button"
                  onClick={() => onLoadPreset(preset)}
                  className="flex-1 text-left min-h-[44px]"
                >
                  <p className="font-display text-sm font-semibold text-[#EDF4F6]">{preset.name}</p>
                  <p className="text-[11px] text-[#9EB0BE]">
                    {p.label} · {Math.round(preset.volume * 100)}% · {Math.round(preset.cutoffHz)} Hz ·{' '}
                    {preset.sleepTimerMinutes === 0 ? 'Contínuo' : `${preset.sleepTimerMinutes} min`}
                  </p>
                </button>
                <button
                  type="button"
                  onClick={() => {
                    setDraftName(preset.name);
                    setEditingSlot(preset);
                  }}
                  aria-label={`Atualizar preset ${preset.name}`}
                  className="flex h-12 w-12 shrink-0 items-center justify-center rounded-xl text-tealcalm hover:bg-night-highest transition"
                >
                  <Save className="h-4 w-4" />
                </button>
              </div>
            );
          })}
        </div>
      </section>

      {/* Save Preset Modal */}
      {editingSlot && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/70 p-4">
          <div className="w-full max-w-sm rounded-3xl border border-night-outline bg-night-surface p-5 space-y-4">
            <h3 className="font-display text-base font-semibold">Salvar ajustes neste preset</h3>
            <p className="text-xs text-[#9EB0BE]">
              Salva {activeProfile.label}, {Math.round(volume * 100)}%, {Math.round(cutoffHz)} Hz e timer de{' '}
              {sleepTimerMinutes === 0 ? 'uso contínuo' : `${sleepTimerMinutes} min`}.
            </p>
            <input
              type="text"
              maxLength={28}
              value={draftName}
              onChange={(e) => setDraftName(e.target.value)}
              placeholder="Nome do preset"
              className="h-11 w-full rounded-xl border border-night-outline bg-night-base px-3 text-sm text-[#EDF4F6] focus:border-tealcalm focus:outline-none"
            />
            <div className="flex justify-end gap-2">
              <button
                type="button"
                onClick={() => setEditingSlot(null)}
                className="h-11 rounded-xl px-4 text-sm text-[#9EB0BE] hover:bg-night-elevated"
              >
                Cancelar
              </button>
              <button
                type="button"
                onClick={() => {
                  onSavePreset(editingSlot.slotIndex, draftName);
                  setEditingSlot(null);
                }}
                className="h-11 rounded-xl bg-tealcalm px-5 text-sm font-semibold text-[#042022]"
              >
                Salvar
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}

function getNatureIcon(id: NoiseProfileId) {
  switch (id) {
    case 'RAIN':
      return CloudRain;
    case 'WATERFALL':
      return Droplets;
    case 'WIND':
      return Wind;
    case 'JUNGLE':
      return Trees;
    case 'MOUNTAIN':
      return Mountain;
    case 'ANIMALS':
      return Bird;
    case 'OCEAN':
      return Waves;
    case 'STREAM':
      return Sparkles;
    case 'FIREPLACE':
      return Flame;
    default:
      return Waves;
  }
}
