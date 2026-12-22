package com.kettlemax.app.ui.settings

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.kettlemax.app.BuildConfig
import com.kettlemax.app.audio.FrenchVoiceOption
import com.kettlemax.app.audio.WorkoutAudioCoach
import com.kettlemax.app.data.update.ReleaseInfo
import com.kettlemax.app.data.update.UpdateUiState
import com.kettlemax.app.domain.engine.AdjustableKettlebellEngine
import com.kettlemax.app.domain.model.FitnessLevel
import com.kettlemax.app.domain.model.PlateInventory
import com.kettlemax.app.domain.model.UserProfile
import com.kettlemax.app.ui.components.SmartWeightSelector
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    profile: UserProfile,
    updateState: UpdateUiState,
    onCheckUpdates: () -> Unit,
    onDownloadUpdate: (ReleaseInfo) -> Unit,
    onInstallReadyUpdate: () -> Unit,
    onBack: () -> Unit,
    onUpdateWeight: (Double) -> Unit,
    onUpdateAdjustable: (Boolean, PlateInventory, Boolean) -> Unit,
    onUpdateLevel: (FitnessLevel) -> Unit,
    onUpdateDarkTheme: (Boolean) -> Unit,
    onUpdateAudio: (Boolean, Boolean) -> Unit,
    onUpdateVoiceProfile: (String?, Float) -> Unit,
    onUpdateShokz: (Boolean, Boolean) -> Unit,
    onUpdateReminders: (Boolean, Int, Int, List<Int>) -> Unit,
    onExportJson: suspend () -> String,
    onImportJson: (String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var availableVoices by remember { mutableStateOf<List<FrenchVoiceOption>>(emptyList()) }
    var activeAutoVoiceId by remember { mutableStateOf<String?>(null) }

    val testCoach = remember {
        WorkoutAudioCoach(
            context = context,
            voiceEnabled = true,
            beepsEnabled = true,
            shokzModeEnabled = profile.shokzAudioMode,
            preferredVoiceName = profile.preferredVoiceName,
            speechRate = profile.speechRate,
            onVoicesLoaded = { voices, activeId ->
                availableVoices = voices
                activeAutoVoiceId = activeId
            }
        )
    }
    DisposableEffect(Unit) {
        onDispose { testCoach.release() }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onUpdateReminders(true, profile.reminderHour, profile.reminderMinute, profile.reminderDays)
            onShowMessage("Rappels d'entraînement activés")
        } else {
            onShowMessage("Permission notifications refusée")
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    val json = onExportJson()
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                    }
                }.onSuccess {
                    onShowMessage("Sauvegarde JSON exportée avec succès")
                }.onFailure {
                    onShowMessage("Impossible d'exporter le fichier")
                }
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                val raw = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                if (raw != null) {
                    onImportJson(raw)
                }
            }.onFailure {
                onShowMessage("Impossible de lire le fichier sélectionné")
            }
        }
    }

    val dayLabels = listOf(1 to "L", 2 to "M", 3 to "M", 4 to "J", 5 to "V", 6 to "S", 7 to "D")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Réglages") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Decathlon Adjustable Kettlebell (12-24 kg) Configurator
            item {
                val inv = profile.plateInventory
                SettingsCard(title = "Kettlebell Ajustable Decathlon (12–24 kg)") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Mode Ajustable 12–24 kg (pas de 0,5 kg)", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Recettes de disques 28 mm, micro-chargement et plancher 12 kg",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = profile.adjustableKbMode,
                            onCheckedChange = { onUpdateAdjustable(it, inv, profile.twoBlockModeEnabled) }
                        )
                    }

                    if (profile.adjustableKbMode) {
                        Text(
                            text = "Plage débloquée : 12 kg → ${AdjustableKettlebellEngine.formatKg(inv.maxAchievableKg)}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.tertiary
                        )

                        // Quick Decathlon Kit Presets
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(
                                "Base 12 kg seule" to PlateInventory.BASE_ONLY,
                                "Kit 12–20 kg" to PlateInventory.STARTER_KIT_20KG,
                                "Kit Complet 24 kg" to PlateInventory.FULL_KIT_24KG
                            ).forEach { (label, preset) ->
                                FilterChip(
                                    selected = inv == preset,
                                    onClick = { onUpdateAdjustable(true, preset, profile.twoBlockModeEnabled) },
                                    label = { Text(label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                    )
                                )
                            }
                        }

                        // Individual 28 mm Plate Counters
                        PlateCounterRow(
                            label = "Disques 2 kg (28 mm)",
                            count = inv.plates2kg,
                            maxCount = 6,
                            onChange = { onUpdateAdjustable(true, inv.copy(plates2kg = it), profile.twoBlockModeEnabled) }
                        )
                        PlateCounterRow(
                            label = "Disques 1 kg (28 mm)",
                            count = inv.plates1kg,
                            maxCount = 4,
                            onChange = { onUpdateAdjustable(true, inv.copy(plates1kg = it), profile.twoBlockModeEnabled) }
                        )
                        PlateCounterRow(
                            label = "Disques 0,5 kg (28 mm)",
                            count = inv.plates05kg,
                            maxCount = 4,
                            onChange = { onUpdateAdjustable(true, inv.copy(plates05kg = it), profile.twoBlockModeEnabled) }
                        )

                        Text(
                            text = "Astuce Decathlon : privilégie les disques fonte 28 mm de 0,5 / 1 / 2 kg (les disques de 4 kg sont trop épais pour fermer la cloche). Kit idéal jusqu'à 24 kg : 5×2 kg + 1×1 kg + 2×0,5 kg.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Mode 2 Blocs (1 seul changement / séance)", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "Sépare automatiquement Jambes/Swings (lourd) et Épaules/TGU (plus léger) avec pause 60s",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = profile.twoBlockModeEnabled,
                                onCheckedChange = { onUpdateAdjustable(true, inv, it) }
                            )
                        }
                    }
                }
            }

            // Default Kettlebell & Level
            item {
                SettingsCard(title = "Profil & Poids actif") {
                    Text("Poids actif par défaut :", style = MaterialTheme.typography.labelLarge)
                    SmartWeightSelector(
                        selectedWeightKg = profile.defaultWeightKg,
                        adjustableMode = profile.adjustableKbMode,
                        plateInventory = profile.plateInventory,
                        onSelectWeight = onUpdateWeight
                    )
                    Spacer(Modifier.height(6.dp))
                    Text("Niveau :", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FitnessLevel.entries.forEach { lvl ->
                            FilterChip(
                                selected = profile.level == lvl,
                                onClick = { onUpdateLevel(lvl) },
                                label = { Text(lvl.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                        }
                    }
                }
            }

            // Appearance
            item {
                SettingsCard(title = "Apparence") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Mode Sombre « Acier & Ambre »", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Contraste maximal et économie OLED pendant l'effort",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(checked = profile.darkTheme, onCheckedChange = onUpdateDarkTheme)
                    }
                }
            }

            // Audio Coach
            item {
                SettingsCard(title = "Coaching Audio (Pendant séance)") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Voix de synthèse FR (TTS)", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Annonce exercices, changements gauche/droite (avec ducking musique)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = profile.voiceCoachEnabled,
                            onCheckedChange = { onUpdateAudio(it, profile.beepsEnabled) }
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Bips sonores 3-2-1 & Cloche", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Signaux rythmiques pour chronos et transitions",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = profile.beepsEnabled,
                            onCheckedChange = { onUpdateAudio(profile.voiceCoachEnabled, it) }
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text("Voix française du coach (Neurale HD)", style = MaterialTheme.typography.labelLarge)
                    Text(
                        text = "Sélectionne une voix ci-dessous pour l'écouter instantanément dans ton casque.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = profile.preferredVoiceName == null,
                            onClick = {
                                onUpdateVoiceProfile(null, profile.speechRate)
                                testCoach.updateVoiceSelection(null, profile.speechRate)
                                testCoach.speak("Voix automatique haute qualité activée. On attaque les swings !")
                            },
                            label = { Text("Auto (Meilleure HD)") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                        availableVoices.take(8).forEach { v ->
                            val isSelected = profile.preferredVoiceName == v.id
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    onUpdateVoiceProfile(v.id, profile.speechRate)
                                    testCoach.updateVoiceSelection(v.id, profile.speechRate)
                                    testCoach.speak("Kettle Max prêt ! Bras gauche, dix répétitions, c'est parti.")
                                },
                                label = { Text(v.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                        }
                    }

                    Text("Cadence de parole", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            "Posé (0,90×)" to 0.90f,
                            "Naturel (0,98×)" to 0.98f,
                            "Dynamique (1,08×)" to 1.08f
                        ).forEach { (label, rate) ->
                            val selected = kotlin.math.abs(profile.speechRate - rate) < 0.03f
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    onUpdateVoiceProfile(profile.preferredVoiceName, rate)
                                    testCoach.updateVoiceSelection(profile.preferredVoiceName, rate)
                                    testCoach.speak("Repos soixante secondes. Respire bien.")
                                },
                                label = { Text(label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                testCoach.voiceEnabled = true
                                testCoach.beepsEnabled = true
                                testCoach.shokzModeEnabled = profile.shokzAudioMode
                                testCoach.updateVoiceSelection(profile.preferredVoiceName, profile.speechRate)
                                testCoach.playStartBell()
                                testCoach.speak("Kettle Max prêt ! Bras gauche, dix répétitions, c'est parti.")
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.RecordVoiceOver, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.size(6.dp))
                            Text("Tester")
                        }
                        OutlinedButton(
                            onClick = { WorkoutAudioCoach.openSystemTtsSettings(context) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Packs voix HD")
                        }
                    }
                }
            }

            // Shokz Bone-Conduction Headset Optimization
            item {
                val btConnected = remember { testCoach.isBluetoothHeadsetConnected() }
                SettingsCard(title = "Casque Shokz (Conduction osseuse)") {
                    Text(
                        text = if (btConnected) "✓ Casque Bluetooth détecté" else "Aucun casque Bluetooth connecté actuellement",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (btConnected) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Profil audio Shokz (anti-coupure)", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Pré-impulsion 240 ms avant la voix + débit 0,96× et bips doux sur les pommettes",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = profile.shokzAudioMode,
                            onCheckedChange = { onUpdateShokz(it, profile.shokzVolumeButtonControl) }
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Contrôle mains-libres (boutons Volume)", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "En séance : Volume + valide la série / passe le repos, Volume - met en Pause",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = profile.shokzVolumeButtonControl,
                            onCheckedChange = { onUpdateShokz(profile.shokzAudioMode, it) }
                        )
                    }
                }
            }

            // Local Reminders
            item {
                SettingsCard(title = "Rappels d'entraînement locaux") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Activer les rappels", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Notification locale les jours sélectionnés",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = profile.remindersEnabled,
                            onCheckedChange = { enabled ->
                                if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    onUpdateReminders(enabled, profile.reminderHour, profile.reminderMinute, profile.reminderDays)
                                }
                            }
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        dayLabels.forEach { (dayNum, label) ->
                            val active = dayNum in profile.reminderDays
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        val updated = if (active && profile.reminderDays.size > 1) {
                                            profile.reminderDays - dayNum
                                        } else {
                                            (profile.reminderDays + dayNum).distinct().sorted()
                                        }
                                        onUpdateReminders(profile.remindersEnabled, profile.reminderHour, profile.reminderMinute, updated)
                                    },
                                color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Heure : %02d:%02d".format(profile.reminderHour, profile.reminderMinute),
                            style = MaterialTheme.typography.titleMedium
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    val newHour = (profile.reminderHour - 1 + 24) % 24
                                    onUpdateReminders(profile.remindersEnabled, newHour, profile.reminderMinute, profile.reminderDays)
                                }
                            ) { Text("-1h") }
                            OutlinedButton(
                                onClick = {
                                    val newHour = (profile.reminderHour + 1) % 24
                                    onUpdateReminders(profile.remindersEnabled, newHour, profile.reminderMinute, profile.reminderDays)
                                }
                            ) { Text("+1h") }
                        }
                    }
                }
            }

            // GitHub 1-Tap App Updates
            item {
                SettingsCard(title = "Mises à jour de l'application (GitHub)") {
                    Text(
                        text = "Version installée : v${BuildConfig.VERSION_NAME} · Dépôt : ${BuildConfig.GITHUB_REPO}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    when (updateState) {
                        UpdateUiState.Idle -> {
                            Text(
                                text = "Vérification automatique au démarrage ou en 1 clic ci-dessous.",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        UpdateUiState.Checking -> {
                            Text(
                                text = "Vérification sur GitHub Releases…",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                        }
                        UpdateUiState.UpToDate -> {
                            Text(
                                text = "✓ Tu utilises déjà la dernière version (v${BuildConfig.VERSION_NAME}).",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        }
                        is UpdateUiState.Available -> {
                            Text(
                                text = "Nouvelle version disponible : v${updateState.release.versionName}",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            if (updateState.release.releaseNotes.isNotBlank()) {
                                Text(
                                    text = updateState.release.releaseNotes,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Button(
                                onClick = { onDownloadUpdate(updateState.release) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.SystemUpdate, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.size(8.dp))
                                Text("Télécharger & installer v${updateState.release.versionName}")
                            }
                        }
                        is UpdateUiState.Downloading -> {
                            Text(
                                text = "Téléchargement de v${updateState.release.versionName}… ${updateState.progressPercent}%",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            LinearProgressIndicator(
                                progress = { updateState.progressPercent / 100f },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(4.dp))
                            )
                        }
                        is UpdateUiState.ReadyToInstall -> {
                            Text(
                                text = "APK v${updateState.release.versionName} téléchargé et prêt à être installé.",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                            Button(
                                onClick = onInstallReadyUpdate,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.SystemUpdate, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.size(8.dp))
                                Text("Installer v${updateState.release.versionName} maintenant")
                            }
                        }
                        is UpdateUiState.Error -> {
                            Text(
                                text = "Erreur : ${updateState.message}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }

                    if (updateState !is UpdateUiState.Downloading && updateState !is UpdateUiState.Checking) {
                        OutlinedButton(
                            onClick = onCheckUpdates,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.SystemUpdate, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.size(8.dp))
                            Text("Vérifier les mises à jour")
                        }
                    }
                }
            }

            // Local Backup Export / Import JSON
            item {
                SettingsCard(title = "Sauvegarde locale (100 % hors-ligne)") {
                    Text(
                        text = "Exporte ton historique, tes records personnels, tes favoris et ton profil en JSON pour les transférer facilement sur un nouveau téléphone.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { exportLauncher.launch("kettle_max_backup.json") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Upload, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.size(6.dp))
                            Text("Exporter JSON")
                        }
                        OutlinedButton(
                            onClick = { importLauncher.launch(arrayOf("application/json", "text/plain")) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.size(6.dp))
                            Text("Importer JSON")
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun PlateCounterRow(
    label: String,
    count: Int,
    maxCount: Int,
    onChange: (Int) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = { onChange((count - 1).coerceAtLeast(0)) },
                enabled = count > 0,
                modifier = Modifier.size(34.dp)
            ) {
                Icon(Icons.Default.Remove, contentDescription = "Moins")
            }
            Text(
                text = "$count",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 10.dp)
            )
            IconButton(
                onClick = { onChange((count + 1).coerceAtMost(maxCount)) },
                enabled = count < maxCount,
                modifier = Modifier.size(34.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Plus")
            }
        }
    }
}

@Composable
private fun SettingsCard(
    title: String,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            content()
        }
    }
}
