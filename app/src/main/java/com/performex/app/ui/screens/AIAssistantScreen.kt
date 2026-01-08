package com.performex.app.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Games
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.performex.app.data.LocalKnowledgeBase
import com.performex.app.ui.theme.PrimaryBlue
import com.performex.app.ui.theme.SecondaryPurple
import androidx.compose.ui.graphics.graphicsLayer
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle




import androidx.compose.ui.platform.LocalContext
import com.performex.app.data.ChatMessage
import com.performex.app.data.Task
import com.performex.app.data.repository.LocalChatRepository
import com.performex.app.data.repository.LocalTaskRepository
import android.widget.Toast
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.History
import java.util.Calendar
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.Date

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AIAssistantScreen(onBack: () -> Unit, onNavigateToTicTacToe: () -> Unit) {
    val context = LocalContext.current
    val chatRepository = remember { LocalChatRepository(context) }
    val taskRepository = remember { LocalTaskRepository(context) }
    
    var messageText by remember { mutableStateOf("") }
    var messages by remember { mutableStateOf(emptyList<ChatMessage>()) }
    var isTyping by remember { mutableStateOf(false) }
    var currentLanguage by remember { mutableStateOf("en") } // en, kn, hi
    var showLanguageMenu by remember { mutableStateOf(false) }

    // Removed showHistoryDialog as we load history inline

    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    // Localized Strings Helper
    fun getString(en: String, kn: String, hi: String): String {
        return when(currentLanguage) {
            "kn" -> kn
            "hi" -> hi
            else -> en
        }
    }

    // Rollover Suggestions State
    var suggestionIndex by remember { mutableIntStateOf(0) }
    val suggestions = listOf(
        getString("Ask about salary...", "Sambala bagge keli...", "Salary ke baare mein puchein..."),
        getString("Upload payoff slip...", "Sambala cheeti upload maadi...", "Pay slip upload karein..."),
        getString("Create task Update Server...", "Kelasa create maadi...", "Task banayein..."),
        getString("Check leave balance...", "Raje vivara nodi...", "Chutti balance dekhein..."),
        getString("Git workflow...", "Git niyamagalu...", "Git workflow...")
    )

    LaunchedEffect(Unit) {
        while(true) {
            delay(50) // Minimal delay for animation loop
            suggestionIndex = (suggestionIndex + 1) % suggestions.size
        }
    }

    // Fresh Start - Only show greeting
    LaunchedEffect(Unit) {
        val calendar = Calendar.getInstance()
        val hour = calendar.get(Calendar.HOUR_OF_DAY)
            // Casual Greeting
            val greeting = when (hour) {
                in 0..11 -> getString("Hey there! Good Morning ☀️", "Namaskara! Shubhodaya ☀️", "Namaste! Suprabhat ☀️")
                in 12..16 -> getString("Hi! Good Afternoon \uD83D\uDC4B", "Namaskara! Shubha Madhyahna \uD83D\uDC4B", "Namaste! Shubh Dopahar \uD83D\uDC4B")
                else -> getString("Hello! Good Evening \uD83C\uDF19", "Namaskara! Shubha Sanje \uD83C\uDF19", "Namaste! Shubh Sandhya \uD83C\uDF19")
            }

            messages = listOf(
                ChatMessage("1", "$greeting " + getString(
                    "I'm your AI pal here at PerformEx. What's on your mind?",
                    "Naanu nimma PerformEx AI snehita. Enu samachara?",
                    "Main aapka PerformEx AI dost hoon. Kya chal raha hai?"
                ), false)
            )
        }


    // Save messages whenever they change (append to history)
    LaunchedEffect(messages) {
        if (messages.size > 1) { 
             // Logic to append new messages to history
        }
    }

    // Premium Dark Background
    val bgBrush = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF0F172A), // Deep Slate Blue
            Color(0xFF1E1B4B), // Deep Indigo
            Color(0xFF000000)  // Black
        )
    )

    fun sendMessage(text: String = messageText) {
        if (text.isBlank()) return
        
        val userMsg = ChatMessage(System.currentTimeMillis().toString(), text, true)
        messages = messages + userMsg
        
        // Save to history
        coroutineScope.launch {
            val currentHistory = chatRepository.getMessages().toMutableList()
            currentHistory.add(userMsg)
            chatRepository.saveMessages(currentHistory)
        }

        messageText = ""
        isTyping = true

        coroutineScope.launch {
            // Scroll to bottom
            delay(100)
            listState.animateScrollToItem(messages.size - 1)
            
            // Simulate AI thinking delay
            // Instant response
            
            var responseText = ""
            
            // Demo Logic & Task Creation
            val lowerText = text.lowercase()
            
            if (lowerText.contains("claim") && (lowerText.contains("reimbursement") || lowerText.contains("expense"))) {
                responseText = getString(
                    "Sure thing! \uD83D\uDCB8 To claim a reimbursement, just upload your receipt here using the paperclip icon, or go to the Payroll section -> Claims. I can help you draft it if you have the details!",
                    "Khandita! \uD83D\uDCB8 Reimbursement claim maadalu, illi paperclip icon belsi receipt upload maadi, athava Payroll -> Claims ge hogi.",
                    "Bilkul! \uD83D\uDCB8 Reimbursement claim karne ke liye, bas yahan paperclip icon se receipt upload karein, ya Payroll -> Claims section mein jayein."
                )
            } else if (lowerText.contains("wifi") || lowerText.contains("wi-fi") || lowerText.contains("password")) {
                responseText = getString(
                    "Ah, the classic question! \uD83D\uDCF6 The office Wi-Fi is **PerformEx_Secure**. The password is **Innovation@2026**. Don't share it with guests though! \uD83D\uDE09",
                    "Office Wi-Fi hesaru **PerformEx_Secure**. Password **Innovation@2026**. Guests jote share maadbedi! \uD83D\uDE09",
                    "Office Wi-Fi ka naam **PerformEx_Secure** hai. Password **Innovation@2026** hai. Guests ke saath share mat karna! \uD83D\uDE09"
                )
            } else if (lowerText.contains("git") && (lowerText.contains("workflow") || lowerText.contains("flow"))) {
                responseText = getString(
                    "Here's how we roll with Git: \uD83D\uDCBB\n1. **Branch out** from `develop` for new features.\n2. Commit often with clear messages.\n3. Raise a **PR** and get it reviewed by a peer.\n4. Squash and merge! \nNeed help with a specific command?",
                    "Git workflow heege ide: \uD83D\uDCBB\n1. Hosa feature ge `develop` inda branch maadi.\n2. Regular aagi commit maadi.\n3. **PR** raise maadi review padiyiri.\n4. Squash mattu merge maadi!",
                    "Git workflow aise kaam karta hai: \uD83D\uDCBB\n1. Naye features ke liye `develop` se branch banayein.\n2. Regular commits karein.\n3. **PR** raise karein aur review karwayein.\n4. Squash aur merge karein!"
                )
            } else if (text.startsWith("Create task", ignoreCase = true) || text.startsWith("kelasa", ignoreCase = true) || text.startsWith("karya", ignoreCase = true)) {
                val taskTitle = text.replace("Create task", "", true).replace("kelasa", "", true).replace("karya", "", true).trim()
                if (taskTitle.isNotEmpty()) {
                    val newTask = Task(
                        id = System.currentTimeMillis().toString(),
                        title = taskTitle,
                        status = "Pending",
                        description = "Created via AI Assistant ($currentLanguage)"
                    )
                    taskRepository.saveTask(newTask)
                    responseText = getString(
                        "You got it! \uD83D\uDCCC I've created the task \"$taskTitle\" and added it to your board.",
                        "Aytu! \uD83D\uDCCC \"$taskTitle\" kelasa create maadiddene.",
                        "Ho gaya! \uD83D\uDCCC Maine \"$taskTitle\" task bana diya hai."
                    )
                } else {
                    responseText = getString(
                        "What should I name the task? Just say 'Create task [Task Name]'.",
                        "Kelasada hesaru enu? 'Create task [Name]' anta heli.",
                        "Task ka naam kya rakhun? Bas boliye 'Create task [Naam]'."
                    )
                }
            } 
            // Upload Logic Simulation
            else if (text.contains("upload", ignoreCase = true) && (text.contains("slip", ignoreCase = true) || text.contains("image", ignoreCase = true) || text.contains("cheeti", ignoreCase = true) || text.contains("parchi", ignoreCase = true))) {
                 responseText = getString(
                     "No worries! Just tap that little paperclip icon \uD83D\uDCCE to upload your document.",
                     "Chinte beda! Document upload maadalu paperclip icon belsi.",
                     "Chinta mat karein! Document upload karne ke liye paperclip icon dabayein."
                 )
            }
            else {
                responseText = LocalKnowledgeBase.getResponse(text, currentLanguage)
            }
            
            val aiMsg = ChatMessage(
                System.currentTimeMillis().toString(),
                responseText,
                false
            )
            messages = messages + aiMsg
            
            // Save AI response to history
            val currentHistory = chatRepository.getMessages().toMutableList()
            currentHistory.add(aiMsg)
            chatRepository.saveMessages(currentHistory)
            isTyping = false
            delay(100)
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    fun determineContext(): String {
        val lastMsg = messages.lastOrNull { !it.isUser }?.text?.lowercase() ?: ""
        val lastUserMsg = messages.lastOrNull { it.isUser }?.text?.lowercase() ?: ""
        
        return when {
            lastMsg.contains("claim") || lastMsg.contains("expense") || lastMsg.contains("bill") || 
            lastUserMsg.contains("claim") || lastUserMsg.contains("expense") -> "expense"
            
            lastMsg.contains("task") || lastMsg.contains("work") || 
            lastUserMsg.contains("task") || lastUserMsg.contains("create") -> "task"
            
            lastMsg.contains("error") || lastMsg.contains("bug") || lastMsg.contains("issue") || 
            lastUserMsg.contains("error") || lastUserMsg.contains("bug") || lastUserMsg.contains("fix") -> "error"
            
            else -> "general"
        }
    }

    fun onUploadClick() {
        val contextType = determineContext()
        val (fileName, responseEn, responseKn, responseHi) = when(contextType) {
            "expense" -> UploadSimulationData(
                "taxi_receipt.jpg", 
                "I've attached 'taxi_receipt.jpg' to your pending claim.",
                "'taxi_receipt.jpg' annu nimma claim ge serisiddene.",
                "'taxi_receipt.jpg' ko aapke claim mein jod diya gaya hai."
            )
            "task" -> UploadSimulationData(
                "design_mockup.png",
                "I've added 'design_mockup.png' to the task.",
                "'design_mockup.png' annu kelasakke serisiddene.",
                "'design_mockup.png' ko task mein jod diya gaya hai."
            )
            "error" -> UploadSimulationData(
                "error_screenshot.png",
                "Thanks! I've logged this error with the screenshot 'error_screenshot.png'.",
                "Dhanyavada! 'error_screenshot.png' jote error record maadiddene.",
                "Dhanyavaad! 'error_screenshot.png' ke saath error record kar liya hai."
            )
            else -> UploadSimulationData(
                "payoff_slip_jan.pdf",
                "I've uploaded 'payoff_slip_jan.pdf' to your documents.",
                "'payoff_slip_jan.pdf' annu nimma dakhalege serisiddene.",
                "'payoff_slip_jan.pdf' ko aapke documents mein jod diya gaya hai."
            )

        }

        Toast.makeText(context, getString("Simulating Upload: $fileName", "Upload Maduttide: $fileName", "Upload Ho Raha Hai: $fileName"), Toast.LENGTH_SHORT).show()
        
        coroutineScope.launch {
            // Instant upload
            val uploadMsg = ChatMessage(System.currentTimeMillis().toString(), "📎 " + getString("Uploaded: $fileName", "Upload Aagide: $fileName", "Upload Hua: $fileName"), true)
            messages = messages + uploadMsg
            // Save to history
            val history1 = chatRepository.getMessages().toMutableList()
            history1.add(uploadMsg)
            chatRepository.saveMessages(history1)
            
            isTyping = true
            delay(1000)
            val aiMsg = ChatMessage(System.currentTimeMillis().toString(), getString(responseEn, responseKn, responseHi), false)
            messages = messages + aiMsg
            
            // Save to history
            val history2 = chatRepository.getMessages().toMutableList()
            history2.add(aiMsg)
            chatRepository.saveMessages(history2)
            isTyping = false
        }
    }

    // Helper data class for the quadruple
    data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(
                                    Brush.linearGradient(listOf(PrimaryBlue, SecondaryPurple)),
                                    CircleShape
                                )
                                .padding(8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color.White)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("PerformEx AI", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.White)
                            Text(getString("Online • Local Mode", "Online • Sthaliya Mode", "Online • Sthaniya Mode"), fontSize = 12.sp, color = Color.Green.copy(alpha = 0.8f))
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                actions = {
                    // History Icon
                    // History Icon - Load History Inline
                    IconButton(onClick = { 
                        coroutineScope.launch {
                            val history = chatRepository.getMessages()
                            if (history.isNotEmpty()) {
                                // Filter out messages already in the list (simple check by ID or content)
                                val currentIds = messages.map { it.id }.toSet()
                                val newHistory = history.filter { !currentIds.contains(it.id) }
                                
                                if (newHistory.isNotEmpty()) {
                                    // Prepend history (excluding current greeting if it duplicates)
                                    // Actually, we want to show history *before* the current session messages.
                                    // But we also want to keep the "Fresh Start" greeting if it's unique.
                                    
                                    // Simple approach: Load all history, then add a divider, then current session?
                                    // Or just merge them.
                                    
                                    // Let's merge and sort by timestamp if possible, or just prepend.
                                    // Since we don't have reliable timestamps for the "Fresh Start" greeting (it's new),
                                    // we will just prepend the history to the current messages.
                                    
                                    val historyDivider = ChatMessage(
                                        System.currentTimeMillis().toString(),
                                        "--- History Loaded ---",
                                        false
                                    )
                                    
                                    messages = newHistory + listOf(historyDivider) + messages
                                    Toast.makeText(context, "History loaded", Toast.LENGTH_SHORT).show()
                                    // Scroll to top or keep position? 
                                    // Usually better to stay at bottom or scroll to the divider.
                                    delay(100)
                                    listState.scrollToItem(newHistory.size) // Scroll to divider
                                } else {
                                    Toast.makeText(context, "No new history to load", Toast.LENGTH_SHORT).show()
                                }
                            } else {
                                Toast.makeText(context, "No history found", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }) {
                        Icon(Icons.Default.History, contentDescription = "History", tint = Color.White)
                    }

                    Box {
                        // Language Text Icon
                        IconButton(onClick = { showLanguageMenu = true }) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .border(1.dp, Color.White, CircleShape)
                                    .padding(4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = when(currentLanguage) {
                                        "kn" -> "Ka"
                                        "hi" -> "Hi"
                                        else -> "E"
                                    },
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                        DropdownMenu(
                            expanded = showLanguageMenu,
                            onDismissRequest = { showLanguageMenu = false },
                            modifier = Modifier.background(Color(0xFF1E293B))
                        ) {
                            DropdownMenuItem(
                                text = { Text("English", color = Color.White) },
                                onClick = { currentLanguage = "en"; showLanguageMenu = false }
                            )
                            DropdownMenuItem(
                                text = { Text("Kannada (ಕನ್ನಡ)", color = Color.White) },
                                onClick = { currentLanguage = "kn"; showLanguageMenu = false }
                            )
                            DropdownMenuItem(
                                text = { Text("Hindi (हिंदी)", color = Color.White) },
                                onClick = { currentLanguage = "hi"; showLanguageMenu = false }
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                    actionIconContentColor = Color.White
                ),
                modifier = Modifier.background(Color(0xFF0F172A).copy(alpha = 0.95f))
            )
        },
        bottomBar = {
            // Glassmorphic Input Area
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF0F172A))
                    .padding(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Color(0xFF1E293B),
                            RoundedCornerShape(32.dp)
                        )
                        .border(
                            1.dp,
                            Brush.linearGradient(listOf(PrimaryBlue.copy(alpha = 0.5f), SecondaryPurple.copy(alpha = 0.5f))),
                            RoundedCornerShape(32.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    // Upload Button
                    IconButton(onClick = { onUploadClick() }) {
                        Icon(Icons.Default.AttachFile, contentDescription = "Upload", tint = Color.Gray)
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        if (messageText.isEmpty()) {
                            AnimatedContent(
                                targetState = suggestionIndex,
                                transitionSpec = {
                                    (fadeIn(animationSpec = tween(600)) + slideInVertically { height -> height } + scaleIn()).togetherWith(
                                        fadeOut(animationSpec = tween(600)) + slideOutVertically { height -> -height } + scaleOut())
                                },
                                label = "suggestion_anim"
                            ) { index ->
                                Text(
                                    text = suggestions[index % suggestions.size],
                                    color = Color.Gray.copy(alpha = 0.7f),
                                    maxLines = 1,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                        
                        OutlinedTextField(
                            value = messageText,
                            onValueChange = { messageText = it },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color.Transparent,
                                unfocusedBorderColor = Color.Transparent,
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                cursorColor = PrimaryBlue,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                            keyboardActions = KeyboardActions(onSend = { sendMessage() }),
                            singleLine = true
                        )
                    }
                    
                    IconButton(
                        onClick = { sendMessage() },
                        modifier = Modifier
                            .size(44.dp)
                            .background(
                                Brush.linearGradient(listOf(PrimaryBlue, SecondaryPurple)),
                                CircleShape
                            )
                    ) {
                        Icon(Icons.Default.Send, contentDescription = "Send", tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                }
            }
        },
        containerColor = Color.Transparent
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(bgBrush)
                .padding(padding)
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 16.dp),
                    contentPadding = PaddingValues(vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(messages) { msg ->
                        MessageBubble(msg)
                    }
                    
                    if (isTyping) {
                        item {
                            TypingIndicator()
                        }
                    }
                }
                
                // Quick Prompts
                if (messages.size <= 1) { // Show prompts if history is short
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            getString("Suggested for you", "Nimage sallahegalu", "Aapke liye sujhaav"),
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.Gray
                        )
                        
                        val prompts = listOf(
                            getString("Claim Reimbursement", "Kharchu Padeyiri", "Vyay ka daava karein") to Icons.Default.AttachMoney,
                            getString("Office Wi-Fi Password", "Office Wi-Fi Password", "Office Wi-Fi Password") to Icons.Default.Wifi,
                            getString("Git Workflow", "Git Niyamagalu", "Git Workflow") to Icons.Default.Code
                        )

                        prompts.forEachIndexed { index, (prompt, icon) ->
                            var visible by remember { mutableStateOf(false) }
                            LaunchedEffect(Unit) {
                                delay(index * 100L)
                                visible = true
                            }

                            AnimatedVisibility(
                                visible = visible,
                                enter = fadeIn() + slideInVertically { it / 2 }
                            ) {
                                QuickPromptChip(
                                    text = prompt, 
                                    icon = icon,
                                    onClick = { 
                                        sendMessage(prompt) 
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Removed HistoryDialog UI
}

@Composable
fun MessageBubble(message: ChatMessage) {
    val alignment = if (message.isUser) Alignment.End else Alignment.Start
    
    val backgroundModifier = if (message.isUser) {
        Modifier.background(
            Brush.horizontalGradient(listOf(PrimaryBlue, SecondaryPurple)),
            RoundedCornerShape(20.dp, 20.dp, 4.dp, 20.dp)
        )
    } else {
        Modifier.background(
            Color(0xFF1E293B).copy(alpha = 0.8f),
            RoundedCornerShape(20.dp, 20.dp, 20.dp, 4.dp)
        )
    }
    
    val textColor = Color.White

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = alignment
    ) {
        Box(
            modifier = backgroundModifier
                .widthIn(max = 300.dp)
                .shadow(elevation = 4.dp, shape = RoundedCornerShape(20.dp), spotColor = if(message.isUser) PrimaryBlue else Color.Black)
        ) {
            // Parse Markdown for Bold Text
            val annotatedString = buildAnnotatedString {
                val parts = message.text.split("**")
                parts.forEachIndexed { index, part ->
                    if (index % 2 == 1) {
                        // Odd index = inside ** **, so make it bold
                        withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                            append(part)
                        }
                    } else {
                        // Even index = normal text
                        append(part)
                    }
                }
            }

            Text(
                text = annotatedString,
                modifier = Modifier.padding(16.dp),
                color = textColor,
                style = MaterialTheme.typography.bodyMedium.copy(
                    lineHeight = 24.sp,
                    fontSize = 18.sp // Increased font size
                )
            )
        }
        
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = if(message.isUser) "You" else "PerformEx AI",
            style = MaterialTheme.typography.labelSmall,
            color = Color.Gray,
            modifier = Modifier.padding(horizontal = 8.dp)
        )
    }
}

@Composable
fun TypingIndicator() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .background(Color(0xFF1E293B).copy(alpha = 0.8f), RoundedCornerShape(20.dp, 20.dp, 20.dp, 4.dp))
            .padding(16.dp)
    ) {
        repeat(3) { index ->
            val infiniteTransition = rememberInfiniteTransition(label = "typing_dot_\$index")
            val alpha by infiniteTransition.animateFloat(
                initialValue = 0.3f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(600, delayMillis = index * 200, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "alpha"
            )
            
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(PrimaryBlue.copy(alpha = alpha), CircleShape)
            )
            Spacer(modifier = Modifier.width(4.dp))
        }
    }
}

@Composable
fun QuickPromptChip(text: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF1E293B),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF334155)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(PrimaryBlue.copy(alpha = 0.2f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(16.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(text, color = Color.White, fontWeight = FontWeight.Medium)
            Spacer(modifier = Modifier.weight(1f))
            Icon(Icons.Default.ArrowBack, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(16.dp).rotate(180f))
        }
    }
}

// Helper for rotation
fun Modifier.rotate(degrees: Float) = this.then(
    Modifier.graphicsLayer(rotationZ = degrees)
)


data class UploadSimulationData(
    val fileName: String,
    val responseEn: String,
    val responseKn: String,
    val responseHi: String
)
