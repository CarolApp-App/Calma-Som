import { useEffect, useState } from 'react';
import {
  ArrowLeft,
  ArrowRight,
  Brain,
  CheckCircle2,
  Ear,
  Pause,
  Play,
  RotateCcw,
  Sparkles,
  Wind
} from 'lucide-react';
import { COGNITIVE_CARDS, DEFOCUS_STEPS } from '../data/clinicalContent';

type CbtSection = 'breathing' | 'cognitive' | 'defocus';
type BreathProtocol = '4-7-8' | 'box';
type BreathPhase = { label: string; seconds: number; scale: number; color: string };

const getSequence = (protocol: BreathProtocol): BreathPhase[] =>
  protocol === '4-7-8'
    ? [
        { label: 'Inspire', seconds: 4, scale: 1.0, color: '#5ED0C7' },
        { label: 'Segure', seconds: 7, scale: 1.0, color: '#9AB3E8' },
        { label: 'Expire', seconds: 8, scale: 0.56, color: '#7D99D6' }
      ]
    : [
        { label: 'Inspire', seconds: 4, scale: 1.0, color: '#5ED0C7' },
        { label: 'Segure', seconds: 4, scale: 1.0, color: '#9AB3E8' },
        { label: 'Expire', seconds: 4, scale: 0.56, color: '#7D99D6' },
        { label: 'Pausa', seconds: 4, scale: 0.56, color: '#5ED0C7' }
      ];

export function CbtTab() {
  const [section, setSection] = useState<CbtSection>('breathing');

  return (
    <div className="space-y-4">
      <div className="relative overflow-hidden rounded-3xl border border-night-subtle bg-night-elevated p-5">
        <img
          src="/calm-hero.jpg"
          alt=""
          className="pointer-events-none absolute inset-0 h-full w-full object-cover opacity-35"
        />
        <div className="pointer-events-none absolute inset-0 bg-gradient-to-b from-night-base/30 to-night-base/90" />
        <div className="relative z-10">
          <h2 className="font-display text-xl font-semibold text-[#EDF4F6]">TCC &amp; Habituação</h2>
          <p className="mt-1 text-xs text-lavender">Intervenção de maior evidência clínica (AAO-HNS / NICE)</p>
        </div>
      </div>

      <div className="grid grid-cols-3 gap-2">
        {[
          { id: 'breathing' as const, label: 'Respiração', icon: Wind },
          { id: 'cognitive' as const, label: 'Pensamentos', icon: Brain },
          { id: 'defocus' as const, label: 'Desfocalizar', icon: Ear }
        ].map((item) => {
          const Icon = item.icon;
          const active = section === item.id;
          return (
            <button
              key={item.id}
              type="button"
              onClick={() => setSection(item.id)}
              className={`flex flex-col items-center justify-center rounded-2xl border py-3 px-2 transition min-h-[68px] ${
                active
                  ? 'border-lavender bg-lavender-container text-lavender'
                  : 'border-night-subtle bg-night-elevated text-[#9EB0BE] hover:text-white'
              }`}
            >
              <Icon className="h-5 w-5" />
              <span className="mt-1 text-xs font-medium">{item.label}</span>
            </button>
          );
        })}
      </div>

      {section === 'breathing' && <BreathingExercise />}
      {section === 'cognitive' && <CognitiveSection />}
      {section === 'defocus' && <DefocusExercise />}
    </div>
  );
}

