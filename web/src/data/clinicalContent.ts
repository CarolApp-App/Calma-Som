export type NoiseProfileId =
  | 'WHITE'
  | 'PINK'
  | 'BROWN'
  | 'RAIN'
  | 'WATERFALL'
  | 'WIND'
  | 'JUNGLE'
  | 'MOUNTAIN'
  | 'ANIMALS'
  | 'OCEAN'
  | 'STREAM'
  | 'FIREPLACE';

export type SoundCategory = 'clinical' | 'nature';

export interface NoiseProfile {
  id: NoiseProfileId;
  label: string;
  slopeLabel: string;
  shortDesc: string;
  clinicalNote: string;
  accentHex: string;
  category: SoundCategory;
}

export interface SoundPreset {
  slotIndex: number;
  name: string;
  profileId: NoiseProfileId;
  volume: number; // 0..1
  cutoffHz: number; // 500..8000
  gentleModulation: boolean;
  sleepTimerMinutes: number; // 0 = continuous
}

export interface DiaryEntry {
  id: string;
  timestamp: number;
  annoyanceScore: number; // 0..10
  sleepQuality: number; // 1..5
  triggers: string[];
  note: string;
}

export interface CognitiveCard {
  id: number;
  automaticThought: string;
  distortionLabel: string;
  clinicalReframe: string;
  neuroplasticityNote: string;
}

export interface DefocusStep {
  title: string;
  prompt: string;
  durationSec: number;
}

export interface RedFlagItem {
  id: number;
  title: string;
  description: string;
}

export interface WhoNoiseRow {
  decibels: string;
  maxDuration: string;
  example: string;
}

export const NOISE_PROFILES: NoiseProfile[] = [
  {
    id: 'WHITE',
    label: 'Branco',
    slopeLabel: '0 dB/oit',
    shortDesc: 'Energia uniforme',
    clinicalNote: 'Distribui energia igual em todas as frequências. Útil para mascaramento leve de sons agudos.',
    accentHex: '#C6D9E8',
    category: 'clinical'
  },
  {
    id: 'PINK',
    label: 'Rosa',
    slopeLabel: '-3 dB/oit',
    shortDesc: 'Suave e natural',
    clinicalNote: 'Atenua agudos de forma equilibrada (como chuva suave). Geralmente o mais confortável para uso diário.',
    accentHex: '#E29EB5',
    category: 'clinical'
  },
  {
    id: 'BROWN',
    label: 'Marrom',
    slopeLabel: '-6 dB/oit',
    shortDesc: 'Grave profundo',
    clinicalNote: 'Ênfase em graves relaxantes (como mar distante). Muito indicado para desacelerar e dormir.',
    accentHex: '#D1A47B',
    category: 'clinical'
  },
  {
    id: 'RAIN',
    label: 'Chuva',
    slopeLabel: 'Natureza',
    shortDesc: 'Gotas suaves',
    clinicalNote: 'Chuva contínua com micro-gotas orgânicas suaves. Excelente para reduzir o contraste do silêncio à noite.',
    accentHex: '#7CB9E8',
    category: 'nature'
  },
  {
    id: 'WATERFALL',
    label: 'Cachoeira',
    slopeLabel: 'Natureza',
    shortDesc: 'Queda d’água',
    clinicalNote: 'Fluxo denso e constante de água com modulação grave suave. Ajuda a suavizar zumbidos agudos ou variados.',
    accentHex: '#66D1C1',
    category: 'nature'
  },
  {
    id: 'WIND',
    label: 'Vento',
    slopeLabel: 'Natureza',
    shortDesc: 'Rajadas leves',
    clinicalNote: 'Vento atravessando a mata em ondas lentas e arejadas. Ideal para relaxamento e desfocalização.',
    accentHex: '#A8C6D6',
    category: 'nature'
  },
  {
    id: 'JUNGLE',
    label: 'Selva',
    slopeLabel: 'Natureza',
    shortDesc: 'Mata e grilos',
    clinicalNote: 'Ambiência de selva com folhagens leves, grilos distantes e sons suaves da natureza tropical.',
    accentHex: '#76C493',
    category: 'nature'
  },
  {
    id: 'MOUNTAIN',
    label: 'Montanha',
    slopeLabel: 'Natureza',
    shortDesc: 'Brisa alpina',
    clinicalNote: 'Ar de altitude sereno com sopro amplo e grave distante. Promove sensação de espaço aberto e calma.',
    accentHex: '#9AB3E8',
    category: 'nature'
  },
  {
    id: 'ANIMALS',
    label: 'Animais',
    slopeLabel: 'Natureza',
    shortDesc: 'Pássaros e campo',
    clinicalNote: 'Brisa suave no campo com cantos discretos e distantes de pássaros e insetos, sem sobressaltos.',
    accentHex: '#BBD47E',
    category: 'nature'
  },
  {
    id: 'OCEAN',
    label: 'Oceano',
    slopeLabel: 'Natureza',
    shortDesc: 'Ondas lentas',
    clinicalNote: 'Ondas rítmicas de mar em ciclos lentos (~11 segundos). Convida a respiração a desacelerar.',
    accentHex: '#5FB8D4',
    category: 'nature'
  },
  {
    id: 'STREAM',
    label: 'Riacho',
    slopeLabel: 'Natureza',
    shortDesc: 'Água corrente',
    clinicalNote: 'Córrego leve borbulhando sobre pedras. Textura natural refrescante para foco e leitura.',
    accentHex: '#80D4D8',
    category: 'nature'
  },
  {
    id: 'FIREPLACE',
    label: 'Lareira',
    slopeLabel: 'Natureza',
    shortDesc: 'Calor e estalos',
    clinicalNote: 'Grave aconchegante com estalos raros e bem suaves de lenha queimando. Confortável para relaxar à noite.',
    accentHex: '#E8A26B',
    category: 'nature'
  }
];

