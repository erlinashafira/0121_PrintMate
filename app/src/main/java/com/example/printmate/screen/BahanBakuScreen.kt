package com.example.printmate.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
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
import com.example.printmate.data.model.BahanBaku
import com.example.printmate.viewmodel.BahanBakuViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BahanBakuListScreen(
    viewModel: BahanBakuViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToForm: (BahanBaku?) -> Unit
) {
    val state = viewModel.uiState
    var bahanToDelete by remember { mutableStateOf<BahanBaku?>(null) }

    LaunchedEffect(Unit) {
        viewModel.loadBahanBaku()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Kelola Bahan Baku") },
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
                Icon(Icons.Default.Add, contentDescription = "Tambah Bahan Baku")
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
                placeholder = { Text("Cari nama bahan baku...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true
            )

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
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                ) {
                    Text(msg, modifier = Modifier.padding(12.dp))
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
                        Text("Data bahan baku tidak ditemukan")
                    }
                }
                else -> {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(state.list, key = { it.idBahanBaku }) { item ->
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
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "Stok: ${item.stok} ${item.satuan}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = if (item.stok == 0) {
                                                MaterialTheme.colorScheme.error
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            }
                                        )
                                    }
                                    IconButton(onClick = { onNavigateToForm(item) }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Ubah")
                                    }
                                    IconButton(onClick = { bahanToDelete = item }) {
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

    bahanToDelete?.let { item ->
        AlertDialog(
            onDismissRequest = { bahanToDelete = null },
            title = { Text("Hapus Bahan Baku") },
            text = { Text("Yakin ingin menghapus bahan baku \"${item.nama}\"?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteBahanBaku(item.idBahanBaku)
                        bahanToDelete = null
                    }
                ) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { bahanToDelete = null }) {
                    Text("Batal")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BahanBakuFormScreen(
    viewModel: BahanBakuViewModel,
    bahanBakuId: Int,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val state = viewModel.uiState
    val isEdit = bahanBakuId > 0
    var nama by remember { mutableStateOf("") }
    var satuan by remember { mutableStateOf("") }
    var stokText by remember { mutableStateOf("") }

    LaunchedEffect(bahanBakuId) {
        if (isEdit) {
            viewModel.loadBahanBakuById(bahanBakuId)
        } else {
            viewModel.clearFormState()
            nama = ""
            satuan = ""
            stokText = ""
        }
    }

    LaunchedEffect(state.selectedBahanBaku) {
        if (isEdit) {
            state.selectedBahanBaku?.let { item ->
                nama = item.nama
                satuan = item.satuan
                stokText = item.stok.toString()
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEdit) "Ubah Bahan Baku" else "Tambah Bahan Baku") },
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
                .padding(16.dp),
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
                onValueChange = { if (it.length <= 100) nama = it },
                label = { Text("Nama Bahan Baku *") },
                placeholder = { Text("Contoh: Kertas Vinyl A3+, Akrilik 3mm") },
                isError = state.namaError != null,
                supportingText = {
                    Text(state.namaError ?: "${nama.length}/100 karakter")
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = satuan,
                onValueChange = { if (it.length <= 30) satuan = it },
                label = { Text("Satuan *") },
                placeholder = { Text("Contoh: lembar, pcs, meter") },
                isError = state.satuanError != null,
                supportingText = {
                    Text(state.satuanError ?: "Hanya huruf (maks. 30 karakter)")
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = stokText,
                onValueChange = { input ->
                    // Kunci input hanya digit angka bulat maksimal 6 digit
                    stokText = input.filter { it.isDigit() }.take(6)
                },
                label = { Text("Stok Saat Ini *") },
                placeholder = { Text("Contoh: 50") },
                isError = state.stokError != null,
                supportingText = {
                    Text(state.stokError ?: "Angka bulat minimal 0 (diubah manual oleh Pengelola)")
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Button(
                onClick = {
                    viewModel.saveBahanBaku(
                        idBahanBaku = if (isEdit) bahanBakuId else null,
                        nama = nama,
                        satuan = satuan,
                        stokText = stokText,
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
