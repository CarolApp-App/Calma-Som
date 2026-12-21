import { DiaryEntry } from '../data/clinicalContent';

const formatDateTime = (ts: number) =>
  new Date(ts).toLocaleString('pt-BR', {
    day: '2-digit',
    month: '2-digit',
    year: 'numeric',
    hour: '2-digit',
    minute: '2-digit'
  });

export function buildTextReport(entries: DiaryEntry[]): string {
  const lines: string[] = [
    'RELATÓRIO RESUMIDO — DIÁRIO DO ZUMBIDO (Calma Som)',
    `Gerado em: ${formatDateTime(Date.now())}`,
    '--------------------------------------------------',
    'Aviso: Ferramenta de apoio educacional e autorregulação.',
    'Este resumo auxilia a conversa clínica com seu otorrinolaringologista.',
    ''
  ];

  if (entries.length === 0) {
    lines.push('Nenhum registro salvo ainda.');
    return lines.join('\n');
  }

  const avgAnnoyance = entries.reduce((acc, e) => acc + e.annoyanceScore, 0) / entries.length;
  const avgSleep = entries.reduce((acc, e) => acc + e.sleepQuality, 0) / entries.length;

  const counts = new Map<string, number>();
  for (const entry of entries) {
    for (const tag of entry.triggers) {
      counts.set(tag, (counts.get(tag) ?? 0) + 1);
    }
  }
  const topTriggers = [...counts.entries()].sort((a, b) => b[1] - a[1]);

  lines.push(`RESUMO GERAL (${entries.length} registros)`);
  lines.push(`• Média de incômodo (0–10): ${avgAnnoyance.toFixed(1).replace('.', ',')}`);
  lines.push(`• Média de sono (1–5): ${avgSleep.toFixed(1).replace('.', ',')}`);
  if (topTriggers.length > 0) {
    lines.push('• Moduladores mais frequentes:');
    topTriggers.slice(0, 6).forEach(([tag, count]) => lines.push(`  - ${tag}: ${count}x`));
  }

  lines.push('');
  lines.push('HISTÓRICO DETALHADO');
  entries.slice(0, 40).forEach((entry) => {
    lines.push(`[${formatDateTime(entry.timestamp)}] Incômodo: ${entry.annoyanceScore}/10 | Sono: ${entry.sleepQuality}/5`);
    if (entry.triggers.length > 0) {
      lines.push(`  Fatores: ${entry.triggers.join(', ')}`);
    }
    if (entry.note.trim()) {
      lines.push(`  Obs: ${entry.note.trim()}`);
    }
  });

  return lines.join('\n');
}

export function downloadTextReport(entries: DiaryEntry[]): void {
  const text = buildTextReport(entries);
  const blob = new Blob([text], { type: 'text/plain;charset=utf-8' });
  const url = URL.createObjectURL(blob);
  const a = document.createElement('a');
  a.href = url;
  a.download = 'relatorio_zumbido_calmasom.txt';
  document.body.appendChild(a);
  a.click();
  a.remove();
  URL.revokeObjectURL(url);
}

export function printPdfReport(entries: DiaryEntry[]): void {
  const win = window.open('', '_blank', 'width=820,height=920');
  if (!win) {
    downloadTextReport(entries);
    return;
  }

  const avgAnnoyance =
    entries.length > 0
      ? (entries.reduce((a, e) => a + e.annoyanceScore, 0) / entries.length).toFixed(1).replace('.', ',')
      : '-';
  const avgSleep =
    entries.length > 0
      ? (entries.reduce((a, e) => a + e.sleepQuality, 0) / entries.length).toFixed(1).replace('.', ',')
      : '-';

  const rowsHtml = entries
    .slice(0, 40)
    .map(
      (e) => `
      <tr>
        <td>${formatDateTime(e.timestamp)}</td>
        <td><strong>${e.annoyanceScore}/10</strong></td>
        <td>${e.sleepQuality}/5</td>
        <td>${e.triggers.join(', ') || '—'}</td>
        <td>${e.note.replace(/</g, '&lt;').replace(/>/g, '&gt;') || '—'}</td>
      </tr>`
    )
    .join('');

  win.document.write(`<!doctype html>
  <html lang="pt-BR">
  <head>
    <meta charset="utf-8" />
    <title>Relatório do Zumbido — Calma Som</title>
    <style>
      body { font-family: system-ui, -apple-system, sans-serif; color: #111827; padding: 28px; }
      h1 { color: #0f4c4a; margin: 0 0 4px; font-size: 20px; }
      p.sub { color: #4b5563; margin: 0 0 18px; font-size: 12px; }
      .summary { display: flex; gap: 16px; margin-bottom: 18px; }
      .card { background: #f3f7f8; border: 1px solid #d1e2e5; border-radius: 10px; padding: 10px 14px; font-size: 13px; }
      table { width: 100%; border-collapse: collapse; font-size: 12px; }
      th, td { border-bottom: 1px solid #e5e7eb; padding: 8px 6px; text-align: left; vertical-align: top; }
      th { background: #eaf3f3; color: #0f4c4a; }
      .disclaimer { margin-top: 24px; padding-top: 10px; border-top: 1px solid #e5e7eb; color: #6b7280; font-size: 11px; }
    </style>
  </head>
  <body>
    <h1>Calma Som — Relatório do Diário do Zumbido</h1>
    <p class="sub">Gerado em ${formatDateTime(Date.now())} · Apoio educacional à consulta otorrinolaringológica</p>
    <div class="summary">
      <div class="card"><strong>Registros:</strong> ${entries.length}</div>
      <div class="card"><strong>Média de incômodo:</strong> ${avgAnnoyance} / 10</div>
      <div class="card"><strong>Média de sono:</strong> ${avgSleep} / 5</div>
    </div>
    <table>
      <thead><tr><th>Data/Hora</th><th>Incômodo</th><th>Sono</th><th>Moduladores</th><th>Observação</th></tr></thead>
      <tbody>${rowsHtml}</tbody>
    </table>
    <p class="disclaimer">Nota clínica: este relatório não constitui diagnóstico médico e não substitui avaliação otorrinolaringológica presencial.</p>
    <script>window.onload = () => { window.print(); }</script>
  </body>
  </html>`);
  win.document.close();
}
