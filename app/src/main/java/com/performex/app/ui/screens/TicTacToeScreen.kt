package com.performex.app.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Games
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.performex.app.ui.theme.PrimaryBlue
import com.performex.app.ui.theme.SecondaryPurple
import com.performex.app.ui.theme.SuccessGreen
import com.performex.app.ui.theme.ErrorRed
import com.performex.app.ui.theme.WarningYellow
import kotlinx.coroutines.delay
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

enum class Player { X, O, NONE }
data class WinData(val player: Player, val indices: List<Int>)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TicTacToeScreen(onBack: () -> Unit) {
    // Game State
    var board by remember { mutableStateOf(List(9) { Player.NONE }) }
    var currentPlayer by remember { mutableStateOf(Player.X) }
    var winData by remember { mutableStateOf<WinData?>(null) }
    var isDraw by remember { mutableStateOf(false) }
    var showBalloons by remember { mutableStateOf(false) }
    
    // Timer State
    var timeLeft by remember { mutableStateOf(300) } // 5 minutes in seconds

    // Timer Logic
    LaunchedEffect(Unit) {
        while (timeLeft > 0) {
            delay(1000)
            timeLeft--
        }
        onBack() // Auto-exit when time is up
    }

    fun resetGame() {
        board = List(9) { Player.NONE }
        currentPlayer = Player.X
        winData = null
        isDraw = false
        showBalloons = false
    }

    // Auto-restart on Win or Draw
    LaunchedEffect(winData, isDraw) {
        if (winData != null) {
            delay(3000) // 3 seconds celebration
            resetGame()
        } else if (isDraw) {
            delay(1500)
            resetGame()
        }
    }

