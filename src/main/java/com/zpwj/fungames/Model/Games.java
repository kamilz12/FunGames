package com.zpwj.fungames.Model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

import java.util.List;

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
    private Double rating;

    @ManyToOne
    @JoinColumn(name = "genre_id")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Genres genre;

    @ManyToOne
    @JoinColumn(name = "platform_id")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Platforms platform;

    @OneToMany(mappedBy = "game", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "game"})
    private List<Review> reviews;
}
