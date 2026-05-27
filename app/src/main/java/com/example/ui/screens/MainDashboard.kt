package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MatchPrediction
import com.example.data.LeaderboardMember
import com.example.data.StandingsTeam
import com.example.data.TriviaQuestion
import com.example.ui.theme.*
import com.example.ui.viewmodel.WorldCupViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainDashboard(
    viewModel: WorldCupViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableStateOf(0) }
    
    val predictions by viewModel.predictionsState.collectAsState()
    val leaderboard by viewModel.leaderboardState.collectAsState()
    val trivia by viewModel.triviaState.collectAsState()
    val standings by viewModel.standingsState.collectAsState()

    val tabs = listOf(
        "📋 Templates",
        "⚽ Predictions",
        "📊 Standings",
        "🧠 Trivia",
        "🏆 Leaderboard"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Letter badge avatar bg-[#1B6D32] with text bold white S
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(VibrantGreenDark)
                        ) {
                            Text(
                                text = "S",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                        }
                        Column {
                            Text(
                                text = "Soomra FC",
                                fontWeight = FontWeight.Bold,
                                color = VibrantText,
                                fontSize = 18.sp
                            )
                            Text(
                                text = "2.4M followers • WhatsApp Channel",
                                style = MaterialTheme.typography.bodySmall,
                                color = VibrantMutedText,
                                fontSize = 11.sp
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = VibrantGreenHeader,
                    titleContentColor = VibrantText
                ),
                actions = {
                    IconButton(
                        onClick = {
                            viewModel.resetTrivia()
                            Toast.makeText(context, "Trivia Status Reset!", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.testTag("reset_trivia_appbar")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Reset Games",
                            tint = VibrantGreenDark
                        )
                    }
                }
            )
        },
        containerColor = VibrantBg
    ) { innerPadding ->
        Column(
            modifier = modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            // Horizontal Tab Selector Bar (optimized to match the bottom-bar background #F0F5F0)
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color(0xFFF0F5F0),
                contentColor = VibrantGreenDark,
                edgePadding = 8.dp
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = {
                            Text(
                                text = title,
                                fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal,
                                color = if (selectedTab == index) VibrantGreenDark else VibrantMutedText,
                                fontSize = 13.sp
                            )
                        },
                        modifier = Modifier.testTag("tab_selector_$index")
                    )
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when (selectedTab) {
                    0 -> TemplatesTab(context)
                    1 -> PredictionsTab(predictions, viewModel, context)
                    2 -> StandingsTab(standings, viewModel, context)
                    3 -> TriviaTab(trivia, viewModel, context)
                    4 -> LeaderboardTab(leaderboard, viewModel, context)
                }
            }
        }
    }
}

// Copy helper function
fun copyToClipboard(context: Context, label: String, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val clip = ClipData.newPlainText(label, text)
    clipboard.setPrimaryClip(clip)
    Toast.makeText(context, "$label copied! 📋", Toast.LENGTH_SHORT).show()
}

