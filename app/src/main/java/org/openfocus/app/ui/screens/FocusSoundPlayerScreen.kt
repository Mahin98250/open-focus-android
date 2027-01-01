package org.openfocus.app.ui.screens

import android.content.Context
import android.media.MediaPlayer
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import org.openfocus.app.R
import org.openfocus.app.focus.FocusSound
import org.openfocus.app.focus.FocusSoundStore

private val tracks = linkedMapOf(FocusSound.RAIN to R.raw.rain, FocusSound.NATURE to R.raw.forest,
    FocusSound.WHITE_NOISE to R.raw.white)

internal fun chime(context: Context) {
    if (!context.getSharedPreferences("app_onboarding",0).getBoolean("chimes",true)) return
    val audio = MediaPlayer.create(context.applicationContext,R.raw.bloom) ?: return
    audio.setVolume(.24f,.24f)
    audio.setOnCompletionListener { it.release() }
    audio.setOnErrorListener { player,_,_ -> player.release(); true }
    audio.start()
}

@Composable
internal fun SoundPanel(playing: Boolean) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("app_onboarding",0) }
    val store = remember { FocusSoundStore(context) }
    var choice by remember { mutableStateOf(store.load().takeIf { it in tracks } ?: FocusSound.NONE) }
    var volume by remember { mutableFloatStateOf(prefs.getFloat("volume",.32f)) }
    var preview by remember(playing) { mutableStateOf(false) }
    var cues by remember { mutableStateOf(prefs.getBoolean("chimes",true)) }
    var player by remember { mutableStateOf<MediaPlayer?>(null) }
    val resource = tracks[choice]
    LifecycleResumeEffect(resource, playing, preview) {
        val current = if (resource != null && (playing || preview)) MediaPlayer.create(context,resource) else null
        current?.apply {
            isLooping=true
            setVolume(volume,volume)
            start()
        }
        player=current
        onPauseOrDispose { current?.release(); player=null }
    }
    Column(verticalArrangement=Arrangement.spacedBy(8.dp)) {
        Text("Soundscape",style=MaterialTheme.typography.titleLarge)
        (listOf(FocusSound.NONE)+tracks.keys).chunked(2).forEach { pair ->
            Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                pair.forEach { track ->
                    FilterChip(selected=choice==track, onClick={
                        choice=track
                        store.save(track)
                        preview=!playing && track!=FocusSound.NONE
                    }, modifier=Modifier.weight(1f), label={Text(track.label)})
                }
            }
        }
        if (resource != null) {
            Row(verticalAlignment=Alignment.CenterVertically) {
                if (!playing) TextButton(onClick={preview=!preview}) { Text(if(preview) "Stop" else "Preview") }
                Slider(volume, { volume=it; player?.setVolume(it,it) },modifier=Modifier.weight(1f),
                    onValueChangeFinished={prefs.edit().putFloat("volume",volume).apply()})
                Text("${(volume*100).toInt()}%")
            }
        }
        Row(verticalAlignment=Alignment.CenterVertically) {
            Text("Interface sounds",Modifier.weight(1f))
            Switch(cues,{cues=it; prefs.edit().putBoolean("chimes",it).apply(); if(it) chime(context)})
        }
        Text("Your selection plays while the focus room is open and the timer is running.",
            style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun FocusSoundPlayerScreen(modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement=Arrangement.spacedBy(20.dp)) {
        NightLake(Modifier.fillMaxWidth().height(184.dp).clip(RoundedCornerShape(28.dp)),2,false)
        SoundPanel(false)
    }
}
