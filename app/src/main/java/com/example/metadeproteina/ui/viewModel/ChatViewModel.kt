package com.example.metadeproteina.ui.viewModel

import android.content.Context
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.core.content.edit
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.metadeproteina.components.FoodItem
import com.example.metadeproteina.components.ProteinCalculator
import com.example.metadeproteina.data.*
import com.example.metadeproteina.ui.model.ChatMessage
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.roundToInt

@RequiresApi(Build.VERSION_CODES.O)
class ChatViewModel(context: Context) : ViewModel() {

    // Room DAOs
    private val db = AppDatabase.getInstance(context.applicationContext)
    private val reportDao = db.reportDao()
    private val chatMessageDao = db.chatMessageDao()
    private val foodItemDao = db.foodItemDao()

    // ESTADOS (no topo)
    // Mensagens carregadas do banco e convertidas para UI model
    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _proteinGoal = MutableStateFlow(120)
    val proteinGoal: StateFlow<Int> = _proteinGoal.asStateFlow()

    private val _isDarkMode = MutableStateFlow(true)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    private val _notificationsEnabled = MutableStateFlow(true)
    val notificationsEnabled: StateFlow<Boolean> = _notificationsEnabled.asStateFlow()

    private val _userWeight = MutableStateFlow(70.0)
    val userWeight: StateFlow<Double> = _userWeight.asStateFlow()

    private val _minProteinGoal = MutableStateFlow(0.0)
    val minProteinGoal: StateFlow<Double> = _minProteinGoal.asStateFlow()

    private val _maxProteinGoal = MutableStateFlow(0.0)
    val maxProteinGoal: StateFlow<Double> = _maxProteinGoal.asStateFlow()

    // Itens de alimentos do dia carregados do banco e convertidos para UI model
    private val _foodItems = MutableStateFlow<List<FoodItem>>(emptyList())
    val foodItems: StateFlow<List<FoodItem>> = _foodItems.asStateFlow()

    private val _totalProtein = MutableStateFlow(0.0)
    val totalProtein: StateFlow<Double> = _totalProtein.asStateFlow()

    private val proteinCalculator = ProteinCalculator()

    // Persistência de relatórios
    val allReports: Flow<List<DailyReport>> = reportDao.getAllReports()

