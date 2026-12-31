package com.example.game.data

import com.example.game.model.CarProject
import com.example.game.model.CareerState
import com.example.game.model.EmpireExtraState
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GameRepository(private val dao: GarageDao) {

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()
    private val carAdapter = moshi.adapter(CarProject::class.java)
    private val empireAdapter = moshi.adapter(EmpireExtraState::class.java)

    val careerFlow: Flow<CareerState> = dao.observeCareer().map { entity ->
        entity?.toDomain() ?: CareerState()
    }

    val soldCarsFlow: Flow<List<SoldCarEntity>> = dao.observeSoldCars()

    suspend fun ensureInitialized() {
        if (dao.getCareerOnce() == null) {
            dao.saveCareer(CareerState().toEntity())
        }
    }

    suspend fun saveCareer(state: CareerState) {
        dao.saveCareer(state.toEntity())
    }

    suspend fun recordSoldCar(record: SoldCarEntity) {
        dao.insertSoldCar(record)
    }

    suspend fun resetCareer() {
        dao.clearSoldCars()
        dao.saveCareer(CareerState().toEntity())
    }

    private fun CareerEntity.toDomain(): CareerState {
        val car = activeCarJson?.let { json ->
            runCatching { carAdapter.fromJson(json) }.getOrNull()
        }
        val empire = empireJson?.let { json ->
            runCatching { empireAdapter.fromJson(json) }.getOrNull()
        } ?: EmpireExtraState()
        return CareerState(
            rubles = rubles,
            reputation = reputation,
            carsRestoredCount = carsRestoredCount,
            wrenchLevel = wrenchLevel,
            stillLevel = stillLevel,
            welderLevel = welderLevel,
            paintLevel = paintLevel,
            liftLevel = liftLevel,
            junkyardLevel = junkyardLevel,
            vaporCharge = vaporCharge,
            stillBatchProgress = stillBatchProgress,
            toastLuckBonusActive = toastLuckBonusActive,
            activeCar = car,
            empire = empire
        )
    }

    private fun CareerState.toEntity(): CareerEntity {
        val carJson = activeCar?.let { carAdapter.toJson(it) }
        val empJson = empireAdapter.toJson(empire)
        return CareerEntity(
            id = 1,
            rubles = rubles,
            reputation = reputation,
            carsRestoredCount = carsRestoredCount,
            wrenchLevel = wrenchLevel,
            stillLevel = stillLevel,
            welderLevel = welderLevel,
            paintLevel = paintLevel,
            liftLevel = liftLevel,
            junkyardLevel = junkyardLevel,
            vaporCharge = vaporCharge,
            stillBatchProgress = stillBatchProgress,
            toastLuckBonusActive = toastLuckBonusActive,
            activeCarJson = carJson,
            empireJson = empJson
        )
    }
}
