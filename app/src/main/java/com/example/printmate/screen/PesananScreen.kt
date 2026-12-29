package com.example.printmate.screen

import android.net.Uri
import android.widget.Toast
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
import androidx.compose.material.icons.filled.BrokenImage
import androidx.compose.material.icons.filled.DateRange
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
import com.example.printmate.data.local.LocalImageStorage
import com.example.printmate.data.model.Pelanggan
import com.example.printmate.data.model.Pesanan
import com.example.printmate.data.model.Produk
import com.example.printmate.viewmodel.PesananViewModel
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private val STATUS_LIST = listOf("Diterima", "Produksi", "Selesai", "Diambil")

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

private fun millisToIsoDate(millis: Long): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    sdf.timeZone = TimeZone.getTimeZone("UTC")
    return sdf.format(Date(millis))
}

private fun isoDateToMillis(iso: String): Long? {
    if (iso.isBlank()) return null
    return try {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        sdf.parse(iso.take(10))?.time
    } catch (_: Exception) {
        null
    }
}

@Composable
private fun StatusBadgeColor(status: String) = when (status) {
    "Diterima" -> MaterialTheme.colorScheme.secondaryContainer
    "Produksi" -> MaterialTheme.colorScheme.primaryContainer
    "Selesai" -> MaterialTheme.colorScheme.tertiaryContainer
    "Diambil" -> MaterialTheme.colorScheme.surfaceVariant
    else -> MaterialTheme.colorScheme.surfaceVariant
}

