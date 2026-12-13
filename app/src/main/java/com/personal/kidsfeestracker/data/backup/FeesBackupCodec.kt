package com.personal.kidsfeestracker.data.backup

import com.personal.kidsfeestracker.data.local.entity.FeePaymentEntity
import com.personal.kidsfeestracker.data.local.entity.KidEntity
import org.json.JSONArray
import org.json.JSONObject

data class FeesBackupPayload(
    val kids: List<KidEntity>,
    val feePayments: List<FeePaymentEntity>,
)

object FeesBackupCodec {
    const val FORMAT_VERSION = 1

    fun encode(payload: FeesBackupPayload, exportedAtEpochMillis: Long): String {
        val root = JSONObject()
        root.put("formatVersion", FORMAT_VERSION)
        root.put("exportedAtEpochMillis", exportedAtEpochMillis)
        root.put("kids", JSONArray(payload.kids.map(::kidToJson)))
        root.put("feePayments", JSONArray(payload.feePayments.map(::feeToJson)))
        return root.toString(2)
    }

    fun decode(json: String): Result<FeesBackupPayload> = runCatching {
        val root = JSONObject(json)
        val version = root.getInt("formatVersion")
        require(version == FORMAT_VERSION) { "Unsupported backup version $version." }
        val kids = root.getJSONArray("kids").mapJsonObjects(::kidFromJson)
        val fees = root.getJSONArray("feePayments").mapJsonObjects(::feeFromJson)
        FeesBackupPayload(kids, fees)
    }

    private inline fun <T> JSONArray.mapJsonObjects(crossinline block: (JSONObject) -> T): List<T> =
        (0 until length()).map { i -> block(getJSONObject(i)) }

    private fun kidToJson(k: KidEntity) = JSONObject().apply {
        put("id", k.id)
        put("name", k.name)
        put("annualInterestRateBasisPoints", k.annualInterestRateBasisPoints)
        put("createdAtEpochMillis", k.createdAtEpochMillis)
    }

    private fun kidFromJson(o: JSONObject) = KidEntity(
        id = o.getLong("id"),
        name = o.getString("name"),
        annualInterestRateBasisPoints = o.optInt("annualInterestRateBasisPoints", 700),
        createdAtEpochMillis = o.getLong("createdAtEpochMillis"),
    )

    private fun feeToJson(f: FeePaymentEntity) = JSONObject().apply {
        put("id", f.id)
        put("kidId", f.kidId)
        put("year", f.year)
        put("month", f.month)
        put("schoolName", f.schoolName)
        put("schoolClass", f.schoolClass)
        put("amountMinor", f.amountMinor)
        put("updatedAtEpochMillis", f.updatedAtEpochMillis)
    }

    private fun feeFromJson(o: JSONObject) = FeePaymentEntity(
        id = o.getLong("id"),
        kidId = o.getLong("kidId"),
        year = o.getInt("year"),
        month = o.getInt("month"),
        schoolName = o.optString("schoolName", ""),
        schoolClass = o.getString("schoolClass"),
        amountMinor = o.getLong("amountMinor"),
        updatedAtEpochMillis = o.getLong("updatedAtEpochMillis"),
    )
}