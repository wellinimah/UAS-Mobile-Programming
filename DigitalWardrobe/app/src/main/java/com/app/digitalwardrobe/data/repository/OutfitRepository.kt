package com.app.digitalwardrobe.data.repository

import com.app.digitalwardrobe.data.model.Outfit
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class OutfitRepository {
    private val firestore = FirebaseFirestore.getInstance()

    // [READ] Mengambil data secara Real-time
    fun getOutfits(userId: String): Flow<List<Outfit>> = callbackFlow {
        val collection = firestore.collection("users")
            .document(userId)
            .collection("outfits")
            .orderBy("createdAt", Query.Direction.DESCENDING)

        val snapshotListener = collection.addSnapshotListener { snapshot, e ->
            if (e != null) {
                close(e)
                return@addSnapshotListener
            }

            if (snapshot != null) {
                val outfits = snapshot.documents.mapNotNull { doc ->
                    doc.toObject(Outfit::class.java)?.copy(id = doc.id)
                }
                trySend(outfits)
            }
        }
        awaitClose { snapshotListener.remove() }
    }

    // [CREATE] Tambah Baju Baru
    suspend fun addOutfit(outfit: Outfit) {
        firestore.collection("users")
            .document(outfit.userId)
            .collection("outfits")
            .add(outfit)
            .await()
    }

    // [READ ONE] Ambil 1 data spesifik untuk diedit (INI BARU)
    suspend fun getOutfitById(userId: String, outfitId: String): Outfit? {
        return firestore.collection("users")
            .document(userId)
            .collection("outfits")
            .document(outfitId)
            .get()
            .await()
            .toObject(Outfit::class.java)?.copy(id = outfitId)
    }

    // [UPDATE] Edit Data Baju
    suspend fun updateOutfit(outfit: Outfit) {
        firestore.collection("users")
            .document(outfit.userId)
            .collection("outfits")
            .document(outfit.id)
            .set(outfit)
            .await()
    }

    // [DELETE] Hapus Baju
    suspend fun deleteOutfit(userId: String, outfitId: String) {
        firestore.collection("users")
            .document(userId)
            .collection("outfits")
            .document(outfitId)
            .delete()
            .await()
    }
}