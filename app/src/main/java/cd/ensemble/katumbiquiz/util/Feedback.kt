package cd.ensemble.katumbiquiz.util

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import cd.ensemble.katumbiquiz.R

/** Sounds and vibrations played during a game. Each can be turned off in the settings. */
class Feedback(context: Context) {
    private val pool = SoundPool.Builder().setMaxStreams(3).setAudioAttributes(
        AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()
    ).build()
    private val correct = pool.load(context, R.raw.correct, 1)
    private val wrong = pool.load(context, R.raw.wrong, 1)
    private val tick = pool.load(context, R.raw.tick, 1)

    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= 31) {
        (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
    } else {
        @Suppress("DEPRECATION") context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    var soundsOn = true
    var vibrationOn = true

    fun correct() { play(correct); vibrate(40) }
    fun wrong() { play(wrong); vibrate(longArrayOf(0, 60, 80, 60)) }
    fun tick() = play(tick, 0.6f)

    private fun play(id: Int, vol: Float = 1f) { if (soundsOn) pool.play(id, vol, vol, 1, 0, 1f) }

    private fun vibrate(ms: Long) {
        if (!vibrationOn) return
        val v = vibrator ?: return
        if (Build.VERSION.SDK_INT >= 26) v.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
        else @Suppress("DEPRECATION") v.vibrate(ms)
    }

    private fun vibrate(pattern: LongArray) {
        if (!vibrationOn) return
        val v = vibrator ?: return
        if (Build.VERSION.SDK_INT >= 26) v.vibrate(VibrationEffect.createWaveform(pattern, -1))
        else @Suppress("DEPRECATION") v.vibrate(pattern, -1)
    }
}
