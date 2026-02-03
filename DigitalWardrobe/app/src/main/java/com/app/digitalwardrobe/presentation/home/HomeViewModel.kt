package com.app.digitalwardrobe.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.digitalwardrobe.data.model.Outfit
import com.app.digitalwardrobe.data.repository.OutfitRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HomeViewModel : ViewModel() {
    private val repository = OutfitRepository()

    private val _outfits = MutableStateFlow<List<Outfit>>(emptyList())
    val outfits = _outfits.asStateFlow()

    fun getOutfits(userId: String) {
        viewModelScope.launch {
            repository.getOutfits(userId).collect { daftarBaju ->
                _outfits.value = daftarBaju
            }
        }
    }

    // [BARU] Fungsi untuk mengubah status favorit
    fun toggleFavorite(outfit: Outfit) {
        viewModelScope.launch {
            val newStatus = !outfit.isFavorite
            // Update hanya field isFavorite, sisanya tetap
            repository.updateOutfit(outfit.copy(isFavorite = newStatus))
        }
    }
}