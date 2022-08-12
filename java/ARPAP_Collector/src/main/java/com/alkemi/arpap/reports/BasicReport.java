package com.alkemi.arpap.reports;

import com.alkemi.arpap.db.MongoService;
import com.alkemi.arpap.util.FileService;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.text.SimpleDateFormat;
import java.util.TimeZone;

public class BasicReport {

    static MongoService ms;
    static FileService fs;
    static SimpleDateFormat sdf = new SimpleDateFormat("EEE, MMM d, yyyy hh:mm:ss a z");
    final static ObjectMapper mapper = new ObjectMapper();

    public static void init() {
        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
        fs = new FileService();
        ms = new MongoService();
    }

}
