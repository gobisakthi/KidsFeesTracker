package com.personal.kidsfeestracker.data.cloud

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.tasks.await

data class CloudFeesSnapshot(
    val payloadJson: String,
    val updatedAtEpochMillis: Long,
)

class CloudFeesPortfolioRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val collectionName: String = COLLECTION,
) {
    suspend fun fetch(uid: String): CloudFeesSnapshot? {
        val doc = firestore.collection(collectionName).document(uid).get().await()
        if (!doc.exists()) return null
        val json = doc.getString(FIELD_PAYLOAD) ?: return null
        val updated = doc.getLong(FIELD_UPDATED_AT) ?: 0L
        return CloudFeesSnapshot(payloadJson = json, updatedAtEpochMillis = updated)
    }

    suspend fun upload(uid: String, payloadJson: String, updatedAtEpochMillis: Long) {
        firestore.collection(collectionName).document(uid).set(
            mapOf(
                FIELD_PAYLOAD to payloadJson,
                FIELD_UPDATED_AT to updatedAtEpochMillis,
            ),
        ).await()
    }

    fun listen(uid: String, onSnapshot: (CloudFeesSnapshot?) -> Unit): ListenerRegistration =
        firestore.collection(collectionName).document(uid).addSnapshotListener { snapshot, _ ->
            if (snapshot == null || !snapshot.exists()) {
                onSnapshot(null)
                return@addSnapshotListener
            }
            val json = snapshot.getString(FIELD_PAYLOAD) ?: return@addSnapshotListener
            val updated = snapshot.getLong(FIELD_UPDATED_AT) ?: 0L
            onSnapshot(CloudFeesSnapshot(json, updated))
        }

    companion object {
        const val COLLECTION = "kids_fees_portfolio"
        private const val FIELD_PAYLOAD = "payloadJson"
        private const val FIELD_UPDATED_AT = "updatedAtEpochMillis"
    }
}