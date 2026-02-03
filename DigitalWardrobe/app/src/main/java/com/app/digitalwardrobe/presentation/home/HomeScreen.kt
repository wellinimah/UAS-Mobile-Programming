package com.app.digitalwardrobe.presentation.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.app.digitalwardrobe.data.model.Outfit
import com.app.digitalwardrobe.data.model.UserData
import com.app.digitalwardrobe.presentation.components.OutfitCard
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    userData: UserData?,
    onFabClick: (String?) -> Unit,
    onSignOut: () -> Unit,
    viewModel: HomeViewModel = viewModel()
) {
    val outfitList by viewModel.outfits.collectAsState()
    var showProfileDialog by remember { mutableStateOf(false) }

    val darkBlue = Color(0xFF2C3E50)
    val lightBg = Color(0xFFF8F9FA)

    val mainTabs = listOf("Semua", "Atasan", "Bawahan", "Luaran", "Alas Kaki", "Aksesoris")
    val pagerState = rememberPagerState(pageCount = { mainTabs.size })
    val coroutineScope = rememberCoroutineScope()

    var selectedStyle by remember { mutableStateOf("Semua") }
    var isFavoriteFilterActive by remember { mutableStateOf(false) }

    var showFavDialog by remember { mutableStateOf(false) }
    var outfitToToggle by remember { mutableStateOf<Outfit?>(null) }

    LaunchedEffect(key1 = userData?.userId) {
        userData?.userId?.let { viewModel.getOutfits(it) }
    }

    if (showProfileDialog) {
        ProfileCardDialog(userData, outfitList, { showProfileDialog = false }, onSignOut)
    }

    if (showFavDialog && outfitToToggle != null) {
        val outfit = outfitToToggle!!
        AlertDialog(
            containerColor = Color.White,
            titleContentColor = darkBlue,
            textContentColor = Color.Gray,
            onDismissRequest = { showFavDialog = false },
            icon = { Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFFFD700)) },
            title = { Text(if (outfit.isFavorite) "Hapus Favorit?" else "Tambah Favorit?") },
            text = { Text("Ubah status favorit untuk '${outfit.name}'?") },
            confirmButton = {
                Button(
                    onClick = { viewModel.toggleFavorite(outfit); showFavDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = darkBlue)
                ) { Text("Ya", color = Color.White) }
            },
            dismissButton = {
                TextButton(onClick = { showFavDialog = false }) { Text("Batal", color = Color.Gray) }
            }
        )
    }

    Scaffold(
        containerColor = lightBg,
        topBar = {
            CenterAlignedTopAppBar(
                // [BARU] Icon Gantungan Baju di Kiri Atas
                navigationIcon = {
                    IconButton(onClick = { /* Aksi opsional, misal buka menu */ }) {
                        Icon(
                            imageVector = Icons.Default.Checkroom, // Icon Hanger
                            contentDescription = "Logo",
                            tint = darkBlue, // Warna Biru Gelap
                            modifier = Modifier.size(28.dp)
                        )
                    }
                },
                title = {
                    Text(
                        "My Wardrobe",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                        color = darkBlue
                    )
                },
                actions = {
                    Box(modifier = Modifier.padding(end = 16.dp)) {
                        AsyncImage(
                            model = ImageRequest.Builder(LocalContext.current)
                                .data(userData?.profilePictureUrl)
                                .crossfade(true)
                                .build(),
                            contentDescription = "Profile",
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .clickable { showProfileDialog = true },
                            contentScale = ContentScale.Crop,
                            error = rememberVectorPainter(Icons.Default.Person)
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Transparent)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onFabClick(null) },
                containerColor = darkBlue,
                contentColor = Color.White,
                shape = CircleShape
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah")
            }
        }
    ) { paddingValues ->
        Column(modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
        ) {

            val totalAsset = remember(outfitList) { outfitList.sumOf { it.price } }
            PremiumAssetCard(totalAsset = totalAsset, username = userData?.username)

            // TABS
            ScrollableTabRow(
                selectedTabIndex = pagerState.currentPage,
                edgePadding = 16.dp,
                containerColor = Color.Transparent,
                divider = {},
                indicator = { tabPositions ->
                    if (pagerState.currentPage < tabPositions.size) {
                        TabRowDefaults.Indicator(
                            Modifier
                                .tabIndicatorOffset(tabPositions[pagerState.currentPage])
                                .height(3.dp)
                                .clip(RoundedCornerShape(10.dp)),
                            color = darkBlue
                        )
                    }
                }
            ) {
                mainTabs.forEachIndexed { index, title ->
                    val isSelected = pagerState.currentPage == index
                    Tab(
                        selected = isSelected,
                        onClick = { coroutineScope.launch { pagerState.animateScrollToPage(index) } },
                        text = {
                            Text(
                                text = title,
                                fontWeight = if(isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if(isSelected) darkBlue else Color.Gray
                            )
                        }
                    )
                }
            }

            HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
                val currentTabType = mainTabs[page]
                val itemsInTab = remember(outfitList, currentTabType) {
                    if (currentTabType == "Semua") outfitList
                    else outfitList.filter { it.type.equals(currentTabType, ignoreCase = true) }
                }
                val styles = remember(itemsInTab) {
                    listOf("Semua") + itemsInTab.map { it.category }.filter { it.isNotBlank() }.distinct()
                }
                val finalDisplayList = remember(itemsInTab, selectedStyle, isFavoriteFilterActive) {
                    var result = itemsInTab
                    if (selectedStyle != "Semua") result = result.filter { it.category.equals(selectedStyle, ignoreCase = true) }
                    if (isFavoriteFilterActive) result = result.filter { it.isFavorite }
                    result
                }

                Column(modifier = Modifier.fillMaxSize()) {
                    // CHIPS
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            FilterChip(
                                selected = isFavoriteFilterActive,
                                onClick = { isFavoriteFilterActive = !isFavoriteFilterActive },
                                label = { Icon(Icons.Default.Star, null, tint = if(isFavoriteFilterActive) Color.White else darkBlue) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color(0xFFF1C40F),
                                    containerColor = Color.White
                                ),
                                border = FilterChipDefaults.filterChipBorder(enabled=true, selected=isFavoriteFilterActive, borderColor=Color.Transparent),
                                shape = CircleShape
                            )
                        }
                        items(styles) { style ->
                            val isSelected = selectedStyle == style
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedStyle = style },
                                label = {
                                    Text(
                                        style,
                                        color = if(isSelected) Color.White else darkBlue
                                    )
                                },
                                leadingIcon = if (isSelected) { { Icon(Icons.Default.Check, null, Modifier.size(16.dp), tint = Color.White) } } else null,
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = darkBlue,
                                    containerColor = Color.White
                                ),
                                border = FilterChipDefaults.filterChipBorder(enabled=true, selected=isSelected, borderColor=Color.Transparent),
                                shape = CircleShape
                            )
                        }
                    }

                    if (finalDisplayList.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.Close, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(48.dp))
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Tidak ada item ditemukan", color = Color.Gray)
                            }
                        }
                    } else {
                        LazyVerticalStaggeredGrid(
                            columns = StaggeredGridCells.Fixed(2),
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 100.dp),
                            verticalItemSpacing = 16.dp,
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(finalDisplayList) { outfit ->
                                OutfitCard(
                                    outfit = outfit,
                                    onClick = { onFabClick(outfit.id) },
                                    onFavoriteClick = {
                                        outfitToToggle = outfit
                                        showFavDialog = true
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// [Card Asset & Dialog Profil tetap sama]

@Composable
fun PremiumAssetCard(totalAsset: Double, username: String?) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp).height(140.dp),
        shape = RoundedCornerShape(24.dp), elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize().background(Brush.linearGradient(colors = listOf(Color(0xFF2C3E50), Color(0xFF4CA1AF))))) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(color = Color.White.copy(alpha = 0.1f), radius = size.height * 0.8f, center = androidx.compose.ui.geometry.Offset(size.width, 0f))
            }
            Column(modifier = Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.SpaceBetween) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                    Column {
                        Text("Total Aset Fashion", style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.7f))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Rp ${NumberFormat.getNumberInstance(Locale.GERMANY).format(totalAsset)}", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    Icon(Icons.Outlined.Notifications, null, tint = Color.White.copy(alpha = 0.7f))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                    Text("**** **** **** 2026", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.5f), letterSpacing = 2.sp, fontWeight = FontWeight.Medium)
                    Text((username?.split(" ")?.firstOrNull() ?: "USER").uppercase(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = Color.White, letterSpacing = 1.sp)
                }
            }
        }
    }
}

