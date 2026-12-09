package com.example.podarvore

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.podarvore.data.Denuncia
import com.example.podarvore.data.emPortugues
import com.example.podarvore.ui.componentes.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun AdministracaoScreen(onVoltar: () -> Unit) {
    val uid = FirebaseAuth.getInstance().currentUser?.uid
    var autorizado by remember { mutableStateOf<Boolean?>(null) }
    var denuncias by remember { mutableStateOf<List<Denuncia>>(emptyList()) }
    var erro by remember { mutableStateOf("") }
    var selecionada by remember { mutableStateOf<Denuncia?>(null) }
    var novoStatus by remember { mutableStateOf("Em análise") }
    var andamento by remember { mutableStateOf("") }
    var salvando by remember { mutableStateOf(false) }

    DisposableEffect(uid) {
        if (uid == null) {
            autorizado = false
            onDispose { }
        } else {
            val db = FirebaseFirestore.getInstance()
            val perfil = db.collection("usuarios").document(uid).addSnapshotListener { doc, falha ->
                if (falha != null) {
                    autorizado = false
                    erro = "Não foi possível validar as permissões administrativas."
                } else {
                    autorizado = doc?.getString("role") == "admin"
                    if (autorizado == false) erro = "Acesso restrito a administradores autorizados."
                }
            }
            val dados = db.collection("denuncias").addSnapshotListener { snapshot, falha ->
                if (falha != null) erro = "Não foi possível carregar as denúncias."
                else denuncias = snapshot?.documents.orEmpty().map { d ->
                    Denuncia(
                        id = d.id,
                        usuarioId = d.getString("usuarioId").orEmpty(),
                        numero = d.getString("numero").orEmpty(),
                        descricao = d.getString("descricao").orEmpty(),
                        localizacao = d.getString("localizacao").orEmpty(),
                        area = d.getString("area").orEmpty(),
                        orgaoResponsavel = d.getString("orgaoResponsavel").orEmpty(),
                        status = d.getString("status").orEmpty(),
                        criadaEm = d.getTimestamp("criadaEm")?.toDate(),
                        andamento = d.getString("andamento").orEmpty(),
                        problemasIdentificados = d.get("problemasIdentificados") as? List<String> ?: emptyList(),
                        outroProblema = d.getString("outroProblema").orEmpty()
                    )
                }.sortedByDescending { it.criadaEm?.time ?: 0L }
            }
            onDispose { perfil.remove(); dados.remove() }
        }
    }

    Column(Modifier.fillMaxSize().background(FundoArvore)) {
        CabecalhoArvore("Painel administrativo", onVoltar)
        when (autorizado) {
            null -> CircularProgressIndicator(color = VerdeArvore, modifier = Modifier.padding(24.dp))
            false -> MensagemArvore(erro.ifBlank { "Acesso não autorizado." })
            true -> {
                Text("Denúncias recebidas: ${denuncias.size}", color = CorTextoArvore,
                    fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp))
                if (erro.isNotBlank()) MensagemArvore(erro)
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(denuncias, key = { it.id }) { d ->
                        CartaoArvore(Modifier.fillMaxWidth(), onClick = {
                            selecionada = d
                            novoStatus = d.status.ifBlank { "Pendente" }
                            andamento = d.andamento
                        }) {
                            Text("Denúncia ${d.numero}", fontWeight = FontWeight.Bold, color = CorTextoArvore)
                            Text("${d.status} • ${d.criadaEm.emPortugues()}", color = CorTextoArvore)
                            Text(d.localizacao, color = CorTextoArvore)
                            Text(d.problemasIdentificados.joinToString().ifBlank { "Problemas não informados" },
                                color = CorTextoArvore, style = MaterialTheme.typography.bodySmall)
                            Text("Toque para atualizar", color = VerdeArvore, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }
    }

    selecionada?.let { d ->
        AlertDialog(
            onDismissRequest = { if (!salvando) selecionada = null },
            title = { Text("Atualizar denúncia ${d.numero}") },
            text = {
                Column {
                    Text("Problemas: ${d.problemasIdentificados.joinToString().ifBlank { "Não informado" }}")
                    Spacer(Modifier.height(10.dp))
                    Text("Status")
                    listOf("Pendente", "Em análise", "Em andamento", "Concluída", "Não atendida").forEach { status ->
                        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                            RadioButton(selected = novoStatus == status, onClick = { novoStatus = status })
                            Text(status)
                        }
                    }
                    CampoArvore(andamento, { andamento = it }, "Andamento / observação", linhaUnica = false, minLinhas = 3)
                }
            },
            confirmButton = {
                TextButton(enabled = !salvando, onClick = {
                    val adminAtual = FirebaseAuth.getInstance().currentUser?.uid ?: return@TextButton
                    salvando = true
                    FirebaseFirestore.getInstance().collection("usuarios").document(adminAtual).get()
                        .addOnSuccessListener { perfil ->
                            if (perfil.getString("role") != "admin") {
                                erro = "Permissão administrativa não confirmada."
                                salvando = false
                            } else {
                                val banco = FirebaseFirestore.getInstance()
                                val referenciaDenuncia = banco.collection("denuncias").document(d.id)
                                val referenciaAviso = banco.collection("notificacoes").document()
                                banco.batch()
                                    .update(referenciaDenuncia, mapOf(
                                        "status" to novoStatus,
                                        "andamento" to andamento.trim(),
                                        "atualizadaEm" to FieldValue.serverTimestamp()
                                    ))
                                    .set(referenciaAviso, mapOf(
                                        "usuarioId" to d.usuarioId,
                                        "denunciaId" to d.id,
                                        "titulo" to "Atualização da denúncia ${d.numero}",
                                        "mensagem" to "O status da sua denúncia foi atualizado para: ${novoStatus}. ${andamento.trim()}",
                                        "lida" to false,
                                        "criadaEm" to FieldValue.serverTimestamp()
                                    ))
                                    .commit()
                                    .addOnSuccessListener {
                                        salvando = false
                                        selecionada = null
                                        erro = ""
                                    }.addOnFailureListener {
                                        salvando = false
                                        erro = "Não foi possível atualizar a denúncia: ${it.localizedMessage}"
                                    }
                            }
                        }.addOnFailureListener {
                            salvando = false
                            erro = "Não foi possível validar a conta administrativa."
                        }
                }) { Text(if (salvando) "Salvando..." else "Salvar atualização") }
            },
            dismissButton = { TextButton(enabled = !salvando, onClick = { selecionada = null }) { Text("Cancelar") } }
        )
    }
}
