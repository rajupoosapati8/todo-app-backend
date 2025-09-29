package com.taskmanager.todoappbackend.modules.task.service;

import com.taskmanager.todoappbackend.modules.task.dto.TaskRequest;
import com.taskmanager.todoappbackend.modules.task.model.Task;
import com.taskmanager.todoappbackend.modules.task.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class TaskService {
    private final TaskRepository taskRepository;

    // CREATE
    public Task createTask(TaskRequest request, String userId) {
        // Initialize with the no-args constructor and use setters
        Task task = new Task();
        task.setUserId(userId);
        task.setTitle(request.title());
        task.setDescription(request.description());
        task.setCompleted(request.completed());
        // createdAt and updatedAt are handled automatically by Mongo Auditing

        return taskRepository.save(task);
    }

    // READ (Get All)
    public List<Task> getAllTasks(String userId) {
        return taskRepository.findByUserId(userId);
    }

    // READ (Get One by ID)
    public Task getTaskById(String id, String userId) {
        return taskRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new NoSuchElementException("Task not found with id: " + id));
    }

    // UPDATE
    public Task updateTask(String id, TaskRequest request, String userId) {
        Task existingTask = getTaskById(id, userId);

        existingTask.setTitle(request.title());
        existingTask.setDescription(request.description());
        existingTask.setCompleted(request.completed());

        return taskRepository.save(existingTask);
    }

    // DELETE
    public void deleteTask(String id, String userId) {
        if (!taskRepository.existsByIdAndUserId(id, userId)) {
            throw new NoSuchElementException("Task not found with id: " + id);
        }
        taskRepository.deleteById(id);
    }

}
