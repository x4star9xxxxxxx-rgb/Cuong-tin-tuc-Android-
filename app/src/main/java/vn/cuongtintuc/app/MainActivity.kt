package vn.cuongtintuc.app

import android.content.ContentValues
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Shader
import android.graphics.Typeface
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import android.media.MediaMuxer
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color as ComposeColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import coil.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(primary = ComposeColor(0xFFE3263E), background = ComposeColor(0xFF101116), surface = ComposeColor(0xFF1B1D24))) {
                EditorScreen(onExport = { uri, headline, detail ->
                    lifecycleScope.launch {
                        try {
                            val file = withContext(Dispatchers.IO) { NewsVideoRenderer(this@MainActivity).render(uri, headline, detail) }
                            withContext(Dispatchers.IO) { saveToGallery(file) }
                            file.delete()
                            android.widget.Toast.makeText(this@MainActivity, "Đã xuất video vào thư mục Movies/CuongTinTuc", android.widget.Toast.LENGTH_LONG).show()
                        } catch (e: Exception) {
                            android.widget.Toast.makeText(this@MainActivity, "Không xuất được video: ${e.message}", android.widget.Toast.LENGTH_LONG).show()
                        }
                    }
                })
            }
        }
    }

    private fun saveToGallery(file: File) {
        val values = ContentValues().apply {
            put(MediaStore.Video.Media.DISPLAY_NAME, "CuongTinTuc_${System.currentTimeMillis()}.mp4")
            put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
            put(MediaStore.Video.Media.RELATIVE_PATH, "Movies/CuongTinTuc")
        }
        val uri = contentResolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values) ?: error("Không tạo được tệp video")
        contentResolver.openOutputStream(uri)?.use { out -> file.inputStream().use { it.copyTo(out) } } ?: error("Không ghi được video")
    }
}

