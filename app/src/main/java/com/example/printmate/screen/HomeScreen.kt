package com.example.printmate.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.printmate.ui.theme.Cyan
import com.example.printmate.ui.theme.Ink
import com.example.printmate.ui.theme.Magenta
import com.example.printmate.ui.theme.Poster
import com.example.printmate.ui.theme.Yellow

@Composable
fun HomeScreen(
    userName: String,
    onNavigateToCategories: () -> Unit,
    onNavigateToRawMaterials: () -> Unit,
    onNavigateToProducts: () -> Unit,
    onNavigateToCustomers: () -> Unit,
    onNavigateToOrders: () -> Unit,
    onLogout: () -> Unit
) {
    var showLogoutDialog by remember { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
    ) {
        Column(Modifier.padding(start = 24.dp, end = 12.dp, top = 12.dp, bottom = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                InkBar()
                Spacer(Modifier.weight(1f))
                IconButton(onClick = { showLogoutDialog = true }) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Logout")
                }
            }
            Text("Halo, $userName", style = MaterialTheme.typography.displaySmall)
            Text("Mau cetak apa hari ini?", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        Band("Pesanan", "Catat order dan pantau produksi", Yellow, Ink,
            Modifier.fillMaxWidth().weight(2.2f), onNavigateToOrders, big = true)
        Band("Produk", "Harga dan minimal order", Magenta, Color.White,
            Modifier.fillMaxWidth().weight(1.3f), onNavigateToProducts)
        Band("Pelanggan", "Data pemesan", Cyan, Ink,
            Modifier.fillMaxWidth().weight(1.3f), onNavigateToCustomers)
        Row(Modifier.fillMaxWidth().weight(1.3f)) {
            Band("Kategori", "Jenis produk", Color.White, Ink,
                Modifier.weight(1f).fillMaxHeight(), onNavigateToCategories)
            Band("Bahan Baku", "Stok material", Ink, Color.White,
                Modifier.weight(1f).fillMaxHeight(), onNavigateToRawMaterials)
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Konfirmasi Logout") },
            text = { Text("Apakah Anda yakin ingin keluar dari akun ini?") },
            confirmButton = {
                TextButton(onClick = {
                    showLogoutDialog = false
                    onLogout()
                }) { Text("Logout", color = colors.error) }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) { Text("Batal") }
            }
        )
    }
}

@Composable
private fun Band(
    title: String,
    subtitle: String,
    color: Color,
    ink: Color,
    modifier: Modifier,
    onClick: () -> Unit,
    big: Boolean = false
) {
    Box(
        modifier = modifier
            .background(color)
            .clickable(onClick = onClick)
            .padding(horizontal = 24.dp, vertical = 10.dp)
    ) {
        if (big) {
            RegistrationMark(Modifier.align(Alignment.TopEnd).padding(top = 8.dp).size(64.dp), ink)
        }
        Column(Modifier.align(Alignment.BottomStart)) {
            Text(
                title,
                color = ink,
                fontFamily = Poster,
                fontSize = if (big) 64.sp else 30.sp,
                lineHeight = if (big) 72.sp else 36.sp
            )
            Text(subtitle, color = ink, style = MaterialTheme.typography.bodySmall)
        }
    }
}