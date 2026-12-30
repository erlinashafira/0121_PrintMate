package com.example.printmate.screen

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.printmate.ui.theme.Cyan
import com.example.printmate.ui.theme.Green
import com.example.printmate.ui.theme.Ink
import com.example.printmate.ui.theme.Magenta
import com.example.printmate.ui.theme.Yellow

fun Context.toast(message: String) {
    Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
}

@Composable
fun EmptyState(message: String) {
    Column(
        modifier = Modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.primaryContainer
        ) {
            Icon(
                imageVector = Icons.Default.Inbox,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(20.dp).size(40.dp)
            )
        }
        Text(
            text = message,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/** Strip warna tinta cetak (CMYK). */
@Composable
fun InkBar(modifier: Modifier = Modifier) {
    Row(modifier = modifier.height(10.dp)) {
        listOf(Cyan, Magenta, Yellow, Ink).forEach {
            Box(Modifier.width(28.dp).fillMaxHeight().background(it))
        }
    }
}

/** Tanda sasaran registrasi, seperti di lembar cetak. */
@Composable
fun RegistrationMark(modifier: Modifier = Modifier, color: Color = Ink) {
    Canvas(modifier) {
        val c = Offset(size.width / 2, size.height / 2)
        val r = size.minDimension / 2
        val w = 2.dp.toPx()
        drawCircle(color, r * 0.62f, c, style = Stroke(w))
        drawCircle(color, r * 0.28f, c)
        drawLine(color, Offset(c.x - r, c.y), Offset(c.x + r, c.y), w)
        drawLine(color, Offset(c.x, c.y - r), Offset(c.x, c.y + r), w)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InkTopBar(title: String, onBack: () -> Unit) {
    Column {
        TopAppBar(
            title = { Text(title) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                }
            }
        )
        Box(Modifier.fillMaxWidth().height(3.dp).background(Ink))
    }
}

/** Baris daftar bergaya tiket kerja: garis warna tebal di kiri. */
@Composable
fun Ticket(
    spine: Color = Ink,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .background(Color.White)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
    ) {
        Box(Modifier.width(10.dp).fillMaxHeight().background(spine))
        Column(modifier = Modifier.weight(1f).padding(start = 4.dp), content = content)
    }
}

fun statusColor(status: String): Color = when (status) {
    "Diterima" -> Magenta
    "Produksi" -> Yellow
    "Selesai" -> Green
    else -> Color(0xFF9AA1B5)
}