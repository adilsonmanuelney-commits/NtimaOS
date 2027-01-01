# NtimaOS

### Inspira. Organiza. Conecta.

NtimaOS é um launcher Android leve, com identidade visual própria e interface inspirada em neomorphism. A primeira versão é direccionada ao vivo Y19 e a dispositivos com Android 9 ou superior.

## Funcionalidades da primeira versão

- Actividade seleccionável como ecrã inicial (launcher HOME).
- Relógio e data no ecrã principal.
- Atalho para abrir a lista de aplicações.
- Roda visual de aplicações com ícones seleccionáveis.
- Atalhos para Wi-Fi, som e Definições do Android.
- Interface em tons de azul, lilás e branco.
- Compilação automática do APK de debug através do GitHub Actions.

## Compatibilidade

- Android 9 (API 28) ou superior.
- Java 17, Android Gradle Plugin 8.7.3 e Gradle 8.9.
- Sem bibliotecas externas na primeira versão, para manter o projecto leve.

## Limitações conhecidas

NtimaOS é uma aplicação launcher, não um sistema operativo. O Android continua a controlar o bloqueio seguro, a autenticação biométrica e a barra de estado fora da actividade do launcher. O bloqueio de ecrã personalizado será tratado numa fase posterior, respeitando as APIs e permissões do Android.

## Compilação

Abre o separador Actions no GitHub e executa o workflow Build NtimaOS APK, ou aguarda a execução automática após uma alteração na branch main.

O artefacto gerado chama-se NtimaOS-debug e contém o ficheiro app-debug.apk.

## Estrutura

- app/src/main/ — aplicação Android.
- .github/workflows/android.yml — compilação automática.
- settings.gradle e build.gradle — configuração Gradle.

## Versão

0.1.0 — Primeiro protótipo funcional.