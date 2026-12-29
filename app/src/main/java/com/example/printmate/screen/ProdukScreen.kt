package com.example.printmate.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.printmate.data.model.Produk
import com.example.printmate.viewmodel.ProdukViewModel
import java.text.NumberFormat
import java.util.Locale

private val STATUS_PRODUK_LIST = listOf("Tersedia", "Tidak tersedia")

private fun formatRupiahProduk(amount: Double): String {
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

            state.successMessage?.let { msg ->
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                ) {
                    Text(
                        text = msg,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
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
                            val isAvailable = item.status == "Tersedia"
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                text = item.nama,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                modifier = Modifier.weight(1f, fill = false)
                                            )
                                            Surface(
                                                color = if (isAvailable) {
                                                    MaterialTheme.colorScheme.tertiaryContainer
                                                } else {
                                                    MaterialTheme.colorScheme.errorContainer
                                                },
                                                shape = RoundedCornerShape(6.dp)
                                            ) {
                                                Text(
                                                    text = item.status,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    modifier = Modifier.padding(
                                                        horizontal = 6.dp,
                                                        vertical = 2.dp
                                                    )
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "${item.namaKategori} • ${item.namaBahanBaku}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = "${formatRupiahProduk(item.harga)} • Min. order: ${item.minimalOrder}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Medium
                                        )
                                        if (!item.deskripsi.isNullOrBlank()) {
                                            Text(
                                                text = item.deskripsi,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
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
    val context = LocalContext.current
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
    var minimalOrderText by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("Tersedia") }
    var deskripsi by remember { mutableStateOf("") }

    LaunchedEffect(produkId) {
        viewModel.loadFormData(produkId)
    }

    LaunchedEffect(state.selectedProduk, state.kategoriList, state.bahanBakuList) {
        if (isEdit) {
            state.selectedProduk?.let { item ->
                if (nama.isEmpty()) nama = item.nama
                if (hargaText.isEmpty()) hargaText = item.harga.toLong().toString()
                if (minimalOrderText.isEmpty()) minimalOrderText = item.minimalOrder.toString()
                if (deskripsi.isEmpty()) deskripsi = item.deskripsi ?: ""
                if (selectedKategoriId == 0) {
                    selectedKategoriId = item.idKategori
                    selectedKategoriName = state.kategoriList
                        .firstOrNull { it.idKategori == item.idKategori }?.nama
                        ?: item.namaKategori
                }
                if (selectedBahanId == 0) {
                    selectedBahanId = item.idBahanBaku
                    selectedBahanName = state.bahanBakuList
                        .firstOrNull { it.idBahanBaku == item.idBahanBaku }?.nama
                        ?: item.namaBahanBaku
                }
                status = if (item.status in STATUS_PRODUK_LIST) item.status else "Tersedia"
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

            OutlinedTextField(
                value = nama,
                onValueChange = { if (it.length <= 150) nama = it },
                label = { Text("Nama Produk *") },
                placeholder = { Text("Contoh: Stiker Vinyl Die Cut A6") },
                isError = state.namaError != null,
                supportingText = {
                    Text(state.namaError ?: "${nama.length}/150 karakter")
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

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
                    placeholder = { Text("Pilih kategori") },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedKategori)
                    },
                    isError = state.kategoriError != null,
                    supportingText = {
                        val helper = when {
                            state.kategoriError != null -> state.kategoriError
                            state.kategoriList.isEmpty() -> "Belum ada kategori, tambahkan dulu"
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
                    label = { Text("Bahan Baku *") },
                    placeholder = { Text("Pilih bahan baku") },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedBahan)
                    },
                    isError = state.bahanBakuError != null,
                    supportingText = {
                        val helper = when {
                            state.bahanBakuError != null -> state.bahanBakuError
                            state.bahanBakuList.isEmpty() -> "Belum ada bahan baku, tambahkan dulu"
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
                            text = { Text("${bahan.nama} (Stok: ${bahan.stok.toInt()} ${bahan.satuan})") },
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
                value = hargaText,
                onValueChange = { input ->
                    hargaText = input.filter { it.isDigit() }.take(9)
                },
                label = { Text("Harga Satuan (Rp) *") },
                placeholder = { Text("Contoh: 15000") },
                isError = state.hargaError != null,
                supportingText = {
                    Text(state.hargaError ?: "Angka lebih dari 0 (maks Rp 100.000.000)")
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

            Text(
                text = "Status Ketersediaan *",
                style = MaterialTheme.typography.labelLarge
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(STATUS_PRODUK_LIST) { statusOpt ->
                    FilterChip(
                        selected = status == statusOpt,
                        onClick = { status = statusOpt },
                        label = { Text(statusOpt) }
                    )
                }
            }

            OutlinedTextField(
                value = deskripsi,
                onValueChange = { if (it.length <= 500) deskripsi = it },
                label = { Text("Deskripsi (Opsional)") },
                placeholder = { Text("Spesifikasi ukuran, finishing, atau keterangan produk") },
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
                        onSuccess = {
                            context.toast("Kategori berhasil disimpan")
                            onNavigateBack()
                        }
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
