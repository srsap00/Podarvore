package com.example.podarvore

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.podarvore.ui.componentes.*

private val problemasArvore = listOf(
    "Galhos secos ou mortos" to "Galhos sem folhas, aparentemente mortos ou quebradiços podem cair.",
    "Galhos quebrados ou rachados" to "Quebras e rachaduras podem indicar risco de queda, especialmente após tempestades.",
    "Galhos próximos à rede elétrica" to "Situação que exige avaliação da concessionária. Mantenha distância e não tente intervir.",
    "Galhos obstruindo calçadas" to "Galhos baixos podem dificultar a passagem e a acessibilidade de pedestres.",
    "Galhos obstruindo ruas ou sinalizações" to "Podem atrapalhar a circulação de veículos ou esconder placas e semáforos.",
    "Galhos sobre construções" to "Galhos sobre telhados e imóveis podem exigir avaliação para evitar danos.",
    "Copa desequilibrada ou com crescimento irregular" to "A distribuição irregular pode justificar avaliação técnica, mas não significa necessariamente que a árvore precise de poda."
)

@Composable
fun SelecaoProblemasArvore(
    selecionados: Set<String>,
    aoAlterar: (Set<String>) -> Unit,
    outroProblema: String,
    aoAlterarOutro: (String) -> Unit
) {
    Text("Qual problema você identificou na árvore?", color = CorTextoArvore,
        fontSize = 19.sp, fontWeight = FontWeight.Bold)
    Text("Selecione uma ou mais situações observadas.", color = CorTextoArvore,
        fontSize = 13.sp, modifier = Modifier.padding(top = 5.dp, bottom = 12.dp))
    problemasArvore.forEach { (nome, explicacao) ->
        val marcado = nome in selecionados
        Card(
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                .clickable { aoAlterar(if (marcado) selecionados - nome else selecionados + nome) },
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = if (marcado) Color(0xFFEAF1D9) else Color.White),
            border = BorderStroke(if (marcado) 2.dp else 1.dp, if (marcado) VerdeArvore else Color(0xFFB8B8B8))
        ) {
            Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = marcado, onCheckedChange = {
                    aoAlterar(if (it) selecionados + nome else selecionados - nome)
                }, colors = CheckboxDefaults.colors(checkedColor = VerdeArvore))
                Column(Modifier.weight(1f)) {
                    Text(nome, fontWeight = FontWeight.Bold, color = CorTextoArvore, fontSize = 14.sp)
                    Text(explicacao, color = CorTextoArvore, fontSize = 12.sp, lineHeight = 16.sp)
                }
            }
        }
    }
    val outroMarcado = "Outro problema" in selecionados
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
            .clickable { aoAlterar(if (outroMarcado) selecionados - "Outro problema" else selecionados + "Outro problema") },
        colors = CardDefaults.cardColors(containerColor = if (outroMarcado) Color(0xFFEAF1D9) else Color.White),
        border = BorderStroke(1.dp, VerdeArvore)
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Checkbox(outroMarcado, onCheckedChange = {
                aoAlterar(if (it) selecionados + "Outro problema" else selecionados - "Outro problema")
            })
            Text("Outro problema", fontWeight = FontWeight.Bold, color = CorTextoArvore)
        }
    }
    if (outroMarcado) {
        CampoArvore(outroProblema, aoAlterarOutro, "Descreva o outro problema", linhaUnica = false, minLinhas = 3)
    }
    Card(
        modifier = Modifier.fillMaxWidth().padding(top = 14.dp, bottom = 10.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF0F3E8))
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Info, null, tint = VerdeArvore)
                Spacer(Modifier.width(7.dp))
                Text("Como identificar uma árvore que pode precisar de poda?", fontWeight = FontWeight.Bold, color = CorTextoArvore)
            }
            Spacer(Modifier.height(7.dp))
            Text(
                "Galhos secos, quebrados, próximos à rede elétrica ou que prejudiquem a circulação podem indicar a necessidade de avaliação. Uma árvore muito alta, uma copa grande ou densa, a perda sazonal de folhas ou raízes aparentes não significam, por si só, que ela precise de poda.",
                color = CorTextoArvore, fontSize = 12.sp, lineHeight = 17.sp
            )
            Spacer(Modifier.height(7.dp))
            Text(
                "A poda deve ter justificativa relacionada à segurança, à saúde da árvore ou à desobstrução de espaços públicos. A identificação feita pelo cidadão orienta a denúncia; a necessidade e o procedimento adequado devem ser avaliados por profissionais capacitados.",
                color = CorTextoArvore, fontSize = 12.sp, lineHeight = 17.sp
            )
            Text(
                "Atenção: se houver fios elétricos próximos, mantenha distância e comunique a concessionária. Nunca tente tocar nos galhos ou realizar a poda.",
                color = Color(0xFF8A3B18), fontWeight = FontWeight.Bold, fontSize = 12.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}
