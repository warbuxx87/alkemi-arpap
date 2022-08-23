package com.alkemi.arpap.reports;

import com.alkemi.arpap.db.MongoService;
import com.alkemi.arpap.util.FileService;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TimeZone;
import org.bson.Document;

public class BasicReport {

    static MongoService ms;
    static FileService fs;
    static SimpleDateFormat sdf = new SimpleDateFormat("EEE, MMM d, yyyy hh:mm:ss a z");
    final static ObjectMapper mapper = new ObjectMapper();

    public BasicReport() {
        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
        fs = new FileService();
        ms = new MongoService();
    }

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
}
