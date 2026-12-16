package com.example.printmate.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.printmate.data.model.Produk
import com.example.printmate.viewmodel.ProdukViewModel
import java.text.NumberFormat
import java.util.Locale

private fun formatRupiah(amount: Double): String {
    val formatter = NumberFormat.getNumberInstance(Locale("id", "ID"))
    return "Rp ${formatter.format(amount.toLong())}"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProdukListScreen(
    viewModel: ProdukViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToForm: (Produk?) -> Unit
) {
    val state = viewModel.uiState
    var produkToDelete by remember { mutableStateOf<Produk?>(null) }

    LaunchedEffect(Unit) {
        viewModel.loadInitialList()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Kelola Produk") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { onNavigateToForm(null) }) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Produk")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = viewModel::onSearchQueryChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Cari nama produk...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Filter Kategori (PRD-4)
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                item {
                    FilterChip(
                        selected = state.selectedFilterKategoriId == 0,
                        onClick = { viewModel.onFilterKategoriChange(0) },
                        label = { Text("Semua") }
                    )
                }
                items(state.kategoriList, key = { it.idKategori }) { kat ->
                    FilterChip(
                        selected = state.selectedFilterKategoriId == kat.idKategori,
                        onClick = { viewModel.onFilterKategoriChange(kat.idKategori) },
                        label = { Text(kat.nama) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            state.errorMessage?.let { error ->
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                ) {
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            when {
                state.isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
                state.list.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Data produk tidak ditemukan")
                    }
                }
                else -> {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(state.list, key = { it.idProduk }) { item ->
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.nama,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "${formatRupiah(item.harga)} • Min. order ${item.minimalOrder}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Medium
                                        )
                                        Text(
                                            text = "Kategori: ${item.namaKategori} | Bahan: ${item.namaBahanBaku}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = "Status: ${item.status}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (item.status == "Tersedia") {
                                                MaterialTheme.colorScheme.tertiary
                                            } else {
                                                MaterialTheme.colorScheme.error
                                            },
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                    IconButton(onClick = { onNavigateToForm(item) }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Ubah")
                                    }
                                    IconButton(onClick = { produkToDelete = item }) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Hapus",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    produkToDelete?.let { item ->
        AlertDialog(
            onDismissRequest = { produkToDelete = null },
            title = { Text("Hapus Produk") },
            text = { Text("Yakin ingin menghapus produk \"${item.nama}\"?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteProduk(item.idProduk)
                        produkToDelete = null
                    }
                ) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { produkToDelete = null }) {
                    Text("Batal")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProdukFormScreen(
    viewModel: ProdukViewModel,
    produkId: Int,
    onNavigateBack: () -> Unit
) {
    val state = viewModel.uiState
    val isEdit = produkId > 0

    var selectedKategoriId by remember { mutableIntStateOf(0) }
    var selectedKategoriName by remember { mutableStateOf("") }
    var expandedKategori by remember { mutableStateOf(false) }

    var selectedBahanId by remember { mutableIntStateOf(0) }
    var selectedBahanName by remember { mutableStateOf("") }
    var expandedBahan by remember { mutableStateOf(false) }

    var nama by remember { mutableStateOf("") }
    var hargaText by remember { mutableStateOf("") }
    var minimalOrderText by remember { mutableStateOf("1") }
    var status by remember { mutableStateOf("Tersedia") }
    var deskripsi by remember { mutableStateOf("") }

    LaunchedEffect(produkId) {
        viewModel.loadFormData(produkId)
    }

    LaunchedEffect(state.selectedProduk) {
        if (isEdit) {
            state.selectedProduk?.let { item ->
                selectedKategoriId = item.idKategori
                selectedKategoriName = item.namaKategori
                selectedBahanId = item.idBahanBaku
                selectedBahanName = item.namaBahanBaku
                nama = item.nama
                hargaText = item.harga.toLong().toString()
                minimalOrderText = item.minimalOrder.toString()
                status = item.status
                deskripsi = item.deskripsi ?: ""
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEdit) "Ubah Produk" else "Tambah Produk") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            state.errorMessage?.let { error ->
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            // Dropdown Kategori
            ExposedDropdownMenuBox(
                expanded = expandedKategori,
                onExpandedChange = { expandedKategori = !expandedKategori }
            ) {
                OutlinedTextField(
                    value = selectedKategoriName,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Kategori *") },
                    placeholder = { Text("Pilih kategori produk") },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedKategori)
                    },
                    isError = state.kategoriError != null,
                    supportingText = {
                        val helper = when {
                            state.kategoriError != null -> state.kategoriError
                            state.kategoriList.isEmpty() -> "Belum ada kategori, tambahkan kategori dulu"
                            else -> null
                        }
                        helper?.let { Text(it) }
                    },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = expandedKategori,
                    onDismissRequest = { expandedKategori = false }
                ) {
                    state.kategoriList.forEach { kat ->
                        DropdownMenuItem(
                            text = { Text(kat.nama) },
                            onClick = {
                                selectedKategoriId = kat.idKategori
                                selectedKategoriName = kat.nama
                                expandedKategori = false
                            }
                        )
                    }
                }
            }

            // Dropdown Bahan Baku
            ExposedDropdownMenuBox(
                expanded = expandedBahan,
                onExpandedChange = { expandedBahan = !expandedBahan }
            ) {
                OutlinedTextField(
                    value = selectedBahanName,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Bahan Baku Utama *") },
                    placeholder = { Text("Pilih bahan baku") },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedBahan)
                    },
                    isError = state.bahanBakuError != null,
                    supportingText = {
                        val helper = when {
                            state.bahanBakuError != null -> state.bahanBakuError
                            state.bahanBakuList.isEmpty() -> "Belum ada bahan baku, tambahkan bahan baku dulu"
                            else -> null
                        }
                        helper?.let { Text(it) }
                    },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = expandedBahan,
                    onDismissRequest = { expandedBahan = false }
                ) {
                    state.bahanBakuList.forEach { bahan ->
                        DropdownMenuItem(
                            text = { Text("${bahan.nama} (Stok: ${bahan.stok} ${bahan.satuan})") },
                            onClick = {
                                selectedBahanId = bahan.idBahanBaku
                                selectedBahanName = bahan.nama
                                expandedBahan = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = nama,
                onValueChange = { if (it.length <= 150) nama = it },
                label = { Text("Nama Produk *") },
                placeholder = { Text("Contoh: Stiker Vinyl Die Cut A6, Pin 44mm") },
                isError = state.namaError != null,
                supportingText = {
                    Text(state.namaError ?: "${nama.length}/150 karakter")
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = hargaText,
                onValueChange = { input ->
                    hargaText = input.filter { it.isDigit() }.take(9)
                },
                label = { Text("Harga Satuan (Rp) *") },
                placeholder = { Text("Contoh: 5000") },
                isError = state.hargaError != null,
                supportingText = {
                    val preview = hargaText.toLongOrNull()?.let { formatRupiah(it.toDouble()) }
                    Text(state.hargaError ?: (preview ?: "Minimal Rp 500 – Rp 100.000.000"))
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = minimalOrderText,
                onValueChange = { input ->
                    minimalOrderText = input.filter { it.isDigit() }.take(6)
                },
                label = { Text("Minimal Order *") },
                placeholder = { Text("Contoh: 10") },
                isError = state.minimalOrderError != null,
                supportingText = {
                    Text(state.minimalOrderError ?: "Angka bulat minimal 1")
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // Status Ketersediaan (PRD-2 & PRD-5)
            Text(
                text = "Status Ketersediaan *",
                style = MaterialTheme.typography.labelLarge
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Tersedia", "Tidak tersedia").forEach { option ->
                    FilterChip(
                        selected = status == option,
                        onClick = { status = option },
                        label = { Text(option) }
                    )
                }
            }

            OutlinedTextField(
                value = deskripsi,
                onValueChange = { if (it.length <= 500) deskripsi = it },
                label = { Text("Deskripsi / Spesifikasi (Opsional)") },
                isError = state.deskripsiError != null,
                supportingText = {
                    Text(state.deskripsiError ?: "${deskripsi.length}/500 karakter")
                },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )

            Button(
                onClick = {
                    viewModel.saveProduk(
                        idProduk = if (isEdit) produkId else null,
                        idKategori = selectedKategoriId,
                        idBahanBaku = selectedBahanId,
                        nama = nama,
                        deskripsi = deskripsi,
                        hargaText = hargaText,
                        minimalOrderText = minimalOrderText,
                        status = status,
                        onSuccess = onNavigateBack
                    )
                },
                enabled = !state.isLoading,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (state.isLoading) "Menyimpan..." else "Simpan")
            }
        }
    }
}
