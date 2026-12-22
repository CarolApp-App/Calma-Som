package com.example.model

enum class SoundCategory {
    CLINICAL,
    NATURE
}

enum class NoiseProfile(
    val id: String,
    val label: String,
    val slopeLabel: String,
    val shortDesc: String,
    val clinicalNote: String,
    val category: SoundCategory
) {
    WHITE(
        id = "WHITE",
        label = "Branco",
        slopeLabel = "0 dB/oit",
        shortDesc = "Energia uniforme",
        clinicalNote = "Distribui energia igual em todas as frequências. Útil para mascaramento leve de sons agudos.",
        category = SoundCategory.CLINICAL
    ),
    PINK(
        id = "PINK",
        label = "Rosa",
        slopeLabel = "-3 dB/oit",
        shortDesc = "Suave e natural",
        clinicalNote = "Atenua agudos de forma equilibrada (como chuva suave). Geralmente o mais confortável para uso diário.",
        category = SoundCategory.CLINICAL
    ),
    BROWN(
        id = "BROWN",
        label = "Marrom",
        slopeLabel = "-6 dB/oit",
        shortDesc = "Grave profundo",
        clinicalNote = "Ênfase em graves relaxantes (como mar distante). Muito indicado para desacelerar e dormir.",
        category = SoundCategory.CLINICAL
    ),
    RAIN(
        id = "RAIN",
        label = "Chuva",
        slopeLabel = "Natureza",
        shortDesc = "Gotas suaves",
        clinicalNote = "Chuva contínua com micro-gotas orgânicas suaves. Excelente para reduzir o contraste do silêncio à noite.",
        category = SoundCategory.NATURE
    ),
    WATERFALL(
        id = "WATERFALL",
        label = "Cachoeira",
        slopeLabel = "Natureza",
        shortDesc = "Queda d’água",
        clinicalNote = "Fluxo denso e constante de água com modulação grave suave. Ajuda a suavizar zumbidos agudos ou variados.",
        category = SoundCategory.NATURE
    ),
    WIND(
        id = "WIND",
        label = "Vento",
        slopeLabel = "Natureza",
        shortDesc = "Rajadas leves",
        clinicalNote = "Vento atravessando a mata em ondas lentas e arejadas. Ideal para relaxamento e desfocalização.",
        category = SoundCategory.NATURE
    ),
    JUNGLE(
        id = "JUNGLE",
        label = "Selva",
        slopeLabel = "Natureza",
        shortDesc = "Mata e grilos",
        clinicalNote = "Ambiência de selva com folhagens leves, grilos distantes e sons suaves da natureza tropical.",
        category = SoundCategory.NATURE
    ),
    MOUNTAIN(
        id = "MOUNTAIN",
        label = "Montanha",
        slopeLabel = "Natureza",
        shortDesc = "Brisa alpina",
        clinicalNote = "Ar de altitude sereno com sopro amplo e grave distante. Promove sensação de espaço aberto e calma.",
        category = SoundCategory.NATURE
    ),
    ANIMALS(
        id = "ANIMALS",
        label = "Animais",
        slopeLabel = "Natureza",
        shortDesc = "Pássaros e campo",
        clinicalNote = "Brisa suave no campo com cantos discretos e distantes de pássaros e insetos, sem sobressaltos.",
        category = SoundCategory.NATURE
    ),
    OCEAN(
        id = "OCEAN",
        label = "Oceano",
        slopeLabel = "Natureza",
        shortDesc = "Ondas lentas",
        clinicalNote = "Ondas rítmicas de mar em ciclos lentos (~11 segundos). Convida a respiração a desacelerar.",
        category = SoundCategory.NATURE
    ),
    STREAM(
        id = "STREAM",
        label = "Riacho",
        slopeLabel = "Natureza",
        shortDesc = "Água corrente",
        clinicalNote = "Córrego leve borbulhando sobre pedras. Textura natural refrescante para foco e leitura.",
        category = SoundCategory.NATURE
    ),
    FIREPLACE(
        id = "FIREPLACE",
        label = "Lareira",
        slopeLabel = "Natureza",
        shortDesc = "Calor e estalos",
        clinicalNote = "Grave aconchegante com estalos raros e bem suaves de lenha queimando. Confortável para relaxar à noite.",
        category = SoundCategory.NATURE
    );

    companion object {
        fun fromId(id: String): NoiseProfile = entries.firstOrNull { it.id == id } ?: PINK
        val clinicalProfiles: List<NoiseProfile> get() = entries.filter { it.category == SoundCategory.CLINICAL }
        val natureProfiles: List<NoiseProfile> get() = entries.filter { it.category == SoundCategory.NATURE }
    }
}

