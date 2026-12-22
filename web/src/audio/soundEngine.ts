import { NoiseProfileId } from '../data/clinicalContent';

const MAX_SAFE_GAIN = 0.58; // Soft ceiling safety limiter
const MIN_EXP_GAIN = 0.0001;

export class WebTinnitusSoundEngine {
  private ctx: AudioContext | null = null;
  private buffers: Partial<Record<NoiseProfileId, AudioBuffer>> = {};
  private sourceNode: AudioBufferSourceNode | null = null;
  private lowPassNode: BiquadFilterNode | null = null;
  private notchNode: BiquadFilterNode | null = null;
  private modGainNode: GainNode | null = null;
  private lfoOsc: OscillatorNode | null = null;
  private lfoDepth: GainNode | null = null;
  private userGainNode: GainNode | null = null;
  private envelopeGainNode: GainNode | null = null;
  private limiterNode: DynamicsCompressorNode | null = null;
  private isRunning = false;

  private ensureContext(): AudioContext {
    if (!this.ctx) {
      const AudioCtx =
        window.AudioContext ||
        (window as unknown as { webkitAudioContext: typeof AudioContext }).webkitAudioContext;
      this.ctx = new AudioCtx();
    }
    if (this.ctx.state === 'suspended') {
      void this.ctx.resume();
    }
    return this.ctx;
  }

