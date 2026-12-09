# PodÁrvore — implementação do TCC (versão Spark)

Este projeto mantém o pacote original `com.example.podarvore`, as imagens/fontes de `res` e as telas Android nativas em Kotlin + Jetpack Compose. Nenhuma denúncia de demonstração é criada pelo aplicativo.

## Telas e fluxos implementados

1. **Login**: e-mail/senha, validação, recuperação de senha, Google/Facebook (dependem de configuração externa), acesso ao cadastro.
2. **Cadastro**: nome, e-mail, senha, localização opcional; Firebase Auth + coleção `usuarios`, `criadoEm`, `ultimoLogin` e verificação por e-mail (envio não obrigatório para entrar).
3. **Home**: boas-vindas, três botões em `LazyRow`, duas denúncias recentes reais, botão de nova denúncia, acesso aos detalhes.
4. **Histórico**: todas as denúncias do usuário, ordenadas por data, status, local, data e identificador; estado vazio verdadeiro.
5. **Detalhes**: leitura da denúncia selecionada via ID, foto, local, descrição, data, área, órgão, status, resolução/andamento; abre aplicativo de mapas.
6. **Nova denúncia**: três páginas independentes na interface com dados preservados no fluxo; foto por galeria/câmera, localização atual ou manual, área, órgão, compressão e gravação da foto e dos metadados no Firestore, em lote atômico.
7. **Informações do usuário**: nome, e-mail, localização, data de criação, edição, recuperação de senha, logout.
8. **Sobre nós**: mantém tela original e inclui botão Voltar funcional.

## Estrutura Firestore

`usuarios/{uid}`:
- `nome`: String
- `email`: String
- `localizacao`: String
- `criadoEm`: Timestamp (novos cadastros)
- `ultimoLogin`: Timestamp
- `role`: String, **opcional**, somente atribuído manualmente por administrador confiável

`denuncias/{documentId}`:
- `usuarioId`: uid do Firebase Auth
- `numero`: identificador legível, derivado do ID único
- `descricao`: String
- `localizacao`: endereço digitado ou coordenadas
- `latitude`, `longitude`: Double opcionais (quando GPS usado)
- `area`: `Urbana` ou `Rural`
- `orgaoResponsavel`: `Prefeitura`, `Companhia elétrica` ou `Departamento de trânsito`
- `temFoto`: Boolean, indica existência da fotografia no Firestore
- `status`: começa com `Pendente`
- `criadaEm`, `atualizadaEm`: Timestamp do servidor
- `resolucao`, `andamento`: opcionais, preenchidos por administração, caso existam

`fotos_denuncias/{documentId}` (mesmo ID da denúncia):
- `usuarioId`: uid do Firebase Auth
- `dados`: Bytes/Blob JPEG (até 307.200 bytes = 300 KiB)
- `tipo`: `image/jpeg`
- `criadaEm`: Timestamp do servidor

A foto é redimensionada para no máximo 1280 px no lado maior e comprimida fora da thread de interface. Se necessário, reduz-se a resolução e qualidade até caber no limite. Não são gravadas URLs públicas, Base64 ou metadados EXIF originais. A denúncia e a foto são gravadas em um único batch. As fotos são lidas separadamente apenas na Home (até duas) e nos detalhes; o Histórico não carrega os Blobs.

O app usa listeners em tempo real do Firestore. Para evitar necessidade de índice composto adicional, carrega apenas denúncias do UID autenticado e ordena por data no cliente. Para muitos milhares de registros, pode ser útil um índice e paginação futuramente.

## Configuração externa obrigatória antes de testar

