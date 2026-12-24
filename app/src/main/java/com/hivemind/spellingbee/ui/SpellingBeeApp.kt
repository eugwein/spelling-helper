package com.hivemind.spellingbee.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SlowMotionVideo
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hivemind.spellingbee.data.DifficultyTier
import com.hivemind.spellingbee.game.GameUiState
import com.hivemind.spellingbee.game.ScreenMode
import com.hivemind.spellingbee.game.SpellingBeeViewModel
import com.hivemind.spellingbee.ui.components.AnimatedBeeMascot
import com.hivemind.spellingbee.ui.components.ConfettiOverlay
import com.hivemind.spellingbee.ui.components.SoundWaveIndicator
import com.hivemind.spellingbee.ui.theme.ErrorRose
import com.hivemind.spellingbee.ui.theme.HoneyDeep
import com.hivemind.spellingbee.ui.theme.HoneyGold
import com.hivemind.spellingbee.ui.theme.HoneyInk
import com.hivemind.spellingbee.ui.theme.SuccessGreen
import kotlin.math.roundToInt

@Composable
fun SpellingBeeApp(viewModel: SpellingBeeViewModel) {
    val state by viewModel.uiState.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            HeaderBar(
                cheering = state.answered && (state.lastAttempt?.isCorrect == true),
                sfxEnabled = state.sfxEnabled,
                onToggleSfx = viewModel::toggleSfx,
                onOpenSetup = viewModel::openSetup
            )

            ScoreboardStrip(state = state)

            when (state.screen) {
                ScreenMode.SETUP -> SetupScreen(
                    state = state,
                    onSelectTier = viewModel::selectTier,
                    onSelectRoundLength = viewModel::selectRoundLength,
                    onSpeedChange = viewModel::setSpeechRate,
                    onSelectVoice = viewModel::selectVoice,
                    onTestVoice = viewModel::testPronouncer,
                    onStart = { viewModel.startRound() }
                )

                ScreenMode.PLAYING -> GameScreen(
                    state = state,
                    onSpeakNormal = { viewModel.speakCurrentWord(false) },
                    onSpeakSlow = { viewModel.speakCurrentWord(true) },
                    onDefinition = viewModel::requestDefinition,
                    onSentence = viewModel::requestSentence,
                    onOrigin = viewModel::requestOrigin,
                    onRevealLetter = viewModel::revealLetter,
                    onInputChange = viewModel::onInputChange,
                    onSubmit = { viewModel.submitSpelling(false) },
                    onSkip = { viewModel.submitSpelling(true) },
                    onSpellOut = viewModel::spellOutCurrentWord,
                    onNext = viewModel::nextWord,
                    onFinishEarly = viewModel::finishRoundEarly
                )

                ScreenMode.SUMMARY -> SummaryScreen(
                    state = state,
                    onPracticeMissed = viewModel::practiceMissedWords,
                    onPlayAgain = { viewModel.startRound() },
                    onChangeDifficulty = viewModel::openSetup
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        // Celebratory Confetti Layer
        ConfettiOverlay(triggerId = state.confettiTriggerId)
    }
}

@Composable
private fun HeaderBar(
    cheering: Boolean,
    sfxEnabled: Boolean,
    onToggleSfx: () -> Unit,
    onOpenSetup: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = HoneyGold.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, HoneyGold.copy(alpha = 0.4f))
            ) {
                AnimatedBeeMascot(
                    cheering = cheering,
                    modifier = Modifier.padding(4.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "Spelling Helper",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Advanced Spelling Challenge",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onToggleSfx) {
                Icon(
                    imageVector = if (sfxEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                    contentDescription = "Toggle sound effects",
                    tint = if (sfxEnabled) HoneyDeep else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onOpenSetup) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Voice and Difficulty Setup"
                )
            }
        }
    }
}

