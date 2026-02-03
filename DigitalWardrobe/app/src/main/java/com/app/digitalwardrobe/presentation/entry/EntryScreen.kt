package com.app.digitalwardrobe.presentation.entry

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.app.digitalwardrobe.data.model.UserData
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EntryScreen(
    userData: UserData?,
    outfitId: String? = null,
    onNavigateBack: () -> Unit,
    viewModel: EntryViewModel = viewModel()
) {
    val context = LocalContext.current
    val isEditMode = outfitId != null

    // State UI
    var expandedType by remember { mutableStateOf(false) }
    val typeOptions = listOf("Atasan", "Bawahan", "Luaran", "Alas Kaki", "Aksesoris")
    val scrollState = rememberScrollState()

    // Warna Teks Gelap (untuk dipaksa tampil di background putih)
    val darkTextColor = Color(0xFF2C3E50)

    LaunchedEffect(key1 = outfitId) {
        if (userData != null) viewModel.loadOutfitIfEdit(userData.userId, outfitId)
    }

    LaunchedEffect(key1 = true) {
        viewModel.uiEvent.collectLatest { message ->
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            if (message.contains("Berhasil")) onNavigateBack()
        }
    }

    Scaffold(
        containerColor = Color(0xFFF8F9FA),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        if (isEditMode) "Edit Item" else "New Item",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.Black // Paksa Judul Hitam
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Kembali", tint = Color.Black)
                    }
                },
                actions = {
                    if (isEditMode) {
                        IconButton(onClick = { userData?.let { viewModel.deleteOutfit(it.userId) } }) {
                            Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = Color(0xFFE74C3C))
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Transparent)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(scrollState)
        ) {
            // [1] IMAGE PREVIEW SECTION
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
                    .padding(16.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                if (viewModel.imageUrl.isNotEmpty()) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(viewModel.imageUrl)
                            .crossfade(true)
                            .build(),
                        contentDescription = "Preview",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Image,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = Color.LightGray
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Preview Gambar", color = Color.Gray)
                    }
                }
            }

            // [2] FORM CONTAINER
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 32.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White), // Background Putih Paksa
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    Text(
                        text = "Informasi Produk",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = darkTextColor // Paksa Teks Judul Hitam
                    )

                    // INPUT NAMA
                    ModernTextField(
                        value = viewModel.name,
                        onValueChange = { viewModel.name = it },
                        label = "Nama Barang",
                        placeholder = "Contoh: Kemeja Putih"
                    )

                    // DROPDOWN JENIS
                    ExposedDropdownMenuBox(
                        expanded = expandedType,
                        onExpandedChange = { expandedType = !expandedType },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            readOnly = true,
                            value = viewModel.type,
                            onValueChange = { },
                            label = { Text("Jenis Outfit") },
                            trailingIcon = { Icon(Icons.Default.ArrowDropDown, null, tint = darkTextColor) },
                            // [PERBAIKAN] Memaksa warna teks menjadi gelap
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = darkTextColor,
                                unfocusedBorderColor = Color.LightGray,
                                focusedLabelColor = darkTextColor,
                                unfocusedLabelColor = Color.Gray,
                                focusedTextColor = darkTextColor, // TEKS INPUT HITAM
                                unfocusedTextColor = darkTextColor // TEKS INPUT HITAM
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.menuAnchor().fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = expandedType,
                            onDismissRequest = { expandedType = false },
                            modifier = Modifier.background(Color.White)
                        ) {
                            typeOptions.forEach { selectionOption ->
                                DropdownMenuItem(
                                    text = { Text(selectionOption, color = Color.Black) }, // Opsi Dropdown Hitam
                                    onClick = {
                                        viewModel.type = selectionOption
                                        expandedType = false
                                    }
                                )
                            }
                        }
                    }

                    // INPUT STYLE
                    ModernTextField(
                        value = viewModel.category,
                        onValueChange = { viewModel.category = it },
                        label = "Gaya / Style",
                        placeholder = "Contoh: Formal, Santai"
                    )

                    // INPUT HARGA
                    ModernTextField(
                        value = viewModel.price,
                        onValueChange = { viewModel.price = it },
                        label = "Harga Beli (Rp)",
                        placeholder = "0",
                        keyboardType = KeyboardType.Number
                    )

                    // INPUT URL
                    ModernTextField(
                        value = viewModel.imageUrl,
                        onValueChange = { viewModel.imageUrl = it },
                        label = "Link Gambar (URL)",
                        placeholder = "https://..."
                    )

                    Text(
                        text = "* Tips: Salin link gambar dari Google Images agar tampilan bagus.",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Gray
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // TOMBOL SIMPAN
                    Button(
                        onClick = { userData?.let { viewModel.saveOutfit(it.userId) } },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        contentPadding = PaddingValues()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(Color(0xFF2C3E50), Color(0xFF4CA1AF))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Save, contentDescription = null, tint = Color.White)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    if (isEditMode) "Update Changes" else "Save to Wardrobe",
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// [KOMPONEN] Custom TextField dengan Warna Teks yang DIPAKSA HITAM
@Composable
fun ModernTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    val darkColor = Color(0xFF2C3E50)

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = { Text(placeholder, color = Color.LightGray) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        // [PERBAIKAN] Warna Teks dipaksa gelap agar kontras dengan background putih
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = darkColor,
            unfocusedBorderColor = Color.LightGray,
            focusedLabelColor = darkColor,
            unfocusedLabelColor = Color.Gray,
            cursorColor = darkColor,
            focusedTextColor = darkColor,  // PENTING: Teks saat mengetik
            unfocusedTextColor = darkColor // PENTING: Teks saat diam
        )
    )
}