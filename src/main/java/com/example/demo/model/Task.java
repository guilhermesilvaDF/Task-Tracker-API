package com.example.demo.model;

import jakarta.persistence.*;
<<<<<<< HEAD
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "tasks")
@Getter
@Setter
@NoArgsConstructor
public class Task {
=======
import lombok.Data;
import lombok.Generated;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "tasks")
@Data
public class Task{
>>>>>>> 12d89711443dd0eafe7460cd74c54b3365843e64

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

<<<<<<< HEAD
    @Column(nullable = false)
    private String title;

    @Column(length = 1000)
    private String description;

    @Column(nullable = false)
    private boolean completed;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    void onCreate() {
        this.createdAt = Instant.now();
    }
}
=======
    @NotBlank(message = "O titulo eh obrigatorio")
    private String title;


    private String description;
    private boolean completed;
}
>>>>>>> 12d89711443dd0eafe7460cd74c54b3365843e64
