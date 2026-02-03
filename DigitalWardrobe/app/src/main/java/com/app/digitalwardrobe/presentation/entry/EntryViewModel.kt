package com.app.digitalwardrobe.presentation.entry

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.digitalwardrobe.data.model.Outfit
import com.app.digitalwardrobe.data.repository.OutfitRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch

class EntryViewModel : ViewModel() {
    private val repository = OutfitRepository()

    private val _uiEvent = MutableSharedFlow<String>()
    val uiEvent = _uiEvent.asSharedFlow()

    var name by mutableStateOf("")
    var type by mutableStateOf("Atasan")
    var category by mutableStateOf("")
    var price by mutableStateOf("")
    var imageUrl by mutableStateOf("")

    // Kita tetap butuh variable ini untuk menampung data lama dari database
    // Meskipun tidak ada tombol untuk mengubahnya di EntryScreen
    private var existingIsFavorite = false

    private var currentOutfitId: String? = null
    private var originalCreatedAt: com.google.firebase.Timestamp? = null

    fun loadOutfitIfEdit(userId: String, outfitId: String?) {
        if (outfitId == null) {
            currentOutfitId = null
            originalCreatedAt = null
            name = ""
            type = "Atasan"
            category = ""
            price = ""
            imageUrl = ""
            existingIsFavorite = false // Default False untuk barang baru
            return
        }

        currentOutfitId = outfitId
        viewModelScope.launch {
            val outfit = repository.getOutfitById(userId, outfitId)
            outfit?.let {
                name = it.name
                type = if (it.type.isBlank()) "Atasan" else it.type
                category = it.category
                price = it.price.toInt().toString()
                imageUrl = it.imageUrl
                existingIsFavorite = it.isFavorite // Simpan status favorit lama
                originalCreatedAt = it.createdAt
            }
        }
    }

    fun saveOutfit(userId: String) {
        viewModelScope.launch {
            if (name.isBlank()) {
                _uiEvent.emit("Nama wajib diisi!")
                return@launch
            }
            if (type.isBlank()) type = "Atasan"

            val finalImageUrl = if (imageUrl.isBlank()) {
                "https://source.unsplash.com/random/300x400/?fashion,${type}"
            } else {
                imageUrl
            }

            val timestamp = originalCreatedAt ?: com.google.firebase.Timestamp.now()

            val outfit = Outfit(
                id = currentOutfitId ?: "",
                userId = userId,
                name = name,
                type = type,
                category = category,
                price = price.toDoubleOrNull() ?: 0.0,
                imageUrl = finalImageUrl,
                isFavorite = existingIsFavorite, // Gunakan status yang ada (jangan direset)
                createdAt = timestamp
            )

            try {
                if (currentOutfitId == null) {
                    repository.addOutfit(outfit)
                    _uiEvent.emit("Berhasil disimpan!")
                } else {
                    repository.updateOutfit(outfit)
                    _uiEvent.emit("Berhasil diupdate!")
                }
            } catch (e: Exception) {
                _uiEvent.emit("Error: ${e.message}")
            }
        }
    }

    fun deleteOutfit(userId: String) {
        val id = currentOutfitId ?: return
        viewModelScope.launch {
            try {
                repository.deleteOutfit(userId, id)
                _uiEvent.emit("Berhasil dihapus!")
            } catch (e: Exception) {
                _uiEvent.emit("Gagal hapus: ${e.message}")
            }
        }
    }
}