    // Minimax AI Logic (Standard)
    fun checkWinner(b: List<Player>): WinData? {
        val winPatterns = listOf(
            listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8),
            listOf(0, 3, 6), listOf(1, 4, 7), listOf(2, 5, 8),
            listOf(0, 4, 8), listOf(2, 4, 6)
        )
        for (pattern in winPatterns) {
            if (b[pattern[0]] != Player.NONE &&
                b[pattern[0]] == b[pattern[1]] &&
                b[pattern[1]] == b[pattern[2]]
            ) {
                return WinData(b[pattern[0]], pattern)
            }
        }
        return null
    }

    fun evaluate(b: List<Player>): Int {
        val win = checkWinner(b)
        if (win?.player == Player.O) return 10
        if (win?.player == Player.X) return -10
        return 0
    }

    fun minimax(
        currentBoard: List<Player>,
        depth: Int,
        isMaximizing: Boolean,
        alpha: Int,
        beta: Int
    ): Int {
        val score = evaluate(currentBoard)
        if (score == 10) return score - depth
        if (score == -10) return score + depth
        if (!currentBoard.contains(Player.NONE)) return 0

        var bestScore: Int
        var a = alpha
        var b = beta

        if (isMaximizing) { // AI (O)
            bestScore = Int.MIN_VALUE
            for (i in currentBoard.indices) {
                if (currentBoard[i] == Player.NONE) {
                    val newBoard = currentBoard.toMutableList()
                    newBoard[i] = Player.O
                    val currentScore = minimax(newBoard, depth + 1, false, a, b)
                    bestScore = max(bestScore, currentScore)
                    a = max(a, bestScore)
                    if (b <= a) break
                }
            }
        } else { // Player (X)
            bestScore = Int.MAX_VALUE
            for (i in currentBoard.indices) {
                if (currentBoard[i] == Player.NONE) {
                    val newBoard = currentBoard.toMutableList()
                    newBoard[i] = Player.X
                    val currentScore = minimax(newBoard, depth + 1, true, a, b)
                    bestScore = min(bestScore, currentScore)
                    b = min(b, bestScore)
                    if (b <= a) break
                }
            }
        }
        return bestScore
    }

    fun makeAIMove() {
        var bestScore = Int.MIN_VALUE
        var bestMove = -1
        
        // Optimization: Take center if available
        if (board[4] == Player.NONE) {
            bestMove = 4
        } else {
            for (i in board.indices) {
                if (board[i] == Player.NONE) {
                    val newBoard = board.toMutableList()
                    newBoard[i] = Player.O
                    val score = minimax(newBoard, 0, false, Int.MIN_VALUE, Int.MAX_VALUE)
                    if (score > bestScore) {
                        bestScore = score
                        bestMove = i
                    }
                }
            }
        }

        if (bestMove != -1) {
            val newBoard = board.toMutableList()
            newBoard[bestMove] = Player.O
            board = newBoard
            
            val win = checkWinner(board)
            if (win != null) {
                winData = win
                showBalloons = true
            } else if (!board.contains(Player.NONE)) {
                isDraw = true
            } else {
                currentPlayer = Player.X
            }
        }
    }

    LaunchedEffect(currentPlayer) {
        if (currentPlayer == Player.O && winData == null && !isDraw) {
            // Instant move
            makeAIMove()
        }
    }

    fun onCellClick(index: Int) {
        if (board[index] == Player.NONE && currentPlayer == Player.X && winData == null) {
            val newBoard = board.toMutableList()
            newBoard[index] = Player.X
            board = newBoard
            
            val win = checkWinner(board)
            if (win != null) {
                winData = win
                showBalloons = true
            } else if (!board.contains(Player.NONE)) {
                isDraw = true
            } else {
                currentPlayer = Player.O
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                // Header is ALWAYS visible to prevent fluctuation
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 4.dp
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            // Back Button (Left)
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier.align(Alignment.CenterStart)
                            ) {
                                Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                            }
                            
                            // Rollover Timer Display (Center)
                            val minutes = timeLeft / 60
                            val seconds = timeLeft % 60
                            val isWarning = timeLeft < 20
                            
                            val infiniteTransition = rememberInfiniteTransition(label = "timer_blink")
                            val alpha by infiniteTransition.animateFloat(
                                initialValue = 1f, targetValue = if (isWarning) 0.3f else 1f,
                                animationSpec = infiniteRepeatable(tween(500, easing = LinearEasing), RepeatMode.Reverse),
                                label = "alpha"
                            )
                            
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .graphicsLayer { this.alpha = alpha }
                                    .background(
                                        if (isWarning) ErrorRed.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surfaceVariant, 
                                        RoundedCornerShape(16.dp)
                                    )
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                            ) {
                                Icon(Icons.Default.Timer, contentDescription = null, modifier = Modifier.size(24.dp), tint = if (isWarning) ErrorRed else PrimaryBlue)
                                Spacer(modifier = Modifier.width(8.dp))
                                
                                Text(
                                    text = String.format("%02d:", minutes),
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isWarning) ErrorRed else MaterialTheme.colorScheme.onSurface
                                )
                                
                                // Rollover Animation for Seconds
                                AnimatedContent(
                                    targetState = seconds,
                                    transitionSpec = {
                                        slideInVertically { height -> height } togetherWith slideOutVertically { height -> -height }
                                    },
                                    label = "seconds"
                                ) { targetSeconds ->
                                    Text(
                                        text = String.format("%02d", targetSeconds),
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isWarning) ErrorRed else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                            
                            // Casual Restart Button (Right)
                            FilledTonalButton(
                                onClick = { resetGame() },
                                colors = ButtonDefaults.filledTonalButtonColors(containerColor = SecondaryPurple.copy(alpha = 0.1f)),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                                modifier = Modifier.align(Alignment.CenterEnd)
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(24.dp), tint = SecondaryPurple)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Restart", color = SecondaryPurple, style = MaterialTheme.typography.titleMedium)
                            }
                        }

                        // Styled Mode Section (Centered)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 8.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                                .border(
                                    width = 1.dp,
                                    brush = Brush.linearGradient(listOf(PrimaryBlue, SecondaryPurple)),
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .padding(12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                val infiniteTransition = rememberInfiniteTransition(label = "icon_pulse")
                                val scale by infiniteTransition.animateFloat(
                                    initialValue = 1f, targetValue = 1.1f,
                                    animationSpec = infiniteRepeatable(tween(1000, easing = FastOutSlowInEasing), RepeatMode.Reverse),
                                    label = "scale"
                                )

                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .scale(scale)
                                        .background(Brush.linearGradient(listOf(PrimaryBlue, SecondaryPurple)), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Games, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
                                }

                                Spacer(modifier = Modifier.width(16.dp))

                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Tic-Tac-Toe", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                    Text("Unbeatable AI Mode", style = MaterialTheme.typography.bodyMedium, color = SecondaryPurple, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            },
            containerColor = MaterialTheme.colorScheme.background
        ) { padding ->
            Box(modifier = Modifier.fillMaxSize().padding(padding)) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = when {
                            winData?.player == Player.X -> "You Win!"
                            winData?.player == Player.O -> "AI Wins!"
                            isDraw -> "It's a Draw! Restarting..."
                            currentPlayer == Player.X -> "Your Turn (X)"
                            else -> "AI Thinking..."
                        },
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = when {
                            winData?.player == Player.X -> SuccessGreen
                            winData?.player == Player.O -> ErrorRed
                            isDraw -> WarningYellow
                            else -> MaterialTheme.colorScheme.onBackground
                        }
                    )
                    
                    Spacer(modifier = Modifier.height(32.dp))

                    // Premium Board Container
                    Box(
                        modifier = Modifier
                            .padding(16.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .border(
                                width = 2.dp,
                                brush = Brush.linearGradient(
                                    colors = listOf(PrimaryBlue.copy(alpha = 0.5f), SecondaryPurple.copy(alpha = 0.5f))
                                ),
                                shape = RoundedCornerShape(24.dp)
                            )
                    ) {
                        Box {
                            Column(modifier = Modifier.padding(16.dp)) {
                                for (i in 0 until 3) {
                                    Row {
                                        for (j in 0 until 3) {
                                            val index = i * 3 + j
                                            TicTacToeCell(
                                                player = board[index],
                                                onClick = { onCellClick(index) }
                                            )
                                        }
                                    }
                                }
                            }
                            
                            // Win Line Overlay
                            if (winData != null) {
                                WinLine(winData!!)
                            }
                        }
                    }
                }
            }
        }

        // Balloons Overlay - Placed here to cover EVERYTHING including the header
        if (showBalloons) {
            BalloonsOverlay()
        }
    }
}

