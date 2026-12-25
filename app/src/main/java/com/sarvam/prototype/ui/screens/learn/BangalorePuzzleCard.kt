package com.sarvam.prototype.ui.screens.learn

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class KannadaPuzzle(
    val location: String,
    val rating: String,
    val prompt: String,
    val moves: List<PuzzleMove>,
    val explanation: String
)

private data class PuzzleMove(
    val label: String,
    val kannada: String,
    val isBestMove: Boolean
)

private val bangalorePuzzles = listOf(
    KannadaPuzzle(
        location = "Indiranagar Signal",
        rating = "1-Move · Easy",
        prompt = "Auto anna asks \"Ellige hogabeku?\" You need to stop right here.",
        moves = listOf(
            PuzzleMove("Ille nillisi", "ಇಲ್ಲೇ ನಿಲ್ಲಿಸಿ", true),
            PuzzleMove("Idu eshtu?", "ಇದು ಎಷ್ಟು?", false),
            PuzzleMove("Naanu horage barteeni", "ನಾನು ಹೊರಗೆ ಬರ್ತೀನಿ", false)
        ),
        explanation = "Best move! \"Ille nillisi\" means \"Please stop right here.\""
    ),
    KannadaPuzzle(
        location = "Darshini Counter",
        rating = "1-Move · Easy",
        prompt = "Hot filter coffee is ready. You want to ask if UPI works.",
        moves = listOf(
            PuzzleMove("Meter haaki", "ಮೀಟರ್ ಹಾಕಿ", false),
            PuzzleMove("UPI maadabahudaa?", "ಯುಪಿಐ ಮಾಡಬಹುದಾ?", true),
            PuzzleMove("Yaava gate?", "ಯಾವ ಗೇಟ್?", false)
        ),
        explanation = "Brilliant! \"UPI maadabahudaa?\" means \"Can I pay by UPI?\""
    ),
    KannadaPuzzle(
        location = "Majestic Bus Bay",
        rating = "2-Step · Medium",
        prompt = "Conductor speaks too fast. Slow them down politely!",
        moves = listOf(
            PuzzleMove("Ondu ticket kodi", "ಒಂದು ಟಿಕೆಟ್ ಕೊಡಿ", false),
            PuzzleMove("Swalpa nidhaanavaagi maataadi", "ಸ್ವಲ್ಪ ನಿಧಾನವಾಗಿ ಮಾತಾಡಿ", true),
            PuzzleMove("Metro station ellide?", "ಮೆಟ್ರೋ ಸ್ಟೇಷನ್ ಎಲ್ಲಿದೆ?", false)
        ),
        explanation = "Clean save! Saying \"Swalpa nidhaanavaagi maataadi\" asks them to speak slowly."
    )
)

/**
 * Chess-puzzle-style daily tactical challenge set at Bengaluru landmarks.
 */
@Composable
fun BangalorePuzzleCard(
    onSolvedXp: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val charcoal = Color(0xFF141417)
    var puzzleIndex by remember { mutableIntStateOf(0) }
    var pickedIndex by remember { mutableIntStateOf(-1) }
    val puzzle = bangalorePuzzles[puzzleIndex]
    val solved = pickedIndex >= 0 && puzzle.moves[pickedIndex].isBestMove

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = charcoal
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFFFFC15A)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.Extension,
                            contentDescription = null,
                            tint = charcoal,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text("Daily Puzzle", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                        Text("${puzzle.location} · ${puzzle.rating}", color = Color.White.copy(alpha = 0.68f), fontSize = 11.sp)
                    }
                }
                Surface(shape = RoundedCornerShape(10.dp), color = Color.White.copy(alpha = 0.14f)) {
                    Text(
                        text = "+15 XP",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        color = Color(0xFFFFC15A),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = puzzle.prompt,
                color = Color.White,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(12.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                puzzle.moves.forEachIndexed { idx, move ->
                    val isPicked = pickedIndex == idx
                    val bg = when {
                        isPicked && move.isBestMove -> Color(0xFFB5F2D6)
                        isPicked && !move.isBestMove -> Color(0xFFF669A8)
                        else -> Color.White.copy(alpha = 0.10f)
                    }
                    val fg = when {
                        isPicked && move.isBestMove -> charcoal
                        isPicked && !move.isBestMove -> Color.White
                        else -> Color.White
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(bg)
                            .clickable(enabled = !solved) {
                                pickedIndex = idx
                                if (move.isBestMove) onSolvedXp(15)
                            }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(move.label, color = fg, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(move.kannada, color = fg.copy(alpha = 0.78f), fontSize = 11.sp)
                        }
                        if (isPicked) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(if (move.isBestMove) charcoal else Color.White.copy(alpha = 0.25f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    if (move.isBestMove) Icons.Rounded.Check else Icons.Rounded.Close,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (pickedIndex >= 0) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (solved) puzzle.explanation else "Not quite — try another move!",
                        color = if (solved) Color(0xFFB5F2D6) else Color(0xFFFFC15A),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    if (solved) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    puzzleIndex = (puzzleIndex + 1) % bangalorePuzzles.size
                                    pickedIndex = -1
                                },
                            shape = RoundedCornerShape(12.dp),
                            color = Color.White,
                            border = BorderStroke(0.dp, Color.Transparent)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Next", color = charcoal, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                                Spacer(modifier = Modifier.width(3.dp))
                                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = charcoal, modifier = Modifier.size(13.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}