@Composable
private fun EditorScreen(onExport: (Uri?, String, String) -> Unit) {
    val context = LocalContext.current
    var headline by remember { mutableStateOf("TIN TỨC MỚI NHẤT HÔM NAY") }
    var detail by remember { mutableStateOf("Cập nhật những thông tin đáng chú ý trong ngày. Nội dung cần được kiểm chứng trước khi đăng tải.") }
    var photo by remember { mutableStateOf<Uri?>(null) }
    var exporting by remember { mutableStateOf(false) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { photo = it }

    Column(Modifier.fillMaxSize().background(ComposeColor(0xFF101116)).verticalScroll(rememberScrollState()).padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(painterResource(R.drawable.logo_cuong_tin_tuc), null, Modifier.size(76.dp), contentScale = ContentScale.Fit)
            Column(Modifier.weight(1f)) {
                Text("CƯỜNG TIN TỨC", color = ComposeColor.White, fontSize = 21.sp, fontWeight = FontWeight.Black)
                Text("TRÌNH TẠO VIDEO TIN TỨC", color = ComposeColor(0xFFFF596B), fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
        Text("Tạo video tự động", color = ComposeColor.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("Nhập tiêu đề, nội dung và chọn ảnh. Ứng dụng sẽ dựng video dọc có ngày đăng, nền đỏ và dấu nhận diện kênh.", color = ComposeColor(0xFFB8BBC5), fontSize = 13.sp)

        Card(colors = CardDefaults.cardColors(containerColor = ComposeColor(0xFF1B1D24)), shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("XEM TRƯỚC PHONG CÁCH", color = ComposeColor(0xFFFF6676), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Box(Modifier.fillMaxWidth().height(230.dp).background(Brush.verticalGradient(listOf(ComposeColor(0xFF242832), ComposeColor(0xFF65051C), ComposeColor(0xFF17030A))), RoundedCornerShape(10.dp)), contentAlignment = Alignment.Center) {
                    if (photo != null) AsyncImage(model = photo, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                    Column(Modifier.align(Alignment.BottomStart).fillMaxWidth().background(Brush.verticalGradient(listOf(ComposeColor.Transparent, ComposeColor(0xEE65051C)))).padding(14.dp)) {
                        Text("NGÀY ĐĂNG: ${SimpleDateFormat("dd/MM/yyyy", Locale("vi", "VN")).format(Date())}", color = ComposeColor.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text(headline.ifBlank { "TIÊU ĐỀ TIN TỨC" }.uppercase(), color = ComposeColor.White, fontSize = 20.sp, lineHeight = 24.sp, fontWeight = FontWeight.Black)
                        Text("CƯỜNG TIN TỨC", color = ComposeColor(0xFFFFC6CC), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
                OutlinedButton(onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.AddPhotoAlternate, null); Spacer(Modifier.width(8.dp)); Text(if (photo == null) "Chọn ảnh minh họa" else "Đổi ảnh minh họa")
                }
            }
        }
        OutlinedTextField(value = headline, onValueChange = { headline = it }, label = { Text("Tiêu đề tin tức") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
        OutlinedTextField(value = detail, onValueChange = { detail = it }, label = { Text("Nội dung tóm tắt") }, modifier = Modifier.fillMaxWidth(), minLines = 4)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.VideoLibrary, contentDescription = null, tint = ComposeColor(0xFFFF6676))
            Spacer(Modifier.width(8.dp)); Text("Video dọc 9:16 • 720 × 1280 • MP4", color = ComposeColor(0xFFB8BBC5), fontSize = 12.sp)
        }
        Button(onClick = { onExport(photo, headline, detail) }, enabled = !exporting && headline.isNotBlank(), modifier = Modifier.fillMaxWidth().height(54.dp), shape = RoundedCornerShape(14.dp)) {
            Icon(Icons.Default.AutoAwesome, null); Spacer(Modifier.width(8.dp)); Text("TẠO VIDEO VÀ LƯU MP4", fontWeight = FontWeight.Bold)
        }
        Text("Bản thử nghiệm 0.1 • Video hiện dùng ảnh tĩnh, tiêu đề, ngày đăng và watermark. Hãy kiểm tra tính chính xác của tin và quyền sử dụng ảnh trước khi đăng.", color = ComposeColor(0xFF858A96), fontSize = 11.sp)
    }
}

private class NewsVideoRenderer(private val activity: ComponentActivity) {
    private val width = 720
    private val height = 1280
    private val fps = 24
    private val durationSeconds = 7

    fun render(imageUri: Uri?, headline: String, detail: String): File {
        val bitmap = imageUri?.let { activity.contentResolver.openInputStream(it)?.use { input -> BitmapFactory.decodeStream(input) } }
        val output = File(activity.cacheDir, "cuong_tin_tuc_${System.currentTimeMillis()}.mp4")
        val format = MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_AVC, width, height).apply {
            setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420Planar)
            setInteger(MediaFormat.KEY_BIT_RATE, 4_000_000)
            setInteger(MediaFormat.KEY_FRAME_RATE, fps)
            setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1)
        }
        val encoder = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC)
        var muxer: MediaMuxer? = null
        var track = -1
        var muxerStarted = false
        try {
            encoder.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
            encoder.start()
            muxer = MediaMuxer(output.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
            val info = MediaCodec.BufferInfo()
            val totalFrames = fps * durationSeconds
            var inputDone = false
            var frame = 0
            while (true) {
                if (!inputDone) {
                    val index = encoder.dequeueInputBuffer(10_000)
                    if (index >= 0) {
                        val buffer = encoder.getInputBuffer(index) ?: error("Encoder input unavailable")
                        if (frame < totalFrames) {
                            val frameBitmap = drawFrame(bitmap, headline, detail, frame.toFloat() / totalFrames)
                            val yuv = bitmapToI420(frameBitmap)
                            frameBitmap.recycle()
                            buffer.clear(); buffer.put(yuv)
                            val pts = frame * 1_000_000L / fps
                            encoder.queueInputBuffer(index, 0, yuv.size, pts, 0)
                            frame++
                        } else {
                            encoder.queueInputBuffer(index, 0, 0, frame * 1_000_000L / fps, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                            inputDone = true
                        }
                    }
                }
                val outIndex = encoder.dequeueOutputBuffer(info, 10_000)
                when {
                    outIndex == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> { track = muxer.addTrack(encoder.outputFormat); muxer.start(); muxerStarted = true }
                    outIndex >= 0 -> {
                        val encoded = encoder.getOutputBuffer(outIndex) ?: error("Encoder output unavailable")
                        if (info.size > 0 && muxerStarted) { encoded.position(info.offset); encoded.limit(info.offset + info.size); muxer.writeSampleData(track, encoded, info) }
                        val eos = info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0
                        encoder.releaseOutputBuffer(outIndex, false)
                        if (eos) break
                    }
                }
            }
        } finally {
            try { encoder.stop() } catch (_: Exception) {}
            encoder.release()
            if (muxerStarted) try { muxer?.stop() } catch (_: Exception) {}
            muxer?.release()
            bitmap?.recycle()
        }
        return output
    }

    private fun drawFrame(source: Bitmap?, headline: String, detail: String, progress: Float): Bitmap {
        val out = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val c = Canvas(out)
        c.drawColor(Color.rgb(20, 20, 25))
        if (source != null) {
            val scale = maxOf(width.toFloat() / source.width, height.toFloat() / source.height) * (1f + progress * 0.04f)
            val dw = source.width * scale; val dh = source.height * scale
            val rect = Rect(((width - dw) / 2).toInt(), ((height - dh) / 2).toInt(), ((width + dw) / 2).toInt(), ((height + dh) / 2).toInt())
            val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { colorFilter = android.graphics.ColorMatrixColorFilter(android.graphics.ColorMatrix().apply { setSaturation(0.25f) }) }
            c.drawBitmap(source, null, rect, p)
        } else {
            val p = Paint().apply { shader = LinearGradient(0f, 0f, width.toFloat(), height.toFloat(), Color.DKGRAY, Color.rgb(80, 5, 25), Shader.TileMode.CLAMP) }
            c.drawRect(0f, 0f, width.toFloat(), height.toFloat(), p)
        }
        val overlay = Paint().apply { shader = LinearGradient(0f, 480f, 0f, height.toFloat(), Color.TRANSPARENT, Color.rgb(95, 0, 28), Shader.TileMode.CLAMP) }
        c.drawRect(0f, 420f, width.toFloat(), height.toFloat(), overlay)
        val datePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textSize = 25f; typeface = Typeface.create("sans-serif-condensed", Typeface.BOLD) }
        val date = SimpleDateFormat("dd/MM/yyyy", Locale("vi", "VN")).format(Date())
        c.drawText("NGÀY ĐĂNG: $date", 58f, 790f, datePaint)
        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textSize = 53f; typeface = Typeface.create("sans-serif-condensed", Typeface.BOLD) }
        val titleLayout = StaticLayout.Builder.obtain(headline.uppercase(), 0, headline.length, titlePaint, width - 116).setAlignment(Layout.Alignment.ALIGN_NORMAL).setLineSpacing(0f, 1.05f).setIncludePad(false).build()
        c.save(); c.translate(58f, 830f); titleLayout.draw(c); c.restore()
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(255, 220, 225); textSize = 29f; typeface = Typeface.create("sans-serif", Typeface.NORMAL) }
        val bodyLayout = StaticLayout.Builder.obtain(detail, 0, detail.length, bodyPaint, width - 116).setAlignment(Layout.Alignment.ALIGN_NORMAL).setLineSpacing(6f, 1f).setMaxLines(4).build()
        c.save(); c.translate(58f, 1010f); bodyLayout.draw(c); c.restore()
        val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textSize = 30f; typeface = Typeface.create("sans-serif-black", Typeface.BOLD); setShadowLayer(5f, 1f, 2f, Color.BLACK) }
        c.drawText("CƯỜNG TIN TỨC", 58f, 1215f, brandPaint)
        val line = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(220, 20, 50); strokeWidth = 8f }
        c.drawLine(58f, 1235f, 662f, 1235f, line)
        return out
    }

    private fun bitmapToI420(bitmap: Bitmap): ByteArray {
        val w = bitmap.width; val h = bitmap.height
        val pixels = IntArray(w * h); bitmap.getPixels(pixels, 0, w, 0, 0, w, h)
        val out = ByteArray(w * h * 3 / 2)
        var yIndex = 0; var uIndex = w * h; var vIndex = uIndex + (w * h / 4)
        for (row in 0 until h) for (col in 0 until w) {
            val color = pixels[row * w + col]
            val r = Color.red(color); val g = Color.green(color); val b = Color.blue(color)
            val y = ((66 * r + 129 * g + 25 * b + 128) shr 8) + 16
            val u = ((-38 * r - 74 * g + 112 * b + 128) shr 8) + 128
            val v = ((112 * r - 94 * g - 18 * b + 128) shr 8) + 128
            out[yIndex++] = y.coerceIn(0, 255).toByte()
            if (row % 2 == 0 && col % 2 == 0) { out[uIndex++] = u.coerceIn(0, 255).toByte(); out[vIndex++] = v.coerceIn(0, 255).toByte() }
        }
        return out
    }
}
