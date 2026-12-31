package com.example.game.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.game.model.CarProject
import com.example.game.model.PartType
import kotlin.concurrent.thread
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

data class EngineAudioProfile(
    val running: Boolean = false,
    val rpm: Float = 900f,
    val beltSqueal: Float = 0f,
    val misfire: Float = 0f,
    val pistonKnock: Float = 0f,
    val gasketHiss: Float = 0f,
    val valveTick: Float = 0f,
    val alternatorWhine: Float = 0f,
    val weakStarter: Float = 0f,
    val exhaustLeak: Float = 0f,
    val sportExhaust: Boolean = false,
    val turboKit: Boolean = false
)

enum class GarageSfx {
    BOLT_RATCHET,
    GRINDER_SPARK,
    WELD_ARC,
    SPRAY_MIST,
    SCANNER_STEAM,
    CENSOR_BEEP,
    GLASS_CLINK,
    CASH_CHIME,
    POP_CLICK
}

private data class ActiveSfx(
    val type: GarageSfx,
    var ageSec: Float = 0f,
    val durationSec: Float
)

class GarageAudioEngine {

    private val sampleRate = 22050
    @Volatile private var alive = false
    @Volatile var muted = false
    @Volatile var profile: EngineAudioProfile = EngineAudioProfile()

    @Volatile
    var latestWaveform: FloatArray = FloatArray(48)

    private val activeSfxLock = Any()
    private val activeSfx = ArrayList<ActiveSfx>(8)
    private var audioThread: Thread? = null

    fun start() {
        if (alive) return
        alive = true
        audioThread = thread(name = "GarageAudioSynth", isDaemon = true) {
            runSynthLoop()
        }
    }

    fun stop() {
        alive = false
        audioThread = null
    }

    fun updateFromCar(car: CarProject?, running: Boolean, rpm: Float) {
        if (car == null || !running) {
            profile = EngineAudioProfile(running = false, rpm = rpm)
            return
        }
        val map = car.parts.associateBy { it.partType }
        fun defect(type: PartType): Float {
            val c = map[type]?.condition ?: 100
            return ((70 - c) / 70f).coerceIn(0f, 1f)
        }
        profile = EngineAudioProfile(
            running = true,
            rpm = rpm,
            beltSqueal = defect(PartType.DRIVE_BELT),
            misfire = defect(PartType.SPARK_PLUGS),
            pistonKnock = maxOf(defect(PartType.PISTONS_RINGS), defect(PartType.CRANKSHAFT_BEARINGS) * 0.85f),
            gasketHiss = defect(PartType.HEAD_GASKET),
            valveTick = defect(PartType.CAMSHAFT),
            alternatorWhine = defect(PartType.ALTERNATOR),
            weakStarter = maxOf(defect(PartType.BATTERY), defect(PartType.STARTER)),
            exhaustLeak = defect(PartType.EXHAUST_SYSTEM),
            sportExhaust = car.tuning.hasSportExhaust,
            turboKit = car.tuning.hasTurboKit
        )
    }

    fun playSfx(sfx: GarageSfx) {
        if (muted) return
        val dur = when (sfx) {
            GarageSfx.BOLT_RATCHET -> 0.16f
            GarageSfx.GRINDER_SPARK -> 0.34f
            GarageSfx.WELD_ARC -> 0.38f
            GarageSfx.SPRAY_MIST -> 0.32f
            GarageSfx.SCANNER_STEAM -> 0.65f
            GarageSfx.CENSOR_BEEP -> 0.38f
            GarageSfx.GLASS_CLINK -> 0.55f
            GarageSfx.CASH_CHIME -> 0.42f
            GarageSfx.POP_CLICK -> 0.08f
        }
        synchronized(activeSfxLock) {
            if (activeSfx.size > 6) activeSfx.removeAt(0)
            activeSfx.add(ActiveSfx(sfx, 0f, dur))
        }
    }

