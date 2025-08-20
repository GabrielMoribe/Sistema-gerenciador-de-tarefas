import axios from 'axios'

// Usando URL relativa pois configuramos proxy no Vite
const API_BASE_URL = '/api'

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
})

export const taskService = {
  // Buscar todas as tarefas (com filtros opcionais)
  getTasks: (filters = {}) => {
    const params = new URLSearchParams()
    
    if (filters.taskCompletionDate) {
      params.append('taskCompletionDate', filters.taskCompletionDate)
    }
    if (filters.taskDueDate) {
      params.append('taskDueDate', filters.taskDueDate)
    }
    if (filters.dueBefore) {
      params.append('dueBefore', filters.dueBefore)
    }
    if (filters.dueAfter) {
      params.append('dueAfter', filters.dueAfter)
    }
    if (filters.completed !== undefined) {
      params.append('completed', filters.completed)
    }

    const queryString = params.toString()
    const url = queryString ? `/tasks?${queryString}` : '/tasks'
    
    return api.get(url)
  },

  // Buscar uma tarefa específica
  getTask: (taskId) => {
    return api.get(`/tasks/${taskId}`)
  },

  // Criar nova tarefa
  createTask: (taskData) => {
    return api.post('/tasks', taskData)
  },

  // Atualizar tarefa
  updateTask: (taskId, taskData) => {
    return api.put(`/tasks/${taskId}`, taskData)
  },

  // Marcar tarefa como concluída
  completeTask: (taskId) => {
    return api.patch(`/tasks/${taskId}`)
  },

  // Deletar tarefa
  deleteTask: (taskId) => {
    return api.delete(`/tasks/${taskId}`)
  },
}

export default api
