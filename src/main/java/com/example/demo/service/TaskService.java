package com.example.demo.service;

<<<<<<< HEAD
import com.example.demo.dto.TaskRequest;
import com.example.demo.dto.TaskResponse;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.model.Task;
import com.example.demo.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TaskService {

    private final TaskRepository taskRepository;

    public Page<TaskResponse> findAll(Boolean completed, Pageable pageable) {
        Page<Task> page = (completed == null)
                ? taskRepository.findAll(pageable)
                : taskRepository.findByCompleted(completed, pageable);
        return page.map(TaskResponse::from);
    }

    public TaskResponse findById(Long id) {
        return TaskResponse.from(getOrThrow(id));
    }

    @Transactional
    public TaskResponse create(TaskRequest request) {
        Task task = new Task();
        apply(task, request);
        return TaskResponse.from(taskRepository.save(task));
    }

    @Transactional
    public TaskResponse update(Long id, TaskRequest request) {
        Task task = getOrThrow(id);
        apply(task, request);
        return TaskResponse.from(taskRepository.save(task));
    }

    @Transactional
    public void delete(Long id) {
        taskRepository.delete(getOrThrow(id));
    }

    private Task getOrThrow(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id " + id));
    }

    private void apply(Task task, TaskRequest request) {
        task.setTitle(request.title());
        task.setDescription(request.description());
        task.setCompleted(request.completed());
=======
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.model.Task;
import com.example.demo.repository.TaskRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.*;

@Service
public class TaskService {

    @Autowired
    private TaskRepository taskRepository;


    public Page<Task> findAll(Pageable pageable){
        return taskRepository.findAll(pageable);
    }

    public Task findById(Long id){
        return taskRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Tarefa nao encontrada com o ID " + id));
    }

    public Task save(Task task){
        return taskRepository.save(task);
    }

    public void delete(Long id){
        if(taskRepository.existsById(id)){
            taskRepository.deleteById(id);
        }
        else throw new ResourceNotFoundException("Tarefa nao encontrada com o ID " + id);
    }

    public Task update(Long id, Task newTask){
        Task task = taskRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Tarefa nao encontrada com o ID " + id));

        task.setDescription(newTask.getDescription());
        task.setTitle(newTask.getTitle());
        task.setCompleted(newTask.isCompleted());

        return taskRepository.save(task);
    }

    public List<Task> getDone(){
        return taskRepository.findByCompletedTrue();
    }

    public List<Task> notDoneTasks(){
        return taskRepository.findByCompletedFalse();
>>>>>>> 12d89711443dd0eafe7460cd74c54b3365843e64
    }
}
