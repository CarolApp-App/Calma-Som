import { useState } from 'react';
import { BarChart3, FileDown, FileText, Plus, Share2, Star, Trash2 } from 'lucide-react';
import { DiaryEntry, TRIGGER_TAGS } from '../data/clinicalContent';
import { downloadTextReport, printPdfReport } from '../utils/exportReport';

interface DiaryTabProps {
  entries: DiaryEntry[];
  onAddEntry: (entry: Omit<DiaryEntry, 'id' | 'timestamp'>) => void;
  onDeleteEntry: (id: string) => void;
  onNotify: (msg: string) => void;
}

const scoreColor = (score: number) =>
  score <= 3 ? '#63D0A1' : score <= 6 ? '#EBB562' : '#F27D72';

const scoreLabel = (score: number) =>
  score <= 2 ? 'Leve' : score <= 5 ? 'Moderado' : score <= 7 ? 'Incômodo alto' : 'Muito intenso';

export function DiaryTab({ entries, onAddEntry, onDeleteEntry, onNotify }: DiaryTabProps) {
  const [annoyance, setAnnoyance] = useState(4);
  const [sleep, setSleep] = useState(3);
  const [triggers, setTriggers] = useState<string[]>([]);
  const [note, setNote] = useState('');

  const toggleTrigger = (tag: string) => {
    setTriggers((prev) => (prev.includes(tag) ? prev.filter((t) => t !== tag) : [...prev, tag]));
  };

  const handleSave = () => {
    onAddEntry({ annoyanceScore: annoyance, sleepQuality: sleep, triggers, note: note.trim() });
    setTriggers([]);
    setNote('');
  };

  const last7 = entries.slice(0, 7).reverse();
  const avg7 =
    last7.length > 0
      ? (last7.reduce((a, e) => a + e.annoyanceScore, 0) / last7.length).toFixed(1).replace('.', ',')
      : null;

  return (
    <div className="space-y-4">
      <div>
        <h2 className="font-display text-xl font-semibold text-[#EDF4F6]">Diário do Zumbido</h2>
        <p className="text-xs text-[#9EB0BE]">
          Registro rápido em menos de 20 segundos · Salvo apenas neste navegador (localStorage)
        </p>
      </div>

      {/* Quick Log Card */}
      <section className="rounded-3xl border border-night-subtle bg-night-elevated p-4 space-y-4">
        <div className="flex items-center justify-between">
          <span className="font-display text-sm font-semibold">Nível de incômodo hoje</span>
          <span
            className="rounded-xl px-2.5 py-1 text-xs font-semibold"
            style={{ backgroundColor: `${scoreColor(annoyance)}25`, color: scoreColor(annoyance) }}
          >
            {annoyance}/10 · {scoreLabel(annoyance)}
          </span>
        </div>

        <input
          type="range"
          min={0}
          max={10}
          step={1}
          value={annoyance}
          onChange={(e) => setAnnoyance(Number(e.target.value))}
          aria-label="Nível de incômodo de 0 a 10"
          className="calma-slider"
          style={{ '--slider-accent': scoreColor(annoyance) } as React.CSSProperties}
        />

        <div>
          <p className="font-display text-sm font-semibold mb-1.5">Qualidade do sono</p>
          <div className="flex items-center gap-1">
            {[1, 2, 3, 4, 5].map((star) => (
              <button
                key={star}
                type="button"
                onClick={() => setSleep(star)}
                aria-label={`Qualidade do sono ${star} de 5`}
                className="flex h-12 w-12 items-center justify-center rounded-xl hover:bg-night-highest transition"
              >
                <Star
                  className={`h-7 w-7 ${
                    star <= sleep ? 'fill-amberwarn text-amberwarn' : 'text-[#6D8191]'
                  }`}
                />
              </button>
            ))}
            <span className="ml-2 font-mono text-xs text-[#9EB0BE]">{sleep} / 5</span>
          </div>
        </div>

        <div>
          <p className="font-display text-sm font-semibold mb-2">Possíveis moduladores do dia</p>
          <div className="flex flex-wrap gap-2">
            {TRIGGER_TAGS.map((tag) => {
              const selected = triggers.includes(tag);
              return (
                <button
                  key={tag}
                  type="button"
                  onClick={() => toggleTrigger(tag)}
                  className={`min-h-[40px] rounded-xl border px-3 py-1.5 text-xs font-medium transition ${
                    selected
                      ? 'border-tealcalm bg-tealcalm-container text-tealcalm'
                      : 'border-night-outline bg-night-surface text-[#9EB0BE] hover:text-white'
                  }`}
                >
                  {tag}
                </button>
              );
            })}
          </div>
        </div>

        <textarea
          rows={2}
          maxLength={160}
          value={note}
          onChange={(e) => setNote(e.target.value)}
          placeholder="Observação rápida (opcional)"
          className="w-full rounded-xl border border-night-outline bg-night-base px-3 py-2.5 text-sm text-[#EDF4F6] placeholder-[#6D8191] focus:border-tealcalm focus:outline-none"
        />

        <button
          type="button"
          onClick={handleSave}
          className="flex h-12 w-full items-center justify-center gap-2 rounded-2xl bg-tealcalm font-display text-sm font-semibold text-[#042022] hover:opacity-95 active:scale-[0.99] transition"
        >
          <Plus className="h-4 w-4" />
          <span>Registrar dia</span>
        </button>
      </section>

      {/* 7-day SVG Chart */}
      <section className="rounded-3xl border border-night-subtle bg-night-elevated p-4 space-y-3">
        <div className="flex items-center justify-between">
          <div className="flex items-center gap-2 font-display text-sm font-semibold">
            <BarChart3 className="h-4 w-4 text-tealcalm" />
            <span>Evolução (últimos 7 dias)</span>
          </div>
          {avg7 && <span className="font-mono text-xs text-tealcalm">Média {avg7}</span>}
        </div>

        {last7.length === 0 ? (
          <div className="py-6 text-center">
            <p className="font-display text-sm font-semibold text-[#EDF4F6]">Nenhum registro ainda</p>
            <p className="mt-1 text-xs text-[#9EB0BE] leading-relaxed">
              Faça seu primeiro registro rápido acima para acompanhar sua evolução dos últimos 7 dias e levar dados objetivos ao seu otorrinolaringologista.
            </p>
          </div>
        ) : (
          <TrendSvgChart entries={last7} />
        )}
      </section>

      {/* Export for ENT */}
      <section className="rounded-3xl border border-night-subtle bg-night-elevated p-4 space-y-3">
        <div className="flex items-center gap-2 font-display text-sm font-semibold">
          <Share2 className="h-4 w-4 text-tealcalm" />
          <span>Levar ao Otorrinolaringologista</span>
        </div>
        <p className="text-xs text-[#9EB0BE]">
          Exporte um resumo objetivo com médias e moduladores mais frequentes para apoiar sua consulta.
        </p>
        <div className="grid grid-cols-2 gap-2.5">
          <button
            type="button"
            onClick={() => {
              if (entries.length === 0) onNotify('Adicione pelo menos um registro antes de exportar.');
              else {
                downloadTextReport(entries);
                onNotify('Relatório em texto baixado.');
              }
            }}
            className="flex h-12 items-center justify-center gap-2 rounded-xl border border-night-outline bg-night-surface text-xs font-semibold text-[#EDF4F6] hover:bg-night-highest"
          >
            <FileText className="h-4 w-4 text-tealcalm" />
            <span>Exportar texto</span>
          </button>
          <button
            type="button"
            onClick={() => {
              if (entries.length === 0) onNotify('Adicione pelo menos um registro antes de exportar.');
              else printPdfReport(entries);
            }}
            className="flex h-12 items-center justify-center gap-2 rounded-xl bg-tealcalm text-xs font-semibold text-[#042022] hover:opacity-95"
          >
            <FileDown className="h-4 w-4" />
            <span>Imprimir / PDF</span>
          </button>
        </div>
      </section>

      {/* History */}
      {entries.length > 0 && (
        <section className="space-y-2.5">
          <h3 className="font-display text-sm font-semibold text-[#EDF4F6]">
            Registros salvos ({entries.length})
          </h3>
          {entries.map((entry) => {
            const c = scoreColor(entry.annoyanceScore);
            return (
              <div
                key={entry.id}
                className="flex items-start gap-3 rounded-2xl border border-night-subtle bg-night-elevated pl-3.5 pr-1 py-3"
              >
                <div
                  className="flex h-11 w-11 shrink-0 items-center justify-center rounded-full font-display text-sm font-bold"
                  style={{ backgroundColor: `${c}24`, color: c }}
                >
                  {entry.annoyanceScore}
                </div>
                <div className="flex-1 min-w-0 space-y-0.5">
                  <p className="font-mono text-[11px] text-[#9EB0BE]">
                    {new Date(entry.timestamp).toLocaleString('pt-BR', {
                      day: '2-digit',
                      month: '2-digit',
                      year: 'numeric',
                      hour: '2-digit',
                      minute: '2-digit'
                    })}
                  </p>
                  <p className="text-xs text-[#EDF4F6]">Sono: {entry.sleepQuality}/5 estrelas</p>
                  {entry.triggers.length > 0 && (
                    <p className="text-xs text-tealcalm">{entry.triggers.join(' · ')}</p>
                  )}
                  {entry.note && <p className="text-xs text-[#9EB0BE]">{entry.note}</p>}
                </div>
                <button
                  type="button"
                  onClick={() => onDeleteEntry(entry.id)}
                  aria-label="Remover registro"
                  className="flex h-12 w-12 shrink-0 items-center justify-center rounded-xl text-[#9EB0BE] hover:bg-night-highest hover:text-coralalert"
                >
                  <Trash2 className="h-4 w-4" />
                </button>
              </div>
            );
          })}
        </section>
      )}
    </div>
  );
}

