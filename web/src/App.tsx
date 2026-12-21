import { useEffect, useRef, useState } from 'react';
import {
  AlertTriangle,
  AudioWaveform,
  BookOpen,
  Brain,
  Download,
  MenuSquare
} from 'lucide-react';
import { WebTinnitusSoundEngine } from './audio/soundEngine';
import {
  DEFAULT_PRESETS,
  DiaryEntry,
  NoiseProfileId,
  SoundPreset
} from './data/clinicalContent';
import { RedFlagsModal } from './components/RedFlagsModal';
import { SoundTab } from './components/SoundTab';
import { CbtTab } from './components/CbtTab';
import { DiaryTab } from './components/DiaryTab';
import { GuideTab } from './components/GuideTab';

type TabKey = 'sound' | 'cbt' | 'diary' | 'guide';

const PRESETS_KEY = 'calma_som_presets_v1';
const DIARY_KEY = 'calma_som_diary_v1';

interface BeforeInstallPromptEvent extends Event {
  prompt: () => Promise<void>;
  userChoice: Promise<{ outcome: 'accepted' | 'dismissed' }>;
}

function loadPresets(): SoundPreset[] {
  try {
    const raw = localStorage.getItem(PRESETS_KEY);
    if (!raw) return DEFAULT_PRESETS;
    const parsed = JSON.parse(raw) as SoundPreset[];
    return Array.isArray(parsed) && parsed.length === 3 ? parsed : DEFAULT_PRESETS;
  } catch {
    return DEFAULT_PRESETS;
  }
}

function loadDiary(): DiaryEntry[] {
  try {
    const raw = localStorage.getItem(DIARY_KEY);
    if (!raw) return [];
    const parsed = JSON.parse(raw) as DiaryEntry[];
    return Array.isArray(parsed) ? parsed : [];
  } catch {
    return [];
  }
}

