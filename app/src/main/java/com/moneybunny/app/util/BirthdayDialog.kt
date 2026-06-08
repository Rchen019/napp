package com.moneybunny.app.util

import android.app.Dialog
import android.content.Context
import android.graphics.*
import android.os.Bundle
import android.view.*
import android.view.animation.*
import android.widget.*
import androidx.fragment.app.DialogFragment
import com.moneybunny.app.R

/**
 * A one-time birthday surprise dialog shown on first app launch.
 * Uses SharedPreferences to ensure it only appears once.
 */
class BirthdayDialog : DialogFragment() {

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = Dialog(requireContext(), R.style.BirthdayDialogTheme)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(R.layout.dialog_birthday)
        dialog.window?.apply {
            setBackgroundDrawableResource(android.R.color.transparent)
            setLayout(
                (resources.displayMetrics.widthPixels * 0.88).toInt(),
                WindowManager.LayoutParams.WRAP_CONTENT
            )
        }
        dialog.setCancelable(false)

        // Animate the heart emoji
        val ivHeart = dialog.findViewById<TextView>(R.id.tvHeart)
        val pulse = AnimationUtils.loadAnimation(requireContext(), R.anim.pulse)
        ivHeart.startAnimation(pulse)

        // Confetti canvas
        val confetti = dialog.findViewById<ConfettiView>(R.id.confettiView)
        confetti.start()

        dialog.findViewById<Button>(R.id.btnClose).setOnClickListener {
            dismiss()
        }

        return dialog
    }

    companion object {
        private const val PREF_KEY = "birthday_shown_2025"

        fun showIfNeeded(context: Context, fragmentManager: androidx.fragment.app.FragmentManager) {
            val prefs = context.getSharedPreferences("moneybunny_prefs", Context.MODE_PRIVATE)
            if (!prefs.getBoolean(PREF_KEY, false)) {
                prefs.edit().putBoolean(PREF_KEY, true).apply()
                BirthdayDialog().show(fragmentManager, "birthday")
            }
        }
    }
}

/**
 * Lightweight confetti view drawn on a Canvas – no third-party library needed.
 */
class ConfettiView(context: Context, attrs: android.util.AttributeSet? = null) : View(context, attrs) {

    data class Particle(
        var x: Float, var y: Float,
        val color: Int,
        val size: Float,
        var vy: Float,
        var vx: Float,
        var rotation: Float,
        var rotSpeed: Float,
        var alpha: Int = 255
    )

    private val particles = mutableListOf<Particle>()
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val random = java.util.Random()
    private val colors = intArrayOf(
        Color.parseColor("#FF8FA3"), Color.parseColor("#FFCE73"),
        Color.parseColor("#7EC8A4"), Color.parseColor("#C9AAFF"),
        Color.parseColor("#7EC8E3"), Color.parseColor("#FFB3C1")
    )
    private var running = false
    private val handler = android.os.Handler(android.os.Looper.getMainLooper())

    fun start() {
        running = true
        repeat(60) { spawnParticle() }
        tick()
    }

    private fun spawnParticle() {
        particles.add(
            Particle(
                x        = random.nextFloat() * 800f,
                y        = -random.nextFloat() * 200f,
                color    = colors[random.nextInt(colors.size)],
                size     = 8f + random.nextFloat() * 12f,
                vy       = 2f + random.nextFloat() * 3f,
                vx       = -1.5f + random.nextFloat() * 3f,
                rotation = random.nextFloat() * 360f,
                rotSpeed = -3f + random.nextFloat() * 6f
            )
        )
    }

    private fun tick() {
        if (!running) return
        particles.forEach { p ->
            p.x        += p.vx
            p.y        += p.vy
            p.rotation += p.rotSpeed
            if (p.y > height + 20) { p.y = -20f; p.x = random.nextFloat() * width }
        }
        invalidate()
        handler.postDelayed({ tick() }, 16)
    }

    override fun onDraw(canvas: Canvas) {
        particles.forEach { p ->
            paint.color = p.color
            canvas.save()
            canvas.translate(p.x, p.y)
            canvas.rotate(p.rotation)
            canvas.drawRect(-p.size / 2, -p.size / 3, p.size / 2, p.size / 3, paint)
            canvas.restore()
        }
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        running = false
        handler.removeCallbacksAndMessages(null)
    }
}
