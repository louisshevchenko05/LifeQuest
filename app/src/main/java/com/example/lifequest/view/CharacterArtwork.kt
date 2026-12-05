package com.example.lifequest.view

import com.example.lifequest.R
import com.example.lifequest.model.HeroClass

object CharacterArtwork {

    fun getPortrait(heroClass: HeroClass): Int {

        return when (heroClass) {

            HeroClass.WARRIOR ->
                R.drawable.portrait_warrior

            HeroClass.MAGE ->
                R.drawable.portrait_mage

            HeroClass.RANGER ->
                R.drawable.portrait_ranger

            HeroClass.HEALER ->
                R.drawable.portrait_healer
        }
    }
}