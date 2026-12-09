package dev.mimo.pet.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.runtime.DisposableEffect
import dev.mimo.pet.model.*
import dev.mimo.pet.service.PetOverlayService
import dev.mimo.pet.storage.PetSettingsStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private lateinit var store: PetSettingsStore
    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); store=PetSettingsStore(this); setContent { MimoApp(store) } }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable private fun MimoApp(store: PetSettingsStore) {
    val context= LocalContext.current
    val settings by store.settings.collectAsState(initial = PetSettings())
    var permission by remember { mutableStateOf(Settings.canDrawOverlays(context)) }
    var page by remember { mutableStateOf("Home") }
    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme()) {
        Scaffold(topBar={ TopAppBar(title={Text("Mimo")}, actions={ TextButton(onClick={page=if(page=="Home") "Settings" else "Home"}) { Text(if(page=="Home") "Settings" else "Home") } }) }) { pad ->
            Column(Modifier.padding(pad).fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement=Arrangement.spacedBy(14.dp)) {
                if (page=="Home") {
                    Text("Your little desktop companion", style=MaterialTheme.typography.headlineSmall)
                    Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(18.dp), verticalArrangement=Arrangement.spacedBy(8.dp)) {
                        Text("${settings.themeId.replace('_',' ')} · ${settings.mode.name.lowercase().replaceFirstChar { it.uppercase() }}")
                        Text(if(settings.paused) "Paused" else "Ready to keep you company")
                    } }
                    if (!permission) {
                        Text("Mimo needs display-over-other-apps access to stay visible while you use other apps.")
                        Button(onClick={context.startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${context.packageName}")))}) { Text("Allow overlay") }
                    } else Button(onClick={
                        PetOverlayService.start(context)
                    }, modifier=Modifier.fillMaxWidth()) { Text("Start Mimo") }
                    OutlinedButton(onClick={context.stopService(Intent(context, PetOverlayService::class.java))}, modifier=Modifier.fillMaxWidth()) { Text("Stop Mimo") }
                    TextButton(onClick={page="Customize"}) { Text("Customize pet") }
                    Text("Theme: Default Square")
                } else if(page=="Customize") {
                    TextButton(onClick={page="Home"}) { Text("Back to dashboard") }
                    Customization(settings) { change -> kotlinx.coroutines.MainScope().launch { store.update(change) } }
                } else {
                    Text("Settings", style=MaterialTheme.typography.headlineSmall)
                    Text("Appearance follows your device theme.")
                    Text("Mimo runs only when you start it. Use Stop Mimo to close the overlay service.")
                    Text("Version 0.1.0 · Offline by design")
                    TextButton(onClick={ page="Customize" }) { Text("Pet customization") }
                }
            }
        }
    }
    DisposableEffect(context) {
        val observer = LifecycleEventObserver { _, event -> if(event == Lifecycle.Event.ON_RESUME) permission=Settings.canDrawOverlays(context) }
        val owner = context as? ComponentActivity
        owner?.lifecycle?.addObserver(observer)
        onDispose { owner?.lifecycle?.removeObserver(observer) }
    }
}

@Composable private fun Customization(s: PetSettings, update: ((PetSettings)->PetSettings)->Unit) {
    Column(verticalArrangement=Arrangement.spacedBy(8.dp)) {
        Text("Customization", style=MaterialTheme.typography.titleLarge)
        Text("Pet size: ${s.sizeDp} dp")
        Slider(value=s.sizeDp.toFloat(), onValueChange={v->update { it.copy(sizeDp=v.toInt()) }}, valueRange=48f..192f)
        Text("Opacity")
        Slider(value=s.opacity, onValueChange={v->update { it.copy(opacity=v) }}, valueRange=.25f..1f)
        Text("Animation speed")
        Slider(value=s.animationSpeed, onValueChange={v->update { it.copy(animationSpeed=v) }}, valueRange=.5f..2f)
        Text("Movement intensity")
        Slider(value=s.movementIntensity, onValueChange={v->update { it.copy(movementIntensity=v) }}, valueRange=0f..1f)
        Row { Text("Ambient behavior"); Spacer(Modifier.weight(1f)); Switch(checked=s.ambientEnabled, onCheckedChange={v->update { it.copy(ambientEnabled=v) }}) }
        Row { Text("Touch interactions"); Spacer(Modifier.weight(1f)); Switch(checked=s.touchEnabled, onCheckedChange={v->update { it.copy(touchEnabled=v) }}) }
        Row { Text("Snap to screen edge"); Spacer(Modifier.weight(1f)); Switch(checked=s.snapToEdge, onCheckedChange={v->update { it.copy(snapToEdge=v) }}) }
        Row {
            FilterChip(selected=s.mode==PetMode.INTERACTIVE, onClick={update { it.copy(mode=PetMode.INTERACTIVE) }}, label={Text("Interactive")})
            Spacer(Modifier.width(8.dp))
            FilterChip(selected=s.mode==PetMode.AMBIENT, onClick={update { it.copy(mode=PetMode.AMBIENT) }}, label={Text("Ambient")})
        }
    }
}
