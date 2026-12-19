package app.megatv.ui
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.TextStyle
import tv.own.owntv.mobile.R
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.*
@Composable
fun MegaTVDownloads() {
    val ctx = LocalContext.current; val scope = rememberCoroutineScope()
    var pct by remember { mutableStateOf(0) }; var vel by remember { mutableStateOf(0) }; var eta by remember { mutableStateOf(0) }
    var estado by remember { mutableStateOf(0) }; var job by remember { mutableStateOf<Job?>(null) }
    fun baixar() { if (job?.isActive == true) return; estado = 1
        job = scope.launch(Dispatchers.IO) { try {
            val f = File(ctx.cacheDir, "abertura-megatom.mp4"); var recebido = if (f.exists()) f.length() else 0L
            val c = URL("https://megatom.app/brand/abertura-megatom.mp4").openConnection() as HttpURLConnection
            if (recebido > 0) c.setRequestProperty("Range", "bytes=" + recebido + "-")
            val total = recebido + c.contentLengthLong.coerceAtLeast(0); val t0 = System.currentTimeMillis(); val ini = recebido
            c.inputStream.use { inp -> FileOutputStream(f, recebido > 0).use { out -> val buf = ByteArray(16384); var n: Int
                while (inp.read(buf).also { n = it } > 0) { if (!isActive) throw CancellationException(); out.write(buf, 0, n); recebido += n
                    val secs = (System.currentTimeMillis() - t0) / 1000.0; val sp = if (secs > 0) ((recebido - ini) / secs).toLong() else 0
                    withContext(Dispatchers.Main) { pct = if (total > 0) (recebido * 100 / total).toInt() else 0; vel = (sp / 1024).toInt(); eta = if (sp > 0) ((total - recebido) / sp).toInt() else 0 } } } }
            withContext(Dispatchers.Main) { pct = 100; estado = 3 }
        } catch (e: CancellationException) { withContext(Dispatchers.Main) { if (estado == 1) estado = 2 } }
          catch (e: Exception) { withContext(Dispatchers.Main) { estado = 4 } } } }
    Column(Modifier.fillMaxWidth().background(Color(0xFF101736), RoundedCornerShape(16.dp)).padding(16.dp)) {
        BasicText(stringResource(R.string.megatv_dl_titulo), style = TextStyle(color = Color.White, fontSize = 18.sp))
        Spacer(Modifier.height(8.dp))
        Box(Modifier.fillMaxWidth().height(16.dp).background(Color(0xFF2A335E), RoundedCornerShape(999.dp))) {
            Box(Modifier.fillMaxWidth(pct / 100f).height(16.dp).background(Brush.horizontalGradient(listOf(Color(0xFF00E5FF), Color(0xFF7C4DFF), Color(0xFFFF2EA6))), RoundedCornerShape(999.dp))) }
        Spacer(Modifier.height(8.dp))
        BasicText(stringResource(R.string.megatv_dl_info, pct, vel, eta), style = TextStyle(color = Color(0xFF00E5FF)))
        BasicText(stringResource(when (estado) { 1 -> R.string.megatv_dl_baixando; 2 -> R.string.megatv_dl_pausado; 3 -> R.string.megatv_dl_concluido; 4 -> R.string.megatv_dl_erro; else -> R.string.megatv_dl_pronto }), style = TextStyle(color = Color.White))
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(R.string.megatv_dl_baixar, R.string.megatv_dl_pausar, R.string.megatv_dl_continuar, R.string.megatv_dl_cancelar).forEachIndexed { i, res ->
                Box(Modifier.background(Brush.horizontalGradient(listOf(Color(0xFF00B8D9), Color(0xFF7C4DFF))), RoundedCornerShape(999.dp)).clickable {
                    when (i) { 0, 2 -> baixar(); 1 -> job?.cancel(); 3 -> { estado = 5; job?.cancel(); File(ctx.cacheDir, "abertura-megatom.mp4").delete(); pct = 0; vel = 0; eta = 0 } }
                }.padding(horizontal = 14.dp, vertical = 8.dp)) { BasicText(stringResource(res), style = TextStyle(color = Color.White)) } } }
    }
}
