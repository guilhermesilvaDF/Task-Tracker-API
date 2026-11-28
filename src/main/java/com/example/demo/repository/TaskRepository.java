package com.example.demo.repository;

import com.example.demo.model.Task;
<<<<<<< HEAD
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<Task, Long> {

    Page<Task> findByCompleted(boolean completed, Pageable pageable);
=======
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long>{

    List<Task> findByCompletedTrue();
    List<Task> findByCompletedFalse();
>>>>>>> 12d89711443dd0eafe7460cd74c54b3365843e64
}
