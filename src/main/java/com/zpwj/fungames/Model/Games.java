package com.zpwj.fungames.Model;

import jakarta.persistence.*;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "games")
public class Games {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    private Integer releaseYear;

    @Column
    private Double rating; // 0.0 - 10.0

    @ManyToOne
    @JoinColumn(name = "genre_id")
    private Genres genre;

    @ManyToOne
    @JoinColumn(name = "platform_id")
    private Platforms platform;
}
