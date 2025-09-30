package org.tourist.entity;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long Id;

    private int rating;

    private String commit;

    private LocalDate createdAt;

    private String userName;
    private Long userId;

    @ManyToOne
    @JoinColumn(name = "des_Id")
    private Destination destination;
}
