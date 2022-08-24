package com.alkemi.arpap.reports;

import com.alkemi.arpap.db.MongoService;
import com.alkemi.arpap.util.FileService;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.text.SimpleDateFormat;
import java.util.Date;
import org.bson.Document;

public interface BasicReport {

    final static MongoService ms = new MongoService();
    final static FileService fs = new FileService();
    final static SimpleDateFormat sdf = new SimpleDateFormat("EEE, MMM d, yyyy hh:mm:ss a z");
    final static ObjectMapper mapper = new ObjectMapper();

    public static void writeMetricToDB(String metric, float value) {
        writeMetricToDB(metric, new Double(value));
    }

    public static void writeMetricToDB(String metric, Double value) {
        try {
            Document reportDocument = new Document("timestamp", new Date().getTime())
                    .append(metric, value);
            ms.write(reportDocument);
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    public boolean run();
}