function TrendSvgChart({ entries }: { entries: DiaryEntry[] }) {
  const width = 320;
  const height = 128;
  const padX = 24;
  const padY = 14;
  const innerW = width - padX * 2;
  const innerH = height - padY * 2;

  const pts = entries.map((e, idx) => {
    const x = entries.length === 1 ? width / 2 : padX + (idx / (entries.length - 1)) * innerW;
    const y = padY + innerH - (e.annoyanceScore / 10) * innerH;
    return { x, y, entry: e };
  });

  const lineD = pts.map((p, i) => `${i === 0 ? 'M' : 'L'} ${p.x.toFixed(1)} ${p.y.toFixed(1)}`).join(' ');
  const fillD =
    pts.length >= 2
      ? `${lineD} L ${pts[pts.length - 1].x} ${padY + innerH} L ${pts[0].x} ${padY + innerH} Z`
      : '';

  return (
    <div className="w-full">
      <svg viewBox={`0 0 ${width} ${height + 18}`} className="w-full h-auto overflow-visible">
        <defs>
          <linearGradient id="trendGrad" x1="0" y1="0" x2="0" y2="1">
            <stop offset="0%" stopColor="#5ED0C7" stopOpacity="0.32" />
            <stop offset="100%" stopColor="#5ED0C7" stopOpacity="0" />
          </linearGradient>
        </defs>
        {[0, 5, 10].map((v) => {
          const y = padY + innerH - (v / 10) * innerH;
          return (
            <g key={v}>
              <line x1={padX} y1={y} x2={width - padX} y2={y} stroke="#1C2936" strokeWidth="1" />
              <text x={padX - 6} y={y + 3} textAnchor="end" fill="#6D8191" fontSize="9" fontFamily="JetBrains Mono">
                {v}
              </text>
            </g>
          );
        })}
        {fillD && <path d={fillD} fill="url(#trendGrad)" />}
        {pts.length >= 2 && (
          <path d={lineD} fill="none" stroke="#5ED0C7" strokeWidth="2.5" strokeLinecap="round" strokeLinejoin="round" />
        )}
        {pts.map((p) => (
          <g key={p.entry.id}>
            <circle cx={p.x} cy={p.y} r="5" fill="#182330" stroke="#5ED0C7" strokeWidth="2.5" />
            <text
              x={p.x}
              y={height + 12}
              textAnchor="middle"
              fill="#6D8191"
              fontSize="9"
              fontFamily="JetBrains Mono"
            >
              {new Date(p.entry.timestamp).toLocaleDateString('pt-BR', { day: '2-digit', month: '2-digit' })}
            </text>
          </g>
        ))}
      </svg>
    </div>
  );
}
