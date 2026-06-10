# ⚽ Placar de Futebol de Botão Premium - Memória do Projeto

Este arquivo serve como **memória principal** para retomada dos trabalhos por outra Inteligência Artificial ou desenvolvedor.

---

## 📌 Status Atual do Projeto (Junho/2026 - Versão 1.0)
O aplicativo foi inicializado do zero de forma nativa para Android usando a stack moderna **Jetpack Compose (Material 3)**. Todas as telas e regras de negócio essenciais foram implementadas, validadas e o APK foi gerado com sucesso.

### 📱 Estrutura e Telas Implementadas:
1.  **`MainScreen.kt` (Menu Principal):**
    *   Visual "Stadium Dark" premium.
    *   Acesso para: Partida Rápida, Torneios, Editor de Times e Histórico/Estatísticas.
2.  **`SetupScreen.kt` (Configuração):**
    *   Seleção de times da Casa/Visitante.
    *   Ajuste da duração da partida (slider).
    *   Toggles para: Dividir em 2 tempos, limite de gols (mercy rule), tempo de posse de bola (Shot Clock), efeitos sonoros e controle hands-free por voz.
3.  **`GameScreen.kt` (Scoreboard e Partida):**
    *   Placar interativo com botões gigantes e comemoração de Gol animada em tela cheia com a cor do time correspondente.
    *   Cronômetro principal com efeito visual (pulsante/vermelho) no último minuto.
    *   Controles integrados de: Inverter lados (troca times de lado na tela para bater com a mesa física), Pausar, Retomar, Fim de 1º Tempo com intervalo e Salvamento automático.
    *   **Controle por Voz Nocivo (Nativo):** Utiliza `SpeechRecognizer` para registrar gols e pausar/retomar o cronômetro sem usar as mãos.
    *   **Shot Clock & Toques:** Contador de toques regressivo e tempo limite de jogada com avisos de estouro de tempo.
    *   **Decisão por Pênaltis:** Interface dedicada para marcar acertos (🟢) e erros (🔴) em cobranças alternadas caso o jogo termine empatado.
4.  **`TeamEditorScreen.kt` (Editor de Times):**
    *   Permite a criação de novos times com nomes customizados, símbolos/emojis e escolha de cores primárias/secundárias (Color Picker).
    *   Lista todos os times padrão e customizados com a opção de excluir os criados.
5.  **`TournamentScreen.kt` (Chaveamento):**
    *   Gerador automático de chaves mata-mata para 4 ou 8 times.
    *   Avanço automático dos vencedores e exibição do campeão final.
6.  **`StatsScreen.kt` (Histórico e Métricas):**
    *   Histórico detalhado das partidas jogadas (placar, data, duração e se foi decidido nos pênaltis).
    *   Gráficos e contadores (média de gols, total de jogos) e ranking dos top 5 times vitoriosos.

---

## 🛠️ Arquitetura e Stack Técnica
*   **Linguagem:** Kotlin
*   **UI Framework:** Jetpack Compose (Material 3)
*   **Navegação:** `androidx.navigation3`
*   **Persistência:** `AppRepository.kt` usando `SharedPreferences` e `kotlinx.serialization` (JSON string) para salvar o histórico, torneios e times personalizados sem a sobrecarga do Room.
*   **Áudio Nocivo (Synthesized Sound):** `SoundEffectsManager.kt` gera apitos e comemorações usando a API `AudioTrack` sintetizando ondas senoidais puras e modulações de amplitude de 35Hz em tempo real (100% offline, livre de assets de áudio locais).

---

## 🚀 Como Executar e Compilar o Projeto
Para compilar o aplicativo usando a CLI do Android ou Terminal:
1.  **Limpar e Compilar:**
    ```bash
    ./gradlew clean compileDebugKotlin
    ```
2.  **Gerar APK de Teste:**
    ```bash
    ./gradlew assembleDebug
    ```
    *O APK resultante será gerado em: `app/build/outputs/apk/debug/app-debug.apk`*

---

## 📋 Próximos Passos Recomendados
1.  **Customização do Tempo de Intervalo:** Adicionar na tela de configuração o ajuste de tempo do intervalo entre os dois tempos.
2.  **Súmula Gráfica:** Finalizar a exportação visual de "Card de Súmula" como imagem (.png) para compartilhamento direto no WhatsApp.
3.  **Melhoria do Controle por Voz:** Aprimorar o dicionário fonético de comandos de voz para capturar mais sinônimos regionais de "Gol" e "Para".