    private fun runSynthLoop() {
        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(1024)

        val track = runCatching {
            AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setSampleRate(sampleRate)
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(minBuf * 2)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()
        }.getOrNull() ?: return

        try {
            track.play()
            val chunkSamples = 512
            val pcm = ShortArray(chunkSamples)
            val wavePreview = FloatArray(48)
            val dt = 1f / sampleRate
            val rng = Random(42)

            var crankPhase = 0.0
            var beltPhase = 0.0
            var whinePhase = 0.0
            var turboPhase = 0.0
            var cylinderIndex = 0

            while (alive) {
                val p = profile
                val hasSfx: Boolean
                synchronized(activeSfxLock) { hasSfx = activeSfx.isNotEmpty() }

                if (muted || (!p.running && !hasSfx)) {
                    for (i in wavePreview.indices) wavePreview[i] = 0f
                    latestWaveform = wavePreview.copyOf()
                    Thread.sleep(35)
                    continue
                }

                val baseHz = (p.rpm / 60.0) * 2.0 // 4-cylinder firing frequency
                val twoPi = 2.0 * PI

                for (i in 0 until chunkSamples) {
                    var sample = 0.0

                    if (p.running) {
                        val prevCycle = (crankPhase / twoPi).toInt()
                        val wobble = if (p.weakStarter > 0.25f) {
                            1.0 - p.weakStarter * 0.16 * sin(crankPhase * 0.25)
                        } else 1.0
                        crankPhase += twoPi * baseHz * wobble * dt
                        val newCycle = (crankPhase / twoPi).toInt()
                        if (newCycle != prevCycle) {
                            cylinderIndex = (cylinderIndex + 1) % 4
                        }
                        val cycFrac = ((crankPhase % twoPi) / twoPi).toFloat()

                        // Cylinder combustion pulse (drops cylinder #3 if spark plugs misfire!)
                        val misfireDrop = if (p.misfire > 0.15f && cylinderIndex == 2) {
                            1.0 - p.misfire * 0.88
                        } else 1.0

                        // Smooth cartoon engine purr (deeper bass if sport exhaust!)
                        val bassGain = if (p.sportExhaust) 0.34 else 0.22
                        val engTone = (
                            sin(crankPhase) * bassGain +
                            sin(crankPhase * 2.0) * (if (p.sportExhaust) 0.16 else 0.09) +
                            sin(crankPhase * 0.5) * (if (p.sportExhaust) 0.18 else 0.06)
                        ) * misfireDrop
                        sample += engTone

                        // Exhaust leak rasp
                        if (p.exhaustLeak > 0.1f) {
                            val rasp = (rng.nextDouble() * 2.0 - 1.0) * 0.18 * p.exhaustLeak * (0.4 + 0.6 * sin(crankPhase))
                            sample += rasp
                        }

                        // 1. Belt squeal (unmistakable rhythmic high-pitched chirp)
                        if (p.beltSqueal > 0.1f) {
                            val sqFreq = 2150.0 + (p.rpm * 0.24) + sin(crankPhase * 0.5) * 140.0
                            beltPhase += twoPi * sqFreq * dt
                            val env = (0.45 + 0.55 * sin(crankPhase * 0.5)).coerceIn(0.0, 1.0)
                            sample += sin(beltPhase) * 0.15 * p.beltSqueal * env
                        }

                        // 2. Piston / Rod knock (sharp metallic thwack once per revolution!)
                        if (p.pistonKnock > 0.1f && cycFrac < 0.22f) {
                            val env = exp(-cycFrac * 26.0)
                            sample += sin(cycFrac * 260.0) * 0.38 * p.pistonKnock * env
                        }

                        // 3. Head gasket compression hiss / bubble
                        if (p.gasketHiss > 0.1f) {
                            val hissEnv = if (cycFrac in 0.3f..0.75f) 1.0 else 0.25
                            sample += (rng.nextDouble() * 2.0 - 1.0) * 0.16 * p.gasketHiss * hissEnv
                        }

                        // 4. Camshaft / Valve tick (crisp high metallic click)
                        if (p.valveTick > 0.1f && cycFrac < 0.08f) {
                            val tickEnv = exp(-cycFrac * 55.0)
                            sample += sin(cycFrac * 780.0) * 0.24 * p.valveTick * tickEnv
                        }

                        // 5. Alternator bearing whine
                        if (p.alternatorWhine > 0.1f) {
                            val wFreq = 680.0 + p.rpm * 0.35
                            whinePhase += twoPi * wFreq * dt
                            sample += sin(whinePhase) * 0.11 * p.alternatorWhine
                        }

                        // 6. Turbo Kit whistle above 2100 RPM!
                        if (p.turboKit && p.rpm > 1900f) {
                            val tBoost = ((p.rpm - 1900f) / 3000f).coerceIn(0f, 1f)
                            turboPhase += twoPi * (1600.0 + tBoost * 2400.0) * dt
                            sample += sin(turboPhase) * 0.08 * tBoost
                        }
                    }

                    // Mix one-shot dopamine SFX!
                    synchronized(activeSfxLock) {
                        val iter = activeSfx.iterator()
                        while (iter.hasNext()) {
                            val s = iter.next()
                            val t = s.ageSec
                            s.ageSec += dt
                            if (s.ageSec >= s.durationSec) {
                                iter.remove()
                                continue
                            }
                            val frac = t / s.durationSec
                            sample += synthSfxSample(s.type, t, frac, rng)
                        }
                    }

                    val clamped = sample.coerceIn(-0.95, 0.95)
                    pcm[i] = (clamped * 32767.0).toInt().toShort()

                    if (i % (chunkSamples / wavePreview.size) == 0) {
                        val wi = i / (chunkSamples / wavePreview.size)
                        if (wi in wavePreview.indices) {
                            wavePreview[wi] = clamped.toFloat()
                        }
                    }
                }

                latestWaveform = wavePreview.copyOf()
                track.write(pcm, 0, pcm.size)
            }
        } catch (_: Throwable) {
            // Gracefully handle audio focus / shutdown edge cases
        } finally {
            runCatching {
                track.stop()
                track.release()
            }
        }
    }

