package com.example.lifequest.model

data class Hero(

    val name: String,

    val heroClass: HeroClass,

    val level: Int = 1,

    val xp: Int = 0,

    val gold: Int = 0,

    val strength: Int = heroClass.strength,

    val knowledge: Int = heroClass.knowledge,

    val discipline: Int = heroClass.discipline,

    val endurance: Int = heroClass.endurance,

    val vitality: Int = heroClass.vitality,

    val creativity: Int = heroClass.creativity

) {

    val requiredXp: Int
        get() = 100 + 50 * (level - 1)

}