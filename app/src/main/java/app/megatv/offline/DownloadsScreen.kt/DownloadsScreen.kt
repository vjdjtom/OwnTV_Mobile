package app.megatv.offline

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun DownloadsScreen(licenses: List<OfflineLicense>, onDelete: (OfflineLicense) -> Unit) {
    Column(Modifier.padding(16.dp)) {
        Text("Downloads offline")
        Text("Só conteúdo autorizado local. Expira em 7 dias e apaga automaticamente.")
        if (licenses.isEmpty()) Text("Sem downloads")
        for (license in licenses) {
            Text(license.itemId + " · " + license.quality + " · expira em " + license.daysRemaining() + " dias")
            Button(onClick = { onDelete(license) }) { Text("Apagar") }
        }
    }
}