function BreathingExercise() {
  const [protocol, setProtocol] = useState<BreathProtocol>('4-7-8');
  const [running, setRunning] = useState(false);
  const [stepIdx, setStepIdx] = useState(0);
  const [remaining, setRemaining] = useState(4);
  const [cycles, setCycles] = useState(0);

  const sequence = getSequence(protocol);
  const currentPhase = sequence[stepIdx] ?? sequence[0];

  useEffect(() => {
    if (!running) return;
    const id = window.setInterval(() => {
      setRemaining((prev) => {
        if (prev > 1) return prev - 1;
        const nextIdx = (stepIdx + 1) % sequence.length;
        if (nextIdx === 0) setCycles((c) => c + 1);
        setStepIdx(nextIdx);
        return sequence[nextIdx].seconds;
      });
    }, 1000);
    return () => window.clearInterval(id);
  }, [running, stepIdx, sequence]);

  const changeProtocol = (p: BreathProtocol) => {
    setProtocol(p);
    setRunning(false);
    setStepIdx(0);
    setCycles(0);
    setRemaining(4);
  };

  return (
    <div className="rounded-3xl border border-night-subtle bg-night-elevated p-5 flex flex-col items-center space-y-4">
      <div className="flex gap-2">
        <button
          type="button"
          onClick={() => changeProtocol('4-7-8')}
          className={`h-11 rounded-xl border px-4 text-xs font-semibold transition ${
            protocol === '4-7-8'
              ? 'border-lavender bg-lavender-container text-lavender'
              : 'border-night-outline bg-night-surface text-[#9EB0BE]'
          }`}
        >
          4-7-8
        </button>
        <button
          type="button"
          onClick={() => changeProtocol('box')}
          className={`h-11 rounded-xl border px-4 text-xs font-semibold transition ${
            protocol === 'box'
              ? 'border-lavender bg-lavender-container text-lavender'
              : 'border-night-outline bg-night-surface text-[#9EB0BE]'
          }`}
        >
          Box Breathing
        </button>
      </div>

      <p className="text-center text-xs text-[#9EB0BE]">
        {protocol === '4-7-8'
          ? 'Desaceleração profunda para noite e ansiedade'
          : 'Ritmo 4-4-4-4 para equilíbrio autonômico e foco'}
      </p>

      <div className="relative flex h-52 w-52 items-center justify-center">
        <div
          className="absolute inset-0 rounded-full transition-transform ease-in-out"
          style={{
            backgroundColor: `${currentPhase.color}22`,
            transform: `scale(${running ? currentPhase.scale : 0.72})`,
            transitionDuration: `${running ? currentPhase.seconds * 900 : 400}ms`
          }}
        />
        <div
          className="absolute inset-6 rounded-full border-2 transition-transform ease-in-out"
          style={{
            backgroundColor: `${currentPhase.color}30`,
            borderColor: `${currentPhase.color}B0`,
            transform: `scale(${running ? currentPhase.scale : 0.72})`,
            transitionDuration: `${running ? currentPhase.seconds * 900 : 400}ms`
          }}
        />
        <div className="relative z-10 text-center">
          <p className="font-display text-lg font-semibold text-[#EDF4F6]">
            {running ? currentPhase.label : 'Pronto'}
          </p>
          <p className="font-display text-3xl font-semibold" style={{ color: currentPhase.color }}>
            {running ? `${remaining}s` : protocol === '4-7-8' ? '4-7-8' : '4-4-4-4'}
          </p>
        </div>
      </div>

      <div className="flex items-center gap-3">
        <button
          type="button"
          onClick={() => setRunning((r) => !r)}
          className="flex h-12 items-center gap-2 rounded-2xl bg-lavender px-6 text-sm font-display font-semibold text-[#0D1B33] hover:opacity-95"
        >
          {running ? <Pause className="h-4 w-4" /> : <Play className="h-4 w-4" />}
          <span>{running ? 'Pausar' : 'Iniciar respiração'}</span>
        </button>
        <button
          type="button"
          aria-label="Reiniciar ciclo"
          onClick={() => changeProtocol(protocol)}
          className="flex h-12 w-12 items-center justify-center rounded-2xl border border-night-outline bg-night-surface text-[#9EB0BE] hover:text-white"
        >
          <RotateCcw className="h-4 w-4" />
        </button>
      </div>

      <p className="text-xs text-[#9EB0BE]">Ciclos concluídos nesta sessão: {cycles}</p>
      <p className="text-center text-xs leading-relaxed text-[#9EB0BE]">
        A respiração lenta reduz a ativação do sistema nervoso simpático, diminuindo o estresse que amplifica a percepção do zumbido.
      </p>
    </div>
  );
}

