# APP Restaurante

Aplicativo Android para gestão de restaurante e bar, desenvolvido em Kotlin nativo.

## Funcionalidades

- **Dashboard** — visão geral com mesas livres/ocupadas, pedidos ativos e faturamento do dia
- **Mesas** — abertura, reserva e encerramento de mesas com suporte a cover e seleção de garçom
- **PDV** — ponto de venda com catálogo de produtos por categoria e carrinho de compras
- **Cardápio** — cadastro e edição de produtos organizados por categorias
- **Caixa** — fechamento de pedidos, navegação por data e emissão/compartilhamento de cupom
- **Configurações** — identidade do estabelecimento, temas visuais, mesas, garçons e padrões

## Requisitos

- Android 8.0 (API 26) ou superior
- Armazenamento interno para logo do estabelecimento

## Instalação

1. Acesse a pasta `android/restaurante apk/`
2. Baixe o arquivo `restaurante.apk`
3. No celular, habilite **Instalar apps de fontes desconhecidas** em Configurações → Segurança
4. Abra o arquivo APK e conclua a instalação

## Tecnologias

| Item | Detalhe |
|------|---------|
| Linguagem | Kotlin |
| Banco de dados | SQLite (SQLiteOpenHelper) |
| Arquitetura | MVVM — ViewModel + LiveData |
| UI | Material Design 3, ViewBinding |
| Navegação | Navigation Component + BottomNavigationView |

## Desenvolvido por

**WebSistemas BR** — Sistemas e Aplicativos  
🌐 [websistemasbr.com.br](https://www.websistemasbr.com.br)  
📱 (35) 99903-7763