@Composable
fun TicTacToeCell(player: Player, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(100.dp)
            .padding(4.dp)
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
            .clickable(enabled = player == Player.NONE, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (player != Player.NONE) {
            AnimatedMark(player)
        }
    }
}

@Composable
fun AnimatedMark(player: Player) {
    val transition = updateTransition(targetState = true, label = "MarkTransition")
    val progress by transition.animateFloat(
        transitionSpec = { tween(durationMillis = 400, easing = FastOutSlowInEasing) },
        label = "Progress"
    ) { if (it) 1f else 0f }

    Canvas(modifier = Modifier.size(60.dp)) {
        val strokeWidth = 10.dp.toPx()
        
        // Gradient Brushes
        val xBrush = Brush.linearGradient(
            colors = listOf(Color(0xFF00C6FF), Color(0xFF0072FF)) // Cyan to Blue
        )
        val oBrush = Brush.linearGradient(
            colors = listOf(Color(0xFFFF512F), Color(0xFFDD2476)) // Orange to Pink
        )

        if (player == Player.X) {
            val path1 = Path().apply { moveTo(10f, 10f); lineTo(size.width - 10f, size.height - 10f) }
            val path2 = Path().apply { moveTo(size.width - 10f, 10f); lineTo(10f, size.height - 10f) }

            // Draw Glow (simulated with lower alpha)
            drawPath(path = path1, brush = xBrush, style = Stroke(width = strokeWidth + 8f, cap = StrokeCap.Round), alpha = 0.3f * progress)
            drawPath(path = path2, brush = xBrush, style = Stroke(width = strokeWidth + 8f, cap = StrokeCap.Round), alpha = 0.3f * max(0f, (progress - 0.5f) * 2))

            // Draw Main Stroke
            drawPath(path = path1, brush = xBrush, style = Stroke(width = strokeWidth, cap = StrokeCap.Round), alpha = progress)
            if (progress > 0.5f) {
                drawPath(path = path2, brush = xBrush, style = Stroke(width = strokeWidth, cap = StrokeCap.Round), alpha = (progress - 0.5f) * 2)
            }
        } else {
            // Draw Glow
            drawArc(brush = oBrush, startAngle = 0f, sweepAngle = 360f, useCenter = false, style = Stroke(width = strokeWidth + 8f, cap = StrokeCap.Round), alpha = 0.3f * progress)
            
            // Draw Main Stroke
            drawArc(brush = oBrush, startAngle = -90f, sweepAngle = 360f * progress, useCenter = false, style = Stroke(width = strokeWidth, cap = StrokeCap.Round))
        }
    }
}

