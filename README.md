# FinanceFlow 💰

**FinanceFlow** é um aplicativo Android nativo para controle de fluxo de caixa, desenvolvido em Kotlin. O projeto foi construído seguindo os mais altos padrões de desenvolvimento Android, focado em uma experiência de usuário (UX) fluida e uma arquitetura robusta.

---

## 🎯 Objetivo
O aplicativo permite que usuários registrem suas movimentações financeiras (entradas e saídas), visualizem um extrato detalhado com saldo atualizado e gerenciem seus registros de forma intuitiva.

---

## 🚀 Funcionalidades

### 📝 Lançamentos
- **Cadastro e Edição**: Formulário inteligente para novas transações.
- **Máscara Monetária Real-time**: Entrada de valores "cent-first" (ex: ao digitar 1, torna-se 0,01), facilitando a inserção rápida.
- **Seletor de Data Nativo**: Integração com `MaterialDatePicker`.
- **Diferenciação Visual**: Cores e ícones dinâmicos que mudam conforme a seleção entre Receita ou Despesa.

### 📊 Extrato e Saldo
- **Resumo Financeiro**: Cartão de saldo principal com destaque para Saldo Total, Total de Receitas e Total de Despesas.
- **Lista Inteligente**: RecyclerView utilizando `ListAdapter` e `DiffUtil` para atualizações de lista performáticas e animadas.
- **Feedback Visual**: Itens categorizados com cores (verde para crédito, vermelho para débito) e ícones específicos.

### 🛠️ Gestão de Dados
- **Persistência Local**: Banco de dados SQLite gerenciado via **Room**.
- **Exclusão Segura**: Uso de `BottomSheet` para confirmação antes de deletar registros.
- **Feedback de Sucesso**: Modais elegantes para confirmação de salvamento e alteração.
- **Identidade Visual**: Integração de branding dinâmico com carregamento de logo via [Coil](https://coil-kt.github.io/coil/).

---

## 🏗️ Arquitetura e Padrões
O projeto utiliza a arquitetura **MVVM (Model-View-ViewModel)** com princípios de **Clean Architecture**, dividido nas seguintes camadas:

- **Data**: Implementação do Room, DAOs, Entidades e Repositórios.
- **Domain**: Modelos de negócio puros e Casos de Uso (UseCases) que encapsulam as regras de negócio.
- **Presentation**: UI reativa utilizando Fragments, ViewBinding e ViewModels que observam o estado da tela através de `StateFlow`.
- **DI (Dependency Injection)**: Injeção de dependência manual via `AppContainer`, garantindo baixo acoplamento e testabilidade.

---

## 🛠️ Tecnologias Utilizadas
- **Linguagem**: [Kotlin](https://kotlinlang.org/)
- **UI**: XML Layouts com Material Design 3
- **Persistência**: [Room Database](https://developer.android.com/training/data-storage/room)
- **Navegação**: [Navigation Component](https://developer.android.com/guide/navigation) com SafeArgs
- **Assincronismo**: Coroutines & Flow (Observação reativa de dados)
- **Componentes**: ViewBinding, ListAdapter, BottomSheet, MaterialDatePicker

---

## 📋 Regras de Negócio
1.  **Validação**: Descrições devem ter entre 2 e 80 caracteres. Valores devem ser obrigatoriamente maiores que zero.
2.  **Cálculo de Saldo**: O saldo é a soma de todos os lançamentos do tipo `INCOME` menos a soma dos do tipo `EXPENSE`.
3.  **Ordenação**: Os lançamentos são exibidos por ordem cronológica (mais recentes primeiro).
4.  **Imutabilidade**: O estado da UI é imutável, garantindo previsibilidade e evitando bugs de concorrência.

---

## 🛠️ Como Executar o Projeto
1. Certifique-se de ter o **Android Studio Koala (ou superior)** instalado.
2. Clone este repositório.
3. Sincronize o Gradle.
4. Execute o app em um emulador ou dispositivo físico com **Android 8.0 (API 26) ou superior**.

---

