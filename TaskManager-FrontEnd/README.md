# Todo List Frontend

Frontend desenvolvido em Vue.js para gerenciar tarefas, integrado com o backend Spring Boot.

## 🚀 Funcionalidades

- ✅ **Criar tarefas** com nome, descrição e data de vencimento
- ✏️ **Editar tarefas** existentes
- ✅ **Marcar tarefas como concluídas**
- 🗑️ **Deletar tarefas**
- 🔍 **Filtrar tarefas** por:
  - Status (pendentes/concluídas)
  - Data de vencimento específica
  - Tarefas que vencem antes de uma data
- 📊 **Estatísticas** de tarefas (total, pendentes, concluídas)
- 📱 **Interface responsiva** para desktop e mobile
- ⚠️ **Indicadores visuais** para tarefas atrasadas e que vencem hoje

## 🛠️ Tecnologias

- **Vue.js 3** - Framework JavaScript reativo
- **Composition API** - API moderna do Vue para lógica de componentes
- **Axios** - Cliente HTTP para comunicação com o backend
- **Vite** - Build tool e dev server
- **CSS Grid/Flexbox** - Layout responsivo
- **JavaScript ES6+** - Sintaxe moderna

## 📋 Pré-requisitos

- Node.js 18+ instalado
- Backend Spring Boot rodando na porta 8080
- npm ou yarn

## 🚀 Como executar

1. **Instale as dependências:**
   ```bash
   npm install
   ```

2. **Inicie o servidor de desenvolvimento:**
   ```bash
   npm run dev
   ```

3. **Acesse a aplicação:**
   - Frontend: http://localhost:3000
   - Certifique-se que o backend está rodando em: http://localhost:8080

## 📡 Integração com Backend

O frontend se comunica com o backend através dos seguintes endpoints:

- `GET /api/tasks` - Listar tarefas (com filtros opcionais)
- `POST /api/tasks` - Criar nova tarefa
- `PUT /api/tasks/{taskId}` - Editar tarefa
- `PATCH /api/tasks/{taskId}` - Marcar como concluída
- `DELETE /api/tasks/{taskId}` - Deletar tarefa

## 🎨 Interface

### Tela Principal
- **Header**: Título e subtítulo da aplicação
- **Filtros**: Seção para filtrar tarefas por diferentes critérios
- **Estatísticas**: Cards mostrando total, pendentes e concluídas
- **Lista de Tarefas**: Grid responsivo com cards das tarefas

### Card de Tarefa
- **Status visual**: Cores diferentes para pendentes, concluídas, atrasadas
- **Informações**: Nome, descrição, data de vencimento
- **Ações**: Botões para completar, editar e deletar
- **Indicadores**: Dias restantes ou em atraso

### Modal de Criação/Edição
- **Formulário**: Campos para nome, descrição e data de vencimento
- **Validação**: Limites de caracteres e data mínima
- **Feedback**: Contadores de caracteres

## 📱 Responsividade

A interface se adapta automaticamente para diferentes tamanhos de tela:

- **Desktop**: Layout em grid com múltiplas colunas
- **Tablet**: Layout adaptado com menos colunas
- **Mobile**: Layout em coluna única com botões maiores

## 🎯 Validações

- **Nome da tarefa**: Obrigatório, máximo 20 caracteres
- **Descrição**: Opcional, máximo 100 caracteres
- **Data de vencimento**: Obrigatória, não pode ser no passado

## 🚨 Tratamento de Erros

- Mensagens de erro claras para o usuário
- Feedback visual para operações (loading, sucesso, erro)
- Fallbacks para quando o backend não está disponível

## 🎨 Recursos Visuais

- **Cores**: Esquema de cores moderno e acessível
- **Ícones**: Emojis para melhor UX
- **Animações**: Transições suaves e hover effects
- **Gradientes**: Backgrounds atrativos
- **Sombras**: Profundidade visual

## 📦 Scripts Disponíveis

```bash
# Desenvolvimento
npm run dev

# Build para produção
npm run build

# Preview da build de produção
npm run preview

# Formatação de código
npm run format
```

## 🔧 Configuração

A configuração do Vite inclui:
- Proxy para o backend (porta 8080)
- Servidor de desenvolvimento na porta 3000
- Alias para importações (`@` aponta para `src/`)

## 📁 Estrutura de Arquivos

```
src/
├── components/          # Componentes Vue
│   ├── TodoApp.vue     # Componente principal
│   └── TaskCard.vue    # Card individual da tarefa
├── services/           # Serviços de API
│   └── api.js         # Cliente Axios e endpoints
├── App.vue            # Componente raiz
└── main.js           # Entry point da aplicação
```