export default function App() {
  const engineRef = useRef<WebTinnitusSoundEngine | null>(null);
  if (!engineRef.current) {
    engineRef.current = new WebTinnitusSoundEngine();
  }

  const [activeTab, setActiveTab] = useState<TabKey>('sound');
  const [redFlagsOpen, setRedFlagsOpen] = useState(false);
  const [checkedFlags, setCheckedFlags] = useState<number[]>([]);
  const [toast, setToast] = useState<string | null>(null);
  const [installPrompt, setInstallPrompt] = useState<BeforeInstallPromptEvent | null>(null);

  // Audio state
  const [isPlaying, setIsPlaying] = useState(false);
  const [profileId, setProfileId] = useState<NoiseProfileId>('PINK');
  const [volume, setVolume] = useState(0.4);
  const [cutoffHz, setCutoffHz] = useState(3200);
  const [gentleModulation, setGentleModulation] = useState(true);
  const [sleepTimerMinutes, setSleepTimerMinutes] = useState(30);
  const [remainingSeconds, setRemainingSeconds] = useState(0);
  const [isFadingOut, setIsFadingOut] = useState(false);

  // Persisted data
  const [presets, setPresets] = useState<SoundPreset[]>(loadPresets);
  const [diaryEntries, setDiaryEntries] = useState<DiaryEntry[]>(loadDiary);

  const notify = (msg: string) => {
    setToast(msg);
  };

  useEffect(() => {
    if (!toast) return;
    const t = window.setTimeout(() => setToast(null), 2600);
    return () => window.clearTimeout(t);
  }, [toast]);

  useEffect(() => {
    try {
      localStorage.setItem(PRESETS_KEY, JSON.stringify(presets));
    } catch {
      // Ignore storage quota errors
    }
  }, [presets]);

  useEffect(() => {
    try {
      localStorage.setItem(DIARY_KEY, JSON.stringify(diaryEntries));
    } catch {
      // Ignore storage quota errors
    }
  }, [diaryEntries]);

  useEffect(() => {
    const handler = (e: Event) => {
      e.preventDefault();
      setInstallPrompt(e as BeforeInstallPromptEvent);
    };
    window.addEventListener('beforeinstallprompt', handler);
    return () => window.removeEventListener('beforeinstallprompt', handler);
  }, []);

  useEffect(() => {
    return () => {
      engineRef.current?.dispose();
    };
  }, []);

  // Sleep timer countdown with 30-second exponential fade-out
  useEffect(() => {
    if (!isPlaying || sleepTimerMinutes === 0) {
      setIsFadingOut(false);
      return;
    }
    const id = window.setInterval(() => {
      setRemainingSeconds((prev) => {
        if (prev <= 1) {
          engineRef.current?.stop();
          setIsPlaying(false);
          setIsFadingOut(false);
          return 0;
        }
        const next = prev - 1;
        if (next <= 30) {
          setIsFadingOut(true);
          engineRef.current?.setTimerFade(Math.max(0.001, next / 30));
        }
        return next;
      });
    }, 1000);
    return () => window.clearInterval(id);
  }, [isPlaying, sleepTimerMinutes]);

  const handleTogglePlay = () => {
    const engine = engineRef.current!;
    if (isPlaying) {
      engine.stop();
      setIsPlaying(false);
      setIsFadingOut(false);
    } else {
      engine.start(profileId, volume, cutoffHz, gentleModulation);
      setIsPlaying(true);
      setIsFadingOut(false);
      setRemainingSeconds(sleepTimerMinutes * 60);
    }
  };

  const handleSelectProfile = (id: NoiseProfileId) => {
    setProfileId(id);
    engineRef.current?.setProfile(id, volume, cutoffHz, gentleModulation);
  };

  const handleVolumeChange = (v: number) => {
    setVolume(v);
    engineRef.current?.setVolume(v);
  };

  const handleCutoffChange = (hz: number) => {
    setCutoffHz(hz);
    engineRef.current?.setCutoffHz(hz);
  };

  const handleToggleModulation = (val: boolean) => {
    setGentleModulation(val);
    engineRef.current?.setGentleModulation(val);
  };

  const handleSelectTimer = (minutes: number) => {
    setSleepTimerMinutes(minutes);
    setIsFadingOut(false);
    setRemainingSeconds(minutes * 60);
    if (isPlaying) {
      engineRef.current?.setTimerFade(1.0);
    }
  };

  const handleLoadPreset = (preset: SoundPreset) => {
    setProfileId(preset.profileId);
    setVolume(preset.volume);
    setCutoffHz(preset.cutoffHz);
    setGentleModulation(preset.gentleModulation);
    setSleepTimerMinutes(preset.sleepTimerMinutes);
    setRemainingSeconds(preset.sleepTimerMinutes * 60);
    setIsFadingOut(false);
    if (isPlaying) {
      engineRef.current?.setProfile(
        preset.profileId,
        preset.volume,
        preset.cutoffHz,
        preset.gentleModulation
      );
    }
    notify(`Preset "${preset.name}" aplicado`);
  };

  const handleSavePreset = (slotIndex: number, name: string) => {
    const cleanName = name.trim() || `Favorito ${slotIndex + 1}`;
    setPresets((prev) =>
      prev.map((p) =>
        p.slotIndex === slotIndex
          ? {
              slotIndex,
              name: cleanName,
              profileId,
              volume,
              cutoffHz,
              gentleModulation,
              sleepTimerMinutes
            }
          : p
      )
    );
    notify(`Salvo em "${cleanName}"`);
  };

  const handleAddDiaryEntry = (entry: Omit<DiaryEntry, 'id' | 'timestamp'>) => {
    const newItem: DiaryEntry = {
      id: `${Date.now()}-${Math.random().toString(36).slice(2, 7)}`,
      timestamp: Date.now(),
      ...entry
    };
    setDiaryEntries((prev) => [newItem, ...prev]);
    notify('Registro salvo neste aparelho');
  };

  const handleDeleteDiaryEntry = (id: string) => {
    setDiaryEntries((prev) => prev.filter((e) => e.id !== id));
    notify('Registro removido');
  };

  const handleInstallPwa = async () => {
    if (!installPrompt) return;
    await installPrompt.prompt();
    await installPrompt.userChoice;
    setInstallPrompt(null);
  };

  return (
    <div className="min-h-screen bg-night-base text-[#EDF4F6] flex flex-col">
      {/* Persistent Top Bar */}
      <header className="sticky top-0 z-30 border-b border-night-subtle bg-night-base/90 backdrop-blur-md">
        <div className="mx-auto flex max-w-lg items-center justify-between gap-2 px-4 py-2.5">
          <div className="flex items-center gap-2.5 min-w-0">
            <div className="flex h-9 w-9 shrink-0 items-center justify-center rounded-xl bg-tealcalm-container text-tealcalm">
              <AudioWaveform className="h-5 w-5" />
            </div>
            <div className="min-w-0">
              <h1 className="font-display text-sm font-semibold leading-tight truncate">Calma Som</h1>
              <p className={`text-[11px] truncate ${isPlaying ? 'text-tealcalm' : 'text-[#9EB0BE]'}`}>
                {isPlaying ? 'Terapia sonora ativa' : 'Apoio ao manejo do zumbido'}
              </p>
            </div>
          </div>

          <div className="flex items-center gap-1.5">
            {installPrompt && (
              <button
                type="button"
                onClick={() => void handleInstallPwa()}
                className="flex h-10 items-center gap-1 rounded-full border border-tealcalm/40 bg-tealcalm-container px-3 text-xs font-medium text-tealcalm"
              >
                <Download className="h-3.5 w-3.5" />
                <span className="hidden sm:inline">Instalar</span>
              </button>
            )}
            <button
              type="button"
              onClick={() => setRedFlagsOpen(true)}
              className="flex h-10 items-center gap-1.5 rounded-full border border-coralalert/45 bg-coralalert-container px-3 text-xs font-semibold text-coralalert hover:brightness-110 transition"
            >
              <AlertTriangle className="h-3.5 w-3.5" />
              <span>Alerta</span>
            </button>
          </div>
        </div>
      </header>

      {/* Main Content */}
      <main className="mx-auto w-full max-w-lg flex-1 px-4 pt-4 pb-28">
        {activeTab === 'sound' && (
          <SoundTab
            isPlaying={isPlaying}
            profileId={profileId}
            volume={volume}
            cutoffHz={cutoffHz}
            gentleModulation={gentleModulation}
            sleepTimerMinutes={sleepTimerMinutes}
            remainingSeconds={remainingSeconds}
            isFadingOut={isFadingOut}
            presets={presets}
            onTogglePlay={handleTogglePlay}
            onSelectProfile={handleSelectProfile}
            onVolumeChange={handleVolumeChange}
            onCutoffChange={handleCutoffChange}
            onToggleModulation={handleToggleModulation}
            onSelectTimer={handleSelectTimer}
            onLoadPreset={handleLoadPreset}
            onSavePreset={handleSavePreset}
          />
        )}
        {activeTab === 'cbt' && <CbtTab />}
        {activeTab === 'diary' && (
          <DiaryTab
            entries={diaryEntries}
            onAddEntry={handleAddDiaryEntry}
            onDeleteEntry={handleDeleteDiaryEntry}
            onNotify={notify}
          />
        )}
        {activeTab === 'guide' && (
          <GuideTab
            checkedFlags={checkedFlags}
            onToggleFlag={(id) =>
              setCheckedFlags((prev) =>
                prev.includes(id) ? prev.filter((x) => x !== id) : [...prev, id]
              )
            }
            onOpenRedFlags={() => setRedFlagsOpen(true)}
          />
        )}
      </main>

      {/* Snackbar Toast */}
      {toast && (
        <div className="fixed bottom-24 left-1/2 z-40 -translate-x-1/2 rounded-full border border-night-outline bg-night-highest px-4 py-2 text-xs font-medium text-[#EDF4F6] shadow-xl">
          {toast}
        </div>
      )}

      {/* Material 3 Bottom Navigation Bar */}
      <nav
        aria-label="Navegação principal"
        className="fixed bottom-0 left-0 right-0 z-30 border-t border-night-subtle bg-night-surface/95 backdrop-blur-md pb-[env(safe-area-inset-bottom)]"
      >
        <div className="mx-auto grid max-w-lg grid-cols-4 px-2 py-1.5">
          {[
            { id: 'sound' as const, label: 'Som', icon: AudioWaveform },
            { id: 'cbt' as const, label: 'TCC', icon: Brain },
            { id: 'diary' as const, label: 'Diário', icon: MenuSquare },
            { id: 'guide' as const, label: 'Guia', icon: BookOpen }
          ].map((item) => {
            const Icon = item.icon;
            const active = activeTab === item.id;
            return (
              <button
                key={item.id}
                type="button"
                onClick={() => setActiveTab(item.id)}
                className="flex flex-col items-center justify-center gap-1 py-1.5 min-h-[56px]"
              >
                <span
                  className={`flex h-8 w-14 items-center justify-center rounded-full transition ${
                    active ? 'bg-tealcalm-container text-tealcalm' : 'text-[#9EB0BE]'
                  }`}
                >
                  <Icon className="h-5 w-5" />
                </span>
                <span className={`text-[11px] font-medium ${active ? 'text-tealcalm' : 'text-[#9EB0BE]'}`}>
                  {item.label}
                </span>
              </button>
            );
          })}
        </div>
      </nav>

      <RedFlagsModal open={redFlagsOpen} onClose={() => setRedFlagsOpen(false)} />
    </div>
  );
}
