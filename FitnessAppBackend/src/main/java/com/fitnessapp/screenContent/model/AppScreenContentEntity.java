package com.fitnessapp.screenContent.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(
        name = "app_screen_content",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_app_screen_content_screen_key",
                        columnNames = "screen_key"
                )
        }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AppScreenContentEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "screen_key", nullable = false, unique = true, length = 100)
    private String screenKey; //GAME_HOME //EXERCISE_HOME

    @Column(nullable = false, length = 150)
    private String title;

    @Column(name = "sub_title", length = 250)
    private String subTitle;

    @Column(length = 1000)
    private String description;

    @Column(nullable = false)
    @Builder.Default
    private boolean active = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }
}