// ==========================================
// 1. TEMPLATES TAB
// ==========================================
@Composable
fun TemplatesTab(context: Context) {
    val templatesList = listOf(
        CopyableCampaign(
            title = "🗳️ Prediction Poll: Opening Match (Mexico vs Qualifier)",
            tag = "poll_mexico",
            caption = "Post this on June 10 or early June 11 to hype up the historic kickoff at Estadio Azteca!",
            content = """⚽ *SOOMRA FC WORLD CUP PREDICTION!* ⚽

The wait is officially OVER! The 2026 World Cup kicks off tomorrow at the historic Estadio Azteca! 🇲🇽🔥

Who takes the crown in the massive opening fixture? Drop your vote below right now! 👇

*(Admin: Create a native WhatsApp poll with these exact options)*
🗳️ Mexico Win 🇲🇽
🗳️ Draw 🤝
🗳️ Opening Opponent Win 🌍"""
        ),
        CopyableCampaign(
            title = "🌍 Predictions Day 2: Canada & USA Double Header",
            tag = "poll_day2",
            caption = "Post on June 12. Canada makes debut in Toronto & USA starts in Los Angeles on home turf!",
            content = """🌍 *DAY 2: THE NORTH AMERICAN SHOWDOWN* 🌍

Massive matchday today as both co-hosts step onto the pitch for the first time! 🇨🇦 🇺🇸

Which home nation secures a dominant 3 points today? Cast your votes below, Soomra FC! 👇

*(Admin: Create a poll with these options)*
🗳️ Canada wins in Toronto! 🇨🇦
🗳️ USA wins in Los Angeles! 🇺🇸
🗳️ Both drop points! 🤯"""
        ),
        CopyableCampaign(
            title = "🧠 Historical Trivia: Continuous World Cup streak",
            tag = "trivia_continuous",
            caption = "Test your channel's real football IQ anytime during launch week!",
            content = """🧠 *SOOMRA FC WORLD CUP TRIVIA* 🧠

Let’s test your actual football IQ before the matches start. No cheating! ❌

*Question:* Only one country has successfully qualified for *every single* FIFA World Cup tournament since its inception in 1930. Which nation holds this flawless record? 🏆🇧🇷🇩🇪🇮🇹

*The first 3 members to reply with the correct country name get pinned at the top of our channel as our Matchday Experts!* Go! 👇

*(Answer for Admin: Brazil)*"""
        ),
        CopyableCampaign(
            title = "💡 Pro Engagement Tip: Channel Reaction Keys",
            tag = "reaction_keys",
            caption = "Copy this at the footer of text posts. Let channel followers vote with single tap emojis!",
            content = """💥 *SOOMRA FC FAN FAVORITE REACTION KEYS* 💥
Show your allegiance instantly! React to this message right now with your team's hero:

 👍 = Supporting Argentina / Messi 🇦🇷
 🔥 = Supporting Portugal / Ronaldo 🇵🇹
 ❤️ = Supporting Brazil / Neymar Jr. 🇧🇷
 ⚡ = Supporting France / Mbappe 🇫🇷

Let's see who dominates the reactions! 👇"""
        )
    )

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("templates_tab_container")
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = VibrantGreenHeader),
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, VibrantCardBorder, RoundedCornerShape(28.dp))
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("🚀", fontSize = 24.sp, modifier = Modifier.padding(end = 8.dp))
                        Text(
                            "WhatsApp Broadcast Templates",
                            fontWeight = FontWeight.Bold,
                            color = VibrantGreenDark,
                            fontSize = 18.sp
                        )
                    }
                    Text(
                        "These ready-to-use templates are fully optimized with locked-in 2026 World Cup opening dates, host flags, and emojis. Tap 'Copy to Channel' to instantly sync your WhatsApp broadcast updates!",
                        style = MaterialTheme.typography.bodySmall,
                        color = VibrantText.copy(alpha = 0.8f),
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
        }

        items(templatesList) { campaign ->
            Card(
                colors = CardDefaults.cardColors(containerColor = VibrantCardWhite),
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, VibrantCardBorder, RoundedCornerShape(28.dp))
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = campaign.title,
                        fontWeight = FontWeight.Bold,
                        color = VibrantText,
                        fontSize = 16.sp
                    )
                    Text(
                        text = campaign.caption,
                        style = MaterialTheme.typography.bodySmall,
                        color = VibrantMutedText,
                        modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(VibrantBg, RoundedCornerShape(16.dp))
                            .border(1.dp, VibrantCardBorder, RoundedCornerShape(16.dp))
                            .padding(14.dp)
                    ) {
                        Text(
                            text = campaign.content,
                            style = MaterialTheme.typography.bodyMedium,
                            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                            color = VibrantText.copy(alpha = 0.9f)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = { copyToClipboard(context, "Copy-Paste Template", campaign.content) },
                        colors = ButtonDefaults.buttonColors(containerColor = VibrantGreenDark, contentColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .align(Alignment.End)
                            .testTag("copy_btn_${campaign.tag}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share, 
                            contentDescription = "Copy",
                            modifier = Modifier.size(16.dp).padding(end = 4.dp),
                            tint = Color.White
                        )
                        Text("Copy to WhatsApp", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

data class CopyableCampaign(
    val title: String,
    val tag: String,
    val caption: String,
    val content: String
)

// ==========================================
// 2. PREDICTIONS TAB (INTERACTIVE VOTING)
// ==========================================
@Composable
fun PredictionsTab(
    predictions: List<MatchPrediction>,
    viewModel: WorldCupViewModel,
    context: Context
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("predictions_tab_container")
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = VibrantGreenHeader),
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, VibrantCardBorder, RoundedCornerShape(28.dp))
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        "⚽ Match Predictions Arena",
                        fontWeight = FontWeight.Bold,
                        color = VibrantGreenDark,
                        fontSize = 18.sp
                    )
                    Text(
                        "Test prediction outcomes for the 2026 World Cup's historical launch games! Select your predicted outcome below to see vote metrics, and help Soomra FC channels benchmark member voting trends.",
                        style = MaterialTheme.typography.bodySmall,
                        color = VibrantText.copy(alpha = 0.8f),
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
        }

        if (predictions.isEmpty()) {
            item {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Loading interactive fixtures...", color = VibrantMutedText)
                }
            }
        } else {
            items(predictions) { match ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = VibrantCardWhite),
                    shape = RoundedCornerShape(28.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            if (match.isPredicted) VibrantGreenDark.copy(alpha = 0.8f) else VibrantCardBorder,
                            RoundedCornerShape(28.dp)
                        )
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = match.kickoffDate,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = VibrantTriviaText
                            )
                            Badge(
                                containerColor = if (match.matchStatus == "Upcoming") VibrantGreenDark else AccentRed,
                                contentColor = Color.White
                            ) {
                                Text(
                                    match.matchStatus.uppercase(),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Score board UI
                        Row(
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            // Home Team
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                                Text(match.homeFlag, fontSize = 36.sp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(match.homeTeam, fontWeight = FontWeight.Bold, color = VibrantText, textAlign = TextAlign.Center)
                            }

                            // VS / Score Indicator
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(VibrantBg, RoundedCornerShape(20.dp))
                                    .border(1.dp, VibrantCardBorder, RoundedCornerShape(20.dp))
                            ) {
                                Text("VS", fontWeight = FontWeight.Black, color = VibrantGreenDark, fontSize = 14.sp)
                            }

                            // Away Team
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                                Text(match.awayFlag, fontSize = 36.sp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(match.awayTeam, fontWeight = FontWeight.Bold, color = VibrantText, textAlign = TextAlign.Center)
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(14.dp), tint = VibrantMutedText)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(match.stadium, fontSize = 11.sp, color = VibrantMutedText)
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Choices
                        Text(
                            text = "Cast Your Channel Prediction:",
                            fontWeight = FontWeight.Bold,
                            color = VibrantText,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            val options = listOf("HOME", "DRAW", "AWAY")
                            options.forEach { option ->
                                val isSelected = match.predictedChoice == option
                                OutlinedButton(
                                    onClick = { viewModel.makePrediction(match.matchId, option) },
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = if (isSelected) VibrantGreenDark else VibrantButtonBg,
                                        contentColor = if (isSelected) Color.White else VibrantText
                                    ),
                                    border = BorderStroke(
                                        1.dp,
                                        if (isSelected) VibrantGreenDark else VibrantButtonBorder
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp) // Touch target minimum
                                        .testTag("match_${match.matchId}_btn_${option}")
                                ) {
                                    val textToShow = when (option) {
                                        "HOME" -> match.homeTeam
                                        "DRAW" -> "Draw 🤝"
                                        "AWAY" -> "Opponent 🌍"
                                        else -> option
                                    }
                                    Text(
                                        textToShow,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        if (match.isPredicted) {
                            Spacer(modifier = Modifier.height(16.dp))
                            Column(modifier = Modifier.padding(top = 4.dp)) {
                                Text(
                                    "🗳️ WhatsApp Live Member Poll Simulator Metrics:",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = VibrantMutedText
                                )
                                Spacer(modifier = Modifier.height(8.dp))

                                val percentages = when (match.matchId) {
                                    1 -> if (match.predictedChoice == "HOME") Triple(82, 12, 6) else if (match.predictedChoice == "AWAY") Triple(42, 12, 46) else Triple(52, 38, 10)
                                    2 -> if (match.predictedChoice == "HOME") Triple(75, 15, 10) else if (match.predictedChoice == "AWAY") Triple(35, 15, 50) else Triple(45, 45, 10)
                                    3 -> if (match.predictedChoice == "HOME") Triple(86, 10, 4) else if (match.predictedChoice == "AWAY") Triple(30, 10, 60) else Triple(40, 50, 10)
                                    else -> Triple(60, 20, 20)
                                }

                                PredictMetricBar("Home (${match.homeTeam})", percentages.first, VibrantGreenDark)
                                PredictMetricBar("Draw 🤝", percentages.second, VibrantGreenHeader)
                                PredictMetricBar("Opening Opponent 🌍", percentages.third, Color(0xFFF09B90))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PredictMetricBar(label: String, percentage: Int, color: Color) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(label, fontSize = 11.sp, color = VibrantText, fontWeight = FontWeight.Bold)
            Text("$percentage%", fontSize = 11.sp, color = VibrantGreenDark, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(2.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(VibrantButtonBg)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(percentage / 100f)
                    .background(color)
            )
        }
    }
}

// ==========================================
// 3. STANDINGS & SHEDS TAB
// ==========================================
@Composable
fun StandingsTab(
    standings: List<StandingsTeam>,
    viewModel: WorldCupViewModel,
    context: Context
) {
    var selectedGroupTab by remember { mutableStateOf("Group A") }
    var statsEditTeam by remember { mutableStateOf<StandingsTeam?>(null) }

    val filteredList = standings.filter { it.groupName == selectedGroupTab }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("standings_tab_container")
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = VibrantGreenHeader),
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, VibrantCardBorder, RoundedCornerShape(28.dp))
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        "📊 World Cup 2026 Host Pools",
                        fontWeight = FontWeight.Bold,
                        color = VibrantGreenDark,
                        fontSize = 18.sp
                    )
                    Text(
                        "Live, interactive tables for groups containing co-hosts (Mexico - Grp A, Canada - Grp B, USA - Grp D). Tap any host nation row to dynamically simulate a new match score, updating standing matrices instantly!",
                        style = MaterialTheme.typography.bodySmall,
                        color = VibrantText.copy(alpha = 0.8f),
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
        }

        // Host Group Filter Buttons (Bento styled)
        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                val groupsList = listOf("Group A", "Group B", "Group D")
                groupsList.forEach { groupItem ->
                    val isGroupSelected = selectedGroupTab == groupItem
                    val hostBadgeText = when (groupItem) {
                        "Group A" -> "🇲🇽 Mexico"
                        "Group B" -> "🇨🇦 Canada"
                        "Group D" -> "🇺🇸 USA"
                        else -> ""
                    }
                    Button(
                        onClick = { selectedGroupTab = groupItem },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isGroupSelected) VibrantGreenDark else VibrantButtonBg,
                            contentColor = if (isGroupSelected) Color.White else VibrantText
                        ),
                        border = BorderStroke(1.dp, if (isGroupSelected) VibrantGreenDark else VibrantButtonBorder),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("filter_btn_${groupItem.replace(" ", "")}")
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(groupItem, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text(hostBadgeText, fontSize = 9.sp, color = if (isGroupSelected) Color.White.copy(alpha = 0.8f) else VibrantMutedText, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }

        // Leaderboard Matrix standings table (Bento style card with white borders and green highlights)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = VibrantCardWhite),
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, VibrantCardBorder, RoundedCornerShape(28.dp))
            ) {
                // Ensure horizontal scrolling for rich tabular data
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                ) {
                    Column(
                        modifier = Modifier
                            .width(720.dp) // Ensures columns have adequate breathing space
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(VibrantGreenHeader)
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("GROUP", fontWeight = FontWeight.Bold, color = VibrantGreenDark, fontSize = 11.sp, modifier = Modifier.weight(1.2f), textAlign = TextAlign.Start)
                            Text("TEAM", fontWeight = FontWeight.Bold, color = VibrantGreenDark, fontSize = 11.sp, modifier = Modifier.weight(1.6f))
                            Text("PLAYED", fontWeight = FontWeight.Bold, color = VibrantGreenDark, fontSize = 11.sp, modifier = Modifier.weight(0.8f), textAlign = TextAlign.Center)
                            Text("WON", fontWeight = FontWeight.Bold, color = VibrantGreenDark, fontSize = 11.sp, modifier = Modifier.weight(0.6f), textAlign = TextAlign.Center)
                            Text("DRAWN", fontWeight = FontWeight.Bold, color = VibrantGreenDark, fontSize = 11.sp, modifier = Modifier.weight(0.6f), textAlign = TextAlign.Center)
                            Text("LOST", fontWeight = FontWeight.Bold, color = VibrantGreenDark, fontSize = 11.sp, modifier = Modifier.weight(0.6f), textAlign = TextAlign.Center)
                            Text("GF", fontWeight = FontWeight.Bold, color = VibrantGreenDark, fontSize = 11.sp, modifier = Modifier.weight(0.7f), textAlign = TextAlign.Center)
                            Text("GA", fontWeight = FontWeight.Bold, color = VibrantGreenDark, fontSize = 11.sp, modifier = Modifier.weight(0.7f), textAlign = TextAlign.Center)
                            Text("GD", fontWeight = FontWeight.Bold, color = VibrantGreenDark, fontSize = 11.sp, modifier = Modifier.weight(0.7f), textAlign = TextAlign.Center)
                            Text("POINTS", fontWeight = FontWeight.Bold, color = VibrantGreenDark, fontSize = 11.sp, modifier = Modifier.weight(0.9f), textAlign = TextAlign.Center)
                        }

                        filteredList.forEachIndexed { idx, team ->
                            val isHighlighted = team.teamName in listOf("Mexico", "Canada", "USA")
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { statsEditTeam = team }
                                    .padding(horizontal = 12.dp, vertical = 14.dp)
                                    .background(if (idx % 2 == 1) VibrantBg.copy(alpha = 0.5f) else Color.Transparent),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(team.groupName, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = VibrantMutedText, modifier = Modifier.weight(1.2f), textAlign = TextAlign.Start)
                                Row(modifier = Modifier.weight(1.6f), verticalAlignment = Alignment.CenterVertically) {
                                    Text(team.flag, fontSize = 16.sp, modifier = Modifier.padding(end = 6.dp))
                                    Text(
                                        team.teamName,
                                        fontWeight = if (isHighlighted) FontWeight.Black else FontWeight.Normal,
                                        color = if (isHighlighted) VibrantGreenDark else VibrantText,
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(team.played.toString(), fontSize = 12.sp, color = VibrantText, modifier = Modifier.weight(0.8f), textAlign = TextAlign.Center)
                                Text(team.won.toString(), fontSize = 12.sp, color = VibrantText, modifier = Modifier.weight(0.6f), textAlign = TextAlign.Center)
                                Text(team.drawn.toString(), fontSize = 12.sp, color = VibrantText, modifier = Modifier.weight(0.6f), textAlign = TextAlign.Center)
                                Text(team.lost.toString(), fontSize = 12.sp, color = VibrantText, modifier = Modifier.weight(0.6f), textAlign = TextAlign.Center)
                                Text(team.goalsFor.toString(), fontSize = 12.sp, color = VibrantText, modifier = Modifier.weight(0.7f), textAlign = TextAlign.Center)
                                Text(team.goalsAgainst.toString(), fontSize = 12.sp, color = VibrantText, modifier = Modifier.weight(0.7f), textAlign = TextAlign.Center)
                                
                                val gd = team.goalsFor - team.goalsAgainst
                                val gdSign = if (gd > 0) "+$gd" else "$gd"
                                Text(gdSign, fontSize = 12.sp, color = if (gd >= 0) VibrantGreenDark else AccentRed, modifier = Modifier.weight(0.7f), textAlign = TextAlign.Center)
                                Text(team.points.toString(), fontWeight = FontWeight.Black, color = VibrantGreenDark, fontSize = 13.sp, modifier = Modifier.weight(0.9f), textAlign = TextAlign.Center)
                            }
                            if (idx < filteredList.size - 1) {
                                HorizontalDivider(color = VibrantCardBorder, thickness = 1.dp)
                            }
                        }
                    }
                }
            }
        }

        // Matches table header
        item {
            Text(
                "📅 2026 WORLD CUP MATCH SCHEDULE & UPDATES",
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = VibrantTriviaText,
                modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
            )
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = VibrantCardWhite),
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, VibrantCardBorder, RoundedCornerShape(28.dp))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                ) {
                    Column(
                        modifier = Modifier
                            .width(620.dp) // Ensures columns have adequate breathing space
                    ) {
                        // Header
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(VibrantGreenHeader)
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("DATE", fontWeight = FontWeight.Bold, color = VibrantGreenDark, fontSize = 11.sp, modifier = Modifier.weight(1.2f))
                            Text("TIME (LOCAL)", fontWeight = FontWeight.Bold, color = VibrantGreenDark, fontSize = 11.sp, modifier = Modifier.weight(1.5f))
                            Text("MATCH", fontWeight = FontWeight.Bold, color = VibrantGreenDark, fontSize = 11.sp, modifier = Modifier.weight(2.2f))
                            Text("RESULT", fontWeight = FontWeight.Bold, color = VibrantGreenDark, fontSize = 11.sp, modifier = Modifier.weight(1.1f), textAlign = TextAlign.Center)
                        }

                        val matches = listOf(
                            WorldCupMatchPlaceholder("June 11, 2026", "17:00 CDMX", "🇲🇽 Mexico vs 🇨🇲 Cameroon", "2 - 1 🏆"),
                            WorldCupMatchPlaceholder("June 11, 2026", "20:00 LA", "🇺🇸 USA vs 🇩🇪 Germany", "1 - 1 🤝"),
                            WorldCupMatchPlaceholder("June 12, 2026", "16:00 CDMX", "🇪🇨 Ecuador vs 🌍 Wildcard", "Upcoming Match"),
                            WorldCupMatchPlaceholder("June 12, 2026", "17:00 Toronto", "🇨🇦 Canada vs 🇯🇵 Japan", "Upcoming Match"),
                            WorldCupMatchPlaceholder("June 12, 2026", "20:00 LA", "🇺🇸 USA vs 🌍 Qualifier", "Upcoming Match"),
                            WorldCupMatchPlaceholder("June 13, 2026", "15:00 NY/NJ", "🇦🇷 Argentina vs ⚡ France", "Upcoming Match"),
                            WorldCupMatchPlaceholder("June 14, 2026", "18:00 Toronto", "🇧🇪 Belgium vs 🌍 Playoff", "Upcoming Match")
                        )

                        matches.forEachIndexed { idx, match ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 12.dp)
                                    .background(if (idx % 2 == 1) VibrantBg.copy(alpha = 0.5f) else Color.Transparent),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(match.date, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = VibrantText, modifier = Modifier.weight(1.2f))
                                Text(match.time, fontSize = 11.sp, color = VibrantMutedText, modifier = Modifier.weight(1.5f))
                                Text(match.fixture, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = VibrantText, modifier = Modifier.weight(2.2f))
                                
                                val isUpcoming = match.result == "Upcoming Match"
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .weight(1.1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isUpcoming) VibrantButtonBg else VibrantGreenHeader)
                                        .padding(vertical = 4.dp)
                                ) {
                                    Text(
                                        text = match.result,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isUpcoming) VibrantMutedText else VibrantGreenDark,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                            if (idx < matches.size - 1) {
                                HorizontalDivider(color = VibrantCardBorder, thickness = 1.dp)
                            }
                        }
                    }
                }
            }
        }
    }

    // Interactive Dialog to Edit Standing Numbers
    statsEditTeam?.let { team ->
        var winsInput by remember { mutableStateOf(team.won.toString()) }
        var drawsInput by remember { mutableStateOf(team.drawn.toString()) }
        var lossesInput by remember { mutableStateOf(team.lost.toString()) }
        var gfInput by remember { mutableStateOf(team.goalsFor.toString()) }
        var gaInput by remember { mutableStateOf(team.goalsAgainst.toString()) }

        AlertDialog(
            onDismissRequest = { statsEditTeam = null },
            containerColor = VibrantCardWhite,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(team.flag, fontSize = 24.sp, modifier = Modifier.padding(end = 8.dp))
                    Text("Simulate ${team.teamName} Match", color = VibrantGreenDark, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Directly edit standings counts (W, D, L, Goals) to simulate updates to live Group tables:", style = MaterialTheme.typography.bodySmall, color = VibrantMutedText)

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = winsInput,
                            onValueChange = { winsInput = it },
                            label = { Text("Wins(W)", fontSize = 10.sp) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = VibrantText, unfocusedTextColor = VibrantText, focusedBorderColor = VibrantGreenDark),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = drawsInput,
                            onValueChange = { drawsInput = it },
                            label = { Text("Draws(D)", fontSize = 10.sp) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = VibrantText, unfocusedTextColor = VibrantText, focusedBorderColor = VibrantGreenDark),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = lossesInput,
                            onValueChange = { lossesInput = it },
                            label = { Text("Loss(L)", fontSize = 10.sp) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = VibrantText, unfocusedTextColor = VibrantText, focusedBorderColor = VibrantGreenDark),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = gfInput,
                            onValueChange = { gfInput = it },
                            label = { Text("Goals For (GF)", fontSize = 11.sp) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = VibrantText, unfocusedTextColor = VibrantText, focusedBorderColor = VibrantGreenDark),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = gaInput,
                            onValueChange = { gaInput = it },
                            label = { Text("Goals Against (GA)", fontSize = 11.sp) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = VibrantText, unfocusedTextColor = VibrantText, focusedBorderColor = VibrantGreenDark),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val w = winsInput.toIntOrNull() ?: 0
                        val d = drawsInput.toIntOrNull() ?: 0
                        val l = lossesInput.toIntOrNull() ?: 0
                        val gf = gfInput.toIntOrNull() ?: 0
                        val ga = gaInput.toIntOrNull() ?: 0
                        
                        viewModel.updateTeamStats(team.id, w, d, l, gf, ga)
                        Toast.makeText(context, "${team.teamName} results simulated!", Toast.LENGTH_SHORT).show()
                        statsEditTeam = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = VibrantGreenDark, contentColor = Color.White)
                ) {
                    Text("Apply & Update Table", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { statsEditTeam = null }) {
                    Text("Cancel", color = VibrantMutedText)
                }
            }
        )
    }
}

