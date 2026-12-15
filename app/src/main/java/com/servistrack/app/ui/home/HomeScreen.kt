package com.servistrack.app.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.servistrack.app.ui.theme.*
import com.servistrack.app.ui.theme.ServisTrackTheme

@Composable
fun HomeScreen(
    role: String,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isTeknisi = role == "teknisi"

    ServisTrackTheme {
        Scaffold(
            modifier = modifier.fillMaxSize(),
            containerColor = Background
        ) { padding ->
            Column(
                modifier = Modifier.fillMaxSize().padding(padding),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "ServisTrack",
                    style = MaterialTheme.typography.displaySmall,
                    color = Ink,
                    modifier = Modifier.padding(horizontal = 24.dp).padding(top = 24.dp)
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Layanan servis elektronik lokal — data tetap di perangkat Anda.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Muted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )
                Spacer(Modifier.height(40.dp))

                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Surface)
                ) {
                    Column(Modifier.padding(24.dp)) {
                        Text(
                            text = "Pesanan servis",
                            style = MaterialTheme.typography.titleLarge,
                            color = Ink
                        )
                        Spacer(Modifier.height(16.dp))
                        Text(
                            text = "Belum ada pesanan. Layanan pesanan akan hadir pada tahapan berikutnya.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Muted,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(24.dp))
                        Button(
                            onClick = { /* TODO: buat pesanan / lihat daftar pesanan */ },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Blue600,
                                contentColor = Color.White
                            )
                        ) {
                            Text("Lihat Pesanan", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
                Spacer(Modifier.height(24.dp))

                Button(
                    onClick = onLogout,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Surface,
                        contentColor = Danger
                    )
                ) {
                    Text("Keluar", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
