# Glass Notes 2.0 — Android

Aplicativo Android mobile com interface Liquid Glass, anotações locais, notas fixadas, pesquisa, exportação JSON e assistente IA via Google Gemini.

## Gerar o APK automaticamente pelo GitHub
1. Crie um repositório no GitHub e envie todos os arquivos desta pasta (não apenas o ZIP).
2. Abra a aba **Actions** do repositório.
3. Se aparecer, habilite workflows; depois execute **Build APK** em **Run workflow**. Um push na branch `main` também dispara a compilação.
4. Abra a execução concluída e baixe o artefato **Glass-Notes-2.0-APK**.
5. Extraia o ZIP do artefato e instale `app-debug.apk` no Android. O aparelho pode pedir autorização para instalar apps dessa origem.

## Ativar a IA
Dentro do app: Ajustes → cole sua chave Gemini → Salvar chave. Cada usuário deve usar sua própria chave. Gere uma chave no Google AI Studio. O uso depende das cotas e condições da conta Google. A chave é guardada localmente no aparelho; não compartilhe o APK com uma chave embutida (nenhuma chave está embutida neste projeto).

## Dados
As notas ficam no armazenamento local do app. Use **Exportar notas (.json)** para fazer backup. Desinstalar ou limpar os dados pode apagar as notas.

## Requisitos do build
GitHub Actions usa JDK 17, Gradle 8.9 e Android Gradle Plugin 8.7.3. `minSdk 23` (Android 6.0 ou superior).
