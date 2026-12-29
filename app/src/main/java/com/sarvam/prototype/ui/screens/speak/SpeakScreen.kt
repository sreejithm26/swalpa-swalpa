package com.sarvam.prototype.ui.screens.speak

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FastRewind
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sarvam.prototype.R
import com.sarvam.prototype.data.PlayerProgress
import com.sarvam.prototype.ui.theme.SwalpaColors

private val ink = Color(0xFF141417)
private val secondaryInk = Color(0xFF57575F)
private val amberCard = Color(0xFFFFC15A)
private val periwinkleCard = Color(0xFF9FB8FF)

private data class SituationTile(val title: String, val subtitle: String, @DrawableRes val icon: Int)

private val situations = listOf(
    SituationTile("Delivery", "Gates & arrival", R.drawable.home_parcel),
    SituationTile("Auto", "Stops & meter", R.drawable.home_auto),
    SituationTile("Cab", "Pickup & AC", R.drawable.home_cab),
    SituationTile("Bus", "Tickets & stops", R.drawable.home_bus),
    SituationTile("Buying", "Prices & UPI", R.drawable.home_market),
    SituationTile("Travelling", "Metro & help", R.drawable.home_metro)
)

internal fun situationIcon(topic: String): Int =
    situations.firstOrNull { it.title == topic }?.icon ?: R.drawable.home_mic

@Composable
fun SpeakScreen(
    onSnap: () -> Unit,
    progress: PlayerProgress,
    onOpenSayIt: (String) -> Unit,
    onOpenSayItComposer: (String) -> Unit,
    onOpenConversation: () -> Unit,
    onOpenTrail: () -> Unit,
    onOpenAskAgain: () -> Unit,
    onOpenPreferences: () -> Unit,
    dueCount: Int, onReview: () -> Unit
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .navigationBarsPadding()
            .padding(bottom = 90.dp), // Floating tab bar and its margins
        contentAlignment = Alignment.TopCenter
    ) {
        val availableWidth = maxWidth.coerceAtMost(560.dp) / LocalDensity.current.fontScale
        val compact = availableWidth < 370.dp
        val stack = availableWidth < 320.dp
        val cardHeight = (maxHeight * .20f).coerceIn(126.dp, 166.dp)
        val rowHeight = (maxHeight * .091f).coerceIn(56.dp, 80.dp)
        val sayIt = { onOpenSayItComposer("General") }
        Column(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .heightIn(min = maxHeight.coerceAtMost(800.dp))
                .padding(horizontal = if (compact) 14.dp else 18.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            HomeHeader(progress.levelTitle, onOpenPreferences, dueCount, onReview)
            DailyGoal(progress, onOpenTrail)

            // Keep paired cards the same height even when the text wraps.
            val columns = if (stack) 1 else 2
            val cardModifier = Modifier.heightIn(min = if (stack) 120.dp else cardHeight)
            if (stack) {
                SayItCard(cardModifier, compact, sayIt)
                Spacer(Modifier.height(10.dp))
                ConversationCard(cardModifier, compact, onOpenConversation)
            } else {
                Row(
                    Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val paired = cardModifier.weight(1f).fillMaxHeight()
                    SayItCard(paired, compact, sayIt)
                    ConversationCard(paired, compact, onOpenConversation)
                }
            }

            SnapShortcut(onSnap)
            Column(Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 6.dp)) {
                Text("Situations", color = ink, fontSize = 23.sp, fontWeight = FontWeight.Black)
                Spacer(Modifier.height(4.dp))
                situations.chunked(columns).forEachIndexed { index, row ->
                    if (index > 0) HorizontalDivider(color = Color(0xFFE3E3E7))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        row.forEach { tile ->
                            SituationShortcut(
                                tile = tile,
                                practiced = tile.title in progress.practicedSituations,
                                compact = compact,
                                modifier = Modifier.weight(1f).heightIn(min = rowHeight),
                                onClick = { onOpenSayIt(tile.title) }
                            )
                        }
                    }
                }
            }
            SlowDownButton(onOpenAskAgain)
        }
    }
}

@Composable
internal fun PixelIcon(@DrawableRes resource: Int, size: Dp) {
    Image(
        bitmap = ImageBitmap.imageResource(resource),
        contentDescription = null,
        modifier = Modifier.size(size),
        filterQuality = FilterQuality.None
    )
}

