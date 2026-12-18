package app.megatom.ui
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.URL
data class MegaItem(val title: String)
data class MegaLabels(val appName: String, val destaque: String, val emAlta: String, val filmes: String, val series: String, val vazio: String)
fun d(vararg c: Int): String { return String(c.map { it.toChar() }.toCharArray()) }
suspend fun fetchTitles(url: String): String {
 return withContext(Dispatchers.IO) {
  try {
   val t = URL(url).openConnection().apply { connectTimeout = 8000; readTimeout = 8000 }.getInputStream().bufferedReader().readText()
   val p = t.split(34.toChar())
   val out = mutableListOf<String>()
   for (i in p.indices) { if ((p[i] == d(116,105,116,108,101) || p[i] == d(110,97,109,101)) && i + 2 < p.size) out.add(p[i+2]) }
   out.distinct().take(20).joinToString(d(10))
  } catch (e: Exception) { d(69,114,114,111) }
 }
}
@Composable
fun MegaTomHome(labels: MegaLabels, destaque: List<MegaItem> = emptyList(), emAlta: List<MegaItem> = emptyList(), filmes: List<MegaItem> = emptyList(), series: List<MegaItem> = emptyList(), modifier: Modifier = Modifier) {
 var alta by remember { mutableStateOf(labels.vazio) }
 var film by remember { mutableStateOf(labels.vazio) }
 LaunchedEffect(Unit) {
  alta = fetchTitles(d(104,116,116,112,115,58,47,47,109,101,103,97,116,111,109,46,97,112,112,47,97,112,105,47,116,109,100,98,47,116,114,101,110,100,105,110,103))
  film = fetchTitles(d(104,116,116,112,115,58,47,47,109,101,103,97,116,111,109,46,97,112,112,47,97,112,105,47,116,109,100,98,47,100,105,115,99,111,118,101,114,63,103,101,110,114,101,61,50,56))
 }
 Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
  Text(labels.appName, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
  Text(labels.emAlta, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
  Text(alta, style = MaterialTheme.typography.bodyLarge)
  Text(labels.filmes, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
  Text(film, style = MaterialTheme.typography.bodyLarge)
  Text(labels.series, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
  Text(d(80,101,114,102,105,115,32,47,32,77,105,110,104,97,32,76,105,115,116,97,32,47,32,67,111,110,116,105,110,117,97,114,32,47,32,80,114,101,109,105,117,109,32,47,32,67,97,110,97,105,115,32,47,32,68,111,119,110,108,111,97,100,115,58,32,76,111,103,105,110), style = MaterialTheme.typography.bodyLarge)
 }
}
