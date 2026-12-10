package com.sioms.catalog.entity;


import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "categories")
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false , unique = true ,length = 100)
    private String name;

    @Column(nullable = true , length = 500)
    private String description;

    @Builder.Default
    @Column(nullable = false )
    private Boolean active = true;

    @CreationTimestamp
    @Column(nullable = false , updatable = false)
    private LocalDateTime createdAt ;

    @UpdateTimestamp
    private LocalDateTime updatedAt ;

    @Column(nullable = false , updatable = false)
    private Long createdBy ;

    @Column(nullable = false)
    private Long updatedBy ;

}