1. No **Firebase Console** do projeto vinculado ao `app/google-services.json`, ative **Authentication > E-mail/senha**, **Cloud Firestore** (Standard, banco padrão). Mantenha o plano Spark. Não é necessário ativar Storage ou cadastrar cartão de crédito.
2. **Implante as regras** fornecidas em `firestore.rules`: Firebase Console > Firestore Database > Regras > publicar. Se usar Firebase CLI, execute `firebase deploy --only firestore:rules --project SEU_PROJECT_ID` na pasta do projeto. Revise regras existentes antes de substituir.
   - Recomendado: em Firestore > Índices > Campo único, adicione uma isenção de indexação para o campo `dados` do grupo `fotos_denuncias` (desabilite todos os índices desse campo). `firestore.indexes.json` é uma configuração de referência para CLI; mescle com índices existentes antes de implantá-la para não removê-los. Não é necessário criar as coleções manualmente.
3. **Google Login:** ative o provedor Google no Authentication. Adicione ao app no Firebase as impressões digitais SHA-1/SHA-256 das chaves de assinatura utilizadas e **baixe novamente `google-services.json`**. O arquivo original não possui `oauth_client`, portanto não fornece `default_web_client_id`; até atualizar, o app mostrará uma instrução clara ao tocar no botão Google.
4. **Facebook Login:** crie um app no Meta for Developers, habilite Facebook Login e vincule o provedor no Firebase Authentication. Preencha `facebook_app_id` e `facebook_client_token` em `app/src/main/res/values/strings.xml` e configure chave hash e URI de redirecionamento OAuth exigidos pela Meta/Firebase. Antes disso o botão mostra uma mensagem de configuração pendente.
5. Acessos de administração a status e resoluções **não** foram colocados no aplicativo do usuário: o arquivo de regras permite atualização dessas informações por contas com `usuarios/{uid}.role = 'admin'`, concedido somente por um administrador de confiança via Console/Admin SDK. A própria pessoa usuária não pode se promover a admin.
6. A visualização de localização abre um aplicativo de mapas instalado ou o navegador, e não exige uma chave da Google Maps API.

## Como executar / validar

1. Abra `Podarvore-main` no Android Studio, sincronize o Gradle, selecione um emulador/dispositivo com Android API 24+ e conectividade.
2. Crie uma conta com e-mail/senha, confirme que o documento `usuarios/{uid}` aparece.
3. Entre, abra o perfil, edite nome/localização e confira se os dados são atualizados no Firestore.
4. Confira o estado vazio na Home e no Histórico sem registros.
5. Crie uma denúncia com foto, localização e descrição. Avance para área, selecione o órgão, envie. Confira os documentos de mesmo ID em `fotos_denuncias` e `denuncias`, com `usuarioId` correto e o campo `dados` do tipo bytes.
6. Abra a denúncia pela Home e Histórico, verifique data, foto, status e dados persistidos.
7. Saia e entre com outra conta: confirme que a segunda conta **não** pode listar ou abrir denúncias da primeira.
8. Teste recuperar senha. Depois de configurar OAuth, teste Google e Facebook em dispositivo.
9. Opcional: atualize a denúncia via conta admin, definindo `status`, `resolucao`, `andamento` e `atualizadaEm`; os listeners devem atualizar a tela.

## Segurança e limitações

