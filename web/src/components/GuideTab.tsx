import { useState } from 'react';
import {
  AlertTriangle,
  Brain,
  ChevronDown,
  ChevronUp,
  EarOff,
  Info,
  Scale,
  Shield
} from 'lucide-react';
import { CLINICAL_DISCLAIMER, RED_FLAGS, WHO_NOISE_TABLE } from '../data/clinicalContent';

interface GuideTabProps {
  checkedFlags: number[];
  onToggleFlag: (id: number) => void;
  onOpenRedFlags: () => void;
}

export function GuideTab({ checkedFlags, onToggleFlag, onOpenRedFlags }: GuideTabProps) {
  const [openHabituation, setOpenHabituation] = useState(true);
  const [openMixing, setOpenMixing] = useState(true);
  const [openWho, setOpenWho] = useState(true);

  return (
    <div className="space-y-4">
      <div className="relative h-40 overflow-hidden rounded-3xl border border-night-subtle bg-night-elevated">
        <img
          src="/guide-hero.jpg"
          alt="Ilustração representando habituação auditiva"
          className="h-full w-full object-cover opacity-65"
        />
        <div className="absolute inset-0 bg-gradient-to-t from-night-base/95 via-night-base/40 to-transparent" />
        <div className="absolute bottom-4 left-4 right-4">
          <h2 className="font-display text-xl font-semibold text-[#EDF4F6]">Guia Clínico</h2>
          <p className="text-xs text-tealcalm">Educação em saúde auditiva e proteção contra ruído</p>
        </div>
      </div>

      <div className="flex gap-3 rounded-2xl border border-night-subtle bg-night-elevated p-3.5">
        <Info className="h-4 w-4 shrink-0 text-tealcalm mt-0.5" />
        <p className="text-xs leading-relaxed text-[#9EB0BE]">{CLINICAL_DISCLAIMER}</p>
      </div>

      <AccordionCard
        title="Como funciona a habituação auditiva"
        icon={<Brain className="h-4 w-4 text-tealcalm" />}
        open={openHabituation}
        onToggle={() => setOpenHabituation((v) => !v)}
      >
        <p className="text-xs leading-relaxed text-[#EDF4F6]">
          O cérebro possui filtros automáticos que decidem quais sons merecem atenção — como você deixar de notar o barulho de uma geladeira ou o toque da roupa na pele. Esse processo chama-se habituação.
        </p>
        <p className="text-xs leading-relaxed text-[#9EB0BE]">
          Quando o zumbido é interpretado como sinal de perigo, o sistema límbico mantém o foco fixado nele. A combinação de terapia sonora suave, sono cuidado, redução de estresse e TCC ajuda o cérebro a reclassificá-lo como som neutro de fundo.
        </p>
      </AccordionCard>

      <AccordionCard
        title="Ponto de Mistura vs. Mascaramento Total"
        icon={<Scale className="h-4 w-4 text-tealcalm" />}
        open={openMixing}
        onToggle={() => setOpenMixing((v) => !v)}
      >
        <div className="rounded-xl border border-safezone/35 bg-night-surface p-3 space-y-1">
          <div className="flex items-center justify-between gap-2">
            <span className="text-xs font-semibold text-[#EDF4F6]">Ponto de Mistura (Recomendado)</span>
            <span className="rounded-md bg-safezone/15 px-2 py-0.5 font-mono text-[10px] text-safezone">
              Favorece habituação
            </span>
          </div>
          <p className="text-xs leading-relaxed text-[#9EB0BE]">
            O som externo fica logo abaixo do zumbido, reduzindo o contraste com o silêncio. Você ainda percebe suavemente o zumbido e ouve vozes humanas normalmente.
          </p>
        </div>
        <div className="rounded-xl border border-amberwarn/35 bg-night-surface p-3 space-y-1">
          <div className="flex items-center justify-between gap-2">
            <span className="text-xs font-semibold text-[#EDF4F6]">Mascaramento Total (Cuidado)</span>
            <span className="rounded-md bg-amberwarn/15 px-2 py-0.5 font-mono text-[10px] text-amberwarn">
              Evitar uso alto
            </span>
          </div>
          <p className="text-xs leading-relaxed text-[#9EB0BE]">
            Cobrir completamente o zumbido exige volumes maiores, podendo causar fadiga auditiva e dificultar a habituação natural do cérebro.
          </p>
        </div>
      </AccordionCard>

      <AccordionCard
        title="Tabela OMS de Exposição Segura a Ruídos"
        icon={<EarOff className="h-4 w-4 text-tealcalm" />}
        open={openWho}
        onToggle={() => setOpenWho((v) => !v)}
      >
        <p className="text-xs leading-relaxed text-[#9EB0BE]">
          Pela Regra dos 3 dB da OMS, cada aumento de 3 dBA dobra a energia sonora e corta pela metade o tempo seguro de exposição sem proteção auditiva:
        </p>
        <div className="overflow-hidden rounded-xl border border-night-subtle">
          <table className="w-full text-left text-xs">
            <thead className="bg-night-highest text-[11px] font-mono text-[#9EB0BE]">
              <tr>
                <th className="px-3 py-2">Nível</th>
                <th className="px-3 py-2">Máx./dia</th>
                <th className="px-3 py-2">Exemplos</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-night-subtle bg-night-surface">
              {WHO_NOISE_TABLE.map((row, idx) => (
                <tr key={row.decibels}>
                  <td className={`px-3 py-2 font-semibold ${idx >= 4 ? 'text-coralalert' : 'text-tealcalm'}`}>
                    {row.decibels}
                  </td>
                  <td className="px-3 py-2 text-[#EDF4F6]">{row.maxDuration}</td>
                  <td className="px-3 py-2 text-[#9EB0BE]">{row.example}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
        <div className="flex items-start gap-2.5 rounded-xl border border-amberwarn/40 bg-amberwarn-container p-3">
          <Shield className="h-4 w-4 shrink-0 text-amberwarn mt-0.5" />
          <p className="text-xs leading-relaxed text-[#EDF4F6] font-medium">
            Proteção essencial: som no fone de ouvido NUNCA substitui protetor auricular físico em shows, trânsito pesado, obras ou ambientes barulhentos.
          </p>
        </div>
      </AccordionCard>

      {/* Red Flags Checklist */}
      <section className="rounded-3xl border border-coralalert/35 bg-night-elevated p-4 space-y-2.5">
        <div className="flex items-center gap-2 font-display text-sm font-semibold text-coralalert">
          <AlertTriangle className="h-4 w-4" />
          <span>Checklist de Sinais de Alerta (Red Flags)</span>
        </div>
        <p className="text-xs text-[#9EB0BE]">Marque se algum destes sintomas está presente atualmente:</p>
        <div className="space-y-1">
          {RED_FLAGS.map((flag) => {
            const checked = checkedFlags.includes(flag.id);
            return (
              <label
                key={flag.id}
                className="flex min-h-[44px] cursor-pointer items-center gap-3 rounded-xl px-2 py-1.5 hover:bg-night-surface"
              >
                <input
                  type="checkbox"
                  checked={checked}
                  onChange={() => onToggleFlag(flag.id)}
                  className="h-5 w-5 rounded accent-coralalert"
                />
                <span className="text-xs text-[#EDF4F6]">{flag.title}</span>
              </label>
            );
          })}
        </div>
        {checkedFlags.length > 0 && (
          <button
            type="button"
            onClick={onOpenRedFlags}
            className="mt-2 h-12 w-full rounded-2xl bg-coralalert text-sm font-display font-semibold text-[#3B0907]"
          >
            Ver orientações de urgência ({checkedFlags.length} marcado(s))
          </button>
        )}
      </section>
    </div>
  );
}

function AccordionCard({
  title,
  icon,
  open,
  onToggle,
  children
}: {
  title: string;
  icon: React.ReactNode;
  open: boolean;
  onToggle: () => void;
  children: React.ReactNode;
}) {
  return (
    <section className="rounded-3xl border border-night-subtle bg-night-elevated overflow-hidden">
      <button
        type="button"
        onClick={onToggle}
        className="flex w-full items-center justify-between gap-3 p-4 text-left min-h-[56px]"
      >
        <div className="flex items-center gap-2.5">
          {icon}
          <span className="font-display text-sm font-semibold text-[#EDF4F6]">{title}</span>
        </div>
        {open ? (
          <ChevronUp className="h-4 w-4 text-[#9EB0BE] shrink-0" />
        ) : (
          <ChevronDown className="h-4 w-4 text-[#9EB0BE] shrink-0" />
        )}
      </button>
      {open && <div className="px-4 pb-4 space-y-2.5">{children}</div>}
    </section>
  );
}
