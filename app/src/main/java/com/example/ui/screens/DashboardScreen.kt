package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.SpanStyle
import com.example.data.Nasabah
import com.example.ui.theme.*
import com.example.ui.viewmodel.KreditViewModel
import coil.compose.AsyncImage

// Stable Indonesian Rupiah Custom Formatting
fun formatRupiah(amount: Double): String {
    val formatter = java.text.DecimalFormat("#,###")
    val symbols = java.text.DecimalFormatSymbols()
    symbols.groupingSeparator = '.'
    symbols.decimalSeparator = ','
    formatter.decimalFormatSymbols = symbols
    return "Rp " + formatter.format(amount)
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: KreditViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val listNasabah by viewModel.allNasabah.collectAsState()
    val isDarkMode by viewModel.isDarkMode.collectAsState()

    // Aggregate values
    val dCount by viewModel.totalDebitur.collectAsState()
    val dPiutang by viewModel.totalPiutangDebited.collectAsState()
    val dMasuk by viewModel.totalUangMasuk.collectAsState()
    val dSaldo by viewModel.totalOutstandingSaldo.collectAsState()

    // Screen layout scroll
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Real app icon image loaded securely via Coil
                        AsyncImage(
                            model = "https://i.postimg.cc/sfNDS3Mn/Whats-App-Image-2026-06-02-at-10-33-41.jpg",
                            contentDescription = "App Emblem",
                            modifier = Modifier
                                .size(45.dp)
                                .clip(CircleShape)
                                .border(1.dp, BrandPay.copy(alpha = 0.3f), CircleShape)
                        )
                        Column {
                            Text(
                                text = buildAnnotatedString {
                                    append("RzKredit ")
                                    withStyle(style = SpanStyle(color = BrandHold)) {
                                        append("Mobile")
                                    }
                                },
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = (-0.5).sp,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(BrandPay)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Dashboard Input Kredit",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                                )
                            }
                        }
                    }
                },
                actions = {
                    // Theme Switch Button
                    IconButton(
                        onClick = { viewModel.toggleTema() },
                        modifier = Modifier.testTag("theme_toggle_button")
                    ) {
                        Text(
                            text = if (isDarkMode) "🌙" else "☀️",
                            fontSize = 18.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    // Exit Logout Button
                    IconButton(
                        onClick = { viewModel.logout() },
                        modifier = Modifier
                            .background(
                                color = MaterialTheme.colorScheme.error.copy(alpha = 0.1f),
                                shape = CircleShape
                            )
                            .testTag("logout_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ExitToApp,
                            contentDescription = "Keluar Portal",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    scrolledContainerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        modifier = modifier
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
        ) {
            val isWide = maxWidth > 840.dp

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // 1. Dashboard aggregates widgets panel row
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    maxItemsInEachRow = 4
                ) {
                    val cardModifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .widthIn(min = 160.dp)

                    StatWidget(
                        title = "Debitur",
                        value = dCount.toString(),
                        accentColor = BrandHold,
                        icon = Icons.Default.People,
                        modifier = cardModifier.testTag("widget_debitur")
                    )
                    StatWidget(
                        title = "Piutang",
                        value = formatRupiah(dPiutang),
                        accentColor = BrandWarn,
                        icon = Icons.Default.BarChart,
                        modifier = cardModifier.testTag("widget_piutang")
                    )
                    StatWidget(
                        title = "Masuk",
                        value = formatRupiah(dMasuk),
                        accentColor = BrandPay,
                        icon = Icons.Default.Payments,
                        modifier = cardModifier.testTag("widget_masuk")
                    )
                    StatWidget(
                        title = "Saldo",
                        value = formatRupiah(dSaldo),
                        accentColor = BrandDanger,
                        icon = Icons.Default.TrendingDown,
                        modifier = cardModifier.testTag("widget_saldo")
                    )
                }

                // 2. Main forms and database section (Stacked/Grid based on screen width)
                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        Column(
                            modifier = Modifier.weight(1.3f),
                            verticalArrangement = Arrangement.spacedBy(20.dp)
                        ) {
                            FormsPanel(viewModel)
                        }

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            DatabasePanel(viewModel, heightLimit = 640.dp)
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        FormsPanel(viewModel)
                        DatabasePanel(viewModel, heightLimit = 400.dp)
                    }
                }
            }
        }
    }
}