function CognitiveSection() {
  const [index, setIndex] = useState(0);
  const [revealed, setRevealed] = useState(false);
  const [readIds, setReadIds] = useState<number[]>([]);
  const card = COGNITIVE_CARDS[index];

  const handleReveal = () => {
    setRevealed((r) => {
      const next = !r;
      if (next && !readIds.includes(card.id)) {
        setReadIds((prev) => [...prev, card.id]);
      }
      return next;
    });
  };

  return (
    <div className="rounded-3xl border border-night-subtle bg-night-elevated p-5 space-y-4">
      <div className="flex items-center justify-between">
        <span className="rounded-xl bg-amberwarn-container px-2.5 py-1 text-xs font-medium text-amberwarn">
          {card.distortionLabel}
        </span>
        <span className="font-mono text-xs text-[#9EB0BE]">
          {index + 1} / {COGNITIVE_CARDS.length}
        </span>
      </div>

      <div>
        <p className="text-xs text-[#9EB0BE]">Pensamento automático comum:</p>
        <h3 className="mt-1 font-display text-lg font-semibold leading-snug text-[#EDF4F6]">
          {card.automaticThought}
        </h3>
      </div>

      {revealed && (
        <div className="space-y-2.5">
          <div className="rounded-2xl border border-tealcalm/40 bg-tealcalm-container/70 p-4">
            <div className="flex items-center gap-1.5 text-xs font-semibold text-tealcalm">
              <Sparkles className="h-3.5 w-3.5" />
              <span>Perspectiva de habituação</span>
            </div>
            <p className="mt-1.5 text-sm leading-relaxed text-[#EDF4F6]">{card.clinicalReframe}</p>
          </div>
          <p className="text-xs leading-relaxed text-[#9EB0BE]">
            <strong>Por que funciona:</strong> {card.neuroplasticityNote}
          </p>
        </div>
      )}

      <button
        type="button"
        onClick={handleReveal}
        className="h-12 w-full rounded-2xl bg-tealcalm text-sm font-display font-semibold text-[#042022] hover:opacity-95"
      >
        {revealed ? 'Ocultar resposta alternativa' : 'Ver alternativa baseada em evidência'}
      </button>

      <div className="flex items-center justify-between">
        <button
          type="button"
          onClick={() => {
            setIndex((i) => (i === 0 ? COGNITIVE_CARDS.length - 1 : i - 1));
            setRevealed(false);
          }}
          className="flex h-11 items-center gap-1.5 rounded-xl border border-night-outline px-3.5 text-xs font-medium text-[#EDF4F6]"
        >
          <ArrowLeft className="h-4 w-4" />
          <span>Anterior</span>
        </button>

        {readIds.includes(card.id) && (
          <span className="flex items-center gap-1 text-xs text-tealcalm">
            <CheckCircle2 className="h-4 w-4" />
            Lido
          </span>
        )}

        <button
          type="button"
          onClick={() => {
            setIndex((i) => (i + 1) % COGNITIVE_CARDS.length);
            setRevealed(false);
          }}
          className="flex h-11 items-center gap-1.5 rounded-xl border border-night-outline px-3.5 text-xs font-medium text-[#EDF4F6]"
        >
          <span>Próximo</span>
          <ArrowRight className="h-4 w-4" />
        </button>
      </div>
    </div>
  );
}

