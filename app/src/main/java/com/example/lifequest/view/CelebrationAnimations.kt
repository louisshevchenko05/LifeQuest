package com.example.lifequest.view

import android.animation.ValueAnimator
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.widget.TextView

object CelebrationAnimations {

    fun reveal(
        view: View,
        delay: Long = 0L
    ) {

        view.animate().cancel()

        view.alpha = 0f
        view.scaleX = 0.85f
        view.scaleY = 0.85f

        view.animate()
            .alpha(1f)
            .scaleX(1f)
            .scaleY(1f)
            .setStartDelay(delay)
            .setDuration(450L)
            .setInterpolator(
                DecelerateInterpolator()
            )
            .start()
    }

    fun celebrateSymbol(view: View) {

        view.animate().cancel()

        view.alpha = 1f
        view.scaleX = 0.5f
        view.scaleY = 0.5f
        view.rotation = -15f

        view.animate()
            .scaleX(1.18f)
            .scaleY(1.18f)
            .rotation(0f)
            .setDuration(350L)
            .withEndAction {

                view.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(200L)
                    .start()
            }
            .start()
    }

    fun countReward(
        textView: TextView,
        amount: Int
    ): ValueAnimator {

        textView.text = "+0"

        return ValueAnimator.ofInt(
            0,
            amount
        ).apply {

            duration = 700L

            interpolator =
                DecelerateInterpolator()

            addUpdateListener { animator ->

                val value =
                    animator.animatedValue as Int

                textView.text = "+$value"
            }

            start()
        }
    }
}