<template>
  <div class="task-card" :class="{ completed: task.completed, overdue: isOverdue }">
    <div class="task-header">
      <div class="task-title-section">
        <h4 class="task-title">{{ task.taskName }}</h4>
        <div class="task-status">
          <span v-if="task.completed" class="status-badge completed">
            <i class="fa fa-check-circle"></i> Concluída
          </span>
          <span v-else-if="isOverdue" class="status-badge overdue">
            <i class="fa fa-exclamation-triangle"></i> Atrasada
          </span>
          <span v-else-if="isDueToday" class="status-badge due-today">
            <i class="fa fa-clock-o"></i> Vence Hoje
          </span>
          <span v-else class="status-badge pending">
            <i class="fa fa-calendar"></i> Pendente
          </span>
        </div>
      </div>
      <div class="task-actions">
        <button
          v-if="!task.completed"
          @click="$emit('complete', task)"
          class="btn btn-success btn-sm"
          title="Marcar como concluída"
        >
          <i class="fa fa-check"></i>
        </button>
        <button
          v-if="!task.completed"
          @click="$emit('edit', task)"
          class="btn btn-primary btn-sm"
          title="Editar tarefa"
        >
          <i class="fa fa-edit"></i>
        </button>
        <button
          @click="$emit('delete', task)"
          class="btn btn-danger btn-sm"
          title="Deletar tarefa"
        >
          <i class="fa fa-trash"></i>
        </button>
      </div>
    </div>

    <div v-if="task.taskDescription" class="task-description">
      {{ task.taskDescription }}
    </div>

    <div class="task-footer">
      <div class="task-dates">
        <div class="date-item">
          <span class="date-label">Vencimento:</span>
          <span class="date-value">{{ formatDate(task.taskDueDate) }}</span>
        </div>
        <div v-if="task.completed && task.taskCompletionDate" class="date-item">
          <span class="date-label">Concluída em:</span>
          <span class="date-value">{{ formatDate(task.taskCompletionDate) }}</span>
        </div>
      </div>
      
      <div v-if="!task.completed" class="days-remaining">
        <span v-if="daysRemaining > 0" class="days-count positive">
          {{ daysRemaining }} dia{{ daysRemaining !== 1 ? 's' : '' }} restante{{ daysRemaining !== 1 ? 's' : '' }}
        </span>
        <span v-else-if="daysRemaining === 0" class="days-count warning">
          Vence hoje
        </span>
        <span v-else class="days-count negative">
          {{ Math.abs(daysRemaining) }} dia{{ Math.abs(daysRemaining) !== 1 ? 's' : '' }} em atraso
        </span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  task: {
    type: Object,
    required: true
  }
})

defineEmits(['edit', 'complete', 'delete'])

// Computadas para formatação de data e status
const today = new Date()
today.setHours(0, 0, 0, 0)

const dueDate = computed(() => {
  const date = new Date(props.task.taskDueDate)
  date.setHours(0, 0, 0, 0)
  return date
})

const daysRemaining = computed(() => {
  const diffTime = dueDate.value - today
  return Math.ceil(diffTime / (1000 * 60 * 60 * 24))
})

const isOverdue = computed(() => {
  return !props.task.completed && daysRemaining.value < 0
})

const isDueToday = computed(() => {
  return !props.task.completed && daysRemaining.value === 0
})

// Função para formatar data
const formatDate = (dateString) => {
  if (!dateString) return ''
  
  const date = new Date(dateString)
  return date.toLocaleDateString('pt-BR', {
    year: 'numeric',
    month: 'short',
    day: 'numeric'
  })
}
</script>

<style scoped>
.task-card {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.2);
  border-radius: 20px;
  padding: 24px;
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
  box-shadow: 0 8px 32px rgba(31, 38, 135, 0.15);
}

.task-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
  background: linear-gradient(90deg, #667eea 0%, #764ba2 100%);
  border-radius: 20px 20px 0 0;
}

.task-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 16px 40px rgba(31, 38, 135, 0.2);
}

.task-card.completed {
  background: rgba(209, 250, 229, 0.95);
  backdrop-filter: blur(20px);
  border-color: rgba(16, 185, 129, 0.3);
}

