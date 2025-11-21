package com.example.predictionapp.grade;

import com.example.predictionapp.auth.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GradePredictionHistoryRepository extends JpaRepository<GradePredictionHistory, Long> {
    List<GradePredictionHistory> findByUser(User user);
}