    private fun synthSfxSample(type: GarageSfx, t: Float, frac: Float, rng: Random): Double {
        val twoPi = 2.0 * PI
        return when (type) {
            GarageSfx.BOLT_RATCHET -> {
                val click = if ((t * 36f).toInt() % 2 == 0) 1.0 else 0.15
                sin(twoPi * 1450.0 * t) * 0.30 * click * (1.0 - frac)
            }
            GarageSfx.GRINDER_SPARK -> {
                val noise = (rng.nextDouble() * 2.0 - 1.0) * 0.25
                val saw = sin(twoPi * (420.0 + frac * 180.0) * t) * 0.22
                (noise + saw) * (1.0 - frac * 0.6)
            }
            GarageSfx.WELD_ARC -> {
                val crackle = if (rng.nextDouble() > 0.35) (rng.nextDouble() * 2.0 - 1.0) else 0.0
                (crackle * 0.35 + sin(twoPi * 120.0 * t) * 0.18) * (1.0 - frac * 0.5)
            }
            GarageSfx.SPRAY_MIST -> {
                val env = sin(frac * PI)
                (rng.nextDouble() * 2.0 - 1.0) * 0.20 * env
            }
            GarageSfx.SCANNER_STEAM -> {
                val env = sin(frac * PI)
                val shimmer = sin(twoPi * (580.0 + 340.0 * frac) * t) * 0.16
                val hiss = (rng.nextDouble() * 2.0 - 1.0) * 0.14
                (shimmer + hiss) * env
            }
            GarageSfx.CENSOR_BEEP -> {
                val env = if (frac < 0.08f) frac / 0.08 else if (frac > 0.9f) (1.0 - frac) / 0.1 else 1.0
                sin(twoPi * 1000.0 * t) * 0.28 * env
            }
            GarageSfx.GLASS_CLINK -> {
                val env = exp(-t * 8.5)
                (sin(twoPi * 2180.0 * t) * 0.28 + sin(twoPi * 3420.0 * t) * 0.20) * env
            }
            GarageSfx.CASH_CHIME -> {
                val freq = when {
                    frac < 0.25f -> 659.25 // E5
                    frac < 0.50f -> 830.61 // G#5
                    frac < 0.75f -> 987.77 // B5
                    else -> 1318.51        // E6
                }
                sin(twoPi * freq * t) * 0.28 * (1.0 - (frac % 0.25f) * 2.5).coerceAtLeast(0.15)
            }
            GarageSfx.POP_CLICK -> {
                sin(twoPi * (520.0 + frac * 480.0) * t) * 0.25 * (1.0 - frac)
            }
        }
    }
}