- Nunca deixe o banco de produção em modo de teste. As regras de acesso por UID precisam ser aplicadas antes de publicar.
- O Spark permite 1 GiB de armazenamento, 50 mil leituras e 20 mil gravações por dia no banco elegível (consulte https://firebase.google.com/docs/firestore/quotas). Cada envio grava dois documentos, e as regras com leituras auxiliares também podem consumir cota. Ao exceder limites gratuitos, operações podem falhar; não há migração automática para Blaze. Firestore não é um serviço de arquivos; esta solução é para o volume limitado do TCC.
- As regras limitam o tamanho do Blob, exigem o mesmo usuário nos dois registros e impedem alterações por usuários comuns. A validação de conteúdo JPEG real é feita no aplicativo; regras do Firestore não decodificam imagens.
- Denúncias antigas permanecem no histórico. Fotos que já estavam no Storage não são migradas nem consultadas automaticamente; nesses casos a interface mostra o ícone de árvore. Se houver arquivos antigos acessíveis, a migração precisará ser feita separadamente.
- Ao excluir uma denúncia com foto via cliente administrador, exclua os dois documentos em um lote. Via Console/Admin SDK, as regras não são aplicadas, portanto a limpeza de ambos é responsabilidade do administrador.
- Novas denúncias criam status `Pendente`, mas não há integração de envio automático para prefeituras/concessionárias: a seleção registra **a indicação do órgão** no banco, não envia uma solicitação externa a ele.
- A disponibilidade de `Google`/`Facebook` depende de cadastro OAuth, segredos e impressão digital no console, não pode ser concluída usando apenas o ZIP.
- **Build de APK não pôde ser concluído neste ambiente:** `./gradlew :app:assembleDebug --offline` tentou baixar o Gradle 9.4.1 e foi interrompido por `UnknownHostException: services.gradle.org`. As regras também não foram publicadas nem executadas no emulador Firebase. É necessária sincronização e build no Android Studio para comprovar a compilação e testes reais com o projeto Firebase.

## Arquivos alterados / adicionados

- Modificados: `app/build.gradle.kts`, `app/src/main/AndroidManifest.xml`, `app/src/main/res/values/strings.xml`, `app/src/main/java/com/example/podarvore/{cadastrar.kt,login.kt,Status_denuncia.kt,sobre_nos.kt}`, `app/src/main/java/com/example/podarvore/navigation/{Rotas.kt,AppNavigation.kt}`, `app/src/main/java/com/example/podarvore/ui/theme/Minhas_denuncias.kt`.
- Adicionados: `app/src/main/java/com/example/podarvore/{Home.kt,InformacoesUsuario.kt,NovaDenuncia.kt}`, `app/src/main/java/com/example/podarvore/{data/Denuncia.kt,ui/componentes/PodarvoreUi.kt}`, `app/src/main/res/xml/file_paths.xml`, `firestore.rules`, `firebase.json`, `README_IMPLEMENTACAO.md`.


## Alterações nesta versão Spark

- `app/build.gradle.kts`: remove dependência do Storage e plugin/runtime de Kotlin Serialization.
- `navigation/Rotas.kt` e `navigation/AppNavigation.kt`: rotas de texto com argumento `id`, mantendo o Navigation Compose; elimina a solicitação do plugin que falhou anteriormente.
- `data/Denuncia.kt`: gravação em lote, leitura protegida de fotos e correção do mapeamento de documentos da lista.
- `data/FotoComprimida.kt`: nova rotina de compressão, limite de bytes e orientação da imagem.
- `ui/componentes/FotoDenuncia.kt`, `Home.kt`, `Status_denuncia.kt`: carregamento de foto binária, indicador de progresso e alternativa visual em caso de falha.
- `NovaDenuncia.kt`, `login.kt`, `cadastrar.kt`: imports de `rememberSaveable` ausentes na versão anterior; validação dos comprimentos de texto em Nova denúncia.
- `firestore.rules`, `firestore.indexes.json`, `firebase.json`: regras e configuração apenas Firestore; removido `storage.rules`.
- Mantido `google-services.json`, identidade visual, configuração OAuth e demais versões do Gradle do projeto anterior. A remoção do plugin resolve a solicitação específica relatada, não comprova que todos os demais artefatos serão resolvidos.

### Testes adicionais recomendados

1. Envie imagem grande de câmera e galeria, inclusive retrato. Confirme orientação e limite de 307.200 bytes.
2. Simule foto inválida ou sem permissão: deve aparecer erro sem criar registro incompleto.
3. Confirme que outra conta não consegue ler `fotos_denuncias/{id}` nem a denúncia, mesmo conhecendo o ID.
4. Verifique foto da Home e detalhes após fechar e reabrir o app. Teste também uma denúncia antiga sem `temFoto`.
5. No plano Spark, confira a aba Uso no Firestore durante os testes.


---

## Atualização de funcionalidades — dezembro de 2026

Esta branch acrescenta uma camada de funcionalidades ao projeto anterior, preservando o pacote e as telas existentes.

### Novas telas e fluxos

- **Identificação de problemas na árvore:** etapa adicionada ao fluxo de nova denúncia. Permite múltipla seleção entre galhos secos/mortos, quebrados/rachados, próximos à rede elétrica, obstrução de calçadas, ruas/sinalizações, galhos sobre construções, copa irregular e outro problema. A opção "Outro problema" exige descrição. Os dados são persistidos nos campos `problemasIdentificados` e `outroProblema`.
- **Orientação educativa:** explica sinais que podem justificar avaliação e deixa claro que altura, copa densa, queda sazonal de folhas e raízes aparentes não determinam, isoladamente, necessidade de poda. Há alerta para manter distância da rede elétrica.
- **Detalhes da denúncia:** passa a exibir os problemas informados pelo cidadão.
- **Chatbot:** assistente local baseado em perguntas frequentes sobre uso do app, denúncias, status, fotografias, poda e rede elétrica. Não usa IA generativa nem envia mensagens para serviço externo; perguntas não reconhecidas recebem orientação para buscar os canais oficiais.
- **Notificações:** tela ligada ao ícone da Home, observa a coleção `notificacoes` e permite marcar avisos como lidos. O painel administrativo cria uma notificação quando atualiza o status de uma denúncia.
- **Painel administrativo:** acessível a perfis com `usuarios/{uid}.role = "admin"`. Lista denúncias, permite alterar status e registrar andamento. O papel não pode ser atribuído pelo próprio usuário no app.
- **Home:** o atalho superior esquerdo abre o chatbot; o sino abre notificações. O acesso a Informações do usuário permanece nos atalhos horizontais.
- **Safe area:** o NavHost usa `safeDrawingPadding()` para respeitar as áreas do sistema. A imagem de capa usa `ContentScale.Crop`, preservando a proporção sem deformar.
- **Histórico:** mantém espaçamento vertical de 15 dp entre cartões e o estado vazio existente.

### Arquivos novos

- `app/src/main/java/com/example/podarvore/ProblemasArvore.kt`
- `app/src/main/java/com/example/podarvore/Chatbot.kt`
- `app/src/main/java/com/example/podarvore/Notificacoes.kt`
- `app/src/main/java/com/example/podarvore/Administracao.kt`

### Arquivos modificados

- `Home.kt`, `NovaDenuncia.kt`, `Status_denuncia.kt`, `InformacoesUsuario.kt`
- `data/Denuncia.kt`
- `navigation/AppNavigation.kt`, `navigation/Rotas.kt`
- `firestore.rules`
- `app/src/main/res/values/strings.xml`

### Configurações ainda necessárias

1. Publique as novas regras de `firestore.rules` no projeto Firebase vinculado ao app. As regras passam a exigir os campos `problemasIdentificados` e `outroProblema` ao criar novas denúncias.
2. Crie o primeiro administrador manualmente por procedimento confiável no Firebase Console ou Admin SDK, definindo `role: "admin"` em `usuarios/{uid}`. Não conceda esse papel pelo cliente Android.
3. Para notificações, a coleção `notificacoes` deve ser escrita por administradores através do painel ou por backend confiável. O app não cria notificações de sistema automaticamente.
4. O chatbot desta versão é uma base de respostas cadastradas. Integração com IA externa exigiria backend, controle de chaves e política de privacidade.
5. Os modelos de e-mail do Firebase Authentication precisam ser personalizados no Firebase Console, em Authentication > Templates. Essa configuração é externa ao código Android.
6. Google Login depende de provedor ativado, SHA-1/SHA-256 cadastradas e `google-services.json` atualizado. Facebook Login depende de App ID, Client Token, hash de chave e URI OAuth configurados no Meta/Firebase.

### Validação

As alterações foram gravadas nesta branch, mas **não foi possível executar Gradle, emulador ou testes integrados do Firebase neste ambiente**. Antes de considerar a versão pronta para entrega, abra a branch no Android Studio, sincronize o Gradle, compile e execute os fluxos de cadastro/login, denúncia, notificações e painel administrativo. Não substitua as regras do projeto publicado sem revisar e testar as permissões no Firebase Emulator Suite ou em projeto de homologação.