    private val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)

    init {
        // Carregar configurações do SharedPreferences
        _userWeight.value = prefs.getFloat("user_weight", 70f).toDouble()
        _proteinGoal.value = prefs.getInt("protein_goal", 120)
        _isDarkMode.value = prefs.getBoolean("is_dark_mode", true)
        _notificationsEnabled.value = prefs.getBoolean("notifications_enabled", true)

        updateProteinGoals()

        // Observar mensagens do banco e atualizar estado
        viewModelScope.launch {
            chatMessageDao.getAllMessages()
                .map { list -> list.map { it.toChatMessage() } }
                .collect { msgs ->
                    _messages.value = msgs
                }
        }

        // Observar alimentos do dia atual e atualizar estado
        viewModelScope.launch {
            foodItemDao.getFoodItemsByDate(currentDateString())
                .map { list -> list.map { it.toFoodItem() } }
                .collect { foods ->
                    _foodItems.value = foods
                    _totalProtein.value = foods.sumOf { it.protein }
                    proteinCalculator.setFoods(foods)  // Atualiza calculadora com alimentos carregados
                }
        }

        checkAndResetForNewDay()
        sendWelcomeMessage()
    }

    // Settings API (com salvamento)
    fun updateProteinGoal(goal: Int) {
        if (goal > 0) {
            _proteinGoal.value = goal
            prefs.edit { putInt("protein_goal", goal) }
        }
    }

    fun toggleDarkMode(enabled: Boolean) {
        _isDarkMode.value = enabled
        prefs.edit { putBoolean("is_dark_mode", enabled) }
    }

    fun toggleNotifications(enabled: Boolean) {
        _notificationsEnabled.value = enabled
        prefs.edit { putBoolean("notifications_enabled", enabled) }
    }

    fun updateUserWeight(weight: Double) {
        if (weight > 0) {
            _userWeight.value = weight
            updateProteinGoals()
            _proteinGoal.value = _minProteinGoal.value.roundToInt()
            prefs.edit { putFloat("user_weight", weight.toFloat()) }
        }
    }

    private fun updateProteinGoals() {
        val (min, max) = proteinCalculator.calculateProteinGoal(_userWeight.value)
        _minProteinGoal.value = min
        _maxProteinGoal.value = max
    }

    // Food handling - adiciona alimento e salva no banco
    fun addFoodItem(food: String, quantity: String): Double? {
        val item = proteinCalculator.addFood(food, quantity)
        if (item != null) {
            viewModelScope.launch {
                foodItemDao.insertFoodItem(item.toEntity(currentDateString()))
            }
            // Atualiza estado local imediatamente
            val list = _foodItems.value.toMutableList()
            list.add(item)
            _foodItems.value = list
            _totalProtein.value = proteinCalculator.totalProtein()
            return item.protein
        }
        return null
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun clearDailyFoods() {
        val today = LocalDate.now(ZoneId.systemDefault())
        saveDailyReport(today)

        viewModelScope.launch {
            foodItemDao.clearFoodItemsByDate(currentDateString())
        }

        try {
            proteinCalculator.clearFoods()
        } catch (_: Throwable) { }
        _foodItems.value = emptyList()
        _totalProtein.value = 0.0

        prefs.edit { putString("last_report_date", today.toString()) }
    }

    // Suggestions
    fun getRecipeSuggestions(): List<String> {
        val goal = _proteinGoal.value.toDouble()
        val total = _totalProtein.value
        val deficit = (goal - total).coerceAtLeast(0.0)
        val suggestions = mutableListOf<String>()
        when {
            deficit <= 0 -> suggestions.add("Você já atingiu a meta mínima. Mantenha o consumo de proteínas.")
            deficit <= 15 -> {
                suggestions.add("1 dose de whey (~${deficit.roundToInt()}g proteína)")
                suggestions.add("1 ovo cozido (~6g) + 1 fatia de queijo (~6g)")
            }
            deficit <= 40 -> {
                suggestions.add("100g de peito de frango (~31g)")
                suggestions.add("1 dose de whey (~24-30g) + 1 iogurte grego")
            }
            else -> {
                suggestions.add("200g de peito de frango (~62g)")
                suggestions.add("2 doses de whey ou frango + ovos")
            }
        }
        return suggestions
    }

    fun getCurrentProgressText(): String {
        val goal = _proteinGoal.value
        val total = _totalProtein.value
        val pct = if (goal > 0) ((total / goal) * 100).roundToInt() else 0
        return "${total.roundToInt()}g / ${goal}g ($pct%)"
    }

    // Relatórios (CORRIGIDOS para java.time)
    @RequiresApi(Build.VERSION_CODES.O)
    private fun checkAndResetForNewDay() {
        val today = LocalDate.now(ZoneId.systemDefault())
        val lastDateStr = prefs.getString("last_report_date", "")
        val lastDate = if (lastDateStr != null) {
            try { LocalDate.parse(lastDateStr) } catch (e: Exception) { today.minusDays(1L) }
        } else {
            today.minusDays(1L)
        }

        if (today.isAfter(lastDate)) {
            if (_totalProtein.value > 0) {
                saveDailyReport(lastDate)
            }
            clearDailyFoods()
        }
    }

    fun saveDailyReport(date: LocalDate) {
        viewModelScope.launch {
            val percentage = if (_proteinGoal.value > 0) {
                ((_totalProtein.value / _proteinGoal.value) * 100).roundToInt().coerceAtMost(100)
            } else 0
            val report = DailyReport(
                date = date,
                totalProtein = _totalProtein.value,
                goal = _proteinGoal.value,
                percentage = percentage
            )
            reportDao.insertReport(report)
            val cutoff = date.minusDays(30L)
            reportDao.deleteOldReports(cutoff)
        }
    }

    suspend fun getWeeklyAverage(): Double? {
        val today = LocalDate.now(ZoneId.systemDefault())
        val weekAgo = today.minusDays(7L)
        return reportDao.getAverageProtein(weekAgo)
    }

    // Chat messages - enviar mensagem e salvar no banco
    fun sendMessage(text: String) {
        if (text.isBlank()) return

        viewModelScope.launch {
            // Salvar mensagem do usuário
            chatMessageDao.insertMessage(ChatMessageEntity(text = text, isUser   = true))

            val lower = text.lowercase().trim()

            val botAnswer: String = when {
                Regex("(?:meu\\s*)?peso\\s*[é:]?.*?(\\d+(?:[.,]\\d+)?)").containsMatchIn(lower) -> {
                    val m = Regex("(\\d+(?:[.,]\\d+)?)").find(lower)
                    val weight = m?.value?.replace(",", ".")?.toDoubleOrNull() ?: _userWeight.value
                    updateUserWeight(weight)
                    "Meta calculada para ${weight.roundToInt()}kg: ${_minProteinGoal.value.roundToInt()}-${_maxProteinGoal.value.roundToInt()} g/dia. Total atual: ${getCurrentProgressText()}"
                }
                lower.startsWith("adicionar ") || lower.startsWith("adicione ") -> {
                    val parts = lower.split(Regex("\\s+"), limit = 3)
                    if (parts.size >= 3) {
                        val food = parts[1]
                        val qty = parts[2].replace("g", "").trim()
                        val added = addFoodItem(food, qty)
                        if (added != null) {
                            "Adicionei $food (${qty}g): +${added.roundToInt()}g proteína. ${getCurrentProgressText()}"
                        } else {
                            "Não reconheço \"$food\" — tente frango, ovo, atum, whey, tofu, lentilha."
                        }
                    } else {
                        "Formato incorreto. Use: adicionar [alimento] [quantidade em g]. Ex: adicionar frango 150"
                    }
                }
                lower.contains("total") || lower.contains("progresso") || lower.contains("hoje") -> {
                    "Progresso: ${getCurrentProgressText()} • Itens registrados: ${_foodItems.value.size}"
                }
                lower.contains("receita") || lower.contains("sugira") || lower.contains("ideia") -> {
                    val s = getRecipeSuggestions()
                    "Sugestões:\n" + s.joinToString("\n") { "• $it" }
                }
                lower.contains("limpar") || lower.contains("zerar") -> {
                    clearDailyFoods()
                    "Lista do dia zerada."
                }
                lower.contains("meta") -> {
                    "Meta atual: ${_proteinGoal.value} g/dia. Baseada no peso ${_userWeight.value.roundToInt()} kg (min ${_minProteinGoal.value.roundToInt()}g)."
                }
                lower.contains("relatório") || lower.contains("histórico") -> {
                    "Relatórios salvos automaticamente. Vá para Configurações > Relatórios para ver."
                }
                else -> {
                    "Desculpa, não entendi. Tente: 'meu peso 90', 'adicionar frango 150', 'progresso' ou 'sugira receita'."
                }
            }

            delay(1000)

            // Salvar resposta do bot
            chatMessageDao.insertMessage(ChatMessageEntity(text = botAnswer, isUser   = false))
        }
    }

    // Enviar mensagem de boas-vindas (salva no banco)
    private fun sendWelcomeMessage() {
        viewModelScope.launch {
            val welcome = ChatMessageEntity(
                text = """
                    Olá! Sou seu assistente de proteínas.
                    - Diga "meu peso é 80" para calcular sua meta.
                    - Use "adicionar frango 150" para registrar alimentos.
                    - Pergunte "progresso" ou "total" para ver o dia.
                    Comece dizendo seu peso (ex: "meu peso 90").
                """.trimIndent(),
                isUser   = false
            )
            chatMessageDao.insertMessage(welcome)
        }
    }

    // Funções auxiliares para conversão entre Entity e UI Model
    private fun ChatMessageEntity.toChatMessage() = ChatMessage(text = this.text, isUser   = this.isUser )
    private fun FoodItemEntity.toFoodItem() = FoodItem(name = this.name, quantity = this.quantityGrams.toString(), protein = this.protein)
    private fun FoodItem.toEntity(date: String) = FoodItemEntity(name = this.name, quantityGrams = this.quantity.toIntOrNull() ?: 0, protein = this.protein, date = date)

    // Função para obter data atual em String ISO
    private fun currentDateString(): String = LocalDate.now(ZoneId.systemDefault()).toString()
}