<template>
  <div class="todo-app">
    <!-- Header -->
    <header class="app-header">
      <div class="header-content">
        <h1 class="app-title">
          <i class="fa fa-check-circle"></i>
          Todo List
        </h1>
        <p class="app-subtitle">Gerencie suas tarefas de forma eficiente</p>
      </div>
      <!-- <button class="btn btn-primary add-task-btn" @click="showCreateModal = true">
        <i class="fas fa-plus"></i>
        Nova Tarefa
      </button> -->
    </header>

    <!-- Alerts -->
    <div v-if="alert.show" :class="`alert alert-${alert.type}`">
      {{ alert.message }}
    </div>

    <!-- Stats Cards -->
    <section class="stats-section">
      <div class="stat-card">
        <div class="stat-icon">
          <i class="fa fa-list"></i>
        </div>
        <div class="stat-content">
          <div class="stat-number">{{ totalTasks }}</div>
          <div class="stat-label">Total</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon">
          <i class="fa fa-clock-o"></i>
        </div>
        <div class="stat-content">
          <div class="stat-number">{{ pendingTasks }}</div>
          <div class="stat-label">Pendentes</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon">
          <i class="fa fa-check"></i>
        </div>
        <div class="stat-content">
          <div class="stat-number">{{ completedTasks }}</div>
          <div class="stat-label">Concluídas</div>
        </div>
      </div>
    </section>

    <!-- Filters Section -->
    <section class="filters-section">
      <div class="filters-header">
        <h3 class="section-title">
          <i class="fa fa-sliders"></i>
          Filtros
        </h3>
        <button @click="clearFilters" class="btn btn-ghost">
          <i class="fa fa-refresh"></i>
          Limpar
        </button>
      </div>
      
      <div class="filters-grid">
        <div class="filter-group">
          <label class="filter-label">Status</label>
          <select v-model="filters.completed" class="filter-select" @change="loadTasks">
            <option value="">Todas</option>
            <option :value="false">Pendentes</option>
            <option :value="true">Concluídas</option>
          </select>
        </div>
        
        <div class="filter-group">
          <label class="filter-label">Vence Antes De</label>
          <input
            v-model="filters.dueBefore"
            type="date"
            class="filter-input"
            @change="loadTasks"
          />
        </div>
        
        <div class="filter-group filter-search">
          <label class="filter-label">Buscar por Nome</label>
          <div class="search-container">
            <i class="fa fa-search search-icon"></i>
            <input
              v-model="filters.searchTerm"
              type="text"
              class="filter-input search-input"
              placeholder="Digite o nome da tarefa..."
              @input="handleSearch"
            />
          </div>
        </div>
      </div>
    </section>

    <!-- Tasks Section -->
    <section class="tasks-section">
      <div class="tasks-header">
        <h3 class="section-title">
          <i class="fa fa-tasks"></i>
          Tarefas
        </h3>
        <button class="btn btn-primary add-task-btn" @click="showCreateModal = true">
            <i class="fa fa-plus"></i>
            Nova Tarefa
      </button> 
      </div>
      
      <div v-if="loading" class="loading-state">
        <div class="spinner"></div>
        <p>Carregando tarefas...</p>
      </div>

      <div v-else-if="tasks.length === 0" class="empty-state">
        <div class="empty-icon">
          <i class="fa fa-clipboard"></i>
        </div>
        <h4>Nenhuma tarefa encontrada</h4>
        <p>Crie uma nova tarefa ou ajuste os filtros</p>
        <button class="btn btn-primary" @click="showCreateModal = true">
          <i class="fa fa-plus"></i>
          Criar primeira tarefa
        </button>
      </div>

      <div v-else class="tasks-grid">
        <TaskCard
          v-for="task in tasks"
          :key="task.taskName + task.taskDueDate"
          :task="task"
          @edit="editTask"
          @complete="completeTask"
          @delete="deleteTask"
        />
      </div>
    </section>

    <!-- Create/Edit Modal -->
    <div v-if="showCreateModal || showEditModal" class="modal-overlay" @click="closeModals">
      <div class="modal" @click.stop>
        <div class="modal-header">
          <h3 class="modal-title">
            <i :class="showCreateModal ? 'fa fa-plus' : 'fa fa-edit'"></i>
            {{ showCreateModal ? 'Nova Tarefa' : 'Editar Tarefa' }}
          </h3>
          <button class="modal-close" @click="closeModals">
            <i class="fa fa-times"></i>
          </button>
        </div>
        
        <form @submit.prevent="saveTask" class="modal-form">
          <div class="form-group">
            <label class="form-label">Nome da Tarefa *</label>
            <input
              v-model="taskForm.taskName"
              type="text"
              class="form-input"
              maxlength="30"
              required
              placeholder="Dê um nome a sua tarefa."
            />
            <small class="form-hint">{{ taskForm.taskName.length }}/30 caracteres</small>
          </div>

          <div class="form-group">
            <label class="form-label">Descrição</label>
            <textarea
              v-model="taskForm.taskDescription"
              class="form-textarea"
              maxlength="45"
              placeholder="Descreva os detalhes da tarefa..."
              rows="1"
            ></textarea>
            <small class="form-hint">{{ taskForm.taskDescription.length }}/45 caracteres</small>
          </div>

          <div class="form-group">
            <label class="form-label">Data de Vencimento *</label>
            <input
              v-model="taskForm.taskDueDate"
              type="date"
              class="form-input"
              required
              :min="today"
            />
          </div>

          <div class="form-actions">
            <button type="button" @click="closeModals" class="btn btn-secondary">
              <i class="fa fa-times"></i>
              Cancelar
            </button>
            <button type="submit" class="btn btn-primary" :disabled="submitting">
              <i :class="submitting ? 'fa fa-spinner fa-spin' : (showCreateModal ? 'fa fa-plus' : 'fa fa-save')"></i>
              {{ submitting ? 'Salvando...' : (showCreateModal ? 'Criar' : 'Salvar') }}
            </button>
          </div>
        </form>
      </div>
    </div>

    <!-- Delete Confirmation Modal -->
    <div v-if="showDeleteModal && taskToDelete" class="modal-overlay" @click="closeModals">
      <div class="modal delete-modal" @click.stop>
        <div class="delete-header">
          <h3><i class="fa fa-trash"></i> Confirmar Exclusão</h3>
          <p>Você tem certeza que deseja deletar a tarefa:</p>
          <h4 class="task-name-highlight">{{ taskToDelete.taskName }}</h4>
        </div>

        <div class="task-preview">
          <div class="task-preview-card">
            <div class="task-preview-header">
              <h5>{{ taskToDelete.taskName }}</h5>
              <div class="task-preview-status">
                <span v-if="taskToDelete.completed" class="status-badge completed">
                  <i class="fa fa-check-circle"></i> Concluída
                </span>
                <span v-else-if="isTaskOverdue(taskToDelete)" class="status-badge overdue">
                  <i class="fa fa-exclamation-triangle"></i> Atrasada
                </span>
                <span v-else-if="isTaskDueToday(taskToDelete)" class="status-badge due-today">
                  <i class="fa fa-clock-o"></i> Vence Hoje
                </span>
                <span v-else class="status-badge pending">
                  <i class="fa fa-calendar"></i> Pendente
                </span>
              </div>
            </div>

            <div v-if="taskToDelete.taskDescription" class="task-preview-description">
              {{ taskToDelete.taskDescription }}
            </div>

            <div class="task-preview-footer">
              <div class="task-preview-dates">
                <div class="date-item">
                  <span class="date-label">Vencimento:</span>
                  <span class="date-value">{{ formatDate(taskToDelete.taskDueDate) }}</span>
                </div>
                <div v-if="taskToDelete.completed && taskToDelete.taskCompletionDate" class="date-item">
                  <span class="date-label">Concluída em:</span>
                  <span class="date-value">{{ formatDate(taskToDelete.taskCompletionDate) }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="delete-warning">
          <p><i class="fa fa-exclamation-triangle"></i> Esta ação não pode ser desfeita!</p>
        </div>

        <div class="form-actions">
          <button type="button" @click="closeModals" class="btn btn-secondary">
            Cancelar
          </button>
          <button @click="confirmDeleteTask" class="btn btn-danger">
            <i class="fa fa-trash"></i> Deletar Tarefa
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { taskService } from '../services/api.js'
import TaskCard from './TaskCard.vue'

// Estado reativo
const tasks = ref([])
const loading = ref(false)
const submitting = ref(false)
const showCreateModal = ref(false)
const showEditModal = ref(false)
const showDeleteModal = ref(false)
const editingTaskId = ref(null)
const taskToDelete = ref(null)

// Alertas
const alert = reactive({
  show: false,
  type: 'success',
  message: ''
})

// Filtros
const filters = reactive({
  completed: '',
  dueBefore: '',
  searchTerm: ''
})

// Formulário de tarefa
const taskForm = reactive({
  taskName: '',
  taskDescription: '',
  taskDueDate: '',
  completed: false,
  taskCompletionDate: null
})

// Data de hoje para validação
const today = computed(() => {
  return new Date().toISOString().split('T')[0]
})

// Estatísticas
const totalTasks = computed(() => tasks.value.length)
const pendingTasks = computed(() => tasks.value.filter(task => !task.completed).length)
const completedTasks = computed(() => tasks.value.filter(task => task.completed).length)

// Funções de alerta
const showAlert = (message, type = 'success') => {
  alert.message = message
  alert.type = type
  alert.show = true
  setTimeout(() => {
    alert.show = false
  }, 5000)
}

// Limpar formulário
const clearForm = () => {
  taskForm.taskName = ''
  taskForm.taskDescription = ''
  taskForm.taskDueDate = ''
  taskForm.completed = false
  taskForm.taskCompletionDate = null
}

// Fechar modais
const closeModals = () => {
  showCreateModal.value = false
  showEditModal.value = false
  showDeleteModal.value = false
  editingTaskId.value = null
  taskToDelete.value = null
  clearForm()
}

// Carregar tarefas
const loadTasks = async () => {
  loading.value = true
  try {
    const cleanFilters = {}
    
    // Apenas adicionar filtros que têm valor (exceto searchTerm que é filtrado localmente)
    Object.keys(filters).forEach(key => {
      if (key !== 'searchTerm' && filters[key] !== '' && filters[key] !== null && filters[key] !== undefined) {
        cleanFilters[key] = filters[key]
      }
    })

    const response = await taskService.getTasks(cleanFilters)
    let filteredTasks = response.data.data

    // Aplicar filtro de busca por nome localmente
    if (filters.searchTerm.trim()) {
      const searchLower = filters.searchTerm.toLowerCase().trim()
      filteredTasks = filteredTasks.filter(task => 
        task.taskName.toLowerCase().includes(searchLower) ||
        task.taskDescription.toLowerCase().includes(searchLower)
      )
    }

    tasks.value = filteredTasks
  } catch (error) {
    console.error('Erro ao carregar tarefas:', error)
    showAlert('Erro ao carregar tarefas. Verifique se o backend está rodando.', 'error')
  } finally {
    loading.value = false
  }
}

// Limpar filtros
const clearFilters = () => {
  filters.completed = ''
  filters.dueBefore = ''
  filters.searchTerm = ''
  loadTasks()
}

// Salvar tarefa (criar ou editar)
const saveTask = async () => {
  submitting.value = true
  try {
    const taskData = {
      taskName: taskForm.taskName.trim(),
      taskDescription: taskForm.taskDescription.trim(),
      taskDueDate: taskForm.taskDueDate
    }

    if (showCreateModal.value) {
      await taskService.createTask(taskData)
      showAlert('Tarefa criada com sucesso!')
    } else {
      // Para edição, precisamos buscar o ID da tarefa
      // Como o backend usa taskName + taskDueDate como identificador único,
      // vamos buscar a tarefa pelo nome e data originais
      await taskService.updateTask(editingTaskId.value, taskData)
      showAlert('Tarefa atualizada com sucesso!')
    }

    closeModals()
    loadTasks()
  } catch (error) {
    console.error('Erro ao salvar tarefa:', error)
    if (error.response?.data?.message) {
      showAlert(error.response.data.message, 'error')
    } else {
      showAlert('Erro ao salvar tarefa', 'error')
    }
  } finally {
    submitting.value = false
  }
}

// Editar tarefa
const editTask = (task) => {
  taskForm.taskName = task.taskName
  taskForm.taskDescription = task.taskDescription
  taskForm.taskDueDate = task.taskDueDate
  editingTaskId.value = task.id // Usar o ID real agora
  showEditModal.value = true
}

// Marcar tarefa como concluída
const completeTask = async (task) => {
  try {
    await taskService.completeTask(task.id) // Usar o ID real
    showAlert('Tarefa marcada como concluída!')
    loadTasks()
  } catch (error) {
    console.error('Erro ao completar tarefa:', error)
    showAlert('Erro ao completar tarefa', 'error')
  }
}

// Deletar tarefa
const deleteTask = (task) => {
  taskToDelete.value = task
  showDeleteModal.value = true
}

// Confirmar deleção da tarefa
const confirmDeleteTask = async () => {
  if (!taskToDelete.value) return
  
  try {
    await taskService.deleteTask(taskToDelete.value.id)
    showAlert('Tarefa deletada com sucesso!')
    closeModals()
    loadTasks()
  } catch (error) {
    console.error('Erro ao deletar tarefa:', error)
    showAlert('Erro ao deletar tarefa', 'error')
  }
}

// Função debounce simples
function debounce(func, wait) {
  let timeout
  return function executedFunction(...args) {
    const later = () => {
      clearTimeout(timeout)
      func(...args)
    }
    clearTimeout(timeout)
    timeout = setTimeout(later, wait)
  }
}

// Função para busca por nome com debounce
const handleSearch = debounce(() => {
  // A busca será feita localmente no frontend
  // filtrando as tarefas pelo nome
  loadTasks()
}, 300)

// Funções utilitárias para a modal de delete
const isTaskOverdue = (task) => {
  if (task.completed) return false
  const today = new Date()
  today.setHours(0, 0, 0, 0)
  const dueDate = new Date(task.taskDueDate)
  dueDate.setHours(0, 0, 0, 0)
  return dueDate < today
}

const isTaskDueToday = (task) => {
  if (task.completed) return false
  const today = new Date()
  today.setHours(0, 0, 0, 0)
  const dueDate = new Date(task.taskDueDate)
  dueDate.setHours(0, 0, 0, 0)
  return dueDate.getTime() === today.getTime()
}

const formatDate = (dateString) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  return date.toLocaleDateString('pt-BR', {
    year: 'numeric',
    month: 'short',
    day: 'numeric'
  })
}