// Stats Widget Composable Element
@Composable
fun StatWidget(
    title: String,
    value: String,
    accentColor: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifierHeight(modifier, 120.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onBackground.copy(alpha = 0.05f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title.uppercase(),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                )

                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(accentColor.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Text(
                text = value,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = accentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// Forms Composable Element panel
@Composable
fun FormsPanel(viewModel: KreditViewModel) {
    val context = LocalContext.current
    val listNasabah by viewModel.allNasabah.collectAsState()

    // Form 1 selection bindings
    val rNama by viewModel.registerNama.collectAsState()
    val rPlafon by viewModel.registerPlafon.collectAsState()
    val rTenor by viewModel.registerTenor.collectAsState()

    // Form 2 selection bindings
    val sNama by viewModel.inputSetorNama.collectAsState()
    val sJumlah by viewModel.inputSetorJumlah.collectAsState()

    // Setup nominal presets
    val presetNominals = listOf(
        1000000.0, 1500000.0, 2000000.0, 2500000.0,
        3000000.0, 3500000.0, 4000000.0, 4500000.0, 5000000.0
    )

    // Form 1 dropdown expanded state tracking
    var nominalExpanded by remember { mutableStateOf(false) }
    var tenorExpanded by remember { mutableStateOf(false) }

    // Form 2 dropdown expanded state tracking
    var debtorSelectionExpanded by remember { mutableStateOf(false) }

    Column(
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {

        // --- FORM 1: PENDAFTARAN PEMINJAM BARU ---
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("form_pendaftaran_baru"),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "1. Pendaftaran Peminjam Baru",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrandHold
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.08f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "KONTRAK BARU",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Divider(color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.05f))

                // Full Name Input
                OutlinedTextField(
                    value = rNama,
                    onValueChange = { viewModel.registerNama.value = it },
                    label = { Text("Nama Lengkap") },
                    placeholder = { Text("Contoh: Lutfia Karim") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_nama_lengkap"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BrandHold
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Nominal Dropdown Selector
                    Box(modifier = Modifier.weight(1f)) {
                        OutlinedTextField(
                            value = "${formatRupiah(rPlafon)} (Angsuran: ${formatRupiah(viewModel.getInstallmentForPlafon(rPlafon))})",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Nominal Peminjaman") },
                            trailingIcon = {
                                IconButton(onClick = { nominalExpanded = true }) {
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = "Pilih Nominal")
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { nominalExpanded = true }
                                .testTag("select_nominal_pinjaman")
                        )
                        DropdownMenu(
                            expanded = nominalExpanded,
                            onDismissRequest = { nominalExpanded = false },
                            modifier = Modifier.fillMaxWidth(0.5f)
                        ) {
                            presetNominals.forEach { value ->
                                val monthly = viewModel.getInstallmentForPlafon(value)
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = "${formatRupiah(value)} (Angsuran: ${monthly / 1000}k)",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    },
                                    onClick = {
                                        viewModel.registerPlafon.value = value
                                        nominalExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Tenor Dropdown Selector
                    Box(modifier = Modifier.weight(0.8f)) {
                        OutlinedTextField(
                            value = "$rTenor Bulan (${rTenor / 12} Thn)",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Tenor") },
                            trailingIcon = {
                                IconButton(onClick = { tenorExpanded = true }) {
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = "Pilih Tenor")
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { tenorExpanded = true }
                                .testTag("select_tenor")
                        )
                        DropdownMenu(
                            expanded = tenorExpanded,
                            onDismissRequest = { tenorExpanded = false }
                        ) {
                            listOf(12, 24).forEach { months ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = "$months Bulan",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    },
                                    onClick = {
                                        viewModel.registerTenor.value = months
                                        tenorExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                // Register Action
                Button(
                    onClick = {
                        viewModel.simpanKontrakBaru { res ->
                            if (res.isSuccess) {
                                Toast.makeText(context, "✔ Kontrak Peminjam Baru Disimpan", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(context, "❌ ${res.exceptionOrNull()?.message}", Toast.LENGTH_LONG).show()
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("submit_kontrak_baru_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrandHold,
                        contentColor = Color.Black
                    )
                ) {
                    Text("SIMPAN KONTRAK BARU", fontWeight = FontWeight.Black, fontSize = 13.sp)
                }
            }
        }

        // --- FORM 2: INPUT SETORAN ANGSURAN ---
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("form_input_setoran"),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            border = BorderStroke(1.5.dp, BrandPay.copy(alpha = 0.4f))
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "2. Input Setoran Angsuran",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrandPay
                    )
                    Surface(
                        color = BrandPay.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "SETORAN",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = BrandPay,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                // --- GREEN CHASSIS CHECKOUT CASHIER PANELS ---
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF03050A), RoundedCornerShape(12.dp))
                        .border(1.5.dp, BrandPay.copy(alpha = 0.8f), RoundedCornerShape(12.dp))
                        .padding(12.dp)
                        .testTag("cashier_led_panel")
                ) {
                    Text(
                        text = "ANGSURAN PER BULAN (RP)",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        color = BrandPay.copy(alpha = 0.8f)
                    )
                    Text(
                        text = formatRupiah(sJumlah),
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Black,
                        fontSize = 28.sp,
                        color = BrandPay,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Debtor Selector Box Dropdown
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = sNama.ifEmpty { "-- Pilih Nasabah --" },
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Pilih Nama Peminjam") },
                        trailingIcon = {
                            IconButton(onClick = { debtorSelectionExpanded = true }) {
                                Icon(Icons.Default.ArrowDropDown, contentDescription = "List Debitur")
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { debtorSelectionExpanded = true }
                            .testTag("select_active_debtor"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BrandPay
                        )
                    )
                    DropdownMenu(
                        expanded = debtorSelectionExpanded,
                        onDismissRequest = { debtorSelectionExpanded = false },
                        modifier = Modifier.fillMaxWidth(0.9f)
                    ) {
                        DropdownMenuItem(
                            text = { Text("-- Pilih Nasabah --", fontWeight = FontWeight.Bold) },
                            onClick = {
                                viewModel.inputSetorNama.value = ""
                                viewModel.inputSetorJumlah.value = 0.0
                                debtorSelectionExpanded = false
                            }
                        )
                        listNasabah.filter { it.sisaTenor > 0 }.forEach { nasabah ->
                            val installment = viewModel.getInstallmentForPlafon(nasabah.plafon)
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "${nasabah.nama} (Dues: ${formatRupiah(installment)})",
                                        fontWeight = FontWeight.Bold
                                    )
                                },
                                onClick = {
                                    viewModel.inputSetorNama.value = nasabah.nama
                                    viewModel.inputSetorJumlah.value = installment
                                    debtorSelectionExpanded = false
                                }
                            )
                        }
                    }
                }

                // Amount text input
                OutlinedTextField(
                    value = if (sJumlah == 0.0) "" else sJumlah.toLong().toString(),
                    onValueChange = {
                        val num = it.toDoubleOrNull() ?: 0.0
                        viewModel.inputSetorJumlah.value = num
                    },
                    label = { Text("Jumlah Setoran (Rp)") },
                    placeholder = { Text("Akan terisi otomatis") },
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_setoran_jumlah"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BrandPay
                    )
                )

                // Save installment transaction Button
                Button(
                    onClick = {
                        viewModel.simpanSetoranSelesai { res ->
                            if (res.isSuccess) {
                                Toast.makeText(context, "💰 Terimakasih, Uang Sudah Masuk", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(context, "❌ ${res.exceptionOrNull()?.message}", Toast.LENGTH_LONG).show()
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("submit_setoran_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrandPay,
                        contentColor = Color.White
                    )
                ) {
                    Text("SIMPAN SETORAN TUNAI", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }
    }
}

// Active borrowers Database Panel
@Composable
fun DatabasePanel(
    viewModel: KreditViewModel,
    heightLimit: androidx.compose.ui.unit.Dp
) {
    val listNasabah by viewModel.allNasabah.collectAsState()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("database_panel_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .padding(20.dp)
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "📜 DATABASE NASABAH AKTIF",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Sinkronisasi Real-Time Offline-First",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                    )
                }

                Surface(
                    color = BrandDanger.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = "SINKRON",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black,
                        color = BrandDanger,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Divider(color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.05f))
            Spacer(modifier = Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = heightLimit)
                    .verticalScroll(rememberScrollState())
            ) {
                if (listNasabah.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Inbox,
                            contentDescription = "Empty",
                            tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.2f),
                            modifier = Modifier.size(50.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Database Kosong",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f)
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listNasabah.forEach { nasabah ->
                            NasabahItemRow(
                                nasabah = nasabah,
                                onDelete = { viewModel.hapusNasabah(nasabah) }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "*Sisa tenor otomatis berkurang saat menerima pembayaran angsuran per bulan",
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        }
    }
}

// Single Borrower Column Item inside custom designed Row
@Composable
fun NasabahItemRow(
    nasabah: Nasabah,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("debitur_row_${nasabah.nama.lowercase().replace(" ", "_")}"),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.background.copy(alpha = 0.6f)
        ),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onBackground.copy(alpha = 0.05f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Name styled in celestial light blue
                Text(
                    text = nasabah.nama,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrandHold,
                    modifier = Modifier.weight(1f)
                )

                // Delete Icon Button to adjust database records
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .size(24.dp)
                        .testTag("delete_debitur_${nasabah.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Hapus Nasabah",
                        tint = MaterialTheme.colorScheme.error.copy(alpha = 0.6f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "PLAFON / TENOR",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f)
                    )
                    Text(
                        text = "${formatRupiah(nasabah.plafon)} / ${nasabah.tenor} bln",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Sisa Tenor Badge
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "SISA TENOR",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f)
                        )
                        Box(
                            modifier = Modifier
                                .background(
                                    color = if (nasabah.sisaTenor > 0) BrandPay.copy(alpha = 0.15f) else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.05f),
                                    shape = RoundedCornerShape(6.dp)
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (nasabah.sisaTenor > 0) BrandPay else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.1f),
                                    shape = RoundedCornerShape(6.dp)
                                )
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "${nasabah.sisaTenor} bln",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                color = if (nasabah.sisaTenor > 0) BrandPay else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                            )
                        }
                    }

                    // Sisa Hutang Dues remaining
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "TUNGGAKAN",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f)
                        )
                        Text(
                            text = formatRupiah(nasabah.sisaHutang),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            color = if (nasabah.sisaHutang > 0) BrandDanger else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                        )
                    }
                }
            }
        }
    }
}

// Workaround modifier helper
private fun modifierHeight(modifier: Modifier, height: androidx.compose.ui.unit.Dp): Modifier {
    return modifier.height(height)
}
