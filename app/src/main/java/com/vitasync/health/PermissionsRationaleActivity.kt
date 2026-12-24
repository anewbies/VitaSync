package com.vitasync.health

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.vitasync.health.ui.theme.VitaSyncTheme

/**
 * Tela de política de privacidade e justificativa de permissões exigida oficialmente
 * pelo Google Health Connect (Android 13 e Android 14+).
 */
class PermissionsRationaleActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            VitaSyncTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "Privacidade e Google Health Connect",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "O VitaSync utiliza o Google Health Connect para sincronizar seus dados de saúde com segurança diretamente no seu dispositivo.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Permissões utilizadas:",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text("• Peso (Leitura e Escrita): acompanha sua evolução corporal e sincroniza pesagens.")
                                Text("• Nutrição (Leitura e Escrita): registra calorias, carboidratos, proteínas e gorduras dos alimentos escaneados.")
                                Text("• Sono (Leitura e Escrita): lê e salva duração, estágios (Profundo, REM, Leve) e qualidade do sono.")
                            }
                        }
                        Text(
                            text = "Seus dados nunca são vendidos ou compartilhados com terceiros. Você pode revogar o acesso a qualquer momento nas configurações do Google Health Connect.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = { finish() },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Entendi")
                        }
                    }
                }
            }
        }
    }
}