.task-card.completed::before {
  background: linear-gradient(90deg, #10b981 0%, #059669 100%);
}

.task-card.overdue {
  background: rgba(254, 226, 226, 0.95);
  backdrop-filter: blur(20px);
  border-color: rgba(239, 68, 68, 0.3);
}

.task-card.overdue::before {
  background: linear-gradient(90deg, #ef4444 0%, #dc2626 100%);
}

.task-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 16px;
  gap: 16px;
}

.task-title-section {
  flex: 1;
  min-width: 0;
}

.task-title {
  font-size: 1.25rem;
  font-weight: 600;
  color: #1f2937;
  margin: 0 0 8px 0;
  line-height: 1.3;
  word-wrap: break-word;
}

.task-status {
  margin-bottom: 8px;
}

.status-badge {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 6px 12px;
  border-radius: 16px;
  font-size: 0.75rem;
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.status-badge.completed {
  background: rgba(16, 185, 129, 0.1);
  color: #059669;
  border: 1px solid rgba(16, 185, 129, 0.2);
}

.status-badge.pending {
  background: rgba(59, 130, 246, 0.1);
  color: #2563eb;
  border: 1px solid rgba(59, 130, 246, 0.2);
}

.status-badge.overdue {
  background: rgba(239, 68, 68, 0.1);
  color: #dc2626;
  border: 1px solid rgba(239, 68, 68, 0.2);
}

.status-badge.due-today {
  background: rgba(245, 158, 11, 0.1);
  color: #d97706;
  border: 1px solid rgba(245, 158, 11, 0.2);
}

.task-actions {
  display: flex;
  gap: 8px;
  flex-shrink: 0;
}

.btn {
  width: 36px;
  height: 36px;
  border: none;
  border-radius: 10px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 0.875rem;
  transition: all 0.2s ease;
  backdrop-filter: blur(10px);
}

.btn-success {
  background: rgba(16, 185, 129, 0.9);
  color: white;
}

.btn-success:hover {
  background: #059669;
  transform: scale(1.05);
}

.btn-primary {
  background: rgba(59, 130, 246, 0.9);
  color: white;
}

.btn-primary:hover {
  background: #2563eb;
  transform: scale(1.05);
}

.btn-danger {
  background: rgba(239, 68, 68, 0.9);
  color: white;
}

.btn-danger:hover {
  background: #dc2626;
  transform: scale(1.05);
}

.task-description {
  background: rgba(200, 200, 220, 0.3);
  backdrop-filter: blur(10px);
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 16px;
  color: #6b7280;
  font-size: 0.9rem;
  line-height: 1.5;
  /* border-left: 4px solid #6366f1; */
}

.task-footer {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.task-dates {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.date-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 0.875rem;
}

.date-label {
  color: #6b7280;
  font-weight: 500;
  min-width: 80px;
  font-size: 0.75rem;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.date-value {
  color: #374151;
  font-weight: 600;
}

.days-remaining {
  padding: 8px 12px;
  border-radius: 12px;
  text-align: center;
  font-size: 0.875rem;
  font-weight: 600;
}

.days-count.positive {
  background: rgba(59, 130, 246, 0.1);
  color: #2563eb;
  border: 1px solid rgba(59, 130, 246, 0.2);
}

.days-count.warning {
  background: rgba(245, 158, 11, 0.1);
  color: #d97706;
  border: 1px solid rgba(245, 158, 11, 0.2);
}

.days-count.negative {
  background: rgba(239, 68, 68, 0.1);
  color: #dc2626;
  border: 1px solid rgba(239, 68, 68, 0.2);
}

/* Responsive */
@media (max-width: 768px) {
  .task-card {
    padding: 20px;
  }
  
  .task-header {
    flex-direction: column;
    gap: 12px;
  }
  
  .task-actions {
    justify-content: center;
    width: 100%;
  }
  
  .task-title {
    font-size: 1.1rem;
    text-align: center;
  }
  
  .task-status {
    text-align: center;
  }
  
  .date-item {
    flex-direction: column;
    align-items: flex-start;
    gap: 4px;
  }
  
  .date-label {
    min-width: auto;
  }
}
</style>