  private getOrCreateBuffer(ctx: AudioContext, profile: NoiseProfileId): AudioBuffer {
    if (this.buffers[profile]) {
      return this.buffers[profile]!;
    }

    const sampleRate = ctx.sampleRate;
    const isClinical = profile === 'WHITE' || profile === 'PINK' || profile === 'BROWN';
    const seconds = isClinical ? 4 : 18;
    const length = sampleRate * seconds;
    const buffer = ctx.createBuffer(1, length, sampleRate);
    const data = buffer.getChannelData(0);

    // Pink & brown filter states
    let b0 = 0, b1 = 0, b2 = 0, b3 = 0, b4 = 0, b5 = 0, b6 = 0;
    let brownLast = 0;

    // Resonator & texture states
    let windLp = 0, windHp = 0, windLp2 = 0, windHp2 = 0;
    let streamLp = 0, streamHp = 0, rainLp = 0;
    let dropEnv = 0, dropFreq = 1200, dropPhase = 0;
    let crackleEnv = 0, crackleBody = 0;

    // Jungle crickets & frog
    let cricketPhase = 0;
    let frogSamplesLeft = 0, frogTotal = 1, frogPhase = 0, frogCooldown = sampleRate * 3;

    // Birds (Animals)
    let birdLeft = 0, birdTotal = 1, birdBase = 1800, birdEnd = 2400, birdPhase = 0;
    let birdCooldown = Math.floor(sampleRate * 1.5), birdNotesLeft = 0;
    let owlLeft = 0, owlTotal = 1, owlPhase = 0, owlCooldown = sampleRate * 6;

    const twoPi = 2 * Math.PI;
    // Choose integer-aligned frequencies so slow modulation loops seamlessly over `seconds`
    const oceanFreq = 2 / seconds; // ~9s gentle ocean wave cycle
    const windFreq = 3 / seconds;
    const waterfallFreq = 4 / seconds;

    for (let i = 0; i < length; i++) {
      const white = Math.random() * 2 - 1;
      const tSec = i / sampleRate;

      // Paul Kellet Pink Noise (-3 dB/oct)
      b0 = 0.99886 * b0 + white * 0.0555179;
      b1 = 0.99332 * b1 + white * 0.0750759;
      b2 = 0.96900 * b2 + white * 0.1538520;
      b3 = 0.86650 * b3 + white * 0.3104856;
      b4 = 0.55000 * b4 + white * 0.5329522;
      b5 = -0.7616 * b5 - white * 0.0168980;
      const pink = (b0 + b1 + b2 + b3 + b4 + b5 + b6 + white * 0.5362) * 0.11;
      b6 = white * 0.115926;

      // Brown Noise (-6 dB/oct)
      brownLast = (brownLast + 0.02 * white) / 1.02;
      const brown = Math.max(-1, Math.min(1, brownLast * 3.4));

      const pSlow = twoPi * oceanFreq * tSec;
      const pMid = twoPi * windFreq * tSec;
      const pWaterfall = twoPi * waterfallFreq * tSec;

      let out = 0;

      switch (profile) {
        case 'WHITE':
          out = white * 0.42;
          break;
        case 'PINK':
          out = pink * 0.85;
          break;
        case 'BROWN':
          out = brown * 1.05;
          break;
        case 'RAIN': {
          rainLp += 0.18 * (pink - rainLp);
          if (dropEnv < 0.002 && Math.random() < 0.00042) {
            dropEnv = 0.08 + Math.random() * 0.1;
            dropFreq = 900 + Math.random() * 1400;
          }
          dropEnv *= 0.9965;
          dropPhase += (twoPi * dropFreq) / sampleRate;
          const droplet = Math.sin(dropPhase) * dropEnv * 0.42;
          out = (rainLp * 0.72 + brown * 0.24 + white * 0.06 + droplet) * 1.05;
          break;
        }
        case 'WATERFALL': {
          const surge = 0.88 + 0.12 * Math.sin(pWaterfall) + 0.06 * Math.sin(pSlow);
          out = (brown * 0.78 + pink * 0.56) * surge * 1.12;
          break;
        }
        case 'WIND': {
          const g1 = 0.5 + 0.5 * Math.sin(pMid);
          const g2 = 0.5 + 0.5 * Math.sin(pSlow + 1.4);
          const c1 = 190 + g1 * 480;
          const a1 = 1 - Math.exp((-twoPi * c1) / sampleRate);
          windLp += a1 * (pink - windLp);
          windHp += 0.015 * (windLp - windHp);
          const band1 = (windLp - windHp) * (0.45 + 0.85 * g1);

          const c2 = 420 + g2 * 560;
          const a2 = 1 - Math.exp((-twoPi * c2) / sampleRate);
          windLp2 += a2 * (brown - windLp2);
          windHp2 += 0.02 * (windLp2 - windHp2);
          const band2 = (windLp2 - windHp2) * (0.35 + 0.55 * g2);
          out = band1 * 1.45 + band2 * 0.95 + brown * 0.14;
          break;
        }
        case 'JUNGLE': {
          const canopy = 0.78 + 0.22 * Math.sin(pSlow);
          const bed = (pink * 0.42 + brown * 0.46) * canopy;

          const cyclePos = tSec % 2;
          const pulseWin =
            cyclePos < 0.75
              ? Math.sin((cyclePos / 0.75) * Math.PI) * Math.max(0, Math.sin(cyclePos * twoPi * 6))
              : 0;
          cricketPhase += (twoPi * 3350) / sampleRate;
          const cricket = Math.sin(cricketPhase) * pulseWin * 0.045;

          let frog = 0;
          if (frogSamplesLeft > 0) {
            const p = 1 - frogSamplesLeft / frogTotal;
            const env = Math.pow(Math.sin(p * Math.PI), 0.8);
            const ribbit = 0.55 + 0.45 * Math.sin(p * twoPi * 4.5);
            frogPhase += (twoPi * 195) / sampleRate;
            frog = Math.sin(frogPhase) * env * ribbit * 0.085;
            frogSamplesLeft--;
          } else {
            frogCooldown--;
            if (frogCooldown <= 0) {
              frogTotal = Math.floor(sampleRate * (0.28 + Math.random() * 0.22));
              frogSamplesLeft = frogTotal;
              frogCooldown = Math.floor(sampleRate * (3.5 + Math.random() * 4.0));
            }
          }
          out = (bed + cricket + frog) * 1.1;
          break;
        }
        case 'MOUNTAIN': {
          const sweep = 0.5 + 0.5 * Math.sin(pSlow + 0.5);
          const c = 280 + sweep * 620;
          const a = 1 - Math.exp((-twoPi * c) / sampleRate);
          windLp += a * (pink - windLp);
          windHp += 0.012 * (windLp - windHp);
          const air = (windLp - windHp) * (0.55 + 0.7 * sweep);
          const whistle = Math.sin(twoPi * 365 * tSec) * Math.pow(sweep, 3) * 0.018;
          out = air * 1.35 + brown * 0.28 + whistle;
          break;
        }
        case 'ANIMALS': {
          const breeze = (pink * 0.30 + brown * 0.28) * (0.85 + 0.15 * Math.sin(pSlow));

          let bird = 0;
          if (birdLeft > 0) {
            const p = 1 - birdLeft / birdTotal;
            const env = Math.pow(Math.sin(p * Math.PI), 1.2);
            const freq = birdBase + (birdEnd - birdBase) * (p * 0.75 + 0.25 * Math.sin(p * Math.PI));
            const trill = Math.sin(p * twoPi * 9) * 55;
            birdPhase += (twoPi * (freq + trill)) / sampleRate;
            bird = Math.sin(birdPhase) * env * 0.075;
            birdLeft--;
          } else {
            birdCooldown--;
            if (birdCooldown <= 0) {
              birdTotal = Math.floor(sampleRate * (0.16 + Math.random() * 0.18));
              birdLeft = birdTotal;
              birdBase = 1450 + Math.random() * 900;
              birdEnd = birdBase + (Math.random() > 0.5 ? 480 : -360);
              if (birdNotesLeft > 0) {
                birdNotesLeft--;
                birdCooldown = Math.floor(sampleRate * (0.12 + Math.random() * 0.18));
              } else {
                birdNotesLeft = 1 + Math.floor(Math.random() * 3);
                birdCooldown = Math.floor(sampleRate * (2.2 + Math.random() * 3.5));
              }
            }
          }

          let coo = 0;
          if (owlLeft > 0) {
            const p = 1 - owlLeft / owlTotal;
            const env = Math.sin(p * Math.PI);
            owlPhase += (twoPi * (390 - p * 45)) / sampleRate;
            coo = Math.sin(owlPhase) * env * 0.055;
            owlLeft--;
          } else {
            owlCooldown--;
            if (owlCooldown <= 0) {
              owlTotal = Math.floor(sampleRate * (0.55 + Math.random() * 0.35));
              owlLeft = owlTotal;
              owlCooldown = Math.floor(sampleRate * (6 + Math.random() * 5));
            }
          }
          out = (breeze + bird + coo) * 1.12;
          break;
        }
        case 'OCEAN': {
          const wave = Math.pow(0.5 + 0.5 * Math.cos(pSlow - Math.PI), 1.7);
          const foam = pink * (0.1 + 0.65 * wave);
          const deep = brown * (0.45 + 0.52 * wave);
          out = (deep + foam) * 1.1;
          break;
        }
        case 'STREAM': {
          const ripple = 0.65 + 0.35 * Math.sin(twoPi * 2.4 * tSec) * Math.sin(pMid * 2);
          const c = 580 + ripple * 1250;
          const a = 1 - Math.exp((-twoPi * c) / sampleRate);
          streamLp += a * (pink + white * 0.25 - streamLp);
          streamHp += 0.045 * (streamLp - streamHp);
          const babble = (streamLp - streamHp) * (0.75 + 0.55 * ripple);
          out = babble * 1.25 + brown * 0.36;
          break;
        }
        case 'FIREPLACE': {
          const warmth = brown * (0.74 + 0.16 * Math.sin(pMid));
          if (crackleEnv < 0.001 && Math.random() < 0.00028) {
            crackleEnv = 0.16 + Math.random() * 0.2;
          }
          crackleEnv *= 0.988;
          crackleBody += 0.22 * (white * crackleEnv - crackleBody);
          out = (warmth + crackleBody * 0.95) * 1.05;
          break;
        }
      }

      data[i] = Math.max(-0.98, Math.min(0.98, out));
    }

    // Apply short seamless crossfade across buffer loop boundary (0.2s)
    const fadeLen = Math.min(Math.floor(sampleRate * 0.2), Math.floor(length / 8));
    for (let i = 0; i < fadeLen; i++) {
      const k = i / fadeLen;
      const tailIdx = length - fadeLen + i;
      const blended = data[i] * k + data[tailIdx] * (1 - k);
      data[i] = blended;
      data[tailIdx] = blended;
    }

    this.buffers[profile] = buffer;
    return buffer;
  }

