package com.example.lifequest.view

import android.content.Context
import android.graphics.drawable.LayerDrawable
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.example.lifequest.R
import com.example.lifequest.model.Boss

object BossArtwork {

    fun getPortrait(
        context: Context,
        bossId: String
    ): Int {

        return context.resources.getIdentifier(
            "boss_$bossId",
            "drawable",
            context.packageName
        )
    }

    fun bindArtwork(
        symbolView: TextView,
        boss: Boss
    ) {

        val context = symbolView.context

        val resourceId =
            getPortrait(context, boss.id)

        val frame = ContextCompat.getDrawable(
            context,
            R.drawable.bg_hero_portrait
        )

        val artwork =
            if (resourceId != 0) {

                ContextCompat.getDrawable(
                    context,
                    resourceId
                )

            } else {

                null
            }

        symbolView.contentDescription =
            boss.name

        if (frame != null && artwork != null) {

            val layers = LayerDrawable(
                arrayOf(frame, artwork)
            )

            val inset =
                (4 * context.resources
                    .displayMetrics.density).toInt()

            layers.setLayerInset(
                1,
                inset,
                inset,
                inset,
                inset
            )

            symbolView.background = layers

            symbolView.text = ""

        } else {

            symbolView.setBackgroundResource(
                R.drawable.bg_hero_portrait
            )

            symbolView.text = boss.symbol
        }
    }
}