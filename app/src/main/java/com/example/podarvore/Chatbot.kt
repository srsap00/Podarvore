package com.example.podarvore

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.podarvore.ui.componentes.*

private val respostasPodArvore = listOf(
    listOf("denúncia", "denunciar", "como faço") to "Para registrar uma denúncia, toque em Nova denúncia, adicione uma foto, informe a localização, identifique o problema observado e escolha a área e o órgão responsável.",
    listOf("acompanhar", "status", "andamento") to "Abra Minhas denúncias e selecione o registro desejado. A tela de detalhes mostra o status e as atualizações disponíveis.",
    listOf("foto", "imagem") to "A foto ajuda a equipe responsável a compreender a situação. Você pode selecionar uma imagem da galeria ou tirar uma fotografia durante o registro.",
    listOf("elétrica", "fio", "fiação", "energia") to "Se houver galhos próximos à rede elétrica, mantenha distância e comunique a concessionária responsável. Não toque nos galhos nem tente fazer a poda.",
    listOf("prefeitura", "responsável", "órgão") to "A responsabilidade pode variar conforme o local e a situação. O aplicativo registra o órgão indicado para orientar o encaminhamento da denúncia.",
    listOf("poda", "precisa podar", "árvore alta") to "Altura ou copa grande não significam, sozinhas, que a árvore precise de poda. A necessidade deve ser avaliada por profissionais capacitados.",
    listOf("conta", "senha", "login", "acessar") to "Na tela de login, use seu e-mail e senha. Se esqueceu a senha, utilize a opção de recuperação de acesso."
)

private fun responderPodArvore(pergunta: String): String {
    val texto = pergunta.lowercase()
    return respostasPodArvore.firstOrNull { (termos, _) -> termos.any(texto::contains) }?.second
        ?: "Ainda não tenho uma resposta segura para essa pergunta. Consulte a equipe responsável pelo PodÁrvore ou utilize a área Sobre nós para conhecer os canais de contato disponíveis."
}

@Composable
fun ChatbotScreen(onVoltar: () -> Unit) {
    var pergunta by remember { mutableStateOf("") }
    val mensagens = remember { mutableStateListOf<Pair<String, Boolean>>() }
    Column(Modifier.fillMaxSize().background(FundoArvore)) {
        CabecalhoArvore("Assistente virtual", onVoltar)
        Text("Olá! Posso ajudar com dúvidas sobre denúncias, poda e acompanhamento.",
            color = CorTextoArvore, modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp))
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (mensagens.isEmpty()) item {
                Text("Experimente perguntar: Como faço uma denúncia? ou Como acompanho meu pedido?",
                    color = CorTextoArvore, modifier = Modifier.padding(8.dp))
            }
            items(mensagens) { (texto, usuario) ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = if (usuario) Arrangement.End else Arrangement.Start) {
                    Surface(
                        color = if (usuario) Color(0xFFDCE8C4) else Color.White,
                        shape = RoundedCornerShape(14.dp),
                        tonalElevation = 1.dp
                    ) {
                        Text(texto, color = CorTextoArvore, modifier = Modifier.widthIn(max = 300.dp).padding(12.dp))
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = pergunta, onValueChange = { pergunta = it }, modifier = Modifier.weight(1f),
                placeholder = { Text("Digite sua pergunta") }, shape = RoundedCornerShape(12.dp),
                maxLines = 3
            )
            IconButton(onClick = {
                val texto = pergunta.trim()
                if (texto.isNotEmpty()) {
                    mensagens.add(texto to true)
                    mensagens.add(responderPodArvore(texto) to false)
                    pergunta = ""
                }
            }, enabled = pergunta.isNotBlank()) {
                Icon(Icons.AutoMirrored.Filled.Send, "Enviar pergunta", tint = VerdeArvore)
            }
        }
    }
}