  private mapVolumeToSafeGain(volume01: number): number {
    const v = Math.max(0, Math.min(1, volume01));
    const perceptual = v * v * 0.82 + v * 0.18;
    return Math.max(MIN_EXP_GAIN, perceptual * MAX_SAFE_GAIN);
  }

  public start(
    profile: NoiseProfileId,
    volume: number,
    cutoffHz: number,
    gentleModulation: boolean
  ): void {
    const ctx = this.ensureContext();
    const now = ctx.currentTime;

    if (this.isRunning) {
      this.stopImmediateNodes();
    }

    const source = ctx.createBufferSource();
    source.buffer = this.getOrCreateBuffer(ctx, profile);
    source.loop = true;

    const lowPass = ctx.createBiquadFilter();
    lowPass.type = 'lowpass';
    lowPass.frequency.setValueAtTime(Math.max(500, Math.min(8000, cutoffHz)), now);
    lowPass.Q.setValueAtTime(0.7, now);

    // Subtle anti-fatigue notch damping around 3.8 kHz
    const notch = ctx.createBiquadFilter();
    notch.type = 'peaking';
    notch.frequency.setValueAtTime(3800, now);
    notch.Q.setValueAtTime(1.1, now);
    notch.gain.setValueAtTime(gentleModulation ? -3.5 : 0, now);

    const modGain = ctx.createGain();
    modGain.gain.setValueAtTime(gentleModulation ? 0.94 : 1.0, now);

    const lfo = ctx.createOscillator();
    lfo.type = 'sine';
    lfo.frequency.setValueAtTime(0.13, now);
    const lfoDepth = ctx.createGain();
    lfoDepth.gain.setValueAtTime(gentleModulation ? 0.06 : 0.0, now);
    lfo.connect(lfoDepth);
    lfoDepth.connect(modGain.gain);
    lfo.start(now);

    const userGain = ctx.createGain();
    userGain.gain.setValueAtTime(this.mapVolumeToSafeGain(volume), now);

    const envelope = ctx.createGain();
    envelope.gain.setValueAtTime(MIN_EXP_GAIN, now);
    envelope.gain.exponentialRampToValueAtTime(1.0, now + 0.35);

    const limiter = ctx.createDynamicsCompressor();
    limiter.threshold.setValueAtTime(-12, now);
    limiter.knee.setValueAtTime(18, now);
    limiter.ratio.setValueAtTime(8, now);
    limiter.attack.setValueAtTime(0.005, now);
    limiter.release.setValueAtTime(0.15, now);

    source.connect(lowPass);
    lowPass.connect(notch);
    notch.connect(modGain);
    modGain.connect(userGain);
    userGain.connect(envelope);
    envelope.connect(limiter);
    limiter.connect(ctx.destination);

    source.start(now);

    this.sourceNode = source;
    this.lowPassNode = lowPass;
    this.notchNode = notch;
    this.modGainNode = modGain;
    this.lfoOsc = lfo;
    this.lfoDepth = lfoDepth;
    this.userGainNode = userGain;
    this.envelopeGainNode = envelope;
    this.limiterNode = limiter;
    this.isRunning = true;
  }

