/**
 * XO Arena Sound Synthesizer (Web Audio API)
 * Generates crisp retro-futuristic sound effects locally without external audio assets.
 */
const SoundFX = (() => {
    let audioCtx = null;
    let muted = localStorage.getItem('xo_arena_muted') === 'true';

    function getContext() {
        if (!audioCtx) {
            const AudioContextClass = window.AudioContext || window.webkitAudioContext;
            if (AudioContextClass) {
                audioCtx = new AudioContextClass();
            }
        }
        if (audioCtx && audioCtx.state === 'suspended') {
            audioCtx.resume().catch(() => {});
        }
        return audioCtx;
    }

    function playTone(freq, duration, type = 'sine', volume = 0.12, delay = 0) {
        if (muted) return;
        const ctx = getContext();
        if (!ctx) return;

        const now = ctx.currentTime + delay;
        const osc = ctx.createOscillator();
        const gain = ctx.createGain();

        osc.type = type;
        osc.frequency.setValueAtTime(freq, now);

        gain.gain.setValueAtTime(0.001, now);
        gain.gain.exponentialRampToValueAtTime(volume, now + 0.015);
        gain.gain.exponentialRampToValueAtTime(0.001, now + duration);

        osc.connect(gain);
        gain.connect(ctx.destination);

        osc.start(now);
        osc.stop(now + duration + 0.02);
    }

    function playMove(mark) {
        if (mark === 'X') {
            playTone(540, 0.12, 'triangle', 0.14);
            playTone(720, 0.1, 'sine', 0.08, 0.04);
        } else {
            playTone(420, 0.13, 'sine', 0.14);
            playTone(620, 0.11, 'triangle', 0.08, 0.04);
        }
    }

    function playWin() {
        const notes = [523.25, 659.25, 783.99, 1046.5];
        notes.forEach((freq, idx) => {
            playTone(freq, 0.24, 'triangle', 0.14, idx * 0.08);
        });
    }

    function playDraw() {
        playTone(392, 0.16, 'sine', 0.11, 0);
        playTone(349.23, 0.22, 'sine', 0.11, 0.14);
    }

    function playError() {
        playTone(190, 0.18, 'sawtooth', 0.08);
    }

    function playClick() {
        playTone(660, 0.06, 'sine', 0.06);
    }

    function isMuted() {
        return muted;
    }

    function toggleMute() {
        muted = !muted;
        localStorage.setItem('xo_arena_muted', String(muted));
        if (!muted) {
            playClick();
        }
        return muted;
    }

    return {
        playMove,
        playWin,
        playDraw,
        playError,
        playClick,
        isMuted,
        toggleMute
    };
})();
