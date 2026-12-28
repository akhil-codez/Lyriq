package com.example

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.test.core.app.ApplicationProvider
import com.example.ui.components.LyriqIntro
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "xhdpi", application = android.app.Application::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class LyriqBrandTest {
    @Test fun splashShowsStemAndWordmarkThenFades() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val intro = LyriqIntro(context)
        intro.layout(0, 0, 720, 1440)
        val bitmap = Bitmap.createBitmap(720, 1440, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val background = context.getColor(R.color.lyriq_midnight)
        intro.seek(0f)
        intro.draw(canvas)
        assertEquals(background, bitmap.getPixel(360, 690)) // play cutout
        assertTrue(bitmap.getPixel(440, 825) != background) // right-hand descender
        assertEquals(background, bitmap.getPixel(300, 825)) // no left-hand hook
        intro.seek(920f)
        intro.draw(canvas)
        assertTrue(android.graphics.Color.red(bitmap.getPixel(250, 810)) > 200)
        intro.seek(1230f)
        assertEquals(0f, intro.alpha, 0f)

        // Set LYRIQ_PREVIEW=1 to export animation frames from Android's native canvas.
        if (System.getenv("LYRIQ_PREVIEW") == "1") {
            val dir = File("build/lyriq-preview").apply { mkdirs() }
            for (frame in 0..37) {
                intro.seek(frame * 1000f / 30f)
                bitmap.eraseColor(background)
                val layer = canvas.saveLayerAlpha(0f, 0f, 720f, 1440f, (255 * intro.alpha).toInt())
                intro.draw(canvas)
                canvas.restoreToCount(layer)
                File(dir, "frame$frame.png").outputStream().use {
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
                }
            }
        }
    }
}
