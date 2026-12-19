package app.megatv.ui

import androidx.compose.ui.graphics.Color

import androidx.compose.foundation.background

import androidx.compose.ui.viewinterop.AndroidView

import androidx.compose.foundation.layout.height

import androidx.compose.foundation.layout.fillMaxWidth

import android.widget.VideoView

import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import app.megatv.api.MegaTVApi
import org.json.JSONArray
import org.json.JSONObject
import kotlinx.coroutines.*
import tv.own.owntv.mobile.R
@Composable fun MegaTVPanel(onClose: () -> Unit) {
var email by remember { mutableStateOf("") }
var senha by remember { mutableStateOf("") }
var estado by remember { mutableStateOf("") }
    val mensagens = listOf(stringResource(R.string.megatv_msg_entre), stringResource(R.string.megatv_msg_premium), stringResource(R.string.megatv_msg_nao_encontrado), stringResource(R.string.megatv_msg_algo), stringResource(R.string.megatv_msg_trailer_sim), stringResource(R.string.megatv_msg_trailer_nao), stringResource(R.string.megatv_msg_feito))
    var codigo by remember { mutableStateOf("") }
    var novaSenha by remember { mutableStateOf("") }
    var mostrarVideo by remember { mutableStateOf(false) }
    var posVideo by remember { mutableStateOf(0) }
    var durVideo by remember { mutableStateOf(0) }
    var videoRef by remember { mutableStateOf<VideoView?>(null) }
    LaunchedEffect(mostrarVideo) { while (mostrarVideo) { videoRef?.let { posVideo = it.currentPosition/1000; durVideo = maxOf(it.duration,0)/1000 }; kotlinx.coroutines.delay(500) } }
    var itens by remember { mutableStateOf(listOf<Triple<String,String,String>>()) }
val scope = rememberCoroutineScope()
fun chamar(bloco: () -> MegaTVApi.Resposta) {
scope.launch {
val r = withContext(Dispatchers.IO) { runCatching { bloco() }.getOrNull() }
estado = if (r == null) mensagens[3] else resumoAmigavel(r, mensagens)
            itens = runCatching {
                val raiz = JSONObject(r?.corpo ?: "{}")
                val arr: JSONArray = listOf("items","results","profiles","perfis","data","games").firstNotNullOfOrNull { raiz.optJSONArray(it) } ?: JSONArray()
                (0 until minOf(arr.length(), 20)).mapNotNull { i ->
                    val o = arr.optJSONObject(i) ?: return@mapNotNull null
                    val titulo = o.optString("title").ifBlank { o.optString("name") }.ifBlank { o.optString("titulo") }.ifBlank { o.optString("nome") }; if (titulo.isBlank()) return@mapNotNull null
                    Triple(titulo, o.optString("mediaType").ifBlank { o.optString("media_type") }.ifBlank { o.optString("type") }.ifBlank { "movie" }, o.optString("id").ifBlank { o.optString("tmdbId") })
                }
            }.getOrDefault(emptyList())
} }
Column(Modifier.fillMaxSize().background(Color(0xFF050818)).verticalScroll(rememberScrollState()).padding(16.dp)) {
Text(stringResource(R.string.megatv_conta))
OutlinedTextField(email, { email = it }, label = { Text(stringResource(R.string.megatv_email)) })
OutlinedTextField(senha, { senha = it },
label = { Text(stringResource(R.string.megatv_senha)) },
visualTransformation = PasswordVisualTransformation())

Button(onClick = { chamar { MegaTVApi.login(email, senha) } }) {
Text(stringResource(R.string.megatv_entrar)) }
Button(onClick = { chamar { MegaTVApi.novidades() } }) {
Text(stringResource(R.string.megatv_novidades)) }
Button(onClick = { chamar { MegaTVApi.perfis() } }) {
Text(stringResource(R.string.megatv_perfis)) }
Button(onClick = { chamar { MegaTVApi.minhaLista() } }) {
Text(stringResource(R.string.megatv_lista)) }
Button(onClick = { chamar { MegaTVApi.continuar() } }) {
Text(stringResource(R.string.megatv_continuar)) }
Button(onClick = { chamar { MegaTVApi.premium() } }) {
Text(stringResource(R.string.megatv_premium)) }
Button(onClick = { chamar { MegaTVApi.canais() } }) {
Text(stringResource(R.string.megatv_canais)) }
Button(onClick = { chamar { MegaTVApi.downloads() } }) {
Text(stringResource(R.string.megatv_downloads)) }
Button(onClick = { chamar { MegaTVApi.alertas() } }) {
Text(stringResource(R.string.megatv_alertas)) }
itens.forEach { item ->
            Button(onClick = { chamar { MegaTVApi.detalhe(item.second, item.third.toLongOrNull() ?: 0L) }; chamar { MegaTVApi.trailer(item.second, item.third.toLongOrNull() ?: 0L) } }) { Text(item.first) }
        }
        MegaTVDownloads()
            Text(estado)
            OutlinedTextField(codigo, { codigo = it }, label = { Text(stringResource(R.string.megatv_codigo)) })
            OutlinedTextField(novaSenha, { novaSenha = it }, label = { Text(stringResource(R.string.megatv_nova_senha)) }, visualTransformation = PasswordVisualTransformation())
            Button(onClick = { chamar { MegaTVApi.pedidoReset(email) } }) { Text(stringResource(R.string.megatv_esqueci_senha)) }
            Button(onClick = { chamar { MegaTVApi.confirmarReset(email, codigo, novaSenha) } }) { Text(stringResource(R.string.megatv_confirmar_senha)) }
            Button(onClick = { mostrarVideo = !mostrarVideo }) { Text(stringResource(R.string.megatv_video)) }
            if (mostrarVideo) { Text(stringResource(R.string.megatv_video_tocando, posVideo, durVideo), color = Color(0xFF00E5FF)); AndroidView(factory = { ctx -> VideoView(ctx).also { vv -> videoRef = vv; vv.setVideoURI(Uri.parse("https://megatom.app/brand/abertura-megatom.mp4")); vv.setOnPreparedListener { mp -> mp.isLooping = true; vv.start() }; vv.requestFocus() } }, modifier = Modifier.fillMaxWidth().height(220.dp)) }

Button(onClick = onClose) {
Text(stringResource(R.string.megatv_fechar)) }
} }

private fun resumoAmigavel(r: MegaTVApi.Resposta, msgs: List<String>): String {
    val corpo = r.corpo.trim()
    if (corpo.startsWith("<")) return when (r.codigo) {
        401 -> msgs[0]
        403 -> msgs[1]
        404 -> msgs[2]
        else -> msgs[3]
    }
    return try {
        val j = org.json.JSONObject(corpo)
        val erro = j.optString("error")
        if (erro == "premium_required") return msgs[1]
        val msg = j.optString("message")
        if (msg.isNotBlank()) return msg
        val titulo = j.optString("title").ifBlank { j.optString("name") }
        if (titulo.isNotBlank()) {
            val sinopse = j.optString("overview")
            val videos = j.optJSONObject("videos")?.optJSONArray("results")
            val trailer = if (videos != null && videos.length() > 0) msgs[4] else msgs[5]
            return listOf(titulo, sinopse, trailer).filter { it.isNotBlank() }.joinToString("\n\n")
        }
        if (erro.isNotBlank()) return msgs[3]
        if (r.codigo in 200..399) msgs[6] else msgs[3]
    } catch (e: Exception) {
        if (r.codigo in 200..399) msgs[6] else msgs[3]
    }
}
