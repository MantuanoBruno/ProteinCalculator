package com.example.metadeproteina.ui

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.metadeproteina.ui.viewModel.ChatViewModel
import kotlinx.coroutines.launch
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DailyReportScreen(
    viewModel: ChatViewModel,
    onBack: () -> Unit
) {
    val reports by viewModel.allReports.collectAsState(initial = emptyList())
    val coroutineScope = rememberCoroutineScope()
    val formatter = remember { DateTimeFormatter.ofPattern("dd/MM/yyyy") }

    // Carrega média semanal
    var weeklyAverage by remember { mutableDoubleStateOf(0.0) }
    LaunchedEffect(Unit) {
        weeklyAverage = viewModel.getWeeklyAverage() ?: 0.0
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Relatórios Diários") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Voltar")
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Resumo Semanal
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Resumo da Semana", style = MaterialTheme.typography.titleMedium)
                    Text("Média: ${weeklyAverage.roundToInt()}g/dia", style = MaterialTheme.typography.bodyLarge)
                    LinearProgressIndicator(
                        progress = { (weeklyAverage / 120f).coerceIn(0.0, 1.0).toFloat() },  // Exemplo com meta 120g
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Lista de Relatórios (mais recente primeiro)
            if (reports.isEmpty()) {
                Text("Nenhum relatório ainda. Use o chat para registrar proteínas!", style = MaterialTheme.typography.bodyMedium)
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(reports) { report ->
                        Card(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    report.date.format(formatter),
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text("${report.totalProtein.roundToInt()}g / ${report.goal}g")
                                Text("(${report.percentage}%)", color = if (report.percentage >= 80) Color.Green else Color.Red)
                                LinearProgressIndicator(
                                    progress = { report.percentage / 100f },
                                    modifier = Modifier.fillMaxWidth(),
                                    color = if (report.percentage >= 80) Color.Green else MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }

            // Botão para Limpar Histórico (opcional)
            Button(
                onClick = {
                    coroutineScope.launch {
                        // Exemplo: Limpa tudo (ajuste)
                        // viewModel.deleteAllReports()  // Adicione no ViewModel se quiser
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Limpar Histórico Antigo")
            }
        }
    }
}
