package com.example.printmate.screen

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.printmate.data.model.Pesanan
import com.example.printmate.data.model.Produk
import com.example.printmate.viewmodel.PesananViewModel
import java.text.NumberFormat
import java.util.Locale

private val STATUS_LIST = listOf("Menunggu", "Diproses", "Selesai", "Dibatalkan")

private fun formatRupiah(amount: Double): String {
    val formatter = NumberFormat.getNumberInstance(Locale("id", "ID"))
    return "Rp ${formatter.format(amount.toLong())}"
}

private fun formatTanggal(raw: String?): String {
    if (raw.isNullOrBlank()) return "-"
    val datePart = raw.take(10)
    val parts = datePart.split("-")
    return if (parts.size == 3) "${parts[2]}-${parts[1]}-${parts[0]}" else datePart
}

@Composable
private fun StatusBadgeColor(status: String) = when (status) {
    "Menunggu" -> MaterialTheme.colorScheme.secondaryContainer
    "Diproses" -> MaterialTheme.colorScheme.primaryContainer
    "Selesai" -> MaterialTheme.colorScheme.tertiaryContainer
    else -> MaterialTheme.colorScheme.errorContainer
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PesananListScreen(
    viewModel: PesananViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToForm: () -> Unit,
    onNavigateToDetail: (Int) -> Unit
) {
    val state = viewModel.uiState
    var pesananToDelete by remember { mutableStateOf<Pesanan?>(null) }

    LaunchedEffect(Unit) {
        viewModel.loadPesanan()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Kelola Pesanan") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onNavigateToForm) {
                Icon(Icons.Default.Add, contentDescription = "Buat Pesanan")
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
                placeholder = { Text("Cari nama, no HP, atau ID pesanan...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true
            )

            Spacer(modifier = Modifier.height(8.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(listOf("Semua") + STATUS_LIST) { status ->
                    FilterChip(
                        selected = state.selectedFilterStatus == status,
                        onClick = { viewModel.onFilterStatusChange(status) },
                        label = { Text(status) }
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
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                state.list.isEmpty() -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Data pesanan tidak ditemukan")
                    }
                }
                else -> {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(state.list, key = { it.idPesanan }) { item ->
                            val canDelete = item.status == "Menunggu" || item.status == "Dibatalkan"
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onNavigateToDetail(item.idPesanan) }
                            ) {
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
                                                text = "Order #${item.idPesanan}",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Surface(
                                                color = StatusBadgeColor(item.status),
                                                shape = RoundedCornerShape(6.dp)
                                            ) {
                                                Text(
                                                    text = item.status,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "${item.namaPelanggan} (${item.noHpPelanggan})",
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                        Text(
                                            text = "${formatRupiah(item.totalHarga)} • ${item.jumlahItem} item • ${formatTanggal(item.tanggalPesan)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                    if (canDelete) {
                                        IconButton(onClick = { pesananToDelete = item }) {
                                            Icon(
                                                Icons.Default.Delete,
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
    }

    pesananToDelete?.let { item ->
        AlertDialog(
            onDismissRequest = { pesananToDelete = null },
            title = { Text("Hapus Pesanan") },
            text = {
                Text(
                    if (item.status == "Menunggu") {
                        "Yakin ingin menghapus Order #${item.idPesanan}? Stok bahan baku akan dikembalikan otomatis."
                    } else {
                        "Yakin ingin menghapus Order #${item.idPesanan}?"
                    }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deletePesanan(item.idPesanan)
                        pesananToDelete = null
                    }
                ) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { pesananToDelete = null }) {
                    Text("Batal")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PesananFormScreen(
    viewModel: PesananViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val state = viewModel.uiState

    var selectedPelangganId by remember { mutableIntStateOf(0) }
    var selectedPelangganName by remember { mutableStateOf("") }
    var expandedPelanggan by remember { mutableStateOf(false) }

    var selectedProduk by remember { mutableStateOf<Produk?>(null) }
    var expandedProduk by remember { mutableStateOf(false) }
    var jumlahText by remember { mutableStateOf("") }

    var catatan by remember { mutableStateOf("") }
    var desainUri by remember { mutableStateOf<String?>(null) }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: SecurityException) {
            }
            desainUri = uri.toString()
        }
    }

    LaunchedEffect(Unit) {
        viewModel.loadFormData()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Buat Pesanan Baru") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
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

            // Dropdown Pelanggan
            ExposedDropdownMenuBox(
                expanded = expandedPelanggan,
                onExpandedChange = { expandedPelanggan = !expandedPelanggan }
            ) {
                OutlinedTextField(
                    value = selectedPelangganName,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Pelanggan *") },
                    placeholder = { Text("Pilih pelanggan") },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedPelanggan)
                    },
                    isError = state.pelangganError != null,
                    supportingText = {
                        val helper = when {
                            state.pelangganError != null -> state.pelangganError
                            state.pelangganList.isEmpty() -> "Belum ada pelanggan, tambahkan dulu"
                            else -> null
                        }
                        helper?.let { Text(it) }
                    },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = expandedPelanggan,
                    onDismissRequest = { expandedPelanggan = false }
                ) {
                    state.pelangganList.forEach { pel ->
                        DropdownMenuItem(
                            text = { Text("${pel.nama} (${pel.noHp})") },
                            onClick = {
                                selectedPelangganId = pel.idPelanggan
                                selectedPelangganName = pel.nama
                                expandedPelanggan = false
                            }
                        )
                    }
                }
            }

            HorizontalDivider()

            Text(
                text = "Tambah Item Produk",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            // Dropdown Produk Tersedia
            ExposedDropdownMenuBox(
                expanded = expandedProduk,
                onExpandedChange = { expandedProduk = !expandedProduk }
            ) {
                OutlinedTextField(
                    value = selectedProduk?.nama ?: "",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Pilih Produk (Tersedia)") },
                    placeholder = { Text("Pilih produk yang dipesan") },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedProduk)
                    },
                    isError = state.itemProdukError != null,
                    supportingText = {
                        val helper = when {
                            state.itemProdukError != null -> state.itemProdukError
                            state.produkTersediaList.isEmpty() -> "Belum ada produk berstatus Tersedia"
                            selectedProduk != null -> {
                                val sisa = viewModel.remainingStockFor(selectedProduk!!.idBahanBaku)
                                "${formatRupiah(selectedProduk!!.harga)} | Min: ${selectedProduk!!.minimalOrder} | Sisa stok: $sisa ${selectedProduk!!.satuanBahanBaku}"
                            }
                            else -> null
                        }
                        helper?.let { Text(it) }
                    },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = expandedProduk,
                    onDismissRequest = { expandedProduk = false }
                ) {
                    state.produkTersediaList.forEach { prod ->
                        val sisa = viewModel.remainingStockFor(prod.idBahanBaku)
                        DropdownMenuItem(
                            text = {
                                Text("${prod.nama} - ${formatRupiah(prod.harga)} (Stok: $sisa)")
                            },
                            onClick = {
                                selectedProduk = prod
                                jumlahText = prod.minimalOrder.toString()
                                viewModel.clearItemErrors()
                                expandedProduk = false
                            }
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Top
            ) {
                OutlinedTextField(
                    value = jumlahText,
                    onValueChange = { input ->
                        jumlahText = input.filter { it.isDigit() }.take(6)
                        viewModel.clearItemErrors()
                    },
                    label = { Text("Jumlah") },
                    isError = state.itemJumlahError != null,
                    supportingText = {
                        state.itemJumlahError?.let { Text(it) }
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                Button(
                    onClick = {
                        val added = viewModel.addDraftItem(selectedProduk, jumlahText)
                        if (added) {
                            selectedProduk = null
                            jumlahText = ""
                        }
                    },
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Tambah")
                }
            }

            state.itemsError?.let { err ->
                Text(
                    text = err,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            // Daftar Item Draft
            if (state.draftItems.isNotEmpty()) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Daftar Item Pesanan",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        state.draftItems.forEach { item ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.namaProduk,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = "${item.jumlah} x ${formatRupiah(item.hargaSatuan)} = ${formatRupiah(item.subtotal)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = { viewModel.removeDraftItem(item.idProduk) }) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = "Hapus item",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                        HorizontalDivider()
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Total Harga", fontWeight = FontWeight.Bold)
                            Text(
                                text = formatRupiah(state.totalDraftHarga),
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            HorizontalDivider()

            // Pilih Gambar Desain Lokal (Opsional, Coil)
            OutlinedButton(
                onClick = { imagePickerLauncher.launch(arrayOf("image/*")) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Image, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (desainUri == null) "Lampirkan Gambar Desain (Opsional)" else "Ganti Gambar Desain")
            }

            desainUri?.let { uriStr ->
                Box(modifier = Modifier.fillMaxWidth()) {
                    AsyncImage(
                        model = Uri.parse(uriStr),
                        contentDescription = "Preview Desain",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                            .clip(RoundedCornerShape(8.dp))
                    )
                    TextButton(
                        onClick = { desainUri = null },
                        modifier = Modifier.align(Alignment.TopEnd)
                    ) {
                        Text("Hapus")
                    }
                }
            }

            OutlinedTextField(
                value = catatan,
                onValueChange = { if (it.length <= 500) catatan = it },
                label = { Text("Catatan Pesanan (Opsional)") },
                placeholder = { Text("Contoh: Laminasi doff, potong die cut") },
                isError = state.catatanError != null,
                supportingText = {
                    Text(state.catatanError ?: "${catatan.length}/500 karakter")
                },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )

            Button(
                onClick = {
                    viewModel.createPesanan(
                        idPelanggan = selectedPelangganId,
                        catatan = catatan,
                        desainUri = desainUri,
                        onSuccess = onNavigateBack
                    )
                },
                enabled = !state.isLoading,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (state.isLoading) "Menyimpan..." else "Simpan Pesanan")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PesananDetailScreen(
    viewModel: PesananViewModel,
    pesananId: Int,
    onNavigateBack: () -> Unit
) {
    val state = viewModel.uiState
    val order = state.selectedPesanan

    var selectedStatus by remember { mutableStateOf("Menunggu") }
    var confirmCancelDialog by remember { mutableStateOf(false) }
    var confirmDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(pesananId) {
        viewModel.loadDetail(pesananId)
    }

    LaunchedEffect(order?.status) {
        order?.let { selectedStatus = it.status }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail Order #$pesananId") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { padding ->
        if (state.isLoading && order == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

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

            state.successMessage?.let { msg ->
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = msg,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            order?.let { item ->
                val isFinalStatus = item.status == "Selesai" || item.status == "Dibatalkan"
                val canDelete = item.status == "Menunggu" || item.status == "Dibatalkan"

                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Informasi Pesanan",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text("Pelanggan: ${item.namaPelanggan}")
                        Text("No. HP: ${item.noHpPelanggan}")
                        Text("Tanggal: ${formatTanggal(item.tanggalPesan)}")
                        Text("Status Saat Ini: ${item.status}", fontWeight = FontWeight.Medium)
                        if (!item.catatan.isNullOrBlank()) {
                            Text("Catatan: ${item.catatan}")
                        }
                    }
                }

                if (!item.desainUri.isNullOrBlank()) {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "Referensi Desain",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            AsyncImage(
                                model = Uri.parse(item.desainUri),
                                contentDescription = "Gambar Desain Pesanan",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(180.dp)
                                    .clip(RoundedCornerShape(8.dp))
                            )
                        }
                    }
                }

                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Item Produk",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        item.details.forEach { d ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(d.namaProduk, fontWeight = FontWeight.Medium)
                                    Text(
                                        text = "${d.jumlah} x ${formatRupiah(d.hargaSatuan)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(formatRupiah(d.subtotal), fontWeight = FontWeight.Medium)
                            }
                        }
                        HorizontalDivider()
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Total Harga", fontWeight = FontWeight.Bold)
                            Text(
                                text = formatRupiah(item.totalHarga),
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                if (!isFinalStatus) {
                    val allowedNext = when (item.status) {
                        "Menunggu" -> listOf("Diproses", "Selesai", "Dibatalkan")
                        "Diproses" -> listOf("Selesai", "Dibatalkan")
                        else -> emptyList()
                    }
                    Text(
                        text = "Perbarui Status",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(allowedNext) { statusOpt ->
                            FilterChip(
                                selected = selectedStatus == statusOpt,
                                onClick = { selectedStatus = statusOpt },
                                label = { Text(statusOpt) }
                            )
                        }
                    }
                    Button(
                        onClick = {
                            if (selectedStatus == "Dibatalkan") {
                                confirmCancelDialog = true
                            } else {
                                viewModel.updateStatus(item.idPesanan, selectedStatus)
                            }
                        },
                        enabled = !state.isLoading && selectedStatus != item.status,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (state.isLoading) "Memproses..." else "Simpan Status")
                    }
                }

                if (canDelete) {
                    OutlinedButton(
                        onClick = { confirmDeleteDialog = true },
                        enabled = !state.isLoading,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Text("Hapus Pesanan")
                    }
                }
            }
        }
    }

    if (confirmCancelDialog && order != null) {
        AlertDialog(
            onDismissRequest = { confirmCancelDialog = false },
            title = { Text("Batalkan Pesanan") },
            text = {
                Text("Pesanan yang dibatalkan tidak bisa diubah kembali. Stok bahan baku akan dikembalikan otomatis.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.updateStatus(order.idPesanan, "Dibatalkan")
                        confirmCancelDialog = false
                    }
                ) {
                    Text("Ya, Batalkan", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmCancelDialog = false }) {
                    Text("Tutup")
                }
            }
        )
    }

    if (confirmDeleteDialog && order != null) {
        AlertDialog(
            onDismissRequest = { confirmDeleteDialog = false },
            title = { Text("Hapus Pesanan") },
            text = {
                Text(
                    if (order.status == "Menunggu") {
                        "Yakin ingin menghapus Order #${order.idPesanan}? Stok bahan baku akan dikembalikan otomatis."
                    } else {
                        "Yakin ingin menghapus Order #${order.idPesanan}?"
                    }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmDeleteDialog = false
                        viewModel.deletePesanan(order.idPesanan, onSuccess = onNavigateBack)
                    }
                ) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDeleteDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }
}
