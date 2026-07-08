package com.megamovie.megamovie.model;

import com.megamovie.megamovie.model.enums.ApiType;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "search_history",
        indexes = {
                @Index(name = "idx_title", columnList = "title"),
                @Index(name = "idx_api", columnList = "api"),
                @Index(name = "idx_searched_at", columnList = "searchedAt")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SearchHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 255)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ApiType api;

    @Column(nullable = false)
    private LocalDateTime searchedAt;

    @PrePersist
    protected void onCreate() {
        searchedAt = LocalDateTime.now();
    }
}