@Composable
fun BoxScope.WinLine(winData: WinData) {
    val transition = updateTransition(targetState = true, label = "LineTransition")
    val progress by transition.animateFloat(
        transitionSpec = { tween(durationMillis = 500) },
        label = "Progress"
    ) { if (it) 1f else 0f }

    Canvas(modifier = Modifier.matchParentSize()) {
        val cellSize = 100.dp.toPx()
        val padding = 16.dp.toPx() // Container padding
        
        val startIdx = winData.indices.first() 
        val endIdx = winData.indices.last()
        
        val startRow = startIdx / 3
        val startCol = startIdx % 3
        val endRow = endIdx / 3
        val endCol = endIdx % 3
        
        val startX = padding + startCol * cellSize + cellSize / 2
        val startY = padding + startRow * cellSize + cellSize / 2
        val endX = padding + endCol * cellSize + cellSize / 2
        val endY = padding + endRow * cellSize + cellSize / 2
        
        val currentEndX = startX + (endX - startX) * progress
        val currentEndY = startY + (endY - startY) * progress

        drawLine(
            color = if (winData.player == Player.X) Color(0xFF00C6FF) else Color(0xFFFF512F),
            start = Offset(startX, startY),
            end = Offset(currentEndX, currentEndY),
            strokeWidth = 12.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}

@Composable
fun BalloonsOverlay() {
    val colors = listOf(
        Color(0xFFFF5252), Color(0xFF448AFF), Color(0xFF69F0AE), 
        Color(0xFFFFD740), Color(0xFFE040FB), Color(0xFF18FFFF)
    )
    Box(modifier = Modifier.fillMaxSize()) {
        repeat(20) { index ->
            Balloon(index, colors[index % colors.size])
        }
    }
}

@Composable
fun Balloon(index: Int, color: Color) {
    val infiniteTransition = rememberInfiniteTransition(label = "balloon_\$index")
    
    // Randomize speed and start position
    val duration = remember { Random.nextInt(3000, 5000) }
    val startDelay = remember { Random.nextInt(0, 1000) }
    
    val offsetY by infiniteTransition.animateFloat(
        initialValue = 1500f,
        targetValue = -300f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = duration, delayMillis = startDelay, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "offsetY"
    )
    
    // Sway animation
    val swayPhase = remember { Random.nextFloat() * 2 * Math.PI }
    val swayAmount = remember { Random.nextFloat() * 50f + 20f } // 20-70dp sway
    
    // Calculate sway manually based on time (approximated by offsetY for simplicity in this context, 
    // or use a separate transition for perfect sine wave. Using a simple ping-pong for sway here.)
    val sway by infiniteTransition.animateFloat(
        initialValue = -swayAmount,
        targetValue = swayAmount,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sway"
    )

    Box(
        modifier = Modifier
            .offset(x = (20 + (index * 20)).dp + sway.dp, y = offsetY.dp)
    ) {
        Canvas(modifier = Modifier.size(40.dp, 100.dp)) {
            // Balloon Body
            val balloonSize = Size(40.dp.toPx(), 50.dp.toPx())
            drawOval(color = color, size = balloonSize)
            
            // Shine
            drawOval(
                color = Color.White.copy(alpha = 0.5f), 
                topLeft = Offset(8.dp.toPx(), 8.dp.toPx()),
                size = Size(10.dp.toPx(), 15.dp.toPx())
            )
            
            // String
            val stringStart = Offset(balloonSize.width / 2, balloonSize.height)
            val stringEnd = Offset(balloonSize.width / 2, balloonSize.height + 40.dp.toPx())
            
            // Draw a wavy string
            val path = Path()
            path.moveTo(stringStart.x, stringStart.y)
            path.cubicTo(
                stringStart.x + 10f, stringStart.y + 15f,
                stringStart.x - 10f, stringStart.y + 30f,
                stringEnd.x, stringEnd.y
            )
            drawPath(path, color = Color.Gray.copy(alpha = 0.6f), style = Stroke(width = 2f))
        }
    }
}
