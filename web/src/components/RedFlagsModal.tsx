import { AlertCircle, ShieldAlert, Stethoscope, X } from 'lucide-react';
import { CLINICAL_DISCLAIMER, RED_FLAGS } from '../data/clinicalContent';

interface RedFlagsModalProps {
  open: boolean;
  onClose: () => void;
}

export function RedFlagsModal({ open, onClose }: RedFlagsModalProps) {
  if (!open) return null;

  return (
    <div
      className="fixed inset-0 z-50 flex items-end sm:items-center justify-center bg-black/70 backdrop-blur-sm p-0 sm:p-4"
      role="dialog"
      aria-modal="true"
      aria-labelledby="red-flags-heading"
    >
      <div className="w-full max-w-lg max-h-[90vh] overflow-y-auto rounded-t-3xl sm:rounded-3xl bg-night-surface border border-night-outline p-5 sm:p-6 shadow-2xl">
        <div className="flex items-start justify-between gap-3">
          <div className="flex items-center gap-3">
            <div className="flex h-11 w-11 shrink-0 items-center justify-center rounded-full bg-coralalert-container text-coralalert">
              <ShieldAlert className="h-6 w-6" />
            </div>
            <h2 id="red-flags-heading" className="font-display text-lg font-semibold text-[#EDF4F6] leading-snug">
              Quando procurar um Otorrino com urgência
            </h2>
          </div>
          <button
            type="button"
            onClick={onClose}
            aria-label="Fechar alerta"
            className="flex h-12 w-12 shrink-0 items-center justify-center rounded-full text-[#9EB0BE] hover:bg-night-elevated hover:text-white transition"
          >
            <X className="h-5 w-5" />
          </button>
        </div>

        <div className="mt-4 rounded-2xl border border-coralalert/35 bg-coralalert-container/60 p-3.5 flex gap-3">
          <Stethoscope className="h-5 w-5 shrink-0 text-coralalert mt-0.5" />
          <p className="text-sm text-[#EDF4F6]">
            Se você apresenta qualquer um desses sinais, procure atendimento otorrinolaringológico ou pronto-atendimento de saúde.
          </p>
        </div>

        <div className="mt-4 space-y-2.5">
          {RED_FLAGS.map((flag) => (
            <div
              key={flag.id}
              className="rounded-2xl border border-night-subtle bg-night-elevated p-3.5 flex gap-3"
            >
              <div className="mt-0.5 flex h-6 w-6 shrink-0 items-center justify-center rounded-full bg-coralalert-container text-coralalert">
                <AlertCircle className="h-4 w-4" />
              </div>
              <div>
                <h3 className="font-display text-sm font-semibold text-[#EDF4F6]">{flag.title}</h3>
                <p className="mt-0.5 text-xs leading-relaxed text-[#9EB0BE]">{flag.description}</p>
              </div>
            </div>
          ))}
        </div>

        <div className="mt-4 rounded-2xl border border-night-subtle bg-night-base/70 p-3.5">
          <p className="text-xs leading-relaxed text-[#9EB0BE]">{CLINICAL_DISCLAIMER}</p>
        </div>

        <button
          type="button"
          onClick={onClose}
          className="mt-4 h-12 w-full rounded-2xl bg-tealcalm text-[#042022] font-display text-sm font-semibold hover:opacity-90 active:scale-[0.99] transition"
        >
          Entendi, fechar
        </button>
      </div>
    </div>
  );
}
