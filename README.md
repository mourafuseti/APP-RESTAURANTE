# APP Restaurante

Aplicativo Android nativo para gestão completa de restaurante e bar — mesas, pedidos, cardápio, caixa e configurações, tudo em um único app.

---

## Funcionalidades

### Dashboard
- Visão geral em tempo real: mesas livres/ocupadas, pedidos ativos e faturamento do dia
- Exibe logo, nome, slogan, telefone e endereço do estabelecimento

### Mesas
- Grade visual de mesas com status por cor (livre, ocupada, reservada, conta pedida)
- Abertura de mesa com seleção de garçom e cobrança de cover
- Reserva e liberação de mesas

### PDV — Ponto de Venda
- Catálogo de produtos com filtro por categoria (via BottomSheet)
- Carrinho com ajuste de quantidade, subtotal por item e total
- Finalização de pedido diretamente da tela

### Cardápio
- Cadastro de categorias e produtos com nome, descrição, preço e disponibilidade
- Filtro por categoria via chips
- Edição e exclusão de itens

### Caixa
- Listagem de pedidos fechados do dia com valor total
- Navegação por data (dia anterior, próximo, calendário)
- Emissão e compartilhamento de cupom fiscal simplificado

### Configurações
- **Identidade**: logo, nome do estabelecimento, slogan, telefone e endereço
- **Temas**: 6 temas de cores (Azul, Verde, Vermelho, Roxo, Laranja, Escuro)
- **Mesas**: adicionar individualmente ou gerar em lote (ex: mesa 1 a 20)
- **Garçons**: cadastrar lista para seleção rápida ao abrir mesa
- **Padrões**: valor de cover padrão, garçom padrão, impressão automática

---

## Download do APK

O arquivo de instalação está disponível em:

```
android/restaurante apk/restaurante.apk
```

### Como instalar

1. Transfira o arquivo `restaurante.apk` para o celular
2. Acesse **Configurações → Segurança → Instalar apps desconhecidos** e habilite para o gerenciador de arquivos
3. Abra o arquivo APK e siga as instruções de instalação

**Requisito mínimo:** Android 8.0 (API 26)

---

## Tecnologias

| Item | Detalhe |
|------|---------|
| Linguagem | Kotlin |
| Banco de dados | SQLite via SQLiteOpenHelper |
| Arquitetura | MVVM — ViewModel + LiveData |
| UI | Material Design 3, ViewBinding |
| Navegação | Navigation Component + BottomNavigationView |
| Build | Gradle (AGP 9.x), minSdk 26, targetSdk 35 |

---

## Estrutura do Projeto

```
app/src/main/
├── java/com/example/atendimento/
│   ├── data/
│   │   ├── db/          # DbHelper (SQLite)
│   │   ├── entity/      # Entidades: Mesa, Pedido, ItemPedido, Produto, Categoria
│   │   ├── prefs/       # ConfigPrefs (SharedPreferences)
│   │   └── repository/  # RestauranteRepository
│   ├── ui/
│   │   ├── dashboard/   # Tela inicial
│   │   ├── mesas/       # Gestão de mesas
│   │   ├── pdv/         # Ponto de venda
│   │   ├── cardapio/    # Cardápio de produtos
│   │   ├── caixa/       # Fechamento e relatório do dia
│   │   ├── pedido/      # Tela de pedido por mesa
│   │   └── config/      # Configurações
│   └── util/            # CupomUtils
└── res/
    ├── layout/          # Layouts XML
    ├── drawable/        # Ícones e fundos vetoriais
    ├── values/          # Cores, temas, strings
    └── values-night/    # Cores para tema escuro
```

---

## Como compilar

```bash
# Clonar o repositório
git clone https://github.com/mourafuseti/APP-RESTAURANTE.git
cd APP-RESTAURANTE

# Gerar APK de debug
./gradlew assembleDebug

# APK gerado em:
# app/build/outputs/apk/debug/app-debug.apk
```

---

## Desenvolvido por

**WebSistemas BR** — Sistemas e Aplicativos  
🌐 [websistemasbr.com.br](https://www.websistemasbr.com.br)  
📱 (35) 99903-7763
