package com.example.podarvore.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.podarvore.DetalhesDenunciaScreen
import com.example.podarvore.InformacoesUsuarioScreen
import com.example.podarvore.ChatbotScreen
import com.example.podarvore.NotificacoesScreen
import com.example.podarvore.AdministracaoScreen
import com.example.podarvore.ChatbotScreen
import com.example.podarvore.NotificacoesScreen
import com.example.podarvore.AdministracaoScreen
import com.example.podarvore.NovaDenunciaScreen
import com.example.podarvore.SobreNosScreen
import com.example.podarvore.TelaDeCadastro
import com.example.podarvore.TelaDeLogin
import com.example.podarvore.TelaHome
import com.example.podarvore.ui.theme.Historico_denuncias
import com.google.firebase.auth.FirebaseAuth

@Composable
fun AppNavigation() {
    val nav = rememberNavController()
    val logado = FirebaseAuth.getInstance().currentUser != null

    fun paraHome() {
        nav.navigate(HomeRoute) {
            popUpTo(nav.graph.id) { inclusive = true }
            launchSingleTop = true
        }
    }
    fun paraLogin() {
        nav.navigate(LoginRoute) {
            popUpTo(nav.graph.id) { inclusive = true }
            launchSingleTop = true
        }
    }
    fun voltar() { if (!nav.popBackStack()) paraHome() }

    NavHost(navController = nav, modifier = Modifier.safeDrawingPadding(), startDestination = if (logado) HomeRoute else LoginRoute) {
        composable(LoginRoute) {
            TelaDeLogin(onIrParaCadastro = { nav.navigate(CadastroRoute) }, onLoginSucesso = { paraHome() })
        }
        composable(CadastroRoute) {
            TelaDeCadastro(onIrParaLogin = { voltar() }, onCadastroSucesso = { paraHome() })
        }
        composable(HomeRoute) {
            TelaHome(
                onIrParaDenuncias = { nav.navigate(HistoricosDenunciasRoute) },
                onIrParaSobre = { nav.navigate(SobreRoute) },
                onIrParaChatbot = { nav.navigate(ChatbotRoute) },
                onIrParaPerfil = { nav.navigate(UsuarioRoute) },
                onIrParaNotificacoes = { nav.navigate(NotificacoesRoute) },
                onNovaDenuncia = { nav.navigate(NovaDenunciaRoute) },
                onDetalhes = { nav.navigate(DetalhesDenunciaRoute(it)) }
            )
        }
        composable(HistoricosDenunciasRoute) {
            Historico_denuncias(onIrParaHome = { voltar() }, onDetalhes = { nav.navigate(DetalhesDenunciaRoute(it)) })
        }
        composable(SobreRoute) { SobreNosScreen(onBack = { voltar() }) }
        composable(UsuarioRoute) {
            InformacoesUsuarioScreen(onVoltar = { voltar() }, onLogout = { paraLogin() }, onAdministracao = { nav.navigate(AdminRoute) })
        }
        composable(ChatbotRoute) { ChatbotScreen(onVoltar = { voltar() }) }
        composable(NotificacoesRoute) { NotificacoesScreen(onVoltar = { voltar() }) }
        composable(AdminRoute) { AdministracaoScreen(onVoltar = { voltar() }) }
        composable(NovaDenunciaRoute) {
            NovaDenunciaScreen(
                onVoltar = { voltar() },
                onConcluida = { id ->
                    nav.navigate(DetalhesDenunciaRoute(id)) {
                        popUpTo(NovaDenunciaRoute) { inclusive = true }
                    }
                }
            )
        }
        composable(DetalhesRoute, arguments = listOf(navArgument("id") { type = NavType.StringType })) { entrada ->
            val id = requireNotNull(entrada.arguments?.getString("id"))
            DetalhesDenunciaScreen(denunciaId = id, onBack = { voltar() })
        }
    }
}
