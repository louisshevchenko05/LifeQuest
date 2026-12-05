package com.example.lifequest.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.lifequest.model.Hero
import com.example.lifequest.model.HeroClass

@Entity(tableName = "heroes")
data class HeroEntity(

    @PrimaryKey
    val id: Int = 1,

    val name: String,
    val heroClass: String,

    val level: Int,
    val xp: Int,
    val gold: Int,

    val strength: Int,
    val knowledge: Int,
    val discipline: Int,
    val endurance: Int,
    val vitality: Int,
    val creativity: Int

) {

    fun toHero(): Hero {

        return Hero(

            name = name,
            heroClass = HeroClass.valueOf(heroClass),

            level = level,
            xp = xp,
            gold = gold,

            strength = strength,
            knowledge = knowledge,
            discipline = discipline,
            endurance = endurance,
            vitality = vitality,
            creativity = creativity
        )
    }

    companion object {

        fun fromHero(hero: Hero): HeroEntity {

            return HeroEntity(

                name = hero.name,
                heroClass = hero.heroClass.name,

                level = hero.level,
                xp = hero.xp,
                gold = hero.gold,

                strength = hero.strength,
                knowledge = hero.knowledge,
                discipline = hero.discipline,
                endurance = hero.endurance,
                vitality = hero.vitality,
                creativity = hero.creativity
            )
        }
    }
}