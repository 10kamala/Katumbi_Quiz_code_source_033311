package cd.ensemble.katumbiquiz.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import cd.ensemble.katumbiquiz.R
import java.io.File

/** Draws a square score card (logo, score, level, hashtag) and opens the Android share sheet. */
object ShareScore {
    fun share(context: Context, correct: Int, total: Int, percent: Int, levelLabel: String, categoriesLabel: String) {
        val size = 1080
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val bg = Paint().apply {
            shader = LinearGradient(0f, 0f, 0f, size.toFloat(), 0xFF28BEEB.toInt(), 0xFF06469A.toInt(), Shader.TileMode.CLAMP)
        }
        c.drawRect(0f, 0f, size.toFloat(), size.toFloat(), bg)

        val bold = ResourcesCompat.getFont(context, R.font.poppins_bold) ?: Typeface.DEFAULT_BOLD
        val medium = ResourcesCompat.getFont(context, R.font.montserrat_semibold) ?: Typeface.DEFAULT

        BitmapFactory.decodeResource(context.resources, R.drawable.logo)?.let { logo ->
            c.drawBitmap(logo, null, RectF(390f, 70f, 690f, 370f), Paint(Paint.FILTER_BITMAP_FLAG))
        }
        fun text(s: String, y: Float, sizePx: Float, color: Int, tf: Typeface) {
            val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                textSize = sizePx; this.color = color; typeface = tf; textAlign = Paint.Align.CENTER
            }
            c.drawText(s, size / 2f, y, p)
        }
        text("Katumbi Quiz", 450f, 64f, 0xFFFFFFFF.toInt(), bold)
        text("Mon score", 560f, 46f, 0xFFFFFFFF.toInt(), medium)
        text("$correct / $total", 700f, 150f, 0xFFF7C519.toInt(), bold)
        text("$percent % · $levelLabel", 790f, 50f, 0xFFFFFFFF.toInt(), medium)
        text(categoriesLabel.take(48), 860f, 36f, 0xDDFFFFFF.toInt(), medium)

        val pill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF0B2463.toInt() }
        c.drawRoundRect(RectF(300f, 915f, 780f, 1015f), 50f, 50f, pill)
        text("#KatumbiQuiz", 985f, 52f, 0xFFF7C519.toInt(), bold)

        val dir = File(context.cacheDir, "shared").apply { mkdirs() }
        val file = File(dir, "katumbi_quiz_score.png")
        file.outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(
                Intent.EXTRA_TEXT,
                "J'ai obtenu $correct/$total ($percent %) au Katumbi Quiz sur le projet de société de Moïse Katumbi ! #KatumbiQuiz"
            )
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Partager mon score"))
    }
}
