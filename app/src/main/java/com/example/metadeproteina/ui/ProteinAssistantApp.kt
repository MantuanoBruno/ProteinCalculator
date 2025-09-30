package com.example.metadeproteina.ui
/*

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.Button
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.TextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.metadeproteina.ui.viewModel.ProteinViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun appBar(
    modifier: Modifier = Modifier
) {
    TopAppBar(
        title = { Text("Meta de Proteina") },
        colors = TopAppBarDefaults.mediumTopAppBarColors(
            containerColor = MaterialTheme.colors.onPrimary
        ),
        modifier = modifier,
        navigationIcon = {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Voltar"
            )
        }
    )
}




@Composable
fun ProteinAssistantApp(viewModel: ProteinViewModel = viewModel()) {
    var step by remember { mutableStateOf(1) }

    var weightInput by remember { mutableStateOf("") }
    var foodInput by remember { mutableStateOf("") }
    var quantityInput by remember { mutableStateOf("") }

    val weight by viewModel.weight.collectAsState()
    val goal by viewModel.goal.collectAsState()
    val foods by viewModel.foods.collectAsState()

    Scaffold(
        topBar = {
            appBar()
        }
    ) { innerPadding ->

        Box (
            modifier = Modifier.padding(innerPadding)
        ){
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                Text(
                    "Assistente Nutricional Proteínas",
                    style = MaterialTheme.typography.body1,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(16.dp))

                when (step) {
                    1 -> {
                        Text("Informe seu peso (kg):")
                        TextField(
                            value = weightInput,
                            onValueChange = { weightInput = it },
                            placeholder = { Text("Ex: 90") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = {
                                weightInput.toDoubleOrNull()?.let { w ->
                                    viewModel.setWeight(w)
                                    step = 2
                                }
                            },
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Text("Calcular meta")
                        }
                    }

                    2 -> {
                        goal?.let { (min, max) ->
                            Text("Sua meta diária de proteína é:")
                            Text(
                                "${min.toInt()} g a ${max.toInt()} g",
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Informe alimentos consumidos e quantidade em gramas:")

                        Row(modifier = Modifier.fillMaxWidth()) {
                            TextField(
                                value = foodInput,
                                onValueChange = { foodInput = it },
                                placeholder = { Text("Alimento") },
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            TextField(
                                value = quantityInput,
                                onValueChange = { quantityInput = it },
                                placeholder = { Text("Quantidade (g) ou proteína (whey)") },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = {
                                if (foodInput.isNotBlank() && quantityInput.isNotBlank()) {
                                    viewModel.addFood(foodInput, quantityInput)
                                    foodInput = ""
                                    quantityInput = ""
                                }
                            },
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Text("Adicionar alimento")
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        if (foods.isNotEmpty()) {
                            Text("Alimentos consumidos:", fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(8.dp))

                            LazyColumn(modifier = Modifier.heightIn(max = 200.dp)) {
                                item {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("Alimento", fontWeight = FontWeight.Bold)
                                        Text("Qtd", fontWeight = FontWeight.Bold)
                                        Text("Prot (g)", fontWeight = FontWeight.Bold)
                                    }
                                }
                                items(foods) { item ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 2.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(item.name)
                                        Text(item.quantity)
                                        Text(String.format("%.1f", item.protein))
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            val total = viewModel.totalProtein()
                            goal?.let { (min, max) ->
                                val faltamin = (min - total).coerceAtLeast(0.0)
                                val faltamax = (max - total).coerceAtLeast(0.0)

                                Text("Total consumido: ${String.format("%.1f", total)} g")
                                Text("Falta para meta mínima: ${String.format("%.1f", faltamin)} g")
                                Text("Falta para meta máxima: ${String.format("%.1f", faltamax)} g")

                                if (faltamin <= 0) {
                                    Text(
                                        "Parabéns! Você atingiu sua meta mínima de proteína.",
                                        fontWeight = FontWeight.Bold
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

@Preview(showBackground = true)
@Composable
fun DefaultPreview() {
    ProteinAssistantApp()
}

 */