// Carregar tarefas ao montar o componente
onMounted(() => {
  loadTasks()
})
</script>

<style scoped>
.todo-app {
  max-width: 1400px;
  margin: 0 auto;
  padding: 24px;
  min-height: 100vh;
}

/* Header */
.app-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  border-radius: 24px;
  padding: 32px;
  margin-bottom: 32px;
  box-shadow: 0 8px 32px rgba(31, 38, 135, 0.15);
  border: 1px solid rgba(255, 255, 255, 0.2);
}

.header-content {
  flex: 1;
}

.app-title {
  font-size: 2.5rem;
  font-weight: 700;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  background-clip: text;
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  margin-bottom: 8px;
  display: flex;
  align-items: center;
  gap: 12px;
}

.app-title i {
  color: #6366f1;
}

.app-subtitle {
  font-size: 1.1rem;
  color: #6b7280;
  margin: 0;
}

.add-task-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 16px 24px;
  font-size: 1rem;
  font-weight: 600;
}

/* Stats Section */
.stats-section {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 24px;
  margin-bottom: 32px;
}

.stat-card {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  border-radius: 20px;
  padding: 24px;
  display: flex;
  align-items: center;
  gap: 20px;
  box-shadow: 0 8px 32px rgba(31, 38, 135, 0.15);
  border: 1px solid rgba(255, 255, 255, 0.2);
  transition: all 0.3s ease;
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 40px rgba(31, 38, 135, 0.2);
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1.5rem;
  color: white;
}

