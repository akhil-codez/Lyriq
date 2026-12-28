package com.example.ui.components

import android.animation.ValueAnimator
import android.app.Activity
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import android.os.Build
import android.provider.Settings
import android.view.View
import android.view.ViewGroup
import android.view.animation.LinearInterpolator
import androidx.core.animation.doOnEnd
import androidx.core.view.doOnPreDraw
import com.example.R
import kotlin.math.PI
import kotlin.math.sin

/** Overlay the already-loading player, without delaying initialization or audio. */
internal fun Activity.showLyriqIntro() {
    if (Settings.Global.getFloat(contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f) return
    val intro = LyriqIntro(this)
    val fill = ViewGroup.LayoutParams.MATCH_PARENT
    addContentView(intro, ViewGroup.LayoutParams(fill, fill))
    if (Build.VERSION.SDK_INT >= 31) {
        splashScreen.setOnExitAnimationListener { it.remove() }
    }
    // Some launchers skip the system splash. Always start on the first app frame.
    intro.doOnPreDraw { intro.start() }
}

internal class LyriqIntro(context: Context) : View(context) {
    private val symbol = requireNotNull(context.getDrawable(R.drawable.ic_launcher_foreground)).mutate()
    private val word = requireNotNull(context.getDrawable(R.drawable.lyriq_word)).mutate()
    private val midnight = context.getColor(R.color.lyriq_midnight)
    private val glow = Paint().apply {
        shader = RadialGradient(0f, 0f, 216f, 0xFF173761.toInt(), midnight, Shader.TileMode.CLAMP)
    }
    private val pulse = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF8BCBFF.toInt()
        strokeWidth = 0.9f
        style = Paint.Style.STROKE
    }
    private val accent = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF83B4FF.toInt() }
    private var time = 0f
    private val clock = ValueAnimator.ofFloat(0f, 1230f).apply {
        duration = 1230L
        interpolator = LinearInterpolator()
        addUpdateListener { seek(it.animatedValue as Float) }
        doOnEnd { dismiss() }
    }

    init {
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
        setOnClickListener { dismiss() }
        val density = resources.displayMetrics.density
        val radius = (144 * density).toInt()
        symbol.setBounds(-radius, -radius, radius, radius)
        word.setBounds(0, 0, (129 * density).toInt(), (62 * density).toInt())
        word.setTint(0xFFF4F7FC.toInt())
    }

    fun start() {
        if (isAttachedToWindow) clock.start()
    }

    private fun dismiss() {
        (parent as? ViewGroup)?.removeView(this)
    }

    override fun onDetachedFromWindow() {
        clock.removeAllListeners()
        clock.cancel()
        super.onDetachedFromWindow()
    }

    internal fun seek(ms: Float) {
        time = ms
        alpha = 1f - smooth(990f, 1230f)
        invalidate()
    }

    private fun fraction(start: Float, end: Float) = ((time - start) / (end - start)).coerceIn(0f, 1f)

    private fun smooth(start: Float, end: Float): Float {
        val t = fraction(start, end)
        return t * t * (3f - 2f * t)
    }

    override fun onDraw(canvas: Canvas) {
        canvas.drawColor(midnight)
        val dp = resources.displayMetrics.density
        val settle = smooth(0f, 515f)
        canvas.save()
        canvas.translate(width / 2f, height / 2f)
        canvas.scale(dp, dp)
        canvas.translate(0f, -36f * settle)
        glow.alpha = (195 * smooth(0f, 360f)).toInt()
        canvas.drawCircle(0f, 0f, 216f, glow)

        // Two ripples radiate from the record as it settles above the lettering.
        for (beat in 0..1) {
            val phase = fraction(55f + 120f * beat, 745f + 120f * beat)
            pulse.alpha = (52 * sin(PI * phase) * (1 - phase)).toInt().coerceAtLeast(0)
            canvas.drawCircle(0f, 0f, 58f + 103f * phase, pulse)
        }
        canvas.save()
        val scale = (1f - 0.43f * settle) / dp
        canvas.scale(scale, scale)
        symbol.draw(canvas)
        canvas.restore()

        val reveal = smooth(290f, 640f)
        canvas.translate(-58.8f, 64f + 14f * (1 - reveal))
        canvas.scale(0.8f, 0.8f)
        canvas.save()
        canvas.scale(1f / dp, 1f / dp)
        word.alpha = (255 * reveal).toInt()
        word.draw(canvas)
        canvas.restore()

        val drop = smooth(500f, 690f)
        val bounce = sin(PI * fraction(690f, 855f)).toFloat()
        accent.alpha = (255 * drop).toInt()
        canvas.drawCircle(140.7f, 41.5f - 34 * (1 - drop) - 7 * bounce, 5.7f, accent)
        canvas.restore()
    }
}
