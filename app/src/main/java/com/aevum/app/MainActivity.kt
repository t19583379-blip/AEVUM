
package com.aevum.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale

// AEVUM COLOUR PALETTE

private val Navy = Color(0xFF10182B)
private val CardNavy = Color(0xFF202C43)
private val Silver = Color(0xFFE4E8F1)
private val MutedSilver = Color(0xFFAAB4C5)
private val DividerSilver = Color(0xFF45516A)
private val MontserratExtraBold = FontFamily(
    Font(R.font.montserrat_extrabold)
)

// MAIN ACTIVITY

class MainActivity : ComponentActivity() {

    @Suppress("DEPRECATION")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Draw the navy background behind system bars.
        window.statusBarColor = android.graphics.Color.TRANSPARENT
        window.navigationBarColor = android.graphics.Color.TRANSPARENT

        window.decorView.systemUiVisibility =
            android.view.View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
            android.view.View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
            android.view.View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION

        if (android.os.Build.VERSION.SDK_INT >= 29) {
            window.isNavigationBarContrastEnforced = false
            window.isStatusBarContrastEnforced = false
        }

        setContent {
            MaterialTheme {
                AevumApp()
            }
        }
    }
}

// APP ROOT

@Composable
fun AevumApp() {

    var selectedPage by remember {
        mutableStateOf("Home")
    }

    var showSplash by remember {
        mutableStateOf(true)
    }

    var showSplashTitle by remember {
        mutableStateOf(false)
    }

    // Opening sequence: total duration 1.3 seconds.
    LaunchedEffect(Unit) {
        delay(500L)
        showSplashTitle = true

        delay(800L)
        showSplash = false
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Navy
    ) {

        if (showSplash) {

            SplashScreen(
                showTitle = showSplashTitle
            )

        } else {

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Navy)
                    .windowInsetsPadding(WindowInsets.systemBars)
            ) {

                AnimatedContent(
                    targetState = selectedPage,
                    transitionSpec = {
                        fadeIn() togetherWith fadeOut()
                    },
                    label = "AEVUM page transition"
                ) { page ->

                    if (page == "Home") {
                        HomeScreen(
                            onOpenPage = {
                                selectedPage = it
                            }
                        )
                    } else {
                        SectionScreen(
                            page = page,
                            onBack = {
                                selectedPage = "Home"
                            }
                        )
                    }
                }
            }
        }
    }
}

// AEVUM OPENING SCREEN

@Composable
fun SplashScreen(
    showTitle: Boolean
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Navy)
            .windowInsetsPadding(WindowInsets.systemBars),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        // Official AEVUM logo.
        Image(
            painter = painterResource(
                id = R.drawable.aevum_logo
            ),
            contentDescription = "AEVUM Logo",
            modifier = Modifier.size(170.dp),
            contentScale = ContentScale.Fit
        )

        Spacer(
            modifier = Modifier.height(22.dp)
        )

        // App title appears after 0.5 seconds.
        AnimatedVisibility(
            visible = showTitle,
            enter = fadeIn()
        ) {
            
            Text(
              text = "AEVUM",
              color = Silver,
              fontSize = 32.sp,
              fontFamily = MontserratExtraBold,
              fontWeight = FontWeight.ExtraBold,
               letterSpacing = 5.sp
               ) 
        }
    }
}

// HOMEPAGE

