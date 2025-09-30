package com.example.metadeproteina.ui

import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.metadeproteina.R
import com.example.metadeproteina.ui.model.ChatMessage
import com.example.metadeproteina.ui.viewModel.ChatViewModel
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun ChatScreen(
    viewModel: ChatViewModel = viewModel(),
    onSettingsClick: () -> Unit = {}
) {
    // coleta os estados do ViewModel
    val messages by viewModel.messages.collectAsState(initial = emptyList())
    val proteinGoal by viewModel.proteinGoal.collectAsState()
    val totalProtein by viewModel.totalProtein.collectAsState()
    val isDarkMode by viewModel.isDarkMode.collectAsState()

    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    var input by remember { mutableStateOf(TextFieldValue("")) }

    // Scroll automático para o fim quando chegar nova mensagem
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            // com reverseLayout = true, índice 0 é o item mais recente visualmente
            coroutineScope.launch {
                listState.animateScrollToItem(messages.lastIndex)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar({
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("Meta de Proteína")
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = "${totalProtein.roundToInt()}/${proteinGoal}g",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (totalProtein >= proteinGoal) Color(0xFF4CAF50) else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }, Modifier, {}, {
                IconButton(onClick = onSettingsClick) {
                    Icon(Icons.Default.MoreVert, contentDescription = "Configurações")
                }
            }, TopAppBarDefaults.windowInsets, TopAppBarDefaults.topAppBarColors())
        },
        bottomBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextField(
                    value = input,
                    onValueChange = { input = it },
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp),
                    placeholder = { Text("Digite sua mensagem...") },
                    colors = TextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.LightGray,
                        focusedContainerColor = Color(0xFF1E1E1E),
                        unfocusedContainerColor = Color(0xFF2A2A2A),
                        cursorColor = Color(0xFF4F7DE0)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    maxLines = 3
                )
                Button(onClick = {
                    val text = input.text.trim()
                    if (text.isNotBlank()) {
                        viewModel.sendMessage(text)
                        input = TextFieldValue("")
                    }
                }) {
                    Text("Enviar")
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier
            .fillMaxSize()
            .padding(padding)
        ) {
            // fundo que troca pelo estado de tema do viewModel; se preferir seguir sistema use isSystemInDarkTheme()
            val dark = isDarkMode
            Image(
                painter = painterResource(
                    id = if (dark) R.drawable.protein_app_dark_mode else R.drawable.protein_app_white_mode
                ),
                contentDescription = "Fundo",
                modifier = Modifier.matchParentSize(),
                contentScale = ContentScale.Crop
            )

            // Chat (começa embaixo)
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.Bottom)
            ) {
                items(items = messages) { message: ChatMessage ->
                    Box(modifier = Modifier
                        .fillMaxWidth()
                        .animateItemPlacement(animationSpec = tween(300))
                    ) {
                        ChatBubble(message)
                    }
                }
            }
        }
    }
}

@Composable
fun ChatBubble(message: ChatMessage) {
    val isUser = message.isUser
    val bubbleColor = if (isUser) Color(0xFFB84DFF) else Color(0xFF4F7DE0)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            color = bubbleColor,
            shape = RoundedCornerShape(16.dp),
            tonalElevation = 4.dp,
            modifier = Modifier.widthIn(max = 300.dp)
        ) {
            Text(
                text = message.text,
                color = Color.White,
                modifier = Modifier.padding(12.dp),
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
