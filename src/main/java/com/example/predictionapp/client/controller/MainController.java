package com.example.predictionapp.client.controller;

import com.example.predictionapp.client.ClientApp;
import com.example.predictionapp.client.HttpClientUtil;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class MainController {

    @FXML private TextField attendanceField;
    @FXML private TextField assignmentsField;
    @FXML private TextField midtermField;
    @FXML private TextField finalExamField;
    @FXML private Label predictionLabel;

    @FXML private TextArea chatArea;
    @FXML private TextField questionField;

    @FXML
    public void onPredict() {
        try {
            double attendance = Double.parseDouble(attendanceField.getText());
            double assignments = Double.parseDouble(assignmentsField.getText());
            double midterm = Double.parseDouble(midtermField.getText());
            double finalExam = Double.parseDouble(finalExamField.getText());

            GradeRequest body = new GradeRequest(attendance, assignments, midterm, finalExam);
            GradeResponse response = HttpClientUtil.postJson(
                    "http://localhost:8080/api/grades/predict",
                    body,
                    ClientApp.SESSION.getToken(),
                    GradeResponse.class
            );
            predictionLabel.setText("Predicted grade: " + response.getPredictedGrade());
        } catch (Exception e) {
            predictionLabel.setText("Error: " + e.getMessage());
        }
    }

    @FXML
    public void onAsk() {
        try {
            String question = questionField.getText();
            String json = HttpClientUtil.getText(
                    "http://localhost:8080/api/chatbot/ask?question=" + java.net.URLEncoder.encode(question, "UTF-8"),
                    ClientApp.SESSION.getToken()
            );
            chatArea.appendText("You: " + question + "\n");
            chatArea.appendText("Bot: " + json + "\n\n"); // keep it simple: just raw json
            questionField.clear();
        } catch (Exception e) {
            chatArea.appendText("Error: " + e.getMessage() + "\n");
        }
    }

    public static class GradeRequest {
        public double attendance, assignments, midterm, finalExam;
        public GradeRequest(double a, double b, double c, double d) {
            this.attendance = a; this.assignments = b; this.midterm = c; this.finalExam = d;
        }
    }

    public static class GradeResponse {
        private String predictedGrade;
        public String getPredictedGrade() { return predictedGrade; }
        public void setPredictedGrade(String predictedGrade) { this.predictedGrade = predictedGrade; }
    }
}
