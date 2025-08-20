package com.example.demoTodo_List.task;

import lombok.*;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDate;

@Document(collection = "tasks")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Task {
    @Id private ObjectId id;    //Id do banco de dados MongoDB
    private String taskName;
    private String taskDescription;
    private LocalDate taskDueDate;
    private LocalDate taskCompletionDate;
    private boolean completed;
}




// Exemplo de resposta JSON
//  {
//     "message": "",                       Vem de ApiResponse.message
//     "data": [                            Vem de ApiResponse.data (List<TaskDTO>)
//          {
//            "taskName": "",               Vem de TaskDTO.taskName
//            "taskDescription": "",        Vem de TaskDTO.taskDescription
//            "taskDueDate": "",            Vem de TaskDTO.taskDueDate
//            "completed": false,           Vem de TaskDTO.completed
//            "taskCompletionDate": false   Vem de TaskDTO.taskCompletionDate
//          }
//        ],
//     "timestamp": ""                      Vem de ApiResponse.timestamp
//     "success": true,                     Vem de ApiResponse.success
//        }
