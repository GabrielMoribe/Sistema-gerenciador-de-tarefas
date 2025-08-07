package com.example.demoTodo_List.task;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
public class TaskController {
    @Autowired
    private TaskService taskService;

    //Converte objetos da classe task para dto's
    private TaskDTO toDTO(Task task) {
        TaskDTO dto = new TaskDTO();
        dto.setId(task.getId().toString());
        dto.setTaskName(task.getTaskName());                      // Campo do JSON: "taskName"
        dto.setTaskDescription(task.getTaskDescription());        // Campo do JSON: "taskDescription"
        dto.setTaskDueDate(task.getTaskDueDate());                // Campo do JSON: "taskDueDate"
        dto.setCompleted(task.isCompleted());                     // Campo do JSON: "completed"
        dto.setTaskCompletionDate(task.getTaskCompletionDate());  // Campo do JSON: "taskCompletionDate"
        return dto;
    }

    //Criar tarefa
    @PostMapping("/tasks")
    public ResponseEntity<ApiResponse<TaskDTO>> createTask(@Valid @RequestBody TaskDTO taskDTO) {
        Task task = new Task();
        task.setTaskName(taskDTO.getTaskName());
        task.setTaskDescription(taskDTO.getTaskDescription());
        task.setTaskDueDate(taskDTO.getTaskDueDate());
        Task newTask = taskService.createTask(task);
        ApiResponse<TaskDTO> response = ApiResponse.success(toDTO(newTask));
        return new ResponseEntity<>(response , HttpStatus.CREATED);
    }

    //Editar tarefa
    @PutMapping("/tasks/{taskId}")
    public ResponseEntity<ApiResponse<TaskDTO>> updateTask(@PathVariable String taskId, @Valid @RequestBody TaskDTO taskDTO) {
        Task task = taskService.singleTask(taskId);
        task.setTaskName(taskDTO.getTaskName());
        task.setTaskDescription(taskDTO.getTaskDescription());
        task.setTaskDueDate(taskDTO.getTaskDueDate());
        Task updatedTask = taskService.updateTask(task);
        ApiResponse<TaskDTO> response = ApiResponse.success(toDTO(updatedTask));
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    //Marcar tarefa como concluída
    @PatchMapping("/tasks/{taskId}")
    public ResponseEntity<ApiResponse<TaskDTO>> completeTask(@PathVariable String taskId) {
        Task task = taskService.singleTask(taskId);
        task.setCompleted(true);
        task.setTaskCompletionDate(LocalDate.now());
        Task updatedTask = taskService.updateTask(task);
        ApiResponse<TaskDTO> response = ApiResponse.success(toDTO(updatedTask));
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    //Deletar tarefa
    @DeleteMapping("/tasks/{taskId}")
    public ResponseEntity<ApiResponse<Object>> deleteTask(@PathVariable String taskId) {
        String taskName = taskService.singleTask(taskId).getTaskName();
        taskService.deleteTask(taskId);
        ApiResponse<Object> response = ApiResponse.success("Tarefa: '" + taskName + "' Deletada com sucesso.");
        return new ResponseEntity<>(response, HttpStatus.OK);
    }


    @GetMapping("/tasks/{taskId}")
    public ResponseEntity<ApiResponse<TaskDTO>> getSingleTask(@PathVariable String taskId) {
        Task task = taskService.singleTask(taskId);
        ApiResponse<TaskDTO> response = ApiResponse.success(toDTO(task));
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
    @GetMapping("/tasks")
    public ResponseEntity<ApiResponse<List<TaskDTO>>> getTasks(
            @RequestParam(required = false) LocalDate taskCompletionDate,
            @RequestParam(required = false) LocalDate taskDueDate,
            @RequestParam(required = false) LocalDate dueBefore,
            @RequestParam(required = false) Boolean completed) {
        List<Task> tasks = taskService.findTasksWithFilters(
                taskCompletionDate, taskDueDate, dueBefore, completed);
        List<TaskDTO> taskDTOs = tasks.stream().map(this::toDTO).collect(Collectors.toList());
        ApiResponse<List<TaskDTO>> response = ApiResponse.success(taskDTOs);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }


    //Exemplos de requisições:
    //GET /api/tasks                                    Todas as tarefas
    //GET /api/tasks?taskDueDate=2024-01-15             Tarefas que vencem em 15/01/2024
    //GET /api/tasks?dueBefore=2024-01-15               Tarefas que vencem antes de 15/01/2024
    //GET /api/tasks?taskCompletionDate=2024-01-15      Tarefas completadas em 15/01/2024

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Object>> handleValidationException(MethodArgumentNotValidException ex) {
        String errorMsg = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> e.getDefaultMessage())
                .collect(Collectors.joining("; "));
        ApiResponse<Object> response = ApiResponse.error("Erro de validação: " + errorMsg);
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Object>> handleGeneralException(Exception ex) {
        ApiResponse<Object> response = ApiResponse.error("Erro interno: " + ex.getMessage());
        return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
