package com.aevum.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.time.Duration
import java.time.LocalDate
import java.time.ZoneId

private val Navy = Color(0xFF10182B)
private val CardNavy = Color(0xFF202C43)
private val Silver = Color(0xFFE4E8F1)
private val MutedSilver = Color(0xFFAAB4C5)
private val DividerSilver = Color(0xFF45516A)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                AevumApp()
            }
        }
    }
}

@Composable
fun AevumApp() {
    var selectedPage by remember { mutableStateOf("Home") }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Navy
    ) {
        if (selectedPage == "Home") {
            HomeScreen(
                onOpenPage = { selectedPage = it }
            )
        } else {
            SectionScreen(
                page = selectedPage,
                onBack = { selectedPage = "Home" }
            )
        }
    }
}

@Composable
fun HomeScreen(onOpenPage: (String) -> Unit) {

    var selectedCountdown by remember { mutableStateOf("2027") }
    var currentTime by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            currentTime = System.currentTimeMillis()
            delay(1000)
        }
    }

    val currentDate = LocalDate.now()
    val targetYear = if (selectedCountdown == "2027") {
        2028
    } else {
        currentDate.year + 1
    }

    val targetTime = LocalDate.of(targetYear, 1, 1)
        .atStartOfDay(ZoneId.systemDefault())
        .toInstant()
        .toEpochMilli()

    val remainingSeconds = maxOf(
        0L,
        (targetTime - currentTime) / 1000
    )

    val days = remainingSeconds / 86400
    val hours = (remainingSeconds % 86400) / 3600
    val minutes = (remainingSeconds % 3600) / 60
    val seconds = remainingSeconds % 60

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Navy)
            .padding(horizontal = 22.dp, vertical = 18.dp)
    ) {

        // HEADER

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "AEVUM",
                color = Silver,
                fontSize = 27.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 4.sp
            )

            Text(
                text = "⚙",
                color = Silver,
                fontSize = 27.sp,
                modifier = Modifier.clickable {
                    onOpenPage("Settings")
                }
            )
        }

        Spacer(modifier = Modifier.height(15.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(DividerSilver)
        )

        // COUNTDOWN

        Spacer(modifier = Modifier.height(38.dp))

        Text(
            text = "TIME REMAINING",
            color = MutedSilver,
            fontSize = 12.sp,
            letterSpacing = 3.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = days.toString(),
            color = Silver,
            fontSize = 66.sp,
            fontWeight = FontWeight.Light,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Text(
            text = "DAYS LEFT",
            color = MutedSilver,
            fontSize = 12.sp,
            letterSpacing = 4.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = String.format(
                java.util.Locale.US,
                "%02d : %02d : %02d",
                hours, minutes, seconds
            ),
            color = Silver,
            fontSize = 25.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 2.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Spacer(modifier = Modifier.height(26.dp))

        // COUNTDOWN SWITCHER

        Row(
            modifier = Modifier.align(Alignment.CenterHorizontally),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CountdownTab(
                label = "2027",
                selected = selectedCountdown == "2027",
                onClick = { selectedCountdown = "2027" }
            )

            CountdownTab(
                label = "Next New Year",
                selected = selectedCountdown == "Next New Year",
                onClick = { selectedCountdown = "Next New Year" }
            )
        }

        Spacer(modifier = Modifier.height(34.dp))

        // SECTION GRID

        Text(
            text = "YOUR SPACE",
            color = MutedSilver,
            fontSize = 11.sp,
            letterSpacing = 3.sp
        )

        Spacer(modifier = Modifier.height(15.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            HomeTile(
                title = "TIME",
                symbol = "◷",
                modifier = Modifier.weight(1f),
                onClick = { onOpenPage("Time") }
            )

            HomeTile(
                title = "GOALS",
                symbol = "◎",
                modifier = Modifier.weight(1f),
                onClick = { onOpenPage("Goals") }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            HomeTile(
                title = "PLANNING",
                symbol = "▦",
                modifier = Modifier.weight(1f),
                onClick = { onOpenPage("Planning") }
            )

            HomeTile(
                title = "SETTINGS",
                symbol = "⚙",
                modifier = Modifier.weight(1f),
                onClick = { onOpenPage("Settings") }
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        // TAGLINE

        Text(
            text = "MAKE EVERY MOMENT COUNT.",
            color = MutedSilver,
            fontSize = 10.sp,
            letterSpacing = 2.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
fun CountdownTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .border(
                width = 1.dp,
                color = if (selected) Silver else DividerSilver,
                shape = RoundedCornerShape(30.dp)
            )
            .background(
                color = if (selected) CardNavy else Color.Transparent,
                shape = RoundedCornerShape(30.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 11.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (selected) Silver else MutedSilver,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
fun HomeTile(
    title: String,
    symbol: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .height(105.dp)
            .background(CardNavy, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = symbol,
            color = Silver,
            fontSize = 25.sp
        )

        Text(
            text = title,
            color = Silver,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.5.sp
        )
    }
}

@Composable
fun SectionScreen(
    page: String,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Navy)
            .padding(24.dp)
    ) {
        Text(
            text = "←  BACK",
            color = MutedSilver,
            fontSize = 14.sp,
            modifier = Modifier.clickable(onClick = onBack)
        )

        Spacer(modifier = Modifier.height(40.dp))

        Text(
            text = page.uppercase(),
            color = Silver,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 3.sp
        )

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "Your $page space is being prepared.",
            color = MutedSilver,
            fontSize = 15.sp
        )
    }
}
