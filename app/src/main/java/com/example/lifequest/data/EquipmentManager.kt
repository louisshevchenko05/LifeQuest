package com.example.lifequest.data

import android.content.Context
import androidx.room.withTransaction
import com.example.lifequest.data.database.EquippedItemEntity
import com.example.lifequest.data.database.HeroEntity
import com.example.lifequest.data.database.InventoryEntity
import com.example.lifequest.data.database.LifeQuestDatabase
import com.example.lifequest.model.EquipResult
import com.example.lifequest.model.Equipment
import com.example.lifequest.model.EquipmentType
import com.example.lifequest.model.PurchaseResult

class EquipmentManager(context: Context) {

    private val database =
        LifeQuestDatabase.getDatabase(context)

    private val heroDao =
        database.heroDao()

    private val inventoryDao =
        database.inventoryDao()

    private val equippedDao =
        database.equippedItemDao()

    fun getCatalog(): List<Equipment> {

        return EquipmentCatalog.items
    }

    suspend fun getOwnedIds(): Set<String> {

        return inventoryDao.getOwnedIds().toSet()
    }

    suspend fun getOwnedEquipment(): List<Equipment> {

        return inventoryDao.getAllItems().mapNotNull {

            EquipmentCatalog.getById(it.equipmentId)
        }
    }

    suspend fun purchaseEquipment(
        equipmentId: String
    ): PurchaseResult {

        return database.withTransaction<PurchaseResult> {

            val equipment =
                EquipmentCatalog.getById(equipmentId)
                    ?: return@withTransaction PurchaseResult.ITEM_NOT_FOUND

            val hero =
                heroDao.getHero()?.toHero()
                    ?: return@withTransaction PurchaseResult.HERO_NOT_FOUND

            if (inventoryDao.isOwned(equipmentId)) {
                return@withTransaction PurchaseResult.ALREADY_OWNED
            }

            if (hero.level < equipment.requiredLevel) {
                return@withTransaction PurchaseResult.LEVEL_TOO_LOW
            }

            if (hero.gold < equipment.price) {
                return@withTransaction PurchaseResult.INSUFFICIENT_GOLD
            }

            val updatedHero = hero.copy(
                gold = hero.gold - equipment.price
            )

            heroDao.saveHero(
                HeroEntity.fromHero(updatedHero)
            )

            inventoryDao.insertItem(
                InventoryEntity(
                    equipmentId = equipment.id,
                    purchasedAt = System.currentTimeMillis()
                )
            )

            PurchaseResult.SUCCESS
        }
    }
    suspend fun getEquippedEquipment():
            Map<EquipmentType, Equipment> {

        return equippedDao.getAllEquipped()
            .mapNotNull { record ->

                val equipment =
                    EquipmentCatalog.getById(
                        record.equipmentId
                    )

                if (equipment != null &&
                    equipment.type.name == record.slot
                ) {
                    equipment.type to equipment
                } else {
                    null
                }
            }
            .toMap()
    }

    suspend fun equipEquipment(
        equipmentId: String
    ): EquipResult {

        return database.withTransaction<EquipResult> {

            val equipment =
                EquipmentCatalog.getById(equipmentId)
                    ?: return@withTransaction EquipResult.ITEM_NOT_FOUND

            val hero =
                heroDao.getHero()?.toHero()
                    ?: return@withTransaction EquipResult.HERO_NOT_FOUND

            if (!inventoryDao.isOwned(equipmentId)) {
                return@withTransaction EquipResult.NOT_OWNED
            }

            if (hero.level < equipment.requiredLevel) {
                return@withTransaction EquipResult.LEVEL_TOO_LOW
            }

            val currentItem =
                equippedDao.getEquippedItem(
                    equipment.type.name
                )

            if (currentItem?.equipmentId == equipmentId) {
                return@withTransaction EquipResult.ALREADY_EQUIPPED
            }

            equippedDao.equipItem(
                EquippedItemEntity(
                    slot = equipment.type.name,
                    equipmentId = equipment.id
                )
            )

            EquipResult.SUCCESS
        }
    }

    suspend fun unequipEquipment(
        type: EquipmentType
    ) {

        equippedDao.unequipItem(type.name)
    }

    suspend fun unequipAll() {

        equippedDao.unequipAll()
    }
}