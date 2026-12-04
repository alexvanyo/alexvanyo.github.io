import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.unit.Density
import dev.bnorm.storyboard.Storyboard
import dev.bnorm.storyboard.easel.ScenePreview
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.jetbrains.skia.EncodedImageFormat
import theme.TalkTheme
import java.io.File

fun main(args: Array<String>) = runBlocking {
    val outputDir = File(args.getOrNull(0) ?: "build/slides").apply {
        if (exists()) {
            listFiles()?.filter { it.extension == "png" }?.forEach { it.delete() }
        }
        mkdirs()
    }
    val allFrames = args.contains("--all-frames")
    val darkTheme = !args.contains("--light")

    var capturedStoryboard: Storyboard? = null
    var targetIndex by mutableStateOf(Storyboard.Index(0, 0))

    val width = 1920
    val height = 1080
    val scene = ImageComposeScene(
        width = width,
        height = height,
        density = Density(2f),
    ) {
        TalkTheme(isSystemInDarkTheme = darkTheme) {
            val storyboard = createStoryboard(
                targetSceneIndex = { targetIndex.sceneIndex },
            )
            capturedStoryboard = storyboard
            ScenePreview(
                storyboard = storyboard,
                index = targetIndex,
            )
        }
    }

    try {
        // Warm up composition and allow async Compose resources (fonts, SVGs) to load.
        var nanoTime = 0L
        repeat(20) {
            scene.render(nanoTime)
            delay(50)
            nanoTime += 50_000_000L
        }

        val storyboard = checkNotNull(capturedStoryboard) { "Storyboard was not created" }
        val indicesToRender = if (allFrames) {
            storyboard.indices
        } else {
            storyboard.scenes.mapIndexed { sceneIndex, s ->
                Storyboard.Index(sceneIndex, (s.frames.size - 1).coerceAtLeast(0))
            }
        }

        for ((i, index) in indicesToRender.withIndex()) {
            targetIndex = index
            // Pump frames so border color spring animations and layout coordinates settle.
            repeat(30) {
                nanoTime += 100_000_000L
                scene.render(nanoTime)
            }
            val image = scene.render(nanoTime)
            val pngBytes = checkNotNull(image.encodeToData(EncodedImageFormat.PNG)?.bytes) {
                "Failed to encode PNG for index $index"
            }
            val file = File(outputDir, "slide_${i.toString().padStart(2, '0')}_scene${index.sceneIndex}_frame${index.frameIndex}.png")
            file.writeBytes(pngBytes)
            println("Rendered ${file.name}")
        }
    } finally {
        scene.close()
    }
}
