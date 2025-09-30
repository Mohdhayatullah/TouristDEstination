package org.tourist.entity;

import jakarta.persistence.*;
import lombok.Builder;
import lombok.Data;

@Entity
@Data
@Table(name = "user_detail")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long Id;
    @Column(name = "user_name" ,unique = true)
    private String name;

    @Column(name = "user_email")
    private String email;

    @Column(name = "mobile_number")
    private String phone;

    @Column(unique = true)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @Column(nullable = false)
    boolean enabled;

    String otp;

    @Column(name = "photo_url")
    private String photoUrl;

}