@Composable
private fun ScoreboardStrip(state: GameUiState) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        StatChip(
            label = "Points",
            value = state.score.toString(),
            accent = HoneyDeep,
            modifier = Modifier.weight(1f)
        )
        StatChip(
            label = "Streak",
            value = "${state.streak} (${state.currentMultiplier}x)",
            accent = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        StatChip(
            label = "Best",
            value = state.highScore.toString(),
            accent = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(0.9f)
        )
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Current Bee Rank",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = state.currentRank,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun StatChip(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SetupScreen(
    state: GameUiState,
    onSelectTier: (DifficultyTier) -> Unit,
    onSelectRoundLength: (Int) -> Unit,
    onSpeedChange: (Float) -> Unit,
    onSelectVoice: (String) -> Unit,
    onTestVoice: () -> Unit,
    onStart: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column {
                Text(
                    text = "2026–2027 School Spelling Bee Lists",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "Official 1B, 2B & 3B study lists (450 words built in)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            DifficultyTier.scrippsTiers.forEach { tier ->
                TierOptionCard(
                    tier = tier,
                    selected = state.selectedTier == tier,
                    onClick = { onSelectTier(tier) }
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline)

            Column {
                Text(
                    text = "Other Advanced Practice Lists",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "Extra challenge tiers from Grades 7–8 up to Scripps Finals (120 words)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            DifficultyTier.advancedPracticeTiers.forEach { tier ->
                TierOptionCard(
                    tier = tier,
                    selected = state.selectedTier == tier,
                    onClick = { onSelectTier(tier) }
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline)

            // Round length chips
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Round Length",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val options = listOf(
                        8 to "8 Words",
                        12 to "12 Words",
                        25 to "25 Words",
                        -1 to "Full List",
                        0 to "Endless"
                    )
                    options.forEach { (len, label) ->
                        FilterChip(
                            selected = state.roundLength == len,
                            onClick = { onSelectRoundLength(len) },
                            label = { Text(label) }
                        )
                    }
                }
            }

            // Speech speed slider
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Pronouncer Speed",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${(state.speechRate * 100).roundToInt()}%",
                        style = MaterialTheme.typography.labelLarge,
                        color = HoneyDeep,
                        fontWeight = FontWeight.Bold
                    )
                }
                Slider(
                    value = state.speechRate,
                    onValueChange = onSpeedChange,
                    valueRange = 0.65f..1.20f,
                    colors = SliderDefaults.colors(thumbColor = HoneyGold, activeTrackColor = HoneyGold)
                )
            }

            // Voice Picker (when device exposes multiple English TTS voices)
            if (state.availableVoiceNames.size > 1) {
                var expanded by remember { mutableStateOf(false) }
                Box {
                    OutlinedButton(
                        onClick = { expanded = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Default.RecordVoiceOver, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = state.selectedVoiceName.ifBlank { "System Default Voice" },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        state.availableVoiceNames.forEach { voiceLabel ->
                            DropdownMenuItem(
                                text = { Text(voiceLabel) },
                                onClick = {
                                    onSelectVoice(voiceLabel)
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onTestVoice,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.weight(0.9f),
                    contentPadding = PaddingValues(vertical = 14.dp)
                ) {
                    Text("🎙️ Test Voice", fontWeight = FontWeight.SemiBold)
                }
                Button(
                    onClick = onStart,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = HoneyGold,
                        contentColor = HoneyInk
                    ),
                    modifier = Modifier.weight(1.3f),
                    contentPadding = PaddingValues(vertical = 14.dp)
                ) {
                    Text("Start Bee →", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                }
            }
        }
    }
}

@Composable
private fun TierOptionCard(
    tier: DifficultyTier,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = if (selected) HoneyGold.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) HoneyGold else MaterialTheme.colorScheme.outline
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${tier.emoji} ${tier.title}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = HoneyGold.copy(alpha = 0.2f)
                ) {
                    Text(
                        text = tier.gradeLabel,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = HoneyDeep
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = tier.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GameScreen(
    state: GameUiState,
    onSpeakNormal: () -> Unit,
    onSpeakSlow: () -> Unit,
    onDefinition: () -> Unit,
    onSentence: () -> Unit,
    onOrigin: () -> Unit,
    onRevealLetter: () -> Unit,
    onInputChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onSkip: () -> Unit,
    onSpellOut: () -> Unit,
    onNext: () -> Unit,
    onFinishEarly: () -> Unit
) {
    val wordObj = state.currentWord ?: return
    val totalCount = if (state.selectedTier == DifficultyTier.ADAPTIVE) state.roundLength else state.queue.size
    val progress = if (state.isEndless || totalCount <= 0) 1f else (state.currentIndex.toFloat() / totalCount.toFloat()).coerceIn(0f, 1f)

    // Progress Bar Card
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${wordObj.tier.emoji} ${wordObj.tier.title} (${wordObj.tier.gradeLabel})",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = HoneyDeep
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (state.isEndless) "Word #${state.currentIndex + 1}" else "${state.currentIndex + 1} / $totalCount",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    TextButton(
                        onClick = onFinishEarly,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text("Finish", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(999.dp)),
                color = HoneyGold,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
        }
    }

    // Main Pronouncer & Spelling Card
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = if (state.isSpeaking) "SPEAKING WORD..." else if (state.answered) "CHECK YOUR RESULT" else "LISTEN & SPELL THE WORD",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onSpeakNormal,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = HoneyGold, contentColor = HoneyInk),
                    contentPadding = PaddingValues(horizontal = 22.dp, vertical = 14.dp)
                ) {
                    Icon(Icons.Default.Replay, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Hear Word", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                }

                OutlinedButton(
                    onClick = onSpeakSlow,
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Icon(Icons.Default.SlowMotionVideo, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Slow", fontWeight = FontWeight.Bold)
                }
            }

            SoundWaveIndicator(isSpeaking = state.isSpeaking)

            // Judge Clue Buttons (Definition, Sentence, Origin are free like a real Bee!)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(onClick = onDefinition, shape = RoundedCornerShape(12.dp), contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)) {
                    Text("📖 Definition", style = MaterialTheme.typography.labelMedium)
                }
                OutlinedButton(onClick = onSentence, shape = RoundedCornerShape(12.dp), contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)) {
                    Text("💬 Sentence", style = MaterialTheme.typography.labelMedium)
                }
                OutlinedButton(onClick = onOrigin, shape = RoundedCornerShape(12.dp), contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)) {
                    Text("🌍 Origin", style = MaterialTheme.typography.labelMedium)
                }
                OutlinedButton(
                    onClick = onRevealLetter,
                    enabled = state.canRevealMoreLetters,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text("💡 Letter Hint", style = MaterialTheme.typography.labelMedium)
                }
            }

            // Revealed Clues Panel
            val hasAnyClue = state.showDefinition || state.showSentence || state.showOrigin || state.revealedLetterIndices.isNotEmpty()
            AnimatedVisibility(visible = hasAnyClue) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (state.showOrigin) {
                            Text(
                                text = "${wordObj.partOfSpeech.uppercase()} · Origin: ${wordObj.origin} · ${wordObj.word.length} letters",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = HoneyDeep
                            )
                        }
                        if (state.showDefinition) {
                            Text(
                                text = "Definition: ${wordObj.definition}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        if (state.showSentence) {
                            Text(
                                text = "\"${wordObj.sentence}\"",
                                style = MaterialTheme.typography.bodyMedium,
                                fontStyle = FontStyle.Italic
                            )
                        }
                        if (state.revealedLetterIndices.isNotEmpty()) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                wordObj.word.forEachIndexed { idx, ch ->
                                    val revealed = idx in state.revealedLetterIndices
                                    LetterTile(
                                        char = if (revealed) ch.toString() else "·",
                                        bg = if (revealed) HoneyGold.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surface,
                                        fg = if (revealed) HoneyDeep else MaterialTheme.colorScheme.onSurfaceVariant,
                                        borderColor = if (revealed) HoneyGold else MaterialTheme.colorScheme.outline
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Spelling Input OR Result Feedback
            if (!state.answered) {
                // Using KeyboardType.Password + VisualTransformation.None disables Android keyboard
                // predictive text / autocorrect suggestions while keeping letters clearly visible!
                OutlinedTextField(
                    value = state.inputText,
                    onValueChange = onInputChange,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = {
                        Text(
                            text = "Type your spelling...",
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
                    },
                    textStyle = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        letterSpacing = 2.sp
                    ),
                    shape = RoundedCornerShape(18.dp),
                    visualTransformation = VisualTransformation.None,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.None,
                        autoCorrectEnabled = false,
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = { onSubmit() })
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onSkip) {
                        Text("Skip / Reveal", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Button(
                        onClick = onSubmit,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = HoneyGold, contentColor = HoneyInk),
                        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Check Spelling", fontWeight = FontWeight.ExtraBold)
                    }
                }
            } else {
                val attempt = state.lastAttempt
                if (attempt != null) {
                    val accent = if (attempt.isCorrect) SuccessGreen else ErrorRose
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = accent.copy(alpha = 0.11f),
                        border = BorderStroke(1.5.dp, accent.copy(alpha = 0.45f))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = when {
                                            attempt.isCorrect -> "${if (state.streak >= 3) "🔥" else "🎉"} ${state.lastPraise}"
                                            attempt.wasSkipped -> "👀 Word Revealed"
                                            else -> "🐝 Not quite — great try!"
                                        },
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = if (attempt.isCorrect && state.streak >= 3) {
                                            "${state.streak} in a row! ${state.currentMultiplier}x multiplier active!"
                                        } else if (attempt.isCorrect) {
                                            "You nailed \"${attempt.word.word}\"!"
                                        } else {
                                            "Compare the highlighted letters below:"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = accent.copy(alpha = 0.2f)
                                ) {
                                    Text(
                                        text = "+${attempt.pointsEarned} pts",
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = accent
                                    )
                                }
                            }

                            // Letter-by-letter comparison
                            if (!attempt.wasSkipped && !attempt.isCorrect) {
                                Text(
                                    text = "Your spelling:",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    attempt.userSpelling.forEachIndexed { idx, ch ->
                                        val match = idx < attempt.word.word.length &&
                                            attempt.word.word[idx].lowercaseChar() == ch.lowercaseChar()
                                        LetterTile(
                                            char = ch.toString(),
                                            bg = if (match) SuccessGreen.copy(alpha = 0.2f) else ErrorRose.copy(alpha = 0.2f),
                                            fg = if (match) SuccessGreen else ErrorRose,
                                            borderColor = if (match) SuccessGreen.copy(alpha = 0.5f) else ErrorRose.copy(alpha = 0.5f)
                                        )
                                    }
                                }
                            }

                            Text(
                                text = if (attempt.word.alternates.isNotEmpty()) {
                                    "Correct spelling (also accepts ${attempt.word.alternates.joinToString(", ")}):"
                                } else {
                                    "Correct spelling:"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                attempt.word.word.forEachIndexed { idx, ch ->
                                    val match = !attempt.wasSkipped &&
                                        idx < attempt.userSpelling.length &&
                                        attempt.userSpelling[idx].lowercaseChar() == ch.lowercaseChar()
                                    LetterTile(
                                        char = ch.toString(),
                                        bg = if (match) SuccessGreen.copy(alpha = 0.2f) else HoneyGold.copy(alpha = 0.22f),
                                        fg = if (match) SuccessGreen else HoneyDeep,
                                        borderColor = if (match) SuccessGreen.copy(alpha = 0.5f) else HoneyGold
                                    )
                                }
                            }

                            // Etymology / Word Nerd Tip
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "Word Nerd Note: ${attempt.word.tip}",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = "(${attempt.word.partOfSpeech}, ${attempt.word.origin}) ${attempt.word.definition}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedButton(
                                    onClick = onSpellOut,
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                                ) {
                                    Text("🗣️ Spell Out", style = MaterialTheme.typography.labelMedium)
                                }
                                Button(
                                    onClick = onNext,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = HoneyGold, contentColor = HoneyInk),
                                    contentPadding = PaddingValues(horizontal = 22.dp, vertical = 12.dp)
                                ) {
                                    val isLast = if (state.selectedTier == DifficultyTier.ADAPTIVE) {
                                        !state.isEndless && state.currentIndex + 1 >= state.roundLength
                                    } else {
                                        state.isLastWordInRound
                                    }
                                    Text(
                                        text = if (isLast) "Final Results 🏆" else "Next Word →",
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LetterTile(
    char: String,
    bg: Color,
    fg: Color,
    borderColor: Color
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .border(1.dp, borderColor, RoundedCornerShape(8.dp))
            .padding(horizontal = 9.dp, vertical = 5.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = char,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 16.sp,
            color = fg
        )
    }
}

@Composable
private fun SummaryScreen(
    state: GameUiState,
    onPracticeMissed: () -> Unit,
    onPlayAgain: () -> Unit,
    onChangeDifficulty: () -> Unit
) {
    val total = state.history.size
    val correctCount = state.history.count { it.isCorrect }
    val accuracy = if (total > 0) (correctCount * 100) / total else 0
    val missedCount = total - correctCount

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = when {
                    accuracy >= 90 && total > 0 -> "👑"
                    accuracy >= 70 && total > 0 -> "🏆"
                    else -> "🐝"
                },
                fontSize = 48.sp
            )
            Text(
                text = when {
                    accuracy >= 90 && total > 0 -> "Championship Performance!"
                    accuracy >= 70 && total > 0 -> "Awesome Spelling Bee!"
                    else -> "Great Practice Session!"
                },
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )
            Text(
                text = "You spelled $correctCount of $total words right and reached ${state.currentRank}.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatChip("Score", state.score.toString(), HoneyDeep, Modifier.weight(1f))
                StatChip("Accuracy", "$accuracy%", SuccessGreen, Modifier.weight(1f))
                StatChip("Best Streak", state.bestRoundStreak.toString(), MaterialTheme.colorScheme.onSurface, Modifier.weight(1f))
            }

            if (missedCount > 0) {
                OutlinedButton(
                    onClick = onPracticeMissed,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.5.dp, HoneyGold)
                ) {
                    Text("🔁 Practice Missed Words ($missedCount)", fontWeight = FontWeight.Bold)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onChangeDifficulty,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Difficulty")
                }
                Button(
                    onClick = onPlayAgain,
                    modifier = Modifier.weight(1.3f),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = HoneyGold, contentColor = HoneyInk)
                ) {
                    Text("Play Again →", fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }

    if (state.history.isNotEmpty()) {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "ROUND WORD LOG",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                state.history.forEachIndexed { idx, item ->
                    if (idx > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${if (item.isCorrect) "✅" else "❌"} ${item.word.word}",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = item.word.definition,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (item.isCorrect) "+${item.pointsEarned}" else item.userSpelling,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (item.isCorrect) SuccessGreen else ErrorRose
                        )
                    }
                }
            }
        }
    }
}
