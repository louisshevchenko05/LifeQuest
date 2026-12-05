package com.example.lifequest.view

import android.content.Context
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import com.example.lifequest.model.AdventureRegion

object RegionArtwork {

    fun getWorldMap(
        context: Context
    ): Int {

        return context.resources.getIdentifier(
            "map_world",
            "drawable",
            context.packageName
        )
    }

    fun getRegionImage(
        context: Context,
        regionId: String
    ): Int {

        return context.resources.getIdentifier(
            "region_$regionId",
            "drawable",
            context.packageName
        )
    }

    fun bindRegion(
        imageView: ImageView,
        symbolView: TextView,
        region: AdventureRegion
    ) {

        val imageResource = getRegionImage(
            imageView.context,
            region.id
        )

        symbolView.text = region.symbol

        if (imageResource != 0) {

            imageView.setImageResource(
                imageResource
            )

            imageView.contentDescription =
                region.name

            imageView.visibility =
                View.VISIBLE

            symbolView.visibility =
                View.GONE

        } else {

            imageView.setImageDrawable(null)

            imageView.visibility =
                View.GONE

            symbolView.visibility =
                View.VISIBLE
        }
    }
}