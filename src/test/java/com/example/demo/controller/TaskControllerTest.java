package com.example.demo.controller;

import com.example.demo.dto.TaskRequest;
import com.example.demo.dto.TaskResponse;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.service.TaskService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Standalone MockMvc test: it does not load the Spring context, so it is fast
 * and does not depend on Spring Boot test-slice package names.
 */
@ExtendWith(MockitoExtension.class)
class TaskControllerTest {

    @Mock
    private TaskService service;

    @InjectMocks
    private TaskController controller;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver())
                .build();
    }

    @Test
    void list_returns200WithPage() throws Exception {
        var page = new PageImpl<>(
                List.of(new TaskResponse(1L, "Study", "desc", false, Instant.now())),
                PageRequest.of(0, 10),
                1
        );
        when(service.findAll(isNull(), any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].title").value("Study"))
                .andExpect(jsonPath("$.totalElements").value(1));

        verify(service).findAll(isNull(), any(Pageable.class));
    }

    @Test
    void list_withCompletedFilter_passesFilterToService() throws Exception {
        var page = new PageImpl<>(
                List.of(new TaskResponse(2L, "Done", null, true, Instant.now())),
                PageRequest.of(0, 5),
                1
        );
        when(service.findAll(eq(true), any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/tasks")
                        .param("completed", "true")
                        .param("page", "0")
                        .param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(2))
                .andExpect(jsonPath("$.content[0].completed").value(true))
                .andExpect(jsonPath("$.size").value(5));

        verify(service).findAll(eq(true), any(Pageable.class));
    }

    @Test
    void getById_returns200() throws Exception {
        when(service.findById(1L))
                .thenReturn(new TaskResponse(1L, "Study", "desc", false, Instant.now()));

        mockMvc.perform(get("/tasks/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Study"));
    }

    @Test
    void getById_returns404WhenMissing() throws Exception {
        when(service.findById(99L)).thenThrow(new ResourceNotFoundException("Task not found with id 99"));

        mockMvc.perform(get("/tasks/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Task not found with id 99"));
    }

    @Test
    void create_returns201() throws Exception {
        when(service.create(any(TaskRequest.class)))
                .thenReturn(new TaskResponse(1L, "New", null, false, Instant.now()));

        mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"New\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void create_returns400WhenTitleBlank() throws Exception {
        mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"  \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Validation failed"))
                .andExpect(jsonPath("$.fields.title").exists());
    }

    @Test
    void create_returns400WhenJsonMalformed() throws Exception {
        mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{invalid-json"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void update_returns200() throws Exception {
        when(service.update(eq(1L), any(TaskRequest.class)))
                .thenReturn(new TaskResponse(1L, "Updated", null, true, Instant.now()));

        mockMvc.perform(put("/tasks/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Updated\",\"completed\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.completed").value(true));
    }

    @Test
    void update_returns400WhenTitleBlank() throws Exception {
        mockMvc.perform(put("/tasks/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"\",\"completed\":true}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Validation failed"))
                .andExpect(jsonPath("$.fields.title").exists());
    }

    @Test
    void update_returns404WhenMissing() throws Exception {
        when(service.update(eq(99L), any(TaskRequest.class)))
                .thenThrow(new ResourceNotFoundException("Task not found with id 99"));

        mockMvc.perform(put("/tasks/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Updated\",\"completed\":true}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Task not found with id 99"));
    }

    @Test
    void delete_returns204() throws Exception {
        mockMvc.perform(delete("/tasks/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void delete_returns404WhenMissing() throws Exception {
        doThrow(new ResourceNotFoundException("Task not found with id 1")).when(service).delete(1L);

        mockMvc.perform(delete("/tasks/1"))
                .andExpect(status().isNotFound());
    }
}