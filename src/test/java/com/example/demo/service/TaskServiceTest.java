package com.example.demo.service;

import com.example.demo.dto.TaskRequest;
import com.example.demo.dto.TaskResponse;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.model.Task;
import com.example.demo.repository.TaskRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository repository;

    @InjectMocks
    private TaskService service;

    private Task task(Long id, String title, boolean completed) {
        Task t = new Task();
        t.setId(id);
        t.setTitle(title);
        t.setCompleted(completed);
        return t;
    }

    @Test
    void findById_returnsTask() {
        when(repository.findById(1L)).thenReturn(Optional.of(task(1L, "Study", false)));

        TaskResponse result = service.findById(1L);

        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.title()).isEqualTo("Study");
    }

    @Test
    void findById_throwsWhenMissing() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void findAll_withoutFilter_usesFindAll() {
        Pageable pageable = PageRequest.of(0, 10);
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(task(1L, "A", false))));

        Page<TaskResponse> page = service.findAll(null, pageable);

        assertThat(page.getContent()).hasSize(1);
        verify(repository, never()).findByCompleted(anyBoolean(), any());
    }

    @Test
    void findAll_withFilter_usesFindByCompleted() {
        Pageable pageable = PageRequest.of(0, 10);
        when(repository.findByCompleted(true, pageable))
                .thenReturn(new PageImpl<>(List.of(task(2L, "Done", true))));

        Page<TaskResponse> page = service.findAll(true, pageable);

        assertThat(page.getContent()).extracting(TaskResponse::completed).containsOnly(true);
    }

    @Test
    void create_savesAndReturnsTask() {
        when(repository.save(any(Task.class))).thenAnswer(inv -> {
            Task t = inv.getArgument(0);
            t.setId(5L);
            return t;
        });

        TaskResponse result = service.create(new TaskRequest("New", "desc", false));

        assertThat(result.id()).isEqualTo(5L);
        assertThat(result.title()).isEqualTo("New");
        assertThat(result.description()).isEqualTo("desc");
    }

    @Test
    void update_changesFields() {
        Task existing = task(1L, "Old", false);
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);

        TaskResponse result = service.update(1L, new TaskRequest("Updated", "d", true));

        assertThat(result.title()).isEqualTo("Updated");
        assertThat(result.completed()).isTrue();
    }

    @Test
    void update_throwsWhenMissing() {
        when(repository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(1L, new TaskRequest("x", null, false)))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(repository, never()).save(any());
    }

    @Test
    void delete_removesExistingTask() {
        Task existing = task(1L, "A", false);
        when(repository.findById(1L)).thenReturn(Optional.of(existing));

        service.delete(1L);

        verify(repository).delete(existing);
    }

    @Test
    void delete_throwsWhenMissing() {
        when(repository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.delete(1L)).isInstanceOf(ResourceNotFoundException.class);
        verify(repository, never()).delete(any());
    }
}
