package com.example.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.widget.Toast
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.ui.StudioState
import com.example.ui.StudioTextAlign
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

object ShareAndExportHelper {

    fun copyText(context: Context, text: String, author: String? = null) {
        val full = if (!author.isNullOrBlank()) "$text\n\n— $author" else text
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("Shayari", full))
        Toast.makeText(context, context.getString(R.string.copied_toast), Toast.LENGTH_SHORT).show()
    }

    fun shareText(context: Context, text: String, author: String? = null) {
        val full = buildString {
            append(text)
            if (!author.isNullOrBlank()) {
                append("\n\n— ")
                append(author)
            }
            append("\n\n✨ Shayari Mahal")
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, full)
        }
        context.startActivity(Intent.createChooser(intent, context.getString(R.string.action_share)))
    }

    fun shareToWhatsApp(context: Context, text: String, author: String? = null) {
        val full = buildString {
            append(text)
            if (!author.isNullOrBlank()) {
                append("\n\n— ")
                append(author)
            }
            append("\n\n✨ Shayari Mahal")
        }
        val packages = listOf("com.whatsapp", "com.whatsapp.w4b")
        val targetPkg = packages.firstOrNull { isPackageInstalled(context, it) }
        if (targetPkg != null) {
            try {
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    setPackage(targetPkg)
                    putExtra(Intent.EXTRA_TEXT, full)
                }
                context.startActivity(intent)
                return
            } catch (_: Throwable) {
            }
        }
        Toast.makeText(context, context.getString(R.string.whatsapp_not_installed), Toast.LENGTH_SHORT).show()
        shareText(context, text, author)
    }

    private fun isPackageInstalled(context: Context, pkg: String): Boolean {
        return try {
            context.packageManager.getPackageInfo(pkg, 0)
            true
        } catch (_: Throwable) {
            false
        }
    }

    suspend fun renderStudioBitmap(context: Context, state: StudioState): Bitmap =
        withContext(Dispatchers.Default) {
            val w = state.aspectRatio.widthPx
            val h = state.aspectRatio.heightPx
            val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)

            // 1. Gradient base
            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    0f, 0f, w.toFloat(), h.toFloat(),
                    intArrayOf(
                        state.background.startColor.toArgb(),
                        state.background.centerColor.toArgb(),
                        state.background.endColor.toArgb()
                    ),
                    floatArrayOf(0f, 0.55f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bgPaint)

            // 2. Optional artwork backdrop (center-cropped)
            state.background.imageRes?.let { resId ->
                val art = BitmapFactory.decodeResource(context.resources, resId)
                if (art != null) {
                    val srcRatio = art.width.toFloat() / art.height.toFloat()
                    val dstRatio = w.toFloat() / h.toFloat()
                    val srcRect = if (srcRatio > dstRatio) {
                        val cropW = (art.height * dstRatio).toInt()
                        val left = (art.width - cropW) / 2
                        Rect(left, 0, left + cropW, art.height)
                    } else {
                        val cropH = (art.width / dstRatio).toInt()
                        val top = (art.height - cropH) / 2
                        Rect(0, top, art.width, top + cropH)
                    }
                    val dstRect = Rect(0, 0, w, h)
                    canvas.drawBitmap(art, srcRect, dstRect, Paint(Paint.FILTER_BITMAP_FLAG))
                    art.recycle()
                }
            }

            // 3. Dim scrim for crisp text legibility
            val dimAlpha = (state.overlayDim.coerceIn(0f, 0.85f) * 255).toInt()
            canvas.drawColor(android.graphics.Color.argb(dimAlpha, 8, 7, 12))

            // Subtle radial vignette glow
            val frameMargin = w * 0.065f
            if (state.showGoldFrame) {
                val goldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = android.graphics.Color.argb(175, 223, 184, 88)
                    style = Paint.Style.STROKE
                    strokeWidth = 3f
                }
                val outerRect = RectF(frameMargin, frameMargin, w - frameMargin, h - frameMargin)
                canvas.drawRoundRect(outerRect, 28f, 28f, goldPaint)

                val innerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = android.graphics.Color.argb(75, 223, 184, 88)
                    style = Paint.Style.STROKE
                    strokeWidth = 1.5f
                }
                val innerInset = frameMargin + 16f
                canvas.drawRoundRect(
                    RectF(innerInset, innerInset, w - innerInset, h - innerInset),
                    20f, 20f, innerPaint
                )
            }

            // Resolve typefaces cleanly
            val cinzelTypeface = ResourcesCompat.getFont(context, R.font.cinzel) ?: Typeface.SERIF
            val mainTypefaceBase = ResourcesCompat.getFont(context, state.font.fontRes) ?: Typeface.SERIF
            val mainTypeface = if (state.isBold) {
                Typeface.create(mainTypefaceBase, Typeface.BOLD)
            } else {
                Typeface.create(mainTypefaceBase, Typeface.NORMAL)
            }

            // 4. Category pill at top inside frame
            val topY = frameMargin + h * 0.085f
            if (state.showCategoryTag) {
                val tagPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = android.graphics.Color.rgb(245, 220, 147)
                    textSize = w * 0.025f
                    typeface = Typeface.create(cinzelTypeface, Typeface.BOLD)
                    textAlign = Paint.Align.CENTER
                    letterSpacing = 0.22f
                }
                canvas.drawText(state.categoryLabel.uppercase(), w / 2f, topY, tagPaint)

                // Ornamental gold divider line under category
                val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = android.graphics.Color.argb(180, 223, 184, 88)
                    strokeWidth = 2.5f
                }
                canvas.drawLine(w / 2f - 70f, topY + 26f, w / 2f + 70f, topY + 26f, linePaint)
            }

            // 5. Shayari quote text via StaticLayout
            val scaleFactor = w / 360f
            val textWidth = (w - (frameMargin * 2f) - 110f).toInt().coerceAtLeast(300)
            val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = state.textColor.toArgb()
                textSize = state.fontSizeSp * scaleFactor
                typeface = mainTypeface
                letterSpacing = (state.letterSpacingSp / 16f).coerceIn(-0.05f, 0.4f)
                setShadowLayer(12f, 0f, 3f, android.graphics.Color.argb(140, 0, 0, 0))
            }

            val alignment = when (state.textAlign) {
                StudioTextAlign.LEFT -> Layout.Alignment.ALIGN_NORMAL
                StudioTextAlign.CENTER -> Layout.Alignment.ALIGN_CENTER
                StudioTextAlign.RIGHT -> Layout.Alignment.ALIGN_OPPOSITE
            }

            val layout = StaticLayout.Builder.obtain(
                state.text.ifBlank { "Toote hue dil ki khamoshi..." },
                0,
                state.text.ifBlank { "Toote hue dil ki khamoshi..." }.length,
                textPaint,
                textWidth
            )
                .setAlignment(alignment)
                .setLineSpacing(0f, state.lineHeightMultiplier)
                .setIncludePad(true)
                .build()

            val quoteTop = (h - layout.height) / 2f - (if (state.showAuthor) 24f else 0f)
            val quoteLeft = (w - textWidth) / 2f

            canvas.save()
            canvas.translate(quoteLeft, quoteTop)
            layout.draw(canvas)
            canvas.restore()

            // Decorative quote mark above text
            val quoteGlyphPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.argb(135, 223, 184, 88)
                textSize = w * 0.11f
                typeface = Typeface.SERIF
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText("“", w / 2f, quoteTop - 20f, quoteGlyphPaint)

            // 6. Author signature
            if (state.showAuthor && state.author.isNotBlank()) {
                val authorPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = android.graphics.Color.argb(220, 223, 184, 88)
                    textSize = w * 0.032f
                    typeface = Typeface.create(cinzelTypeface, Typeface.NORMAL)
                    textAlign = Paint.Align.CENTER
                    letterSpacing = 0.08f
                }
                canvas.drawText(
                    "— ${state.author} —",
                    w / 2f,
                    quoteTop + layout.height + w * 0.07f,
                    authorPaint
                )
            }

            // 7. Bottom royal watermark
            if (state.showWatermark) {
                val wmPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = android.graphics.Color.argb(175, 181, 169, 155)
                    textSize = w * 0.022f
                    typeface = Typeface.create(cinzelTypeface, Typeface.BOLD)
                    textAlign = Paint.Align.CENTER
                    letterSpacing = 0.25f
                }
                canvas.drawText("SHAYARI MAHAL", w / 2f, h - frameMargin - h * 0.055f, wmPaint)
            }

            bitmap
        }

    suspend fun saveBitmapToGallery(context: Context, bitmap: Bitmap): Boolean =
        withContext(Dispatchers.IO) {
            val filename = "ShayariMahal_${System.currentTimeMillis()}.png"
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val values = ContentValues().apply {
                        put(MediaStore.Images.Media.DISPLAY_NAME, filename)
                        put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                        put(
                            MediaStore.Images.Media.RELATIVE_PATH,
                            "${Environment.DIRECTORY_PICTURES}/ShayariMahal"
                        )
                        put(MediaStore.Images.Media.IS_PENDING, 1)
                    }
                    val resolver = context.contentResolver
                    val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                        ?: return@withContext false
                    resolver.openOutputStream(uri)?.use { out ->
                        bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                    }
                    values.clear()
                    values.put(MediaStore.Images.Media.IS_PENDING, 0)
                    resolver.update(uri, values, null, null)
                    true
                } else {
                    val dir = File(
                        context.getExternalFilesDir(Environment.DIRECTORY_PICTURES),
                        "ShayariMahal"
                    )
                    if (!dir.exists()) dir.mkdirs()
                    val file = File(dir, filename)
                    FileOutputStream(file).use { out ->
                        bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                    }
                    true
                }
            } catch (_: Throwable) {
                false
            }
        }

    suspend fun shareStudioImage(
        context: Context,
        bitmap: Bitmap,
        targetApp: ShareTarget = ShareTarget.SYSTEM
    ) {
        val uri = withContext(Dispatchers.IO) {
            val cacheDir = File(context.cacheDir, "shayari_cards")
            if (!cacheDir.exists()) cacheDir.mkdirs()
            // Clean old cached cards
            cacheDir.listFiles()?.forEach { if (System.currentTimeMillis() - it.lastModified() > 86_400_000L) it.delete() }
            val file = File(cacheDir, "shayari_card_${System.currentTimeMillis()}.png")
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        }

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, "Created with Shayari Mahal ✨")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        when (targetApp) {
            ShareTarget.WHATSAPP -> {
                val pkg = listOf("com.whatsapp", "com.whatsapp.w4b")
                    .firstOrNull { isPackageInstalled(context, it) }
                if (pkg != null) {
                    shareIntent.setPackage(pkg)
                    try {
                        context.startActivity(shareIntent)
                        return
                    } catch (_: Throwable) {
                    }
                }
                Toast.makeText(context, context.getString(R.string.whatsapp_not_installed), Toast.LENGTH_SHORT).show()
                context.startActivity(Intent.createChooser(shareIntent.setPackage(null), context.getString(R.string.action_share)))
            }
            ShareTarget.INSTAGRAM -> {
                if (isPackageInstalled(context, "com.instagram.android")) {
                    shareIntent.setPackage("com.instagram.android")
                    try {
                        context.startActivity(shareIntent)
                        return
                    } catch (_: Throwable) {
                    }
                }
                Toast.makeText(context, context.getString(R.string.instagram_not_installed), Toast.LENGTH_SHORT).show()
                context.startActivity(Intent.createChooser(shareIntent.setPackage(null), context.getString(R.string.action_share)))
            }
            ShareTarget.SYSTEM -> {
                context.startActivity(Intent.createChooser(shareIntent, context.getString(R.string.action_share)))
            }
        }
    }
}

enum class ShareTarget {
    SYSTEM, WHATSAPP, INSTAGRAM
}