@Composable
private fun HomeHeader(levelTitle: String?, onPreferences: () -> Unit, dueCount: Int, onReview: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(42.dp).clip(RoundedCornerShape(11.dp))
                .clickable(role = Role.Button, onClickLabel = "Preferences", onClick = onPreferences),
            contentAlignment = Alignment.Center
        ) {
            com.sarvam.prototype.ui.screens.SaMark(Modifier.size(42.dp))
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text("Swalpa", fontSize = 23.sp, lineHeight = 25.sp, fontWeight = FontWeight.Black, color = ink)
            if (levelTitle != null) Text(levelTitle, fontSize = 13.sp, lineHeight = 17.sp, color = secondaryInk)
        }
        if (dueCount > 0) androidx.compose.material3.TextButton(onClick = onReview) {
            Text("Review $dueCount", color = Color(0xFF2047D4), fontWeight = FontWeight.Bold)
        }
        IconButton(onClick = onPreferences) {
            Icon(Icons.Outlined.Tune, "Preferences", Modifier.size(26.dp), tint = ink)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DailyGoal(progress: PlayerProgress, onClick: () -> Unit) {
    val completed = progress.dailyActions.coerceAtMost(progress.dailyGoal)
    Column(
        Modifier.fillMaxWidth().padding(vertical = 12.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(role = Role.Button, onClickLabel = "Open learning path", onClick = onClick)
    ) {
        FlowRow(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Daily goal", fontSize = 23.sp, fontWeight = FontWeight.Black, color = ink)
                Spacer(Modifier.width(7.dp))
                Text("$completed/${progress.dailyGoal}", fontSize = 20.sp, color = secondaryInk)
            }
            Row(Modifier.align(Alignment.CenterVertically), verticalAlignment = Alignment.CenterVertically) {
                PixelIcon(R.drawable.home_flame, 22.dp)
                Spacer(Modifier.width(5.dp))
                Text("${progress.streakDays}d streak", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = ink)
            }
        }
        Spacer(Modifier.height(13.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            repeat(progress.dailyGoal) { index ->
                Spacer(
                    Modifier.weight(1f).height(10.dp).background(
                        if (index < completed) Color(0xFF2047F5) else Color(0xFFE0E0E3),
                        RoundedCornerShape(3.dp)
                    )
                )
            }
        }
        Spacer(Modifier.height(9.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Level ${progress.level} · ${progress.xp} XP", modifier = Modifier.weight(1f),
                fontSize = 14.sp, color = secondaryInk, fontWeight = FontWeight.Medium)
            Text(
                if (progress.completedLessonIds.isEmpty()) "Start learning" else "Continue learning",
                fontSize = 14.sp, color = Color(0xFF2047D4), fontWeight = FontWeight.Bold
            )
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = Color(0xFF2047D4))
        }
    }
}

@Composable
private fun SayItCard(modifier: Modifier, compact: Boolean, onClick: () -> Unit) {
    ActionCard(
        "Translate", "One phrase", R.drawable.home_mic,
        amberCard, modifier, compact, onClick
    )
}

@Composable
private fun ConversationCard(modifier: Modifier, compact: Boolean, onClick: () -> Unit) {
    ActionCard(
        "Live talk", "Take turns", R.drawable.home_headphones,
        periwinkleCard, modifier, compact, onClick
    )
}

@Composable
private fun ActionCard(
    title: String,
    subtitle: String,
    @DrawableRes icon: Int,
    color: Color,
    modifier: Modifier,
    compact: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp))
            .background(color)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(if (compact) 12.dp else 16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            PixelIcon(icon, if (compact) 40.dp else 46.dp)
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = ink)
        }
        Column(Modifier.padding(top = 10.dp)) {
            Text(
                title, color = ink, fontSize = if (compact) 21.sp else 24.sp,
                letterSpacing = (-0.5).sp, fontWeight = FontWeight.Black
            )
            Spacer(Modifier.height(3.dp))
            Text(subtitle, color = ink, fontSize = if (compact) 13.sp else 14.sp, lineHeight = 18.sp)
        }
    }
}

@Composable
private fun SituationShortcut(
    tile: SituationTile,
    practiced: Boolean,
    compact: Boolean,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier.clip(RoundedCornerShape(12.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 8.dp, horizontal = if (compact) 0.dp else 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PixelIcon(tile.icon, if (compact) 38.dp else 44.dp)
        Spacer(Modifier.width(if (compact) 9.dp else 12.dp))
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(tile.title, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = ink)
                if (practiced) {
                    Spacer(Modifier.width(4.dp))
                    Icon(Icons.Rounded.CheckCircle, "Done", Modifier.size(14.dp), tint = SwalpaColors.Jade)
                }
            }
            Text(tile.subtitle, fontSize = 13.sp, lineHeight = 17.sp, color = secondaryInk)
        }
    }
}

@Composable
private fun SlowDownButton(onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp).clip(RoundedCornerShape(16.dp))
            .background(Color(0xFFF1F1F3))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Rounded.FastRewind, contentDescription = null, Modifier.size(24.dp), tint = ink)
        Spacer(Modifier.width(10.dp))
        Text(
            "Ask them to slow down", color = ink, fontSize = 16.sp,
            fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f)
        )
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = ink)
    }
}
