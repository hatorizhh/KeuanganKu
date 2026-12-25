package com.keuanganku

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.keuanganku.ui.AddTransactionScreen
import com.keuanganku.ui.AppColors
import com.keuanganku.ui.HistoryScreen
import com.keuanganku.ui.HomeScreen
import com.keuanganku.ui.KeuanganKuTheme
import com.keuanganku.ui.MainViewModel
import com.keuanganku.ui.ReportScreen
import com.keuanganku.ui.WalletsSettingsScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            KeuanganKuTheme {
                KeuanganKuApp()
            }
        }
    }
}

@Composable
fun KeuanganKuApp(vm: MainViewModel = viewModel()) {
    val context = LocalContext.current
    val state by vm.uiState.collectAsStateWithLifecycle()
    val historyFilter by vm.historyFilter.collectAsStateWithLifecycle()
    val selectedReportMonth by vm.selectedReportMonth.collectAsStateWithLifecycle()

    var currentTab by rememberSaveable { mutableIntStateOf(0) }

    val exportCsvLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            context.contentResolver.openOutputStream(uri)?.use { out ->
                out.write(vm.buildCsvContent().toByteArray(Charsets.UTF_8))
            }
            Toast.makeText(context, "CSV berhasil diekspor", Toast.LENGTH_SHORT).show()
        }
    }

    val backupJsonLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            context.contentResolver.openOutputStream(uri)?.use { out ->
                out.write(vm.buildJsonBackupContent().toByteArray(Charsets.UTF_8))
            }
            Toast.makeText(context, "Backup JSON tersimpan", Toast.LENGTH_SHORT).show()
        }
    }

    val restoreJsonLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val jsonText = context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use {
                it.readText()
            }.orEmpty()
            vm.restoreFromJson(jsonText) { _, msg ->
                Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
            }
        }
    }

    Scaffold(
        containerColor = AppColors.Background,
        bottomBar = {
            Column {
                HorizontalDivider(color = AppColors.Border, thickness = 1.dp)
                NavigationBar(
                    containerColor = AppColors.Background,
                    tonalElevation = 0.dp
                ) {
                    val itemColors = NavigationBarItemDefaults.colors(
                        selectedIconColor = AppColors.PrimaryBlue,
                        selectedTextColor = AppColors.PrimaryBlue,
                        unselectedIconColor = AppColors.TextSecondary,
                        unselectedTextColor = AppColors.TextSecondary,
                        indicatorColor = AppColors.PrimaryBlue.copy(alpha = 0.10f)
                    )
                    NavigationBarItem(
                        selected = currentTab == 0,
                        onClick = { currentTab = 0 },
                        icon = { Icon(Icons.Outlined.Home, contentDescription = "Beranda") },
                        label = { Text("Beranda", fontSize = 11.sp) },
                        colors = itemColors
                    )
                    NavigationBarItem(
                        selected = currentTab == 1,
                        onClick = { currentTab = 1 },
                        icon = { Icon(Icons.Outlined.History, contentDescription = "Riwayat") },
                        label = { Text("Riwayat", fontSize = 11.sp) },
                        colors = itemColors
                    )
                    NavigationBarItem(
                        selected = currentTab == 2,
                        onClick = { currentTab = 2 },
                        icon = {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(AppColors.PrimaryBlue),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Outlined.Add, contentDescription = "Catat", tint = Color.White)
                            }
                        },
                        label = { Text("Catat", fontSize = 11.sp) },
                        colors = itemColors
                    )
                    NavigationBarItem(
                        selected = currentTab == 3,
                        onClick = { currentTab = 3 },
                        icon = { Icon(Icons.Outlined.PieChart, contentDescription = "Laporan") },
                        label = { Text("Laporan", fontSize = 11.sp) },
                        colors = itemColors
                    )
                    NavigationBarItem(
                        selected = currentTab == 4,
                        onClick = { currentTab = 4 },
                        icon = { Icon(Icons.Outlined.AccountBalanceWallet, contentDescription = "Dompet") },
                        label = { Text("Dompet", fontSize = 11.sp) },
                        colors = itemColors
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (currentTab) {
                0 -> HomeScreen(
                    state = state,
                    onSeeAllHistory = { currentTab = 1 },
                    onOpenWallets = { currentTab = 4 },
                    onOpenReports = { currentTab = 3 }
                )
                1 -> HistoryScreen(
                    state = state,
                    filter = historyFilter,
                    onUpdateFilter = vm::updateHistoryFilter,
                    onDeleteTransaction = vm::deleteTransaction
                )
                2 -> AddTransactionScreen(
                    state = state,
                    onSaveIncome = vm::recordIncome,
                    onSaveExpense = vm::recordExpense,
                    onSaveTransfer = vm::recordTransfer,
                    onSaved = { currentTab = 0 }
                )
                3 -> ReportScreen(
                    state = state,
                    selectedMonth = selectedReportMonth,
                    onSelectMonth = vm::setReportMonth,
                    onSaveBudget = vm::saveBudget,
                    onExportCsv = { exportCsvLauncher.launch("keuanganku_transaksi.csv") },
                    onBackupJson = { backupJsonLauncher.launch("keuanganku_backup.json") },
                    onRestoreJson = { restoreJsonLauncher.launch(arrayOf("application/json", "*/*")) }
                )
                4 -> WalletsSettingsScreen(
                    state = state,
                    onAddAccount = vm::addAccount,
                    onDeleteAccount = vm::deleteAccount,
                    onAddCategory = vm::addCategory,
                    onDeleteCategory = vm::deleteCategory,
                    onUpdateSettings = vm::updateSettings
                )
            }
        }
    }
}
