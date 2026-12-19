package app.megatv.ui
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
    var itens by remember { mutableStateOf(listOf<Triple<String,String,String>>()) }
val scope = rememberCoroutineScope()
fun chamar(bloco: () -> MegaTVApi.Resposta) {
scope.launch {
val r = withContext(Dispatchers.IO) { runCatching { bloco() }.getOrNull() }
estado = if (r == null) "" else r.codigo.toString() + r.corpo.take(600)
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
Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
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
        Text(estado)
Button(onClick = onClose) {
Text(stringResource(R.string.megatv_fechar)) }
} }
