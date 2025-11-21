package com.example.predictionapp.grade;

import com.example.predictionapp.auth.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/grades")
@RequiredArgsConstructor
public class GradePredictionController {

    private final GradePredictionService predictionService;
    private final GradePredictionHistoryRepository historyRepository;
    private final UserRepository userRepository;

    @PostMapping("/predict")
    public ResponseEntity<GradePredictionResponse> predict(@RequestBody GradePredictionRequest request,
                                                           Principal principal) {
        String grade = predictionService.predictGrade(request);

        var user = userRepository.findByUsername(principal.getName()).orElseThrow();

        GradePredictionHistory history = GradePredictionHistory.builder()
                .attendance(request.getAttendance())
                .assignments(request.getAssignments())
                .midterm(request.getMidterm())
                .finalExam(request.getFinalExam())
                .predictedGrade(grade)
                .createdAt(LocalDateTime.now())
                .user(user)
                .build();

        historyRepository.save(history);

        return ResponseEntity.ok(new GradePredictionResponse(grade));
    }

    @GetMapping("/history")
    public List<GradePredictionHistory> history(Principal principal) {
        var user = userRepository.findByUsername(principal.getName()).orElseThrow();
        return historyRepository.findByUser(user);
    }
}
