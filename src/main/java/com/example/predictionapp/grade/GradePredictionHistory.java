package com.example.predictionapp.grade;

import com.example.predictionapp.auth.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GradePredictionHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private double attendance;
    private double assignments;
    private double midterm;
    private double finalExam;

    private String predictedGrade;
    private String actualGrade; // nullable

    private LocalDateTime createdAt;

    @ManyToOne
    private User user;
}