@Composable
private fun DesainImagePreview(
    path: String?,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val file = remember(path) { LocalImageStorage.existingFile(path) }
    var loadFailed by remember(path) { mutableStateOf(false) }

    if (file == null || loadFailed) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant,
            shape = RoundedCornerShape(8.dp),
            modifier = modifier
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.BrokenImage,
                    contentDescription = "Gambar pengganti",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Gambar desain tidak ditemukan",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    } else {
        AsyncImage(
            model = file,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            onError = { loadFailed = true },
            modifier = modifier.clip(RoundedCornerShape(8.dp))
        )
    }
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
                placeholder = { Text("Cari nama pelanggan...") },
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
                                            text = item.namaPelanggan,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Medium
                                        )
                                        Text(
                                            text = formatRupiah(item.totalHarga),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = "Target: ${formatTanggal(item.tanggalTarget)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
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

    pesananToDelete?.let { item ->
        AlertDialog(
            onDismissRequest = { pesananToDelete = null },
            title = { Text("Hapus Pesanan") },
            text = {
                Text("Yakin ingin menghapus Order #${item.idPesanan} beserta seluruh baris produknya?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deletePesanan(item.idPesanan) { paths ->
                            paths.forEach { LocalImageStorage.deleteIfExists(it) }
                        }
                        pesananToDelete = null
                    }
                ) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            }
            ,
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

    var selectedPelanggan by remember { mutableStateOf<Pelanggan?>(null) }
    var expandedPelanggan by remember { mutableStateOf(false) }

    var tanggalTarget by remember { mutableStateOf("") }
    var showDatePicker by remember { mutableStateOf(false) }

    var selectedProduk by remember { mutableStateOf<Produk?>(null) }
    var expandedProduk by remember { mutableStateOf(false) }
    var jumlahText by remember { mutableStateOf("") }
    var itemDesainPath by remember { mutableStateOf<String?>(null) }

    var catatan by remember { mutableStateOf("") }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val savedPath = LocalImageStorage.copyToInternalStorage(context, uri)
            if (savedPath != null) {
                itemDesainPath?.let { LocalImageStorage.deleteIfExists(it) }
                itemDesainPath = savedPath
            } else {
                Toast.makeText(context, "Gagal menyalin gambar desain", Toast.LENGTH_SHORT).show()
            }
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
                    value = selectedPelanggan?.nama ?: "",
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
                                selectedPelanggan = pel
                                viewModel.clearPelangganError()
                                expandedPelanggan = false
                            }
                        )
                    }
                }
            }

            // Info Pelanggan Terpilih (SRS 3.6.2)
            selectedPelanggan?.let { pel ->
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(pel.nama, fontWeight = FontWeight.SemiBold)
                        Text("No. HP: ${pel.noHp}", style = MaterialTheme.typography.bodySmall)
                        Text(
                            text = "Alamat: ${pel.alamat?.takeIf { it.isNotBlank() } ?: "-"}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            // Tanggal Target Selesai (PSN-2 & PSN-6)
            OutlinedTextField(
                value = if (tanggalTarget.isBlank()) "" else formatTanggal(tanggalTarget),
                onValueChange = {},
                readOnly = true,
                label = { Text("Tanggal Target Selesai *") },
                placeholder = { Text("Pilih tanggal target") },
                trailingIcon = {
                    IconButton(onClick = { showDatePicker = true }) {
                        Icon(Icons.Default.DateRange, contentDescription = "Pilih tanggal")
                    }
                },
                isError = state.tanggalTargetError != null,
                supportingText = {
                    Text(state.tanggalTargetError ?: "Tidak boleh sebelum hari ini")
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showDatePicker = true }
            )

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

            HorizontalDivider()

            Text(
                text = "Tambah Baris Produk",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            // Dropdown Produk Tersedia (PSN-4)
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
                            selectedProduk != null ->
                                "${formatRupiah(selectedProduk!!.harga)} | Minimal order: ${selectedProduk!!.minimalOrder}"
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
                        DropdownMenuItem(
                            text = {
                                Text("${prod.nama} - ${formatRupiah(prod.harga)} (Min: ${prod.minimalOrder})")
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
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // Gambar Desain per Baris Produk (PSN-3 & PSN-9)
            OutlinedButton(
                onClick = { imagePickerLauncher.launch("image/*") },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Image, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    if (itemDesainPath == null) "Lampirkan Gambar Desain Baris Ini (Opsional)"
                    else "Ganti Gambar Desain Baris Ini"
                )
            }

            itemDesainPath?.let { path ->
                Box(modifier = Modifier.fillMaxWidth()) {
                    DesainImagePreview(
                        path = path,
                        contentDescription = "Preview Desain Baris",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                    )
                    TextButton(
                        onClick = {
                            LocalImageStorage.deleteIfExists(path)
                            itemDesainPath = null
                        },
                        modifier = Modifier.align(Alignment.TopEnd)
                    ) {
                        Text("Hapus")
                    }
                }
            }

            Button(
                onClick = {
                    val added = viewModel.addDraftItem(selectedProduk, jumlahText, itemDesainPath)
                    if (added) {
                        selectedProduk = null
                        jumlahText = ""
                        itemDesainPath = null
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Tambah Baris Produk")
            }

            state.itemsError?.let { err ->
                Text(
                    text = err,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            // Daftar Baris Produk Draft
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
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (!item.pathGambarDesain.isNullOrBlank()) {
                                    DesainImagePreview(
                                        path = item.pathGambarDesain,
                                        contentDescription = "Desain ${item.namaProduk}",
                                        modifier = Modifier.size(48.dp)
                                    )
                                }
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
                                IconButton(
                                    onClick = {
                                        LocalImageStorage.deleteIfExists(item.pathGambarDesain)
                                        viewModel.removeDraftItem(item.localId)
                                    }
                                ) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = "Hapus baris",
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

            Button(
                onClick = {
                    viewModel.createPesanan(
                        idPelanggan = selectedPelanggan?.idPelanggan ?: 0,
                        tanggalTarget = tanggalTarget,
                        catatan = catatan,
                        onSuccess = {
                            context.toast("Kategori berhasil disimpan")
                            onNavigateBack()
                        }
                    )
                },
                enabled = !state.isLoading,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (state.isLoading) "Menyimpan..." else "Simpan Pesanan")
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = isoDateToMillis(tanggalTarget) ?: System.currentTimeMillis()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            tanggalTarget = millisToIsoDate(millis)
                            viewModel.clearTanggalTargetError()
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("Pilih")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Batal")
                }
            }
        ) {
            DatePicker(state = datePickerState)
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

    var editTanggalTarget by remember { mutableStateOf("") }
    var editStatus by remember { mutableStateOf("Diterima") }
    var editCatatan by remember { mutableStateOf("") }
    var showDatePicker by remember { mutableStateOf(false) }
    var confirmDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(pesananId) {
        viewModel.loadDetail(pesananId)
    }

    LaunchedEffect(order?.idPesanan, order?.tanggalTarget, order?.status, order?.catatan) {
        order?.let {
            editTanggalTarget = it.tanggalTarget.take(10)
            editStatus = it.status
            editCatatan = it.catatan ?: ""
        }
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
                val normalizedEditCatatan = editCatatan.trim().replace(Regex("\\s+"), " ")
                val normalizedOriginalCatatan = (item.catatan ?: "").trim().replace(Regex("\\s+"), " ")

                val hasChanges = editTanggalTarget != item.tanggalTarget.take(10) ||
                        editStatus != item.status ||
                        normalizedEditCatatan != normalizedOriginalCatatan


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
                        Text("Alamat: ${item.alamatPelanggan?.takeIf { it.isNotBlank() } ?: "-"}")
                        Text("Tanggal Pesan: ${formatTanggal(item.tanggalPesan)}")
                        Text("Target Selesai: ${formatTanggal(item.tanggalTarget)}")
                        Text("Status Saat Ini: ${item.status}", fontWeight = FontWeight.Medium)
                        Text("Catatan: ${item.catatan?.takeIf { it.isNotBlank() } ?: "-"}")
                    }
                }

                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Daftar Produk",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        item.details.forEach { d ->
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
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
                                if (!d.pathGambarDesain.isNullOrBlank()) {
                                    DesainImagePreview(
                                        path = d.pathGambarDesain,
                                        contentDescription = "Desain ${d.namaProduk}",
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(160.dp)
                                    )
                                }
                            }
                            HorizontalDivider()
                        }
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

                // Edit Pesanan: tanggal_target, status, catatan (PSN-12)
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Perbarui Pesanan",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )

                        OutlinedTextField(
                            value = if (editTanggalTarget.isBlank()) "" else formatTanggal(editTanggalTarget),
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Tanggal Target Selesai *") },
                            trailingIcon = {
                                IconButton(onClick = { showDatePicker = true }) {
                                    Icon(Icons.Default.DateRange, contentDescription = "Pilih tanggal")
                                }
                            },
                            isError = state.tanggalTargetError != null,
                            supportingText = {
                                state.tanggalTargetError?.let { Text(it) }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showDatePicker = true }
                        )

                        Text(
                            text = "Status Pengerjaan",
                            style = MaterialTheme.typography.labelLarge
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(STATUS_LIST) { statusOpt ->
                                FilterChip(
                                    selected = editStatus == statusOpt,
                                    onClick = { editStatus = statusOpt },
                                    label = { Text(statusOpt) }
                                )
                            }
                        }

                        OutlinedTextField(
                            value = editCatatan,
                            onValueChange = { if (it.length <= 500) editCatatan = it },
                            label = { Text("Catatan Pesanan (Opsional)") },
                            isError = state.catatanError != null,
                            supportingText = {
                                Text(state.catatanError ?: "${editCatatan.length}/500 karakter")
                            },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 2
                        )

                        Button(
                            onClick = {
                                viewModel.updatePesanan(
                                    idPesanan = item.idPesanan,
                                    tanggalTarget = editTanggalTarget,
                                    status = editStatus,
                                    catatan = editCatatan
                                )
                            },
                            enabled = !state.isLoading && hasChanges,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (state.isLoading) "Menyimpan..." else "Simpan Perubahan")
                        }
                    }
                }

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

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = isoDateToMillis(editTanggalTarget) ?: System.currentTimeMillis()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            editTanggalTarget = millisToIsoDate(millis)
                            viewModel.clearTanggalTargetError()
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("Pilih")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Batal")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (confirmDeleteDialog && order != null) {
        AlertDialog(
            onDismissRequest = { confirmDeleteDialog = false },
            title = { Text("Hapus Pesanan") },
            text = {
                Text("Yakin ingin menghapus Order #${order.idPesanan} beserta seluruh baris produknya?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmDeleteDialog = false
                        val imagePaths = order.details.mapNotNull { it.pathGambarDesain }
                        viewModel.deletePesanan(order.idPesanan) {
                            imagePaths.forEach { LocalImageStorage.deleteIfExists(it) }
                            onNavigateBack()
                        }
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
