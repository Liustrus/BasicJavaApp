package com.example.predictionapp.grade;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import weka.classifiers.Classifier;
import weka.classifiers.trees.J48;
import weka.core.*;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
public class GradePredictionService {

    private Classifier classifier;
    private ArrayList<Attribute> attributes;
    private Instances datasetStructure;

    @PostConstruct
    public void init() {
        try {
            attributes = new ArrayList<>();
            attributes.add(new Attribute("attendance"));
            attributes.add(new Attribute("assignments"));
            attributes.add(new Attribute("midterm"));
            attributes.add(new Attribute("finalExam"));

            List<String> gradeValues = List.of("A", "B", "C", "D", "F");
            Attribute gradeAttr = new Attribute("grade", gradeValues);
            attributes.add(gradeAttr);

            datasetStructure = new Instances("grades", attributes, 0);
            datasetStructure.setClassIndex(attributes.size() - 1);

            Instances training = new Instances(datasetStructure);
            addTrainingInstance(training, 90, 90, 90, 90, "A");
            addTrainingInstance(training, 80, 80, 80, 80, "B");
            addTrainingInstance(training, 70, 70, 70, 70, "C");
            addTrainingInstance(training, 60, 60, 60, 60, "D");
            addTrainingInstance(training, 40, 40, 40, 40, "F");

            classifier = new J48();
            classifier.buildClassifier(training);
            log.info("WEKA model trained with {} instances", training.size());
        } catch (Exception e) {
            log.error("Error training WEKA model", e);
        }
    }

    private void addTrainingInstance(Instances training, double a, double as, double m, double f, String grade) {
        double[] values = new double[attributes.size()];
        values[0] = a;
        values[1] = as;
        values[2] = m;
        values[3] = f;
        values[4] = datasetStructure.classAttribute().indexOfValue(grade);
        training.add(new DenseInstance(1.0, values));
    }

    public String predictGrade(GradePredictionRequest req) {
        try {
            double[] vals = new double[attributes.size()];
            vals[0] = req.getAttendance();
            vals[1] = req.getAssignments();
            vals[2] = req.getMidterm();
            vals[3] = req.getFinalExam();
            vals[4] = Utils.missingValue();

            Instance instance = new DenseInstance(1.0, vals);
            instance.setDataset(datasetStructure);

            double resultIndex = classifier.classifyInstance(instance);
            return datasetStructure.classAttribute().value((int) resultIndex);
        } catch (Exception e) {
            log.error("Prediction error", e);
            return "C"; // default
        }
    }
}