enum class SleepTimerOption(val minutes: Int, val label: String) {
    MIN_15(15, "15 min"),
    MIN_30(30, "30 min"),
    MIN_60(60, "60 min"),
    CONTINUOUS(0, "Contínuo");

    companion object {
        fun fromMinutes(minutes: Int): SleepTimerOption =
            entries.firstOrNull { it.minutes == minutes } ?: CONTINUOUS
    }
}

enum class BreathingProtocol(
    val label: String,
    val subtitle: String,
    val inhaleSec: Int,
    val holdInSec: Int,
    val exhaleSec: Int,
    val holdOutSec: Int
) {
    FOUR_SEVEN_EIGHT(
        label = "4-7-8",
        subtitle = "Desaceleração profunda para noite e ansiedade",
        inhaleSec = 4,
        holdInSec = 7,
        exhaleSec = 8,
        holdOutSec = 0
    ),
    BOX(
        label = "Box Breathing",
        subtitle = "Ritmo 4-4-4-4 para equilíbrio autonômico e foco",
        inhaleSec = 4,
        holdInSec = 4,
        exhaleSec = 4,
        holdOutSec = 4
    )
}

data class CognitiveCard(
    val id: Int,
    val automaticThought: String,
    val distortionLabel: String,
    val clinicalReframe: String,
    val neuroplasticityNote: String
)

data class DefocusStep(
    val title: String,
    val prompt: String,
    val durationSec: Int
)

data class WhoNoiseRow(
    val decibels: String,
    val maxDuration: String,
    val example: String,
    val riskLevel: String
)

data class RedFlagItem(
    val id: Int,
    val title: String,
    val description: String
)

object ClinicalContent {
    val triggerTags: List<String> = listOf(
        "Exposição a ruído alto",
        "Estresse elevado",
        "Cafeína excessiva",
        "Noite mal dormida",
        "Silêncio absoluto",
        "Uso de terapia sonora"
    )

    val redFlags: List<RedFlagItem> = listOf(
        RedFlagItem(
            id = 1,
            title = "Perda auditiva súbita (até 72h)",
            description = "Queda brusca da audição ou ouvido tampado repentinamente em um ou ambos os lados exige avaliação médica imediata."
        ),
        RedFlagItem(
            id = 2,
            title = "Zumbido unilateral novo",
            description = "Som persistente localizado apenas em um ouvido, especialmente quando recente ou associado a dificuldade para ouvir."
        ),
        RedFlagItem(
            id = 3,
            title = "Zumbido pulsátil",
            description = "Zumbido rítmico que acompanha as batidas do coração (sensação de pulso, batida ou sopro)."
        ),
        RedFlagItem(
            id = 4,
            title = "Tontura ou vertigem associada",
            description = "Sensação de rotação, desequilíbrio marcante, enjoo ou crises de vertigem junto ao sintoma auditivo."
        ),
        RedFlagItem(
            id = 5,
            title = "Dor ou secreção no ouvido",
            description = "Dor aguda (otalgia), febre ou saída de líquido, pus ou sangue pelo canal auditivo."
        )
    )

