package com.example.podarvore

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.podarvore.ui.componentes.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import java.text.SimpleDateFormat
import java.util.Locale

private data class AvisoPodArvore(
    val id: String,
    val titulo: String,
    val mensagem: String,
    val lida: Boolean,
    val data: String
)

@Composable
fun NotificacoesScreen(onVoltar: () -> Unit) {
    val uid = FirebaseAuth.getInstance().currentUser?.uid
    var avisos by remember { mutableStateOf<List<AvisoPodArvore>?>(null) }
    var erro by remember { mutableStateOf("") }
    DisposableEffect(uid) {
        if (uid == null) {
            erro = "Entre na sua conta para consultar notificações."
            avisos = emptyList()
            onDispose { }
        } else {
            val listener: ListenerRegistration = FirebaseFirestore.getInstance()
                .collection("notificacoes").whereEqualTo("usuarioId", uid)
                .addSnapshotListener { snapshot, falha ->
                    if (falha != null) {
                        erro = "Não foi possível carregar as notificações."
                        avisos = emptyList()
                    } else {
                        erro = ""
                        avisos = snapshot?.documents.orEmpty().map { doc ->
                            val data = doc.getTimestamp("criadaEm")?.toDate()
                            AvisoPodArvore(
                                id = doc.id,
                                titulo = doc.getString("titulo").orEmpty().ifBlank { "Atualização da denúncia" },
                                mensagem = doc.getString("mensagem").orEmpty(),
                                lida = doc.getBoolean("lida") == true,
                                data = data?.let { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("pt", "BR")).format(it) }.orEmpty()
                            )
                        }.sortedByDescending { it.data }
                    }
                }
            onDispose { listener.remove() }
        }
    }
    Column(Modifier.fillMaxSize().background(FundoArvore)) {
        CabecalhoArvore("Notificações", onVoltar)
        if (erro.isNotBlank()) MensagemArvore(erro)
        when {
            avisos == null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = VerdeArvore)
            }
            avisos!!.isEmpty() -> Column(
                Modifier.fillMaxWidth().padding(top = 65.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(Icons.Default.NotificationsNone, null, tint = VerdeArvore, modifier = Modifier.size(64.dp))
                Text("Você ainda não tem notificações.", color = CorTextoArvore, modifier = Modifier.padding(16.dp))
            }
            else -> LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(avisos!!, key = { it.id }) { aviso ->
                    Card(
                        onClick = {
                            if (!aviso.lida && uid != null) {
                                FirebaseFirestore.getInstance().collection("notificacoes").document(aviso.id)
                                    .update("lida", true)
                            }
                        },
                        colors = CardDefaults.cardColors(containerColor = if (aviso.lida) Color.White else Color(0xFFEAF1D9))
                    ) {
                        Column(Modifier.fillMaxWidth().padding(14.dp)) {
                            Text(aviso.titulo, color = CorTextoArvore, fontWeight = FontWeight.Bold)
                            Text(aviso.mensagem, color = CorTextoArvore, modifier = Modifier.padding(top = 5.dp))
                            if (aviso.data.isNotBlank()) Text(aviso.data, color = CorTextoArvore,
                                style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(top = 7.dp))
                            if (!aviso.lida) Text("Não lida", color = VerdeArvore, fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(top = 4.dp))
                        }
                    }
                }
            }
        }
    }
}
