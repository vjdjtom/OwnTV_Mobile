package app.megatv.api

import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import org.json.JSONObject

/** Cliente de dados MegaTV: mesma base e endpoints do site. Sem credenciais embutidas. */
object MegaTVApi {
    private val base: String = listOf(104,116,116,112,115,58,47,47,109,101,103,97,116,111,109,46,97,112,112).map { it.toChar() }.joinToString("")
    @Volatile private var cookies: String = ""

    data class Resposta(val codigo: Int, val corpo: String)

    private fun pedido(caminho: String, metodo: String = "GET", corpo: String? = null, tipo: String = "application/json"): Resposta {
        val lig = URL(base + caminho).openConnection() as HttpURLConnection
        lig.requestMethod = metodo
        lig.connectTimeout = 15000
        lig.readTimeout = 30000
        lig.instanceFollowRedirects = false
        if (cookies.isNotEmpty()) lig.setRequestProperty("Cookie", cookies)
        if (corpo != null) {
            lig.doOutput = true
            lig.setRequestProperty("Content-Type", tipo)
            OutputStreamWriter(lig.outputStream).use { it.write(corpo) }
        }
        val novos = lig.headerFields["Set-Cookie"].orEmpty().map { it.substringBefore(';') }
        if (novos.isNotEmpty()) cookies = novos.joinToString("; ")
        val fluxo = if (lig.responseCode in 200..399) lig.inputStream else lig.errorStream
        val texto = fluxo?.bufferedReader()?.use { it.readText() } ?: ""
        return Resposta(lig.responseCode, texto)
    }

    fun novidades(): Resposta = pedido("/api/novidades")
    fun trending(): Resposta = pedido("/api/tmdb/trending")
    fun discover(genero: Int): Resposta = pedido("/api/tmdb/discover?genre=" + genero)
    fun detalhe(tipo: String, id: Long): Resposta = pedido("/api/tmdb/details?type=" + tipo + "&id=" + id)
    fun trailer(tipo: String, id: Long): Resposta = pedido("/api/tmdb/details?type=" + tipo + "&id=" + id)
    fun perfis(): Resposta = pedido("/api/perfis")
    fun minhaLista(): Resposta = pedido("/api/minha-lista")
    fun continuar(): Resposta = pedido("/api/progresso")
    fun premium(): Resposta = pedido("/api/premium")
    fun jogos(dias: Int): Resposta = pedido("/api/jogos?days=" + dias)
    fun canais(): Resposta = pedido("/api/canais")
    fun downloads(): Resposta = pedido("/api/downloads")
    fun alertas(): Resposta = pedido("/api/alertas")

    fun pedidoReset(email: String): Resposta = pedido("/api/auth/reset", "POST", JSONObject().put("action", "request").put("email", email).toString())
    fun confirmarReset(email: String, codigo: String, senha: String): Resposta = pedido("/api/auth/reset", "POST", JSONObject().put("action", "confirm").put("email", email).put("code", codigo).put("password", senha).toString())
    fun login(email: String, password: String): Resposta {
        val csrf = pedido("/api/auth/csrf")
        val token = Regex("csrfToken[^a-zA-Z0-9]+([a-zA-Z0-9]+)").find(csrf.corpo)?.groupValues?.get(1) ?: ""
        fun enc(v: String) = URLEncoder.encode(v, "UTF-8")
        val form = "csrfToken=" + enc(token) + "&email=" + enc(email) + "&password=" + enc(password)
        return pedido("/api/auth/callback/credentials", "POST", form, "application/x-www-form-urlencoded")
    }
}