@Composable
fun ScheduleEventRow(date: String, fixture: String, venue: String) {
    Column {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(fixture, fontWeight = FontWeight.Bold, color = VibrantText, fontSize = 12.sp)
            Text(date, fontWeight = FontWeight.Bold, color = VibrantTriviaText, fontSize = 10.sp)
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(venue, style = MaterialTheme.typography.bodySmall, color = VibrantMutedText, fontSize = 10.sp)
    }
}

// ==========================================
// 4. TRIVIA TAB (QUIZ LEAGUE)
// ==========================================
@Composable
fun TriviaTab(
    triviaList: List<TriviaQuestion>,
    viewModel: WorldCupViewModel,
    context: Context
) {
    val score = triviaList.count { it.isAnswered && it.isCorrectlyAnswered }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("trivia_tab_container")
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = VibrantTriviaBg),
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, VibrantCardBorder, RoundedCornerShape(28.dp))
            ) {
                Row(
                    modifier = Modifier.padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "🧠 High-IQ Trivia League",
                            fontWeight = FontWeight.Bold,
                            color = VibrantTriviaText,
                            fontSize = 18.sp
                        )
                        Text(
                            "Warm up Soomra FC channels before predictions start! Take the quiz directly in-app or copy questions and explanations to post online.",
                            style = MaterialTheme.typography.bodySmall,
                            color = VibrantTriviaText.copy(alpha = 0.8f),
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .padding(start = 12.dp)
                            .size(64.dp)
                            .background(VibrantCardWhite, RoundedCornerShape(32.dp))
                            .border(2.dp, VibrantGreenDark, RoundedCornerShape(32.dp))
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("$score/${triviaList.size}", fontWeight = FontWeight.Black, color = VibrantGreenDark, fontSize = 16.sp)
                            Text("SCORE", fontSize = 8.sp, color = VibrantMutedText, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        if (triviaList.isEmpty()) {
            item {
                Text("Loading Trivia Data...", color = VibrantText)
            }
        } else {
            items(triviaList) { question ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = VibrantCardWhite),
                    shape = RoundedCornerShape(28.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            if (question.isAnswered) {
                                if (question.isCorrectlyAnswered) VibrantGreenDark.copy(alpha = 0.8f) else AccentRed.copy(alpha = 0.8f)
                            } else VibrantCardBorder,
                            RoundedCornerShape(28.dp)
                        )
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                "QUESTION 0${question.id}",
                                fontWeight = FontWeight.Black,
                                color = VibrantTriviaText,
                                fontSize = 11.sp
                            )
                            if (question.isAnswered) {
                                Text(
                                    if (question.isCorrectlyAnswered) "CORRECT! 🏆" else "INCORRECT ❌",
                                    fontWeight = FontWeight.Bold,
                                    color = if (question.isCorrectlyAnswered) VibrantGreenDark else AccentRed,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(question.question, fontWeight = FontWeight.Bold, color = VibrantText, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(16.dp))

                        // Render Option Choices
                        val choices = listOf(
                            OptionItem("A", question.optionA),
                            OptionItem("B", question.optionB),
                            OptionItem("C", question.optionC),
                            OptionItem("D", question.optionD)
                        )
                        choices.forEach { option ->
                            val isChosen = question.userSelectedAnswer == option.key
                            val isCorrectKey = question.correctAnswer == option.key
                            val outlineColor = when {
                                question.isAnswered && isCorrectKey -> VibrantGreenDark
                                question.isAnswered && isChosen -> AccentRed
                                else -> VibrantCardBorder
                            }
                            val displayBg = when {
                                question.isAnswered && isCorrectKey -> VibrantButtonBg
                                question.isAnswered && isChosen -> ReactionArgBg
                                else -> VibrantBg
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(displayBg)
                                    .border(1.dp, outlineColor, RoundedCornerShape(12.dp))
                                    .clickable(enabled = !question.isAnswered) {
                                        viewModel.submitTriviaAnswer(question.id, option.key)
                                    }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(24.dp)
                                        .background(
                                            if (isChosen) VibrantGreenDark else VibrantButtonBorder,
                                            RoundedCornerShape(12.dp)
                                        )
                                ) {
                                    Text(
                                        option.key,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isChosen) Color.White else VibrantText,
                                        fontSize = 11.sp
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(option.text, color = VibrantText, fontSize = 12.sp, modifier = Modifier.weight(1f))
                            }
                        }

                        // Animate explanation block when answered
                        AnimatedVisibility(
                            visible = question.isAnswered,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically()
                        ) {
                            Column(
                                modifier = Modifier
                                    .padding(top = 16.dp)
                                    .fillMaxWidth()
                                    .background(VibrantTriviaBg, RoundedCornerShape(16.dp))
                                    .border(1.dp, VibrantCardBorder, RoundedCornerShape(16.dp))
                                    .padding(14.dp)
                            ) {
                                Text(
                                    "🧠 Explanation Matrix Highlight:",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = VibrantTriviaText
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    question.explanation,
                                    fontSize = 11.sp,
                                    color = VibrantTriviaText.copy(alpha = 0.9f)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Button(
                                    onClick = {
                                        val quizPost = """🧠 *SOOMRA FC WORLD CUP TRIVIA* 🧠
❓ *Question:* ${question.question}

🗳 *Options:*
A. ${question.optionA}
B. ${question.optionB}
C. ${question.optionC}
D. ${question.optionD}

💡 *Answer Matrix:* The correct answer is Option *${question.correctAnswer}*!
📖 *Explanation:* ${question.explanation}"""
                                        copyToClipboard(context, "Quiz Post", quizPost)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = VibrantGreenDark, contentColor = Color.White),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.align(Alignment.End)
                                ) {
                                    Icon(Icons.Default.Share, contentDescription = "Share", modifier = Modifier.size(12.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Copy Trivia Post", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

data class OptionItem(val key: String, val text: String)

data class WorldCupMatchPlaceholder(
    val date: String,
    val time: String,
    val fixture: String,
    val result: String
)

// ==========================================
// 5. LEADERBOARD TAB
// ==========================================
@Composable
fun LeaderboardTab(
    leaderboardList: List<LeaderboardMember>,
    viewModel: WorldCupViewModel,
    context: Context
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var newMemberName by remember { mutableStateOf("") }
    var newMemberPredictions by remember { mutableStateOf("0") }
    var newMemberTrivia by remember { mutableStateOf("0") }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("leaderboard_tab_container")
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = VibrantGreenHeader),
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, VibrantCardBorder, RoundedCornerShape(28.dp))
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        "🏆 Soomra FC Prediction Standings",
                        fontWeight = FontWeight.Bold,
                        color = VibrantGreenDark,
                        fontSize = 18.sp
                    )
                    Text(
                        "Track which members are submitting the highest volume of correct match outcomes. Keep the rankings live and copy structured, emoji-framed tables with one click to reward your expert channel tipsters!",
                        style = MaterialTheme.typography.bodySmall,
                        color = VibrantText.copy(alpha = 0.8f),
                        modifier = Modifier.padding(top = 8.dp)
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { showAddDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = VibrantGreenDark, contentColor = Color.White),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("add_member_trigger")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Add", modifier = Modifier.size(16.dp), tint = Color.White)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Add Member", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                if (leaderboardList.isEmpty()) {
                                    Toast.makeText(context, "No members to structure!", Toast.LENGTH_SHORT).show()
                                } else {
                                    val sb = StringBuilder()
                                    sb.append("🏆 *SOOMRA FC WORLD CUP LEADERBOARD* 🏆\n")
                                    sb.append("🔥 *Leaderboard updates every Matchday!*\n\n")
                                    sb.append("Which tipster is ruling the world? Here are the official standings:\n\n")
                                    leaderboardList.forEach { member ->
                                        val medal = when (member.rank) {
                                            1 -> "🥇 "
                                            2 -> "🥈 "
                                            3 -> "🥉 "
                                            else -> "👤 "
                                        }
                                        val totalPoints = member.predictionPoints + member.triviaPoints
                                        sb.append("${medal}*Rank ${member.rank}:* ${member.name} — *$totalPoints Points* (${member.predictionPoints} Predictions, ${member.triviaPoints} Trivia)\n")
                                    }
                                    sb.append("\n💥 _Keep making predictions & trivia to rise inside Soomra FC!_ ⚽👇")
                                    copyToClipboard(context, "Leaderboard Ranks Copy", sb.toString())
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF0F5F0), contentColor = VibrantGreenDark),
                            border = BorderStroke(1.dp, VibrantButtonBorder),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1.3f)
                                .height(48.dp)
                                .testTag("copy_leaderboard_copier")
                        ) {
                            Icon(Icons.Default.Share, contentDescription = "Share", modifier = Modifier.size(16.dp), tint = VibrantGreenDark)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Copy WhatsApp Rank", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        if (leaderboardList.isEmpty()) {
            item {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No leaderboard entries yet. Click Add to create!", color = VibrantMutedText)
                }
            }
        } else {
            item {
                Text(
                    "🏆 EXPERT SCOREBOARD POLES",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = VibrantTriviaText
                )
            }

            items(leaderboardList) { member ->
                val isHighlightedRank = member.rank <= 3
                Card(
                    colors = CardDefaults.cardColors(containerColor = VibrantLeaderboardBg),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            if (isHighlightedRank) VibrantLeaderboardAccent.copy(alpha = 0.6f) else Color(0xFF424940),
                            RoundedCornerShape(24.dp)
                        )
                        .testTag("leaderboards_item_${member.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Rank Avatar
                        val avatarBg = when (member.rank) {
                            1 -> VibrantLeaderboardAccent
                            2 -> Color(0xFFE1E2F6)
                            3 -> Color(0xFFFDE293)
                            else -> Color(0xFF424940)
                        }
                        val avatarColor = when (member.rank) {
                            1 -> Color.Black
                            2 -> Color.Black
                            3 -> Color.Black
                            else -> Color.White
                        }
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(avatarBg)
                        ) {
                            Text(
                                text = when (member.rank) {
                                    1 -> "👑"
                                    2 -> "🥈"
                                    3 -> "🥉"
                                    else -> member.rank.toString()
                                },
                                fontWeight = FontWeight.Black,
                                fontSize = 13.sp,
                                color = avatarColor
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        // Name and sub details
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = member.name,
                                fontWeight = FontWeight.Black,
                                color = if (member.rank == 1) VibrantLeaderboardAccent else Color.White,
                                fontSize = 14.sp
                            )
                            Text(
                                "Rank ${member.rank} in Soomra FC",
                                fontSize = 10.sp,
                                color = if (member.rank == 1) VibrantLeaderboardAccent.copy(alpha = 0.8f) else Color(0xFFB5BBB5)
                            )
                            Text(
                                "${member.predictionPoints + member.triviaPoints} total points",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (member.rank == 1) VibrantLeaderboardAccent else Color(0xFFE8F3E9)
                            )
                        }

                        // Score Adjuster Panel for predictions and trivia
                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                // Predictions adjustment
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("🎯 PREDICT", fontSize = 8.sp, color = Color.LightGray, fontWeight = FontWeight.Bold)
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = {
                                                if (member.predictionPoints > 0) {
                                                    viewModel.updateLeaderboardGuesses(member.id, member.predictionPoints - 1)
                                                }
                                            },
                                            modifier = Modifier.size(22.dp).background(Color(0xFF424940), RoundedCornerShape(11.dp))
                                        ) {
                                            Text("-", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                        Text("${member.predictionPoints}", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp))
                                        IconButton(
                                            onClick = {
                                                viewModel.updateLeaderboardGuesses(member.id, member.predictionPoints + 1)
                                            },
                                            modifier = Modifier.size(22.dp).background(Color(0xFF424940), RoundedCornerShape(11.dp))
                                        ) {
                                            Text("+", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.width(4.dp))

                                // Trivia adjustment
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("🧠 TRIVIA", fontSize = 8.sp, color = Color.LightGray, fontWeight = FontWeight.Bold)
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = {
                                                if (member.triviaPoints > 0) {
                                                    viewModel.updateLeaderboardTrivia(member.id, member.triviaPoints - 1)
                                                }
                                            },
                                            modifier = Modifier.size(22.dp).background(Color(0xFF424940), RoundedCornerShape(11.dp))
                                        ) {
                                            Text("-", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                        Text("${member.triviaPoints}", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp))
                                        IconButton(
                                            onClick = {
                                                viewModel.updateLeaderboardTrivia(member.id, member.triviaPoints + 1)
                                            },
                                            modifier = Modifier.size(22.dp).background(Color(0xFF424940), RoundedCornerShape(11.dp))
                                        ) {
                                            Text("+", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.width(4.dp))

                                IconButton(
                                    onClick = { viewModel.removeMember(member.id) },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Delete Tipster",
                                        tint = AccentRed.copy(alpha = 0.9f),
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor = VibrantCardWhite,
            title = {
                Text("Add New Predictive Challenger", color = VibrantGreenDark, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Add a custom group or channel member to the Soomra FC leaderboard table:", style = MaterialTheme.typography.bodySmall, color = VibrantMutedText)

                    OutlinedTextField(
                        value = newMemberName,
                        onValueChange = { newMemberName = it },
                        label = { Text("Member's Name") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = VibrantText, 
                            unfocusedTextColor = VibrantText,
                            focusedBorderColor = VibrantGreenDark
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("add_member_name_field")
                    )

                    OutlinedTextField(
                        value = newMemberPredictions,
                        onValueChange = { newMemberPredictions = it },
                        label = { Text("Initial Prediction Points") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = VibrantText, 
                            unfocusedTextColor = VibrantText,
                            focusedBorderColor = VibrantGreenDark
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("add_member_predict_field")
                    )

                    OutlinedTextField(
                        value = newMemberTrivia,
                        onValueChange = { newMemberTrivia = it },
                        label = { Text("Initial Trivia Points") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = VibrantText, 
                            unfocusedTextColor = VibrantText,
                            focusedBorderColor = VibrantGreenDark
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("add_member_trivia_field")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val predict = newMemberPredictions.toIntOrNull() ?: 0
                        val trivia = newMemberTrivia.toIntOrNull() ?: 0
                        viewModel.addLeaderboardMember(newMemberName, predict, trivia)
                        newMemberName = ""
                        newMemberPredictions = "0"
                        newMemberTrivia = "0"
                        showAddDialog = false
                        Toast.makeText(context, "Challenger added!", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = VibrantGreenDark, contentColor = Color.White),
                    modifier = Modifier.testTag("add_member_submit")
                ) {
                    Text("Add & Sort List", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Cancel", color = VibrantMutedText)
                }
            }
        )
    }
}