export const SLEEP_TIMER_OPTIONS = [
  { minutes: 15, label: '15 min' },
  { minutes: 30, label: '30 min' },
  { minutes: 60, label: '60 min' },
  { minutes: 0, label: 'Contínuo' }
];

export const DEFAULT_PRESETS: SoundPreset[] = [
  {
    slotIndex: 0,
    name: 'Foco no Trabalho',
    profileId: 'PINK',
    volume: 0.34,
    cutoffHz: 3600,
    gentleModulation: true,
    sleepTimerMinutes: 0
  },
  {
    slotIndex: 1,
    name: 'Dormir Suave',
    profileId: 'BROWN',
    volume: 0.38,
    cutoffHz: 1600,
    gentleModulation: true,
    sleepTimerMinutes: 30
  },
  {
    slotIndex: 2,
    name: 'Alívio Rápido',
    profileId: 'WHITE',
    volume: 0.42,
    cutoffHz: 4500,
    gentleModulation: true,
    sleepTimerMinutes: 15
  }
];

export const TRIGGER_TAGS: string[] = [
  'Exposição a ruído alto',
  'Estresse elevado',
  'Cafeína excessiva',
  'Noite mal dormida',
  'Silêncio absoluto',
  'Uso de terapia sonora'
];

export const CLINICAL_DISCLAIMER =
  'Este aplicativo é uma ferramenta educacional de terapia sonora e autorregulação baseada nas diretrizes AAO-HNS, NICE, Cochrane e OMS. Ele não substitui consulta, diagnóstico ou tratamento médico otorrinolaringológico, não promete cura definitiva e não recomenda suplementos ou medicamentos sem prescrição.';

export const RED_FLAGS: RedFlagItem[] = [
  {
    id: 1,
    title: 'Perda auditiva súbita (até 72h)',
    description: 'Queda brusca da audição ou ouvido tampado repentinamente em um ou ambos os lados exige avaliação médica imediata.'
  },
  {
    id: 2,
    title: 'Zumbido unilateral novo',
    description: 'Som persistente localizado apenas em um ouvido, especialmente quando recente ou associado a dificuldade para ouvir.'
  },
  {
    id: 3,
    title: 'Zumbido pulsátil',
    description: 'Zumbido rítmico que acompanha as batidas do coração (sensação de pulso, batida ou sopro).'
  },
  {
    id: 4,
    title: 'Tontura ou vertigem associada',
    description: 'Sensação de rotação, desequilíbrio marcante, enjoo ou crises de vertigem junto ao sintoma auditivo.'
  },
  {
    id: 5,
    title: 'Dor ou secreção no ouvido',
    description: 'Dor aguda (otalgia), febre ou saída de líquido, pus ou sangue pelo canal auditivo.'
  }
];

