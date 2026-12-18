package app.megatom.api

/** Interfaces do servidor MegaTom. TODO: endpoints ainda nao confirmados em megatom.app; nao inventar rotas. */
interface MegaTomApi {
    suspend fun catalogo(): Result<List<String>> // TODO endpoint catalogo/destaque/em alta/filmes/series/generos
    suspend fun login(email: String, senha: String): Result<String> // TODO endpoint login (token)
    suspend fun perfis(): Result<List<String>> // TODO perfis 3 gratis / 10 Premium
    suspend fun minhaLista(): Result<List<String>> // TODO Minha Lista
    suspend fun historico(): Result<List<String>> // TODO continuar assistindo
    suspend fun premium(): Result<Boolean> // TODO estado Premium
    suspend fun alertas(): Result<List<String>> // TODO alertas de estreia
}
