# E18 OS Aero Launcher

Launcher Android independente com interface inspirada no Windows 7 clássico, menu Iniciar, barra inferior e orientação horizontal.

## Requisitos
- Android 6.0 (API 23) ou superior.
- Tela recomendada: 320 x 240 em paisagem.
- Projeto nativo Kotlin / Android.

## Como gerar o APK
1. Abra esta pasta no Android Studio (versão recente).
2. Aguarde a sincronização do Gradle e a instalação dos componentes Android solicitados.
3. Acesse **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
4. O APK será criado em `app/build/outputs/apk/debug/app-debug.apk`.
5. Instale no aparelho e escolha **E18 OS Aero** como aplicativo de início padrão.

## Observações
- O projeto declara-se como aplicativo HOME; ao pressionar Home, o Android poderá perguntar qual launcher usar.
- O menu Iniciar lista os aplicativos instalados e abre o aplicativo selecionado.
- A interface desenha em uma área lógica 320 x 240 e escala para a tela disponível.
- Este projeto não substitui o Android, não desbloqueia bootloader e não altera firmware.
- A opção “Desligar*” é apenas visual nesta versão; desligamento real é controlado pelo Android.
