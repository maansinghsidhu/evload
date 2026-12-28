package com.northfield.evload.data.local

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Upsert
import com.northfield.evload.domain.model.CalcMethod
import com.northfield.evload.domain.model.ConductorMaterial
import com.northfield.evload.domain.model.EvseAmperage
import com.northfield.evload.domain.model.PanelSurveyInput
import com.northfield.evload.domain.model.ServiceRating
import com.northfield.evload.domain.model.WiringMethod
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "panel_surveys")
data class PanelSurveyEntity(
    @PrimaryKey val id: String,
    val projectName: String,
    val address: String,
    val serviceRatingAmps: Int,
    val calcMethod: String,
    val homeSqFt: Int,
    val smallApplianceCircuits: Int,
    val hasLaundryCircuit: Boolean,
    val hasElectricRange: Boolean,
    val electricRangeVa: Int,
    val hasElectricDryer: Boolean,
    val electricDryerVa: Int,
    val hasWaterHeater: Boolean,
    val waterHeaterVa: Int,
    val hasPoolOrSpa: Boolean,
    val poolSpaVa: Int,
    val customApplianceVa: Int,
    val hvacCoolingVa: Int,
    val electricHeatVa: Int,
    val historicalPeakKw: Double,
    val evseAmps: Int,
    val evemsEnabled: Boolean,
    val conductorMaterial: String,
    val wiringMethod: String,
    val oneWayRunFeet: Int,
    val autoUpsizeForVoltageDrop: Boolean,
    val laborHours: Double,
    val hourlyLaborRate: Double,
    val permitFee: Double,
    val materialMarkupPercent: Double,
    val includePanelUpgradeAllowance: Boolean,
    val notes: String,
    val updatedAtEpochMs: Long,
) {
    fun toDomain(): PanelSurveyInput = PanelSurveyInput(
        id = id,
        projectName = projectName,
        address = address,
        serviceRating = ServiceRating.entries.firstOrNull { it.amps == serviceRatingAmps } ?: ServiceRating.A200,
        calcMethod = runCatching { CalcMethod.valueOf(calcMethod) }.getOrDefault(CalcMethod.NEC_220_82),
        homeSqFt = homeSqFt,
        smallApplianceCircuits = smallApplianceCircuits,
        hasLaundryCircuit = hasLaundryCircuit,
        hasElectricRange = hasElectricRange,
        electricRangeVa = electricRangeVa,
        hasElectricDryer = hasElectricDryer,
        electricDryerVa = electricDryerVa,
        hasWaterHeater = hasWaterHeater,
        waterHeaterVa = waterHeaterVa,
        hasPoolOrSpa = hasPoolOrSpa,
        poolSpaVa = poolSpaVa,
        customApplianceVa = customApplianceVa,
        hvacCoolingVa = hvacCoolingVa,
        electricHeatVa = electricHeatVa,
        historicalPeakKw = historicalPeakKw,
        evseAmperage = EvseAmperage.entries.firstOrNull { it.continuousAmps == evseAmps } ?: EvseAmperage.A48,
        evemsEnabled = evemsEnabled,
        conductorMaterial = runCatching { ConductorMaterial.valueOf(conductorMaterial) }
            .getOrDefault(ConductorMaterial.COPPER),
        wiringMethod = runCatching { WiringMethod.valueOf(wiringMethod) }
            .getOrDefault(WiringMethod.EMT_CONDUIT),
        oneWayRunFeet = oneWayRunFeet,
        autoUpsizeForVoltageDrop = autoUpsizeForVoltageDrop,
        laborHours = laborHours,
        hourlyLaborRate = hourlyLaborRate,
        permitFee = permitFee,
        materialMarkupPercent = materialMarkupPercent,
        includePanelUpgradeAllowance = includePanelUpgradeAllowance,
        notes = notes,
        updatedAtEpochMs = updatedAtEpochMs,
    )

    companion object {
        fun fromDomain(input: PanelSurveyInput): PanelSurveyEntity = PanelSurveyEntity(
            id = input.id,
            projectName = input.projectName,
            address = input.address,
            serviceRatingAmps = input.serviceRating.amps,
            calcMethod = input.calcMethod.name,
            homeSqFt = input.homeSqFt,
            smallApplianceCircuits = input.smallApplianceCircuits,
            hasLaundryCircuit = input.hasLaundryCircuit,
            hasElectricRange = input.hasElectricRange,
            electricRangeVa = input.electricRangeVa,
            hasElectricDryer = input.hasElectricDryer,
            electricDryerVa = input.electricDryerVa,
            hasWaterHeater = input.hasWaterHeater,
            waterHeaterVa = input.waterHeaterVa,
            hasPoolOrSpa = input.hasPoolOrSpa,
            poolSpaVa = input.poolSpaVa,
            customApplianceVa = input.customApplianceVa,
            hvacCoolingVa = input.hvacCoolingVa,
            electricHeatVa = input.electricHeatVa,
            historicalPeakKw = input.historicalPeakKw,
            evseAmps = input.evseAmperage.continuousAmps,
            evemsEnabled = input.evemsEnabled,
            conductorMaterial = input.conductorMaterial.name,
            wiringMethod = input.wiringMethod.name,
            oneWayRunFeet = input.oneWayRunFeet,
            autoUpsizeForVoltageDrop = input.autoUpsizeForVoltageDrop,
            laborHours = input.laborHours,
            hourlyLaborRate = input.hourlyLaborRate,
            permitFee = input.permitFee,
            materialMarkupPercent = input.materialMarkupPercent,
            includePanelUpgradeAllowance = input.includePanelUpgradeAllowance,
            notes = input.notes,
            updatedAtEpochMs = input.updatedAtEpochMs,
        )
    }
}

@Entity(
    tableName = "panel_breaker_slots",
    foreignKeys = [
        ForeignKey(
            entity = PanelSurveyEntity::class,
            parentColumns = ["id"],
            childColumns = ["survey_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["survey_id"])],
)
data class PanelBreakerSlotEntity(
    @PrimaryKey val slotId: String,
    @ColumnInfo(name = "survey_id") val surveyId: String,
    val label: String,
    val breakerAmps: Int,
    val isTwoPole240V: Boolean,
)

@Dao
interface PanelSurveyDao {
    @Query("SELECT * FROM panel_surveys ORDER BY updatedAtEpochMs DESC")
    fun observeAllSurveys(): Flow<List<PanelSurveyEntity>>

    @Query("SELECT * FROM panel_surveys ORDER BY updatedAtEpochMs DESC LIMIT 1")
    suspend fun getLatestSurvey(): PanelSurveyEntity?

    @Upsert
    suspend fun upsertSurvey(entity: PanelSurveyEntity)

    @Query("DELETE FROM panel_surveys WHERE id = :id")
    suspend fun deleteSurveyById(id: String)

    @Query("SELECT * FROM panel_breaker_slots WHERE survey_id = :surveyId ORDER BY label ASC")
    fun observeBreakerSlots(surveyId: String): Flow<List<PanelBreakerSlotEntity>>

    @Upsert
    suspend fun upsertBreakerSlots(slots: List<PanelBreakerSlotEntity>)
}

@Database(
    entities = [PanelSurveyEntity::class, PanelBreakerSlotEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class EvLoadDatabase : RoomDatabase() {
    abstract fun panelSurveyDao(): PanelSurveyDao
}
