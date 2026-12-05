package com.example.lifequest.model

enum class HeroClass(
    val displayName: String,
    val symbol: String,
    val description: String,

    val strength: Int,
    val knowledge: Int,
    val discipline: Int,
    val endurance: Int,
    val vitality: Int,
    val creativity: Int,

    val specialty: QuestCategory
) {

    WARRIOR(
        "Warrior",
        "⚔️",
        "A powerful fighter who excels at physical challenges.",
        15, 5, 10, 12, 10, 5,
        QuestCategory.STRENGTH
    ),

    MAGE(
        "Mage",
        "🔮",
        "A scholar who grows stronger through learning.",
        5, 15, 10, 5, 8, 14,
        QuestCategory.KNOWLEDGE
    ),

    RANGER(
        "Ranger",
        "🏹",
        "An agile adventurer who thrives on exploration.",
        10, 8, 8, 15, 10, 6,
        QuestCategory.ENDURANCE
    ),

    HEALER(
        "Healer",
        "✨",
        "A guardian who values balance and well-being.",
        5, 10, 10, 7, 15, 10,
        QuestCategory.VITALITY
    )
}