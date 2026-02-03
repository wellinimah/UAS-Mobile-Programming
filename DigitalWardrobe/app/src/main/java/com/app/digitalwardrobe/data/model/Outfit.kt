package com.app.digitalwardrobe.data.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.PropertyName

data class Outfit(
    val id: String = "",
    val userId: String = "",
    val name: String = "",

    val type: String = "",
    val category: String = "",

    val imageUrl: String = "",
    val price: Double = 0.0,

    // [PERBAIKAN UTAMA] Memaksa Firestore membaca field ini dengan benar
    @get:PropertyName("isFavorite")
    @set:PropertyName("isFavorite")
    var isFavorite: Boolean = false,

    val notes: String = "",
    val createdAt: Timestamp = Timestamp.now()
)