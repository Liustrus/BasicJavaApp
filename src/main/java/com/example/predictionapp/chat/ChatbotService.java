package com.example.predictionapp.chat;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import opennlp.tools.doccat.DoccatFactory;
import opennlp.tools.doccat.DoccatModel;
import opennlp.tools.doccat.DocumentCategorizerME;
import opennlp.tools.doccat.DocumentSample;
import opennlp.tools.doccat.DocumentSampleStream;
import opennlp.tools.util.InputStreamFactory;
import opennlp.tools.util.ObjectStream;
import opennlp.tools.util.PlainTextByLineStream;
import opennlp.tools.util.TrainingParameters;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
@Slf4j
public class ChatbotService {

    private DoccatModel model;

    @PostConstruct
    public void init() {
        try {
            InputStreamFactory isf = () -> {
                InputStream in = getClass().getResourceAsStream("/data/trainingData.txt");
                if (in == null) {
                    throw new IllegalStateException("trainingData.txt not found in /resources/data/");
                }
                return in;
            };

            ObjectStream<String> lineStream =
                    new PlainTextByLineStream(isf, StandardCharsets.UTF_8);
            ObjectStream<DocumentSample> sampleStream =
                    new DocumentSampleStream(lineStream);

            TrainingParameters params = new TrainingParameters();
            params.put(TrainingParameters.ITERATIONS_PARAM, "10");
            params.put(TrainingParameters.CUTOFF_PARAM, "1");

            model = DocumentCategorizerME.train(
                    "lt",                // language code (any string is fine)
                    sampleStream,
                    params,
                    new DoccatFactory()
            );

            log.info("Chatbot OpenNLP model trained successfully");
        } catch (Exception e) {
            log.error("Error training chatbot model", e);
            model = null; // fallback
        }
    }

    public Map<String, Double> categorize(String question) {
        Map<String, Double> result = new LinkedHashMap<>();

        if (model == null) {
            result.put("unknown", 1.0);
            return result;
        }

        DocumentCategorizerME categorizer = new DocumentCategorizerME(model);

        String[] tokens = question.split("\\s+");

        double[] probs = categorizer.categorize(tokens);

        for (int i = 0; i < categorizer.getNumberOfCategories(); i++) {
            String category = categorizer.getCategory(i);
            double prob = probs[i];
            result.put(category, prob);
        }

        return result;
    }
}
