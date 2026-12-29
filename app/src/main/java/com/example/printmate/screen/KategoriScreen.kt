package com.example.printmate.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.unit.dp
import com.example.printmate.data.model.Kategori
import com.example.printmate.viewmodel.KategoriViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KategoriListScreen(
    viewModel: KategoriViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToForm: (Kategori?) -> Unit
) {
    val state = viewModel.uiState
    var kategoriToDelete by remember { mutableStateOf<Kategori?>(null) }

    LaunchedEffect(Unit) {
        viewModel.loadKategori()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Kelola Kategori") },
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
                Icon(Icons.Default.Add, contentDescription = "Tambah Kategori")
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
                placeholder = { Text("Cari nama kategori...") },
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
                        Text("Data kategori tidak ditemukan")
                    }
                }
                else -> {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(state.list, key = { it.idKategori }) { kategori ->
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = kategori.nama,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        if (!kategori.deskripsi.isNullOrBlank()) {
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = kategori.deskripsi,
                                                style = MaterialTheme.typography.bodyMedium
                                            )
                                        }
                                    }
                                    IconButton(onClick = { onNavigateToForm(kategori) }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Ubah")
                                    }
                                    IconButton(onClick = { kategoriToDelete = kategori }) {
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

    kategoriToDelete?.let { item ->
        AlertDialog(
            onDismissRequest = { kategoriToDelete = null },
            title = { Text("Hapus Kategori") },
            text = { Text("Yakin ingin menghapus kategori \"${item.nama}\"?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteKategori(item.idKategori)
                        kategoriToDelete = null
                    }
                ) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { kategoriToDelete = null }) {
                    Text("Batal")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KategoriFormScreen(
    viewModel: KategoriViewModel,
    kategoriId: Int,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val state = viewModel.uiState
    val isEdit = kategoriId > 0
    var nama by remember { mutableStateOf("") }
    var deskripsi by remember { mutableStateOf("") }

    LaunchedEffect(kategoriId) {
        if (isEdit) {
            viewModel.loadKategoriById(kategoriId)
        } else {
            viewModel.clearFormState()
            nama = ""
            deskripsi = ""
        }
    }

    LaunchedEffect(state.selectedKategori) {
        if (isEdit) {
            state.selectedKategori?.let { item ->
                nama = item.nama
                deskripsi = item.deskripsi ?: ""
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEdit) "Ubah Kategori" else "Tambah Kategori") },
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
                label = { Text("Nama Kategori *") },
                placeholder = { Text("Contoh: Stiker, Pin, Gantungan Kunci") },
                isError = state.namaError != null,
                supportingText = {
                    Text(state.namaError ?: "${nama.length}/100 karakter")
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = deskripsi,
                onValueChange = { if (it.length <= 500) deskripsi = it },
                label = { Text("Deskripsi (Opsional)") },
                isError = state.deskripsiError != null,
                supportingText = {
                    Text(state.deskripsiError ?: "${deskripsi.length}/500 karakter")
                },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )

            Button(
                onClick = {
                    viewModel.saveKategori(
                        idKategori = if (isEdit) kategoriId else null,
                        nama = nama,
                        deskripsi = deskripsi,
                        onSuccess = {
                            context.toast("kategori berhasil disimpan")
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
