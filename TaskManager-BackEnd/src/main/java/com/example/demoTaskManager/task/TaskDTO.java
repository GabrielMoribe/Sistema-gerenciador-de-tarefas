package com.example.demoTodo_List.task;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.bson.types.ObjectId;

import java.time.LocalDate;

@Data
public class TaskDTO {
    private String id;

    @NotBlank(message = "Nome da tarefa é obrigatório ")
    @Size(min=1, max=30, message = "O nome da tarefa deve ter entre 1 e 30 caracteres")
    private String taskName;

    @Size(max=100 , message = "A descrição da tarefa deve ter no máximo 100 caracteres")
    private String taskDescription="";

    @NotNull(message="A data de vencimento é obrigatória")
    private LocalDate taskDueDate;

    private boolean completed=false;
    private LocalDate taskCompletionDate=null;
}
