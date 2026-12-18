package app.megatom.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

// Gerado pela IA MegaTom (Kaggle CPU, Qwen2.5-Coder-0.5B) e revisto/validado antes do commit.
// Sem fontes nem chaves embutidas: os itens vêm da fonte própria do utilizador.
data class MegaItem(val title: String)

@Composable
fun MegaTomHome(
    destaque: List<MegaItem>,
    emAlta: List<MegaItem>,
    filmes: List<MegaItem>,
    series: List<MegaItem>,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        item { Text("MegaTom", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold) }
        item { MegaSection("Destaque", destaque) }
        item { MegaSection("Em alta", emAlta) }
        item { MegaSection("Filmes", filmes) }
        item { MegaSection("Séries", series) }
    }
}

@Composable
private fun MegaSection(title: String, items: List<MegaItem>) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        if (items.isEmpty()) {
            Text("Sem itens da tua fonte.", style = MaterialTheme.typography.bodyMedium)
        } else {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(items) { item ->
                    Card(modifier = Modifier.width(140.dp)) {
                        Text(item.title, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }
    }
}
