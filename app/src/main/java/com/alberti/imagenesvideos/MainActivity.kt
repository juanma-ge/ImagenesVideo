package com.alberti.imagenesvideos

import android.content.Context
import android.media.SoundPool
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.launch
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.FileProvider
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import coil.compose.rememberAsyncImagePainter
import java.io.File

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                MultimediaAppContent()
            }
        }
    }
}

@Composable
fun MultimediaAppContent() {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scrollState),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Text("Ejercicio Multimedia", style = MaterialTheme.typography.headlineMedium)

        HorizontalDivider()

        SectionTitle("1. SoundPool (Local)")
        SoundPoolSection()

        HorizontalDivider()

        SectionTitle("2. ExoPlayer (Audio Remoto)")
        ExoPlayerSection(url = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3", isVideo = false)

        HorizontalDivider()

        SectionTitle("3. ExoPlayer (Video Remoto)")
        ExoPlayerSection(url = "https://storage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4", isVideo = true)

        HorizontalDivider()

        SectionTitle("4. Cámara y Guardado")
        CameraSection()

        Spacer(modifier = Modifier.height(50.dp))
    }
}


@Composable
fun SoundPoolSection() {
    val context = LocalContext.current

    val soundPool = remember { SoundPool.Builder().setMaxStreams(1).build() }
    val soundId = remember { soundPool.load(context, R.raw.pedo, 1) }

    Button(onClick = {
        soundPool.play(soundId, 1f, 1f, 0, 0, 1f)
    }) {
        Text("Reproducir Sonido Corto")
    }
}

@Composable
fun ExoPlayerSection(url: String, isVideo: Boolean) {
    val context = LocalContext.current

    val exoPlayer = remember {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(url))
            prepare()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            exoPlayer.release()
        }
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        if (isVideo) {
            AndroidView(
                factory = { ctx ->
                    PlayerView(ctx).apply {
                        player = exoPlayer

                        layoutParams = android.view.ViewGroup.LayoutParams(
                            android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                            600
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
            )
        } else {
            Button(onClick = {
                if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play()
            }) {
                Text(text = "Play/Pause Música Remota")
            }
        }
    }
}

@Composable
fun CameraSection() {
    val context = LocalContext.current
    var imageUri by remember { mutableStateOf<Uri?>(null) }

    val photoFile = remember {
        File(context.cacheDir, "foto_temporal.jpg").apply {
            createNewFile()
            deleteOnExit()
        }
    }

    val contentUri = FileProvider.getUriForFile(
        context,
        "${context.packageName}.provider",
        photoFile
    )

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            imageUri = contentUri
            Toast.makeText(context, "Foto guardada!", Toast.LENGTH_SHORT).show()
        }
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Button(onClick = { cameraLauncher.launch(contentUri) }) {
            Text("Abrir Cámara")
        }

        if (imageUri != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text("Foto capturada:")
            Image(
                painter = rememberAsyncImagePainter(imageUri),
                contentDescription = "Foto tomada",
                modifier = Modifier.size(200.dp)
            )
        }
    }
}

@Composable
fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary
    )
}