.stat-card:nth-child(1) .stat-icon {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.stat-card:nth-child(2) .stat-icon {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.stat-card:nth-child(3) .stat-icon {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}

.stat-content {
  flex: 1;
}

.stat-number {
  font-size: 2rem;
  font-weight: 700;
  color: #1f2937;
  margin-bottom: 4px;
}

.stat-label {
  font-size: 0.9rem;
  color: #6b7280;
  font-weight: 500;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

/* Filters Section */
.filters-section {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  border-radius: 24px;
  padding: 32px;
  margin-bottom: 32px;
  box-shadow: 0 8px 32px rgba(31, 38, 135, 0.15);
  border: 1px solid rgba(255, 255, 255, 0.2);
}

.filters-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.section-title {
  font-size: 1.5rem;
  font-weight: 600;
  color: #1f2937;
  margin: 0;
  display: flex;
  align-items: center;
  gap: 12px;
}

.section-title i {
  color: #6366f1;
}

.filters-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 24px;
}

.filter-group {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.filter-group.filter-search {
  grid-column: span 2;
}

.filter-label {
  font-size: 0.875rem;
  font-weight: 600;
  color: #374151;
  margin-bottom: 4px;
}

.filter-select,
.filter-input {
  width: 100%;
  padding: 12px 16px;
  border: 2px solid rgba(156, 163, 175, 0.3);
  border-radius: 12px;
  font-size: 1rem;
  background: rgba(255, 255, 255, 0.8);
  backdrop-filter: blur(10px);
  transition: all 0.3s ease;
}

.filter-select:focus,
.filter-input:focus {
  outline: none;
  border-color: #6366f1;
  background: rgba(255, 255, 255, 0.95);
  box-shadow: 0 0 0 3px rgba(99, 102, 241, 0.1);
}

.search-container {
  position: relative;
}

.search-icon {
  position: absolute;
  left: 16px;
  top: 50%;
  transform: translateY(-50%);
  color: #9ca3af;
  font-size: 1rem;
  z-index: 1;
}

.search-input {
  padding-left: 48px;
}

.btn-ghost {
  background: transparent;
  color: #6b7280;
  border: 2px solid rgba(107, 114, 128, 0.3);
  padding: 8px 16px;
  font-size: 0.875rem;
}

.btn-ghost:hover {
  background: rgba(107, 114, 128, 0.1);
  border-color: #6b7280;
  color: #374151;
}

/* Tasks Section */
.tasks-section {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  border-radius: 24px;
  padding: 32px;
  box-shadow: 0 8px 32px rgba(31, 38, 135, 0.15);
  border: 1px solid rgba(255, 255, 255, 0.2);
}

.tasks-header {
  margin-bottom: 50px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.loading-state {
  text-align: center;
  padding: 48px;
  color: #6b7280;
}

.loading-state .spinner {
  width: 40px;
  height: 40px;
  border: 4px solid rgba(99, 102, 241, 0.2);
  border-left: 4px solid #6366f1;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin: 0 auto 16px;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.empty-state {
  text-align: center;
  padding: 64px 32px;
  color: #6b7280;
}

.empty-icon {
  font-size: 4rem;
  color: #d1d5db;
  margin-bottom: 24px;
}

.empty-state h4 {
  font-size: 1.5rem;
  color: #374151;
  margin-bottom: 12px;
}

.empty-state p {
  font-size: 1rem;
  margin-bottom: 24px;
}

.tasks-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
  gap: 24px;
}

/* Modal Styles */
.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 1px solid rgba(229, 231, 235, 0.5);
}

.modal-title {
  font-size: 1.5rem;
  font-weight: 600;
  color: #1f2937;
  margin: 0;
  display: flex;
  align-items: center;
  gap: 12px;
}

.modal-title i {
  color: #6366f1;
}

.modal-close {
  width: 40px;
  height: 40px;
  border: none;
  background: rgba(107, 114, 128, 0.1);
  border-radius: 10px;
  color: #6b7280;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s ease;
}

.modal-close:hover {
  background: rgba(239, 68, 68, 0.1);
  color: #ef4444;
}

.modal-form {
  display: flex;
  flex-direction: column;
  gap: 20px;
}
.form-actions {
  display: flex;
  gap: 16px; 
}

/* Responsivo */
@media (max-width: 768px) {
  .todo-app {
    padding: 16px;
  }
  
  .app-header {
    flex-direction: column;
    gap: 20px;
    padding: 24px;
    text-align: center;
  }
  
  .app-title {
    font-size: 2rem;
  }
  
  .stats-section {
    grid-template-columns: 1fr;
    gap: 16px;
  }
  
  .filters-grid {
    grid-template-columns: 1fr;
    gap: 16px;
  }
  
  .filter-group.filter-search {
    grid-column: span 1;
  }
  
  .tasks-grid {
    grid-template-columns: 1fr;
    gap: 16px;
  }
  
    .form-actions {
    flex-direction: column;
  }
}

@media (min-width: 769px) and (max-width: 1024px) {
  .stats-section {
    grid-template-columns: repeat(3, 1fr);
  }
  
  .filters-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .filter-group.filter-search {
    grid-column: span 2;
  }
  
  .tasks-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (min-width: 1025px) {
  .filters-grid {
    grid-template-columns: repeat(3, 1fr);
  }
  
  .filter-group.filter-search {
    grid-column: span 1;
  }
  
  .tasks-grid {
    grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
  }
}

/* Estilos para a Modal de Delete */
.delete-modal {
  max-width: 600px;
}

.delete-header {
  text-align: center;
  margin-bottom: 24px;
}

.delete-header h3 {
  color: #ef4444;
  margin-bottom: 8px;
}

.delete-header p {
  color: #6b7280;
  margin-bottom: 8px;
}

.task-name-highlight {
  color: #1f2937;
  font-weight: 600;
  font-size: 1.1rem;
  margin: 0;
}

.task-preview {
  margin-bottom: 24px;
}

.task-preview-card {
  background: #f9fafb;
  border: 2px solid #e5e7eb;
  border-radius: 12px;
  padding: 20px;
}

.task-preview-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 12px;
  gap: 16px;
}

.task-preview-header h5 {
  font-size: 1.25rem;
  font-weight: 600;
  color: #1f2937;
  margin: 0;
  flex: 1;
}

.task-preview-status .status-badge {
  display: inline-block;
  padding: 4px 8px;
  border-radius: 20px;
  font-size: 0.75rem;
  font-weight: 500;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.task-preview-status .status-badge i {
  margin-right: 4px;
}

.status-badge.completed {
  background-color: #d1fae5;
  color: #065f46;
  border: 1px solid #a7f3d0;
}

.status-badge.pending {
  background-color: #dbeafe;
  color: #1e40af;
  border: 1px solid #93c5fd;
}

.status-badge.overdue {
  background-color: #fee2e2;
  color: #991b1b;
  border: 1px solid #fca5a5;
}

.status-badge.due-today {
  background-color: #fef3c7;
  color: #92400e;
  border: 1px solid #fcd34d;
}

.task-preview-description {
  color: #6b7280;
  font-size: 0.9rem;
  line-height: 1.5;
  margin-bottom: 16px;
  padding: 12px;
  background-color: #ffffff;
  border-radius: 8px;
  border-left: 4px solid #3b82f6;
}

.task-preview-footer {
  padding-top: 16px;
  border-top: 1px solid #e5e7eb;
}

.task-preview-dates {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.date-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.date-label {
  font-size: 0.75rem;
  color: #6b7280;
  font-weight: 500;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  min-width: 80px;
}

.date-value {
  font-size: 0.875rem;
  color: #374151;
  font-weight: 500;
}

.delete-warning {
  background: #fef2f2;
  border: 1px solid #fecaca;
  border-radius: 8px;
  padding: 12px 16px;
  margin-bottom: 24px;
  text-align: center;
}

.delete-warning p {
  color: #991b1b;
  font-weight: 500;
  margin: 0;
  font-size: 0.9rem;
}

@media (max-width: 768px) {
  .delete-modal {
    max-width: 95%;
  }
  
  .task-preview-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
  
  .task-preview-dates {
    gap: 4px;
  }
  
  .date-item {
    flex-direction: column;
    align-items: flex-start;
    gap: 2px;
  }
}
</style>