@Composable
fun HomeScreen(
    onOpenPage: (String) -> Unit
) {

    var currentTime by remember {
        mutableLongStateOf(System.currentTimeMillis())
    }

    // Update the countdown continuously.
    LaunchedEffect(Unit) {
        while (true) {
            currentTime = System.currentTimeMillis()
            delay(1000L)
        }
    }

    val now = Instant.ofEpochMilli(currentTime)

    val currentDate = LocalDate.now()

    // Automatically target January 1 of the next year.
    val nextYear = currentDate.year + 1

    val targetTime = LocalDate
        .of(nextYear, 1, 1)
        .atStartOfDay(ZoneId.systemDefault())
        .toInstant()

    val remainingSeconds = maxOf(
        0L,
        Duration.between(now, targetTime).seconds
    )

    // Total hours, not just the hour component of a day.
    val totalMinutes = remainingSeconds / 60L
    val totalHours = totalMinutes / 60L
    val remainingMinutes = totalMinutes % 60L

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Navy)
    ) {

        // HEADER

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = 22.dp,
                    end = 22.dp,
                    top = 13.dp,
                    bottom = 13.dp
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            Text(
              text = "AEVUM",
              color = Silver,
             fontSize = 27.sp,
             fontFamily = MontserratExtraBold,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 3.sp
            )

            Canvas(
                modifier = Modifier
                    .size(27.dp)
                    .clickable {
                        onOpenPage("Settings")
                    }
            ) {
                val centre = Offset(
                    size.width / 2f,
                    size.height / 2f
                )

                val outerRadius = size.minDimension * 0.43f
                val innerRadius = size.minDimension * 0.25f

                // Gear teeth
                for (i in 0 until 8) {
                    rotate(
                        degrees = i * 45f,
                        pivot = centre
                    ) {
                        drawLine(
                            color = Silver,
                            start = Offset(
                                centre.x,
                                centre.y - outerRadius * 0.72f
                            ),
                            end = Offset(
                                centre.x,
                                centre.y - outerRadius * 1.08f
                            ),
                            strokeWidth = 3.dp.toPx(),
                            cap = StrokeCap.Square
                        )
                    }
                }

                drawCircle(
                    color = Silver,
                    radius = outerRadius * 0.76f,
                    center = centre,
                    style = Stroke(width = 2.dp.toPx())
                )

                drawCircle(
                    color = Silver,
                    radius = innerRadius,
                    center = centre,
                    style = Stroke(width = 2.dp.toPx())
                )
            }
        }

        // FULL-WIDTH DIVIDER

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(DividerSilver)
        )

        // SCROLLABLE HOMEPAGE CONTENT

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp)
        ) {

            // YEAR-END COUNTDOWN

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        top = 27.dp,
                        bottom = 25.dp
                    ),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Text(
                    text = "HOURS REMAINING THIS YEAR",
                    color = MutedSilver,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 2.5.sp
                )

                Spacer(modifier = Modifier.height(13.dp))

                Text(
                    text = String.format(
                        Locale.US,
                        "%,d",
                        totalHours
                    ),
                    color = Silver,
                    fontSize = 60.sp,
                    fontWeight = FontWeight.Light,
                    fontFamily = FontFamily.SansSerif,
                    letterSpacing = (-2).sp,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = String.format(
                        Locale.US,
                        "%02d MINUTES",
                        remainingMinutes
                    ),
                    color = MutedSilver,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 2.sp
                )
            }

            // SECTION HEADING

            Text(
                text = "YOUR SPACE",
                color = MutedSilver,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 2.5.sp
            )

            Spacer(modifier = Modifier.height(14.dp))

            // FIRST ROW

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

            // SECOND ROW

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
                    title = "PROGRESS",
                    symbol = "↗",
                    modifier = Modifier.weight(1f),
                    onClick = { onOpenPage("Progress") }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // THIRD ROW

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                HomeTile(
                    title = "JOURNAL",
                    symbol = "▤",
                    modifier = Modifier.weight(1f),
                    onClick = { onOpenPage("Journal") }
                )

                HomeTile(
                    title = "DASHBOARD",
                    symbol = "⌘",
                    modifier = Modifier.weight(1f),
                    onClick = { onOpenPage("Dashboard") }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // FOURTH ROW

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                HomeTile(
                    title = "TO-DO LIST",
                    symbol = "☑",
                    modifier = Modifier.weight(1f),
                    onClick = { onOpenPage("To-Do List") }
                )

                HomeTile(
                    title = "YEARLY MEMORIES",
                    symbol = "▧",
                    modifier = Modifier.weight(1f),
                    onClick = { onOpenPage("Yearly Memories") }
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // HOMEPAGE TAGLINE

            Text(
                text = "MAKE EVERY MOMENT COUNT.",
                color = MutedSilver,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 2.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}

// HOMEPAGE SECTION TILE

@Composable
fun HomeTile(
    title: String,
    symbol: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {

    Column(
        modifier = modifier
            .height(94.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(CardNavy)
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {

        Text(
            text = symbol,
            color = Silver,
            fontSize = 24.sp,
            fontWeight = FontWeight.Light
        )

        Text(
            text = title,
            color = Silver,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.sp
        )
    }
}

// SECTION PLACEHOLDER
// Actual section features will be implemented separately.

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
            fontSize = 27.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp
        )

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "Your $page space is coming soon.",
            color = MutedSilver,
            fontSize = 14.sp
        )
    }
}
