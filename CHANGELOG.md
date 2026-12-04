# Changelog

Todas as mudanças notáveis deste projeto serão documentadas neste arquivo.

O formato é baseado em [Keep a Changelog](https://keepachangelog.com/pt-BR/1.1.0/),
e este projeto adere ao [Versionamento Semântico](https://semver.org/lang/pt-BR/).


## [2.0.0] - 2026-12-03

### modificado
- atualiza pacotes para refletir a mudança de nome do projeto (2lopes -> gelatostock)

## [1.2.1] - 2026-12-03

### Corrigido
-  corrige bug de o aplicativo fechar ao instalar atualizações através da checagem automática.

## [1.2.0] - 2026-12-03

### Adicionado
- Logo oficial do GelatoStock no cabeçalho de todas as telas com variantes adaptadas para os temas claro e escuro (`ic_gelatostock_logo_light` e `ic_gelatostock_logo_dark`).
- Tema escuro completo com opção de seleção nas Configurações (`Claro` como padrão, `Escuro` e `Seguir sistema`), incluindo ajuste dinâmico de contraste das barras do sistema e tema de janela noturno (`values-night`).
- Opção de acessibilidade para tamanho da fonte nas Configurações (`Pequeno`, `Padrão`, `Grande`, `Muito grande` e `Máximo`), com prévia ao vivo e persistência local.
- Arquivo `CHANGELOG.md` inicial estruturado a partir do histórico Git local e remoto.

### Alterado
- Na tela de Vendas, a mensagem de carrinho vazio agora é exibida apenas quando há sabores ativos com estoque disponível para adicionar; caso contrário, apenas a mensagem central de nenhum sabor ativo é mostrada.

### Corrigido
- Corrigida a sobreposição da barra de navegação do sistema sobre a barra de navegação do aplicativo ao restaurar os `WindowInsets` corretos em `AppNavigation` e remover insets duplicados no `Scaffold` interno de `FlavorsScreen`.
- Recolhimento automático da barra de navegação do sistema ao abrir o aplicativo e ao retomar foco, utilizando modo imersivo transitório por gesto.

## [1.1.0] - 2026-11-24

### Adicionado
- Sistema de verificação, download e instalação de atualizações disponíveis via GitHub Releases (`UpdateChecker`, `FileProvider` e permissão `INTERNET`).
- Cards visuais de resumo e cabeçalho nas telas de Sabores, Produção, Estoque, Vendas, Histórico, Backup e Configurações (`3479718`, `10163ba`).
- Menu de navegação inferior com gaveta modal `Mais opções` para acesso às telas secundárias.

### Alterado
- Redesign visual com Material 3, nova paleta de cores artesanal e tipografia atualizada (`Color.kt`, `Theme.kt`, `Type.kt`).
- Atualização da versão do aplicativo para `1.1.0` (`versionCode = 3`).

## [1.0.0] - 2026-10-30

### Adicionado
- Lançamento público inicial do GelatoStock sob licença `GPL-3.0-only` e documentação de avisos de terceiros (`THIRD_PARTY_NOTICES.md`).
- Cadastro e gerenciamento de sabores (preço padrão opcional e ativação/inativação).
- Registro de produção e vendas com proteção contra estoque negativo e cálculo financeiro seguro.
- Consulta de estoque em tempo real e histórico completo com paginação, filtros e detalhamento.
- Correções de estoque (perdas, ajustes por contagem e estornos de venda e produção).
- Alerta configurável de estoque baixo persistido em Room (schema versão 6).
- Exportação e restauração de backup em JSON (compatível com formatos 1 e 2) com validação transacional de integridade.
- Suíte de testes unitários e instrumentados para regras de domínio, migrações de banco, repositórios e interface Compose.

[não lançado]: https://github.com/MrSkillFull/gelato-stock/compare/v1.0.0...HEAD
[2.0.0]: https://github.com/MrSkillFull/gelato-stock/compare/v1.2.1...v2.0.0
[1.2.1]: https://github.com/MrSkillFull/gelato-stock/compare/v1.2.0...v1.2.1
[1.2.0]: https://github.com/MrSkillFull/gelato-stock/compare/v1.1.0...v1.2.0
[1.1.0]: https://github.com/MrSkillFull/gelato-stock/compare/v1.0.0...v1.1.0
[1.0.0]: https://github.com/MrSkillFull/gelato-stock/releases/tag/v1.0.0