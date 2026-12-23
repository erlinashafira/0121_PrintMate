package com.example.printmate.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import com.example.printmate.data.model.Pelanggan
import com.example.printmate.viewmodel.PelangganViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PelangganListScreen(
    viewModel: PelangganViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToForm: (Pelanggan?) -> Unit
) {
    val state = viewModel.uiState
    var pelangganToDelete by remember { mutableStateOf<Pelanggan?>(null) }

    LaunchedEffect(Unit) {
        viewModel.loadPelanggan()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Kelola Pelanggan") },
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
                Icon(Icons.Default.Add, contentDescription = "Tambah Pelanggan")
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
                placeholder = { Text("Cari nama atau nomor HP...") },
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
                        Text("Data pelanggan tidak ditemukan")
                    }
                }
                else -> {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(state.list, key = { it.idPelanggan }) { item ->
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
                                            text = item.noHp,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Medium
                                        )
                                        if (!item.email.isNullOrBlank()) {
                                            Text(
                                                text = item.email,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        if (!item.alamat.isNullOrBlank()) {
                                            Text(
                                                text = item.alamat,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    IconButton(onClick = { onNavigateToForm(item) }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Ubah")
                                    }
                                    IconButton(onClick = { pelangganToDelete = item }) {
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

    pelangganToDelete?.let { item ->
        AlertDialog(
            onDismissRequest = { pelangganToDelete = null },
            title = { Text("Hapus Pelanggan") },
            text = { Text("Yakin ingin menghapus pelanggan \"${item.nama}\"?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deletePelanggan(item.idPelanggan)
                        pelangganToDelete = null
                    }
                ) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { pelangganToDelete = null }) {
                    Text("Batal")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PelangganFormScreen(
    viewModel: PelangganViewModel,
    pelangganId: Int,
    onNavigateBack: () -> Unit
) {
    val state = viewModel.uiState
    val isEdit = pelangganId > 0

    var nama by remember { mutableStateOf("") }
    var noHp by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var alamat by remember { mutableStateOf("") }

    LaunchedEffect(pelangganId) {
        viewModel.loadFormData(pelangganId)
    }

    LaunchedEffect(state.selectedPelanggan) {
        if (isEdit) {
            state.selectedPelanggan?.let { item ->
                nama = item.nama
                noHp = item.noHp
                email = item.email ?: ""
                alamat = item.alamat ?: ""
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEdit) "Ubah Pelanggan" else "Tambah Pelanggan") },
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
                onValueChange = { if (it.length <= 100) nama = it },
                label = { Text("Nama Pelanggan *") },
                placeholder = { Text("Contoh: Budi Santoso, BEM UMY") },
                isError = state.namaError != null,
                supportingText = {
                    Text(state.namaError ?: "${nama.length}/100 karakter")
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = noHp,
                onValueChange = { input ->
                    noHp = input.filterIndexed { index, ch ->
                        ch.isDigit() || (index == 0 && ch == '+')
                    }.take(16)
                },
                label = { Text("Nomor HP / WhatsApp *") },
                placeholder = { Text("Contoh: 081234567890") },
                isError = state.noHpError != null,
                supportingText = {
                    Text(state.noHpError ?: "Format 08... atau +628...")
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = email,
                onValueChange = { if (it.length <= 100) email = it },
                label = { Text("Email (Opsional)") },
                placeholder = { Text("Contoh: pelanggan@gmail.com") },
                isError = state.emailError != null,
                supportingText = {
                    state.emailError?.let { Text(it) }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = alamat,
                onValueChange = { if (it.length <= 255) alamat = it },
                label = { Text("Alamat (Opsional)") },
                placeholder = { Text("Contoh: Jl. Brawijaya, Kasihan, Bantul") },
                isError = state.alamatError != null,
                supportingText = {
                    Text(state.alamatError ?: "${alamat.length}/255 karakter")
                },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )

            Button(
                onClick = {
                    viewModel.savePelanggan(
                        idPelanggan = if (isEdit) pelangganId else null,
                        nama = nama,
                        noHp = noHp,
                        email = email,
                        alamat = alamat,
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
