package com.example.predictionapp.grade;

import lombok.Data;

@Data
public class GradePredictionRequest {
    private double attendance;
    private double assignments;
    private double midterm;
    private double finalExam;
}