    val cognitiveCards: List<CognitiveCard> = listOf(
        CognitiveCard(
            id = 1,
            automaticThought = "“Esse som nunca vai me deixar em paz.”",
            distortionLabel = "Catastrofização",
            clinicalReframe = "O zumbido pode ser intenso em alguns dias, mas a forma como meu cérebro reage a ele muda. Milhões de pessoas passam a percebê-lo como um som de fundo neutro.",
            neuroplasticityNote = "A habituação não exige que o som desapareça: ela ensina o sistema límbico a deixar de classificá-lo como ameaça."
        ),
        CognitiveCard(
            id = 2,
            automaticThought = "“Com esse zumbido eu não vou conseguir dormir hoje.”",
            distortionLabel = "Previsão negativa",
            clinicalReframe = "O silêncio total aumenta o contraste do som. Com enriquecimento sonoro suave no Ponto de Mistura e respiração lenta, meu corpo consegue descansar mesmo ouvindo algum ruído.",
            neuroplasticityNote = "Tensão pré-sono ativa o alerta simpático e amplifica a atenção ao zumbido; reduzir o alerta abre caminho para o sono."
        ),
        CognitiveCard(
            id = 3,
            automaticThought = "“Se aumentou hoje, é sinal de que estou piorando para sempre.”",
            distortionLabel = "Generalização",
            clinicalReframe = "Flutuações de volume e percepção são comuns e costumam refletir fadiga, estresse, cafeína ou ruído recente — raramente significam piora definitiva.",
            neuroplasticityNote = "Registrar o dia no diário ajuda o cérebro a enxergar padrões reais e recuperar sensação de previsibilidade."
        ),
        CognitiveCard(
            id = 4,
            automaticThought = "“Preciso ficar checando se o som ainda está lá.”",
            distortionLabel = "Hipervigilância",
            clinicalReframe = "Monitorar o zumbido mantém o filtro auditivo ligado no máximo. Ao gentilmente voltar minha atenção para tarefas, conversas ou o ambiente, desacelero esse circuito.",
            neuroplasticityNote = "Atenção funciona como um holofote: o que monitoramos com alarme tende a parecer maior."
        ),
        CognitiveCard(
            id = 5,
            automaticThought = "“Ninguém entende o que estou passando; estou sozinho nisso.”",
            distortionLabel = "Isolamento cognitivo",
            clinicalReframe = "Cerca de 10% a 15% dos adultos vivenciam zumbido em algum grau. Existem abordagens com evidência científica sólida e profissionais especializados para me apoiar.",
            neuroplasticityNote = "Buscar acompanhamento otorrinolaringológico e apoio comportamental reduz o peso emocional."
        ),
        CognitiveCard(
            id = 6,
            automaticThought = "“Só vou poder aproveitar a vida quando o silêncio total voltar.”",
            distortionLabel = "Pensamento tudo-ou-nada",
            clinicalReframe = "Posso retomar atividades prazerosas, descanso e foco gradualmente agora, usando estratégias de conforto sonoro enquanto meu cérebro aprende a habituar.",
            neuroplasticityNote = "Engajar-se em experiências significativas compete diretamente pela atenção antes capturada pelo zumbido."
        )
    )

    val defocusSteps: List<DefocusStep> = listOf(
        DefocusStep(
            title = "Postura e ancoragem",
            prompt = "Apoie os pés no chão e relaxe os ombros. Deixe a mandíbula solta. Não tente lutar contra nenhum som — apenas permita-se estar presente.",
            durationSec = 20
        ),
        DefocusStep(
            title = "Sons externos distantes",
            prompt = "Leve a atenção para o som mais distante que conseguir notar fora de você: trânsito leve, vento, ventilador ou ruído da rua. Apenas identifique.",
            durationSec = 25
        ),
        DefocusStep(
            title = "Sons externos próximos",
            prompt = "Agora mude o foco para sons próximos no ambiente: o relógio, o próprio ritmo da respiração ou o movimento das roupas.",
            durationSec = 25
        ),
        DefocusStep(
            title = "Sensações corporais",
            prompt = "Desloque a atenção para o tato: o peso dos braços apoiados, a temperatura das mãos e o contato das costas com a cadeira ou cama.",
            durationSec = 25
        ),
        DefocusStep(
            title = "Alternância flexível",
            prompt = "Escolha conscientemente alternar entre um som ambiente externo e a sensação dos pés no chão, percebendo que você conduz o foco da atenção.",
            durationSec = 25
        )
    )

    val whoNoiseTable: List<WhoNoiseRow> = listOf(
        WhoNoiseRow("85 dBA", "8 horas", "Trânsito intenso, escritório ruidoso", "Limite seguro base"),
        WhoNoiseRow("88 dBA", "4 horas", "Secador de cabelo, trânsito pesado", "Atenção (+3 dB)"),
        WhoNoiseRow("91 dBA", "2 horas", "Metrô, ferramentas elétricas leves", "Risco moderado"),
        WhoNoiseRow("94 dBA", "1 hora", "Liquidificador, fone em volume alto", "Use pausas"),
        WhoNoiseRow("97 dBA", "30 min", "Show moderado, serra elétrica", "Use protetor auricular"),
        WhoNoiseRow("100 dBA", "15 min", "Boate, fone no máximo, motocicleta", "Risco elevado")
    )
}
