package app.megatv.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import tv.own.owntv.mobile.R
import app.megatv.api.MegaTVApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

data class MegaItem(val titulo: String, val subtitulo: String, val id: Long, val tipo: String)

private fun itensDe(corpo: String): List<MegaItem> {
    val out = mutableListOf<MegaItem>()
    try {
        val j = JSONObject(corpo)
        for (chave in listOf("items", "results", "games", "data", "canais", "channels")) {
            val arr: JSONArray = j.optJSONArray(chave) ?: continue
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val titulo = o.optString("title").ifBlank { o.optString("name") }
                    .ifBlank { listOf(o.optString("home"), o.optString("away")).filter { it.isNotBlank() }.joinToString(" x ") }
                if (titulo.isBlank()) continue
                val sub = listOf(o.optString("country"), o.optString("leagueName"), o.optString("category"), o.optString("type"), o.optString("date"))
                    .filter { it.isNotBlank() }.joinToString(" · ")
                val id = o.optLong("tmdbId", o.optLong("id", 0L))
                val tipo = o.optString("type").ifBlank { "movie" }
                out.add(MegaItem(titulo, sub, id, tipo))
            }
            if (out.isNotEmpty()) break
        }
    } catch (e: Exception) { }
    return out
}

@Composable
fun MegaTVTabScreen(secao: String) {
    val tituloRes = when (secao) {
        "biblioteca" -> R.string.megatv_aba_biblioteca
        "tv" -> R.string.megatv_aba_tv
        "esportes" -> R.string.megatv_aba_esportes
        else -> R.string.megatv_aba_inicio
    }
    val carregando = stringResource(R.string.megatv_carregando)
    val vazio = stringResource(R.string.megatv_vazio)
    val premium = stringResource(R.string.megatv_msg_premium)
    val entre = stringResource(R.string.megatv_msg_entre)
    val algo = stringResource(R.string.megatv_msg_algo)
    var itens by remember(secao) { mutableStateOf<List<MegaItem>>(emptyList()) }
    var estado by remember(secao) { mutableStateOf(carregando) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(secao) {
        val resultado = withContext(Dispatchers.IO) {
            when (secao) {
                "biblioteca" -> listOf(MegaTVApi.minhaLista(), MegaTVApi.continuar())
                "tv" -> listOf(MegaTVApi.canais())
                "esportes" -> listOf(MegaTVApi.jogos(1), MegaTVApi.jogos(7))
                else -> listOf(MegaTVApi.novidades(), MegaTVApi.trending())
            }
        }
        val todos = resultado.flatMap { itensDe(it.corpo) }.distinctBy { it.titulo }
        itens = todos
        estado = when {
            todos.isNotEmpty() -> ""
            resultado.any { it.codigo == 403 } -> premium
            resultado.any { it.codigo == 401 } -> entre
            resultado.all { it.codigo in 200..399 } -> vazio
            else -> algo
        }
    }
    Column(Modifier.fillMaxSize().background(Color(0xFF050818)).verticalScroll(rememberScrollState()).padding(20.dp)) {
        BasicText(stringResource(tituloRes), style = TextStyle(color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold))
        BasicText(stringResource(R.string.megatv_fonte_site), style = TextStyle(color = Color(0xFF00E5FF), fontSize = 14.sp), modifier = Modifier.padding(vertical = 8.dp))
        if (estado.isNotBlank()) BasicText(estado, style = TextStyle(color = Color.White, fontSize = 17.sp), modifier = Modifier.padding(vertical = 12.dp))
        itens.forEach { item ->
            Column(Modifier.fillMaxWidth().focusable().clickable {
                if (item.id > 0) scope.launch {
                    val r = withContext(Dispatchers.IO) { MegaTVApi.detalhe(item.tipo, item.id) }
                    estado = try {
                        val j = JSONObject(r.corpo)
                        listOf(j.optString("title").ifBlank { j.optString("name") }, j.optString("overview")).filter { it.isNotBlank() }.joinToString("\n\n").ifBlank { algo }
                    } catch (e: Exception) { algo }
                }
            }.background(Color(0xFF11173A)).padding(14.dp)) {
                BasicText(item.titulo, style = TextStyle(color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold))
                if (item.subtitulo.isNotBlank()) BasicText(item.subtitulo, style = TextStyle(color = Color(0xFFAAB3D6), fontSize = 14.sp))
            }
            BasicText("", modifier = Modifier.padding(4.dp))
        }
    }
}
