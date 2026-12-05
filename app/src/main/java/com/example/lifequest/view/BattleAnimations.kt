package com.example.lifequest.view

import android.animation.ObjectAnimator
import android.graphics.Color
import android.view.View
import android.widget.TextView

object BattleAnimations {

    private fun dp(
        view: View,
        value: Float
    ): Float {

        return value *
                view.resources.displayMetrics.density
    }

    fun attack(view: View) {

        ObjectAnimator.ofFloat(
            view,
            "translationX",
            0f,
            -dp(view, 9f),
            dp(view, 9f),
            -dp(view, 5f),
            dp(view, 5f),
            0f
        ).apply {

            duration = 280

            start()
        }
    }

    fun pulse(
        view: View,
        scale: Float = 1.12f
    ) {

        view.animate().cancel()

        view.scaleX = 1f
        view.scaleY = 1f

        view.animate()
            .scaleX(scale)
            .scaleY(scale)
            .setDuration(140)
            .withEndAction {

                view.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(180)
                    .start()
            }
            .start()
    }

    fun showDamage(
        textView: TextView,
        amount: Int,
        critical: Boolean = false
    ) {

        if (amount <= 0) return

        val message =
            if (critical) {

                "CRITICAL!\n-$amount"

            } else {

                "-$amount"
            }

        val color =
            if (critical) {

                Color.parseColor("#F1D99D")

            } else {

                Color.parseColor("#FF7777")
            }

        showFloatingText(
            textView,
            message,
            color
        )
    }

    fun showHealing(
        textView: TextView,
        amount: Int
    ) {

        if (amount <= 0) return

        showFloatingText(
            textView,
            "+$amount HP",
            Color.parseColor("#85E89D")
        )
    }

    fun showFloatingText(
        textView: TextView,
        message: String,
        color: Int
    ) {

        textView.animate().cancel()

        textView.text = message

        textView.setTextColor(color)

        textView.gravity =
            android.view.Gravity.CENTER

        textView.alpha = 1f

        textView.translationY = 0f

        textView.visibility = View.VISIBLE

        textView.animate()
            .translationY(-dp(textView, 36f))
            .alpha(0f)
            .setDuration(850)
            .withEndAction {

                textView.visibility = View.GONE
                textView.alpha = 1f
                textView.translationY = 0f
            }
            .start()
    }
}