function DefocusExercise() {
  const totalSec = DEFOCUS_STEPS.reduce((a, s) => a + s.durationSec, 0);
  const [running, setRunning] = useState(false);
  const [elapsed, setElapsed] = useState(0);
  const completed = elapsed >= totalSec;

  useEffect(() => {
    if (!running || completed) return;
    const id = window.setInterval(() => {
      setElapsed((prev) => {
        if (prev + 1 >= totalSec) {
          setRunning(false);
          return totalSec;
        }
        return prev + 1;
      });
    }, 1000);
    return () => window.clearInterval(id);
  }, [running, completed, totalSec]);

  let acc = 0;
  let stepIdx = DEFOCUS_STEPS.length - 1;
  for (let i = 0; i < DEFOCUS_STEPS.length; i++) {
    acc += DEFOCUS_STEPS[i].durationSec;
    if (elapsed < acc) {
      stepIdx = i;
      break;
    }
  }
  const activeStep = DEFOCUS_STEPS[stepIdx];
  const remaining = Math.max(0, totalSec - elapsed);
  const pct = Math.min(100, (elapsed / totalSec) * 100);

  return (
    <div className="rounded-3xl border border-night-subtle bg-night-elevated p-5 flex flex-col items-center space-y-4">
      <h3 className="text-center font-display text-base font-semibold text-[#EDF4F6]">
        Treino de Desfocalização Auditiva (2 min)
      </h3>

      <div className="relative flex h-36 w-36 items-center justify-center">
        <svg viewBox="0 0 120 120" className="h-full w-full -rotate-90">
          <circle cx="60" cy="60" r="52" stroke="#1C2936" strokeWidth="8" fill="none" />
          <circle
            cx="60"
            cy="60"
            r="52"
            stroke="#5ED0C7"
            strokeWidth="8"
            strokeLinecap="round"
            fill="none"
            strokeDasharray={`${2 * Math.PI * 52}`}
            strokeDashoffset={`${2 * Math.PI * 52 * (1 - pct / 100)}`}
            className="transition-all duration-300"
          />
        </svg>
        <div className="absolute text-center">
          <p className="font-display text-2xl font-semibold text-[#EDF4F6]">
            {String(Math.floor(remaining / 60)).padStart(2, '0')}:{String(remaining % 60).padStart(2, '0')}
          </p>
          <p className="font-mono text-[11px] text-tealcalm">
            {completed ? 'Concluído!' : `Etapa ${stepIdx + 1}/${DEFOCUS_STEPS.length}`}
          </p>
        </div>
      </div>

      <div className="w-full rounded-2xl border border-night-subtle bg-night-surface p-4">
        <p className="font-display text-sm font-semibold text-tealcalm">
          {completed ? 'Excelente prática' : activeStep.title}
        </p>
        <p className="mt-1.5 text-sm leading-relaxed text-[#EDF4F6]">
          {completed
            ? 'Você treinou seu cérebro a alternar o foco atencional de forma flexível. Pequenas práticas diárias fortalecem a habituação auditiva.'
            : activeStep.prompt}
        </p>
      </div>

      <div className="flex items-center gap-3">
        <button
          type="button"
          onClick={() => {
            if (completed) {
              setElapsed(0);
              setRunning(true);
            } else {
              setRunning((r) => !r);
            }
          }}
          className="flex h-12 items-center gap-2 rounded-2xl bg-tealcalm px-6 text-sm font-display font-semibold text-[#042022]"
        >
          {running ? <Pause className="h-4 w-4" /> : <Play className="h-4 w-4" />}
          <span>{running ? 'Pausar' : completed ? 'Repetir exercício' : elapsed > 0 ? 'Continuar' : 'Iniciar 2 minutos'}</span>
        </button>
        <button
          type="button"
          aria-label="Reiniciar treino"
          onClick={() => {
            setRunning(false);
            setElapsed(0);
          }}
          className="flex h-12 w-12 items-center justify-center rounded-2xl border border-night-outline bg-night-surface text-[#9EB0BE]"
        >
          <RotateCcw className="h-4 w-4" />
        </button>
      </div>
    </div>
  );
}
