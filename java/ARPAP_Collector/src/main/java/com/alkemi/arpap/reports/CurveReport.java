package com.alkemi.arpap.reports;

import static com.alkemi.arpap.conf.Constants.CURVE_POOL_IDS;
import com.alkemi.arpap.service.CurveApiService;
import static com.alkemi.arpap.util.FileService.writeFile;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.Date;

public class CurveReport extends BasicReport {

    static CurveApiService curveApi;

    public CurveReport() {
        curveApi = new CurveApiService();
    }

    public static void run() {
        try {
            String report = "printCurveDetails";
            JsonNode pools = curveApi.getPoolInfo();
            for (int i = 0; i < pools.size(); i++) {
                final JsonNode pool = pools.get(i);
//                if (CURVE_POOL_IDS.contains("'" + pool.get("id").asText() + "'")) {
                    report += "\r\n" + ("------------------------------------------------");
                    final JsonNode name = pool.get("name");
                    final JsonNode usdTotal = pool.get("usdTotal");
                    report += "\r\n" + (pool.get("id").asText());
                    if (name != null) {
                        report += "\r\n" + ("Pool Name " + name);
                    }
                    report += "\r\n" + ("usdTotal " + usdTotal.asLong());
                    report += "\r\n" + (pool.get("coins").size() + " coins in the pool;");
                    for (int j = 0; j < pool.get("coins").size(); j++) {
                        final JsonNode coinInfo = pool.get("coins").get(j);
                        report += "\r\n" + (coinInfo.toString());
                    }
//                }
            }
            writeFile("CurveDetails." + new Date().getTime() + ".report.txt", report);
            System.out.println(report);
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }
}
