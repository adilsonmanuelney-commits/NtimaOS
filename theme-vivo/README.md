# NtimaOS Theme — Vivo iTheme

Este diretório contém a fonte do tema Vivo NtimaOS, separada da aplicação Android NtimaOS.

## Alvo inicial

- Dispositivo de validação: vivo Y19 (PD1934F).
- Ambiente reportado: Funtouch OS 9.2 / Android 9.
- Build reportada: PD1934F_EX_G_9.99.99.
- Aplicação: iTheme com secções Local e Temas locais.

A build reportada não é suficiente para garantir compatibilidade binária com todos os pacotes .itz. O pacote final só será marcado como instalável depois de validado no iTheme deste dispositivo.

## Direcção visual

- Nome: NtimaOS.
- Assinatura: Inspira. Organiza. Conecta.
- Linguagem: neomorphism com superfícies claras, sombras suaves e relevo subtil.
- Paleta: azul profundo, azul-ciano, lilás e branco.
- Evitar: glassmorphism excessivo, gradientes genéricos e ícones sem consistência.
- O wallpaper deve reservar áreas de contraste para relógio, notificações e ícones.

## Estrutura de trabalho prevista

- `source/wallpaper/` — wallpapers originais em resolução adequada ao ecrã.
- `source/lockscreen/` — recursos visuais do ecrã de bloqueio, quando suportados pelo formato de origem.
- `source/icons/` — ícones PNG por identificador de pacote Android.
- `source/launcher/` — recursos visuais do launcher Vivo, quando presentes no tema de referência.
- `package/` — conteúdo preparado para empacotamento .itz.
- `validation/` — inventário, compatibilidade e resultados de testes no dispositivo.

## Regra de empacotamento

Um .itz é um arquivo ZIP com uma estrutura interna específica da família de temas Vivo/Funtouch OS. Não se deve inventar um `description.xml`, identificadores, ficheiros de autorização ou nomes de recursos. A estrutura e os metadados devem ser derivados de um tema de origem exportado pelo próprio iTheme ou de um pacote de referência cuja compatibilidade com o alvo esteja demonstrada.

## Próxima validação necessária

Usar um tema gratuito já instalado no iTheme como referência. Se o iTheme disponibilizar exportação/partilha do tema, guardar o ficheiro original sem o modificar e identificar a estrutura interna. Se não houver exportação, recolher um pacote .itz gratuito conhecido por funcionar nesta instalação.

Não instalar firmware, não desbloquear bootloader e não alterar ficheiros de sistema para aplicar este tema.

## Estado

- [x] Separação do tema Vivo em relação ao launcher Android.
- [x] Identificação do alvo inicial e da linguagem visual.
- [x] Referência técnica de estrutura .itz consultada.
- [ ] Estrutura interna validada contra um tema aceite pelo iTheme do dispositivo.
- [ ] Recursos gráficos originais NtimaOS.
- [ ] Empacotamento .itz.
- [ ] Teste de aplicação e reversão no vivo Y19.
