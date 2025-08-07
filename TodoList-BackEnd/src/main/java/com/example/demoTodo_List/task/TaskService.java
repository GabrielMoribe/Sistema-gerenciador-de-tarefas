package com.example.demoTodo_List.task;

import com.example.demoTodo_List.exceptions.InvalidTaskException;
import com.example.demoTodo_List.exceptions.TaskNotFoundException;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class TaskService {
    @Autowired
    private TaskRepository taskRepository;


    //Create a new task
    public Task createTask(Task task){
        if (task == null) {
            throw new InvalidTaskException("Tarefa Inválida");
        }
        return taskRepository.save(task);
    }

    //Atualizar uma task
    public Task updateTask(Task updatedTask) {
        if (updatedTask == null  ||  updatedTask.getId()==null ) {
            throw new InvalidTaskException("Dados inválidos, por favor verifique os dados da tarefa.");
        }
        // Verifica se a tarefa existe antes de atualizar
        Optional<Task> existingTaskOpt = taskRepository.findById(updatedTask.getId());
        if (existingTaskOpt.isPresent()) {
            return taskRepository.save(updatedTask);
        } else {
            throw new InvalidTaskException("Tarefa nao encontrada com Id: " + updatedTask.getId());
        }
    }

    //Deletar uma task
    public void deleteTask(String taskId) {
        if(taskId==null || taskId.trim().isEmpty()){
            throw new InvalidTaskException("Dados invalidos.");
        }

        try{
            ObjectId objectId = new ObjectId(taskId);
            Optional<Task> task = taskRepository.findById(objectId);
            if (task.isPresent()) {
                taskRepository.deleteById(objectId);
            } else {
                throw new TaskNotFoundException("Tarefa nao encontrada com id: " + taskId);
            }
        }catch(IllegalArgumentException e){
            throw new IllegalArgumentException("Formato de id invalido: " + taskId, e);
        }
    }


    //Filtrar por taskId
    public Task singleTask(String taskId){

        if(taskId==null || taskId.trim().isEmpty()){
            throw new InvalidTaskException("Dados invalidos.");
        }

        try{
            ObjectId objectId = new ObjectId(taskId);
            return taskRepository.findById(objectId)
                    .orElseThrow(() -> new TaskNotFoundException("Tarefa nao encontrada com id: " + taskId));
        }catch(IllegalArgumentException e){
            throw new InvalidTaskException("Formato de id invalido: " + taskId);
        }
    }

    public List<Task> findTasksWithFilters(LocalDate taskCompletionDate, LocalDate taskDueDate,
                                           LocalDate dueBefore, Boolean completed) {
        List<Task> tasks = taskRepository.findAll(Sort.by(Sort.Direction.ASC, "taskDueDate"));

        return tasks.stream()
                .filter(task -> taskCompletionDate == null ||
                        (task.getTaskCompletionDate() != null && task.getTaskCompletionDate().equals(taskCompletionDate)))
                .filter(task -> taskDueDate == null || task.getTaskDueDate().equals(taskDueDate))
                .filter(task -> dueBefore == null || task.getTaskDueDate().isBefore(dueBefore))
                .filter(task -> completed == null || task.isCompleted() == completed)
                .toList();
    }


}