export const COGNITIVE_CARDS: CognitiveCard[] = [
  {
    id: 1,
    automaticThought: '“Esse som nunca vai me deixar em paz.”',
    distortionLabel: 'Catastrofização',
    clinicalReframe:
      'O zumbido pode ser intenso em alguns dias, mas a forma como meu cérebro reage a ele muda. Milhões de pessoas passam a percebê-lo como um som de fundo neutro.',
    neuroplasticityNote:
      'A habituação não exige que o som desapareça: ela ensina o sistema límbico a deixar de classificá-lo como ameaça.'
  },
  {
    id: 2,
    automaticThought: '“Com esse zumbido eu não vou conseguir dormir hoje.”',
    distortionLabel: 'Previsão negativa',
    clinicalReframe:
      'O silêncio total aumenta o contraste do som. Com enriquecimento sonoro suave no Ponto de Mistura e respiração lenta, meu corpo consegue descansar mesmo ouvindo algum ruído.',
    neuroplasticityNote:
      'Tensão pré-sono ativa o alerta simpático e amplifica a atenção ao zumbido; reduzir o alerta abre caminho para o sono.'
  },
  {
    id: 3,
    automaticThought: '“Se aumentou hoje, é sinal de que estou piorando para sempre.”',
    distortionLabel: 'Generalização',
    clinicalReframe:
      'Flutuações de volume e percepção são comuns e costumam refletir fadiga, estresse, cafeína ou ruído recente — raramente significam piora definitiva.',
    neuroplasticityNote:
      'Registrar o dia no diário ajuda o cérebro a enxergar padrões reais e recuperar sensação de previsibilidade.'
  },
  {
    id: 4,
    automaticThought: '“Preciso ficar checando se o som ainda está lá.”',
    distortionLabel: 'Hipervigilância',
    clinicalReframe:
      'Monitorar o zumbido mantém o filtro auditivo ligado no máximo. Ao gentilmente voltar minha atenção para tarefas, conversas ou o ambiente, desacelero esse circuito.',
    neuroplasticityNote:
      'Atenção funciona como um holofote: o que monitoramos com alarme tende a parecer maior.'
  },
  {
    id: 5,
    automaticThought: '“Ninguém entende o que estou passando; estou sozinho nisso.”',
    distortionLabel: 'Isolamento cognitivo',
    clinicalReframe:
      'Cerca de 10% a 15% dos adultos vivenciam zumbido em algum grau. Existem abordagens com evidência científica sólida e profissionais especializados para me apoiar.',
    neuroplasticityNote:
      'Buscar acompanhamento otorrinolaringológico e apoio comportamental reduz o peso emocional.'
  },
  {
    id: 6,
    automaticThought: '“Só vou poder aproveitar a vida quando o silêncio total voltar.”',
    distortionLabel: 'Pensamento tudo-ou-nada',
    clinicalReframe:
      'Posso retomar atividades prazerosas, descanso e foco gradualmente agora, usando estratégias de conforto sonoro enquanto meu cérebro aprende a habituar.',
    neuroplasticityNote:
      'Engajar-se em experiências significativas compete diretamente pela atenção antes capturada pelo zumbido.'
  }
];

export const DEFOCUS_STEPS: DefocusStep[] = [
  {
    title: 'Postura e ancoragem',
    prompt:
      'Apoie os pés no chão e relaxe os ombros. Deixe a mandíbula solta. Não tente lutar contra nenhum som — apenas permita-se estar presente.',
    durationSec: 20
  },
  {
    title: 'Sons externos distantes',
    prompt:
      'Leve a atenção para o som mais distante que conseguir notar fora de você: trânsito leve, vento, ventilador ou ruído da rua. Apenas identifique.',
    durationSec: 25
  },
  {
    title: 'Sons externos próximos',
    prompt:
      'Agora mude o foco para sons próximos no ambiente: o relógio, o próprio ritmo da respiração ou o movimento das roupas.',
    durationSec: 25
  },
  {
    title: 'Sensações corporais',
    prompt:
      'Desloque a atenção para o tato: o peso dos braços apoiados, a temperatura das mãos e o contato das costas com a cadeira ou cama.',
    durationSec: 25
  },
  {
    title: 'Alternância flexível',
    prompt:
      'Escolha conscientemente alternar entre um som ambiente externo e a sensação dos pés no chão, percebendo que você conduz o foco da atenção.',
    durationSec: 25
  }
];

export const WHO_NOISE_TABLE: WhoNoiseRow[] = [
  { decibels: '85 dBA', maxDuration: '8 horas', example: 'Trânsito intenso, escritório ruidoso' },
  { decibels: '88 dBA', maxDuration: '4 horas', example: 'Secador de cabelo, trânsito pesado' },
  { decibels: '91 dBA', maxDuration: '2 horas', example: 'Metrô, ferramentas elétricas leves' },
  { decibels: '94 dBA', maxDuration: '1 hora', example: 'Liquidificador, fone em volume alto' },
  { decibels: '97 dBA', maxDuration: '30 min', example: 'Show moderado, serra elétrica' },
  { decibels: '100 dBA', maxDuration: '15 min', example: 'Boate, fone no máximo, motocicleta' }
];