  public setProfile(
    profile: NoiseProfileId,
    volume: number,
    cutoffHz: number,
    gentleModulation: boolean
  ): void {
    if (!this.isRunning || !this.ctx) return;
    this.start(profile, volume, cutoffHz, gentleModulation);
  }

  public setVolume(volume: number): void {
    if (!this.ctx || !this.userGainNode) return;
    const now = this.ctx.currentTime;
    const target = this.mapVolumeToSafeGain(volume);
    this.userGainNode.gain.cancelScheduledValues(now);
    this.userGainNode.gain.setValueAtTime(Math.max(MIN_EXP_GAIN, this.userGainNode.gain.value), now);
    this.userGainNode.gain.exponentialRampToValueAtTime(target, now + 0.08);
  }

  public setCutoffHz(cutoffHz: number): void {
    if (!this.ctx || !this.lowPassNode) return;
    const now = this.ctx.currentTime;
    const target = Math.max(500, Math.min(8000, cutoffHz));
    this.lowPassNode.frequency.cancelScheduledValues(now);
    this.lowPassNode.frequency.setValueAtTime(Math.max(400, this.lowPassNode.frequency.value), now);
    this.lowPassNode.frequency.exponentialRampToValueAtTime(target, now + 0.1);
  }

  public setGentleModulation(enabled: boolean): void {
    if (!this.ctx || !this.notchNode || !this.lfoDepth || !this.modGainNode) return;
    const now = this.ctx.currentTime;
    this.notchNode.gain.setTargetAtTime(enabled ? -3.5 : 0, now, 0.12);
    this.lfoDepth.gain.setTargetAtTime(enabled ? 0.06 : 0.0, now, 0.12);
    this.modGainNode.gain.setTargetAtTime(enabled ? 0.94 : 1.0, now, 0.12);
  }

  public setTimerFade(gain01: number): void {
    if (!this.ctx || !this.envelopeGainNode) return;
    const now = this.ctx.currentTime;
    const target = Math.max(MIN_EXP_GAIN, Math.min(1, gain01));
    this.envelopeGainNode.gain.cancelScheduledValues(now);
    this.envelopeGainNode.gain.setValueAtTime(Math.max(MIN_EXP_GAIN, this.envelopeGainNode.gain.value), now);
    this.envelopeGainNode.gain.exponentialRampToValueAtTime(target, now + 0.45);
  }

  public stop(): void {
    if (!this.isRunning || !this.ctx || !this.envelopeGainNode) {
      this.stopImmediateNodes();
      return;
    }
    const now = this.ctx.currentTime;
    this.envelopeGainNode.gain.cancelScheduledValues(now);
    this.envelopeGainNode.gain.setValueAtTime(Math.max(MIN_EXP_GAIN, this.envelopeGainNode.gain.value), now);
    this.envelopeGainNode.gain.exponentialRampToValueAtTime(MIN_EXP_GAIN, now + 0.25);
    this.isRunning = false;

    const oldSource = this.sourceNode;
    const oldLfo = this.lfoOsc;
    window.setTimeout(() => {
      try {
        oldSource?.stop();
        oldSource?.disconnect();
        oldLfo?.stop();
        oldLfo?.disconnect();
      } catch {
        // Ignore already stopped nodes
      }
    }, 300);
  }

  private stopImmediateNodes(): void {
    try {
      this.sourceNode?.stop();
      this.sourceNode?.disconnect();
      this.lfoOsc?.stop();
      this.lfoOsc?.disconnect();
      this.lowPassNode?.disconnect();
      this.notchNode?.disconnect();
      this.modGainNode?.disconnect();
      this.lfoDepth?.disconnect();
      this.userGainNode?.disconnect();
      this.envelopeGainNode?.disconnect();
      this.limiterNode?.disconnect();
    } catch {
      // Ignore cleanup errors
    }
    this.sourceNode = null;
    this.lfoOsc = null;
    this.isRunning = false;
  }

  public dispose(): void {
    this.stopImmediateNodes();
    if (this.ctx) {
      void this.ctx.close();
      this.ctx = null;
    }
  }
}
