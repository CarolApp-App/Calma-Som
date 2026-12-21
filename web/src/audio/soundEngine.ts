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
      const AudioCtx = window.AudioContext || (window as unknown as { webkitAudioContext: typeof AudioContext }).webkitAudioContext;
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
    const length = sampleRate * 4; // 4s seamless loop buffer
    const buffer = ctx.createBuffer(1, length, sampleRate);
    const data = buffer.getChannelData(0);

    if (profile === 'WHITE') {
      for (let i = 0; i < length; i++) {
        data[i] = (Math.random() * 2 - 1) * 0.42;
      }
    } else if (profile === 'PINK') {
      // Paul Kellet refined -3 dB/octave filter
      let b0 = 0, b1 = 0, b2 = 0, b3 = 0, b4 = 0, b5 = 0, b6 = 0;
      for (let i = 0; i < length; i++) {
        const white = Math.random() * 2 - 1;
        b0 = 0.99886 * b0 + white * 0.0555179;
        b1 = 0.99332 * b1 + white * 0.0750759;
        b2 = 0.96900 * b2 + white * 0.1538520;
        b3 = 0.86650 * b3 + white * 0.3104856;
        b4 = 0.55000 * b4 + white * 0.5329522;
        b5 = -0.7616 * b5 - white * 0.0168980;
        const pink = (b0 + b1 + b2 + b3 + b4 + b5 + b6 + white * 0.5362) * 0.11;
        b6 = white * 0.115926;
        data[i] = Math.max(-1, Math.min(1, pink * 0.85));
      }
    } else {
      // Leaky integrator Brown Noise (-6 dB/octave)
      let lastOut = 0;
      for (let i = 0; i < length; i++) {
        const white = Math.random() * 2 - 1;
        lastOut = (lastOut + 0.02 * white) / 1.02;
        data[i] = Math.max(-1, Math.min(1, lastOut * 3.4));
      }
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

    // Subtle anti-fatigue notch damping around 4 kHz
    const notch = ctx.createBiquadFilter();
    notch.type = 'peaking';
    notch.frequency.setValueAtTime(3800, now);
    notch.Q.setValueAtTime(1.1, now);
    notch.gain.setValueAtTime(gentleModulation ? -3.5 : 0, now);

    const modGain = ctx.createGain();
    modGain.gain.setValueAtTime(gentleModulation ? 0.92 : 1.0, now);

    const lfo = ctx.createOscillator();
    lfo.type = 'sine';
    lfo.frequency.setValueAtTime(0.13, now);
    const lfoDepth = ctx.createGain();
    lfoDepth.gain.setValueAtTime(gentleModulation ? 0.08 : 0.0, now);
    lfo.connect(lfoDepth);
    lfoDepth.connect(modGain.gain);
    lfo.start(now);

    const userGain = ctx.createGain();
    userGain.gain.setValueAtTime(this.mapVolumeToSafeGain(volume), now);

    const envelope = ctx.createGain();
    envelope.gain.setValueAtTime(MIN_EXP_GAIN, now);
    envelope.gain.exponentialRampToValueAtTime(1.0, now + 0.35);

    // Acoustic safety soft peak limiter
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
    // Soft restart with smooth ramp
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
    this.lfoDepth.gain.setTargetAtTime(enabled ? 0.08 : 0.0, now, 0.12);
    this.modGainNode.gain.setTargetAtTime(enabled ? 0.92 : 1.0, now, 0.12);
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
