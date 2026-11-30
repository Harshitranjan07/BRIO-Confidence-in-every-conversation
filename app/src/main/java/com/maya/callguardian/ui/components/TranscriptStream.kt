package com.maya.callguardian.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maya.callguardian.domain.models.Speaker
import com.maya.callguardian.domain.models.TranscriptEvent
import com.maya.callguardian.ui.theme.LocalBrioPalette

@Composable
fun TranscriptStream(
    transcripts: List<TranscriptEvent>,
    modifier: Modifier = Modifier
) {
    val palette = LocalBrioPalette.current
    val listState = rememberLazyListState()

    LaunchedEffect(transcripts.size) {
        if (transcripts.isNotEmpty()) {
            listState.animateScrollToItem(transcripts.size - 1)
        }
    }

    if (transcripts.isEmpty()) {
        LiquidGlassCard(
            modifier = modifier
                .fillMaxWidth()
                .height(148.dp),
            cornerRadius = 20.dp,
            accentTint = palette.skyBlueAccent,
            contentPadding = PaddingValues(20.dp)
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Listening for speech stream\nLive caller transcripts will appear here",
                    color = palette.textSecondary,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    } else {
        LazyColumn(
            state = listState,
            modifier = modifier
                .fillMaxWidth()
                .heightIn(max = 260.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(transcripts, key = { it.id }) { event ->
                val isCaller = event.speaker == Speaker.CALLER
                val bubbleAccent = if (isCaller) palette.skyBlueAccent else palette.purpleAccent

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isCaller) Arrangement.Start else Arrangement.End
                ) {
                    LiquidGlassCard(
                        modifier = Modifier.fillMaxWidth(0.90f),
                        cornerRadius = 18.dp,
                        elevated = !isCaller,
                        accentTint = bubbleAccent,
                        borderAccent = bubbleAccent.copy(alpha = 0.45f),
                        contentPadding = PaddingValues(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isCaller) "CALLER" else "YOU",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp,
                                color = bubbleAccent
                            )
                            if (!event.isFinal) {
                                Text(
                                    text = "LIVE",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = palette.pinkAccent
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = event.text,
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            color = palette.textPrimary
                        )
                    }
                }
            }
        }
    }
}