@Composable
fun ProfileCardDialog(userData: UserData?, outfitList: List<Outfit>, onDismiss: () -> Unit, onSignOut: () -> Unit) {
    val favorites = outfitList.filter { it.isFavorite }.take(3)
    Dialog(onDismissRequest = onDismiss) {
        Card(shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(0.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(modifier = Modifier.background(Brush.verticalGradient(colors = listOf(Color(0xFFE0EAFC), Color.White))).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) { Icon(Icons.Default.Close, "Close", modifier = Modifier.clickable { onDismiss() }, tint = Color.Black) }
                AsyncImage(model = userData?.profilePictureUrl, contentDescription = null, modifier = Modifier.size(80.dp).clip(CircleShape).background(Color.White), contentScale = ContentScale.Crop)
                Spacer(modifier = Modifier.height(12.dp))
                Text(userData?.username ?: "User", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.Black)
                Text("Fashion Enthusiast", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                Spacer(modifier = Modifier.height(24.dp))
                Text("TOP PICKS", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color(0xFF2C3E50), letterSpacing = 1.sp)
                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    favorites.getOrNull(0).let { FavoriteItemSlot(it?.type ?: "Pick 1", it) }
                    favorites.getOrNull(1).let { FavoriteItemSlot(it?.type ?: "Pick 2", it) }
                    favorites.getOrNull(2).let { FavoriteItemSlot(it?.type ?: "Pick 3", it) }
                }
                Spacer(modifier = Modifier.height(32.dp))
                Button(
                    onClick = {
                        onDismiss() // Tutup Instan
                        onSignOut() // Proses Logout Background
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE74C3C)),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Keluar", color = Color.White)
                }
            }
        }
    }
}

@Composable
fun FavoriteItemSlot(label: String, outfit: Outfit?) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(80.dp)) {
        Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.size(80.dp), elevation = CardDefaults.cardElevation(4.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
            if (outfit != null) AsyncImage(model = outfit.imageUrl, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            else Box(modifier = Modifier.fillMaxSize().background(Color(0xFFF1F2F6)), contentAlignment = Alignment.Center) { Icon(Icons.Default.Star, contentDescription = null, tint = Color.LightGray) }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = label, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, maxLines = 1, fontSize = 10.sp, color = Color.Gray)
    }
}

@Composable
fun rememberVectorPainter(image: androidx.compose.ui.graphics.vector.ImageVector) = androidx.compose.ui.graphics.vector.rememberVectorPainter(image)