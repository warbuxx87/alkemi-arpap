package com.alkemi.arpap.reports;

import static com.alkemi.arpap.conf.Constants.CURVE_POOL_IDS;
import com.alkemi.arpap.service.CurveApiService;
import static com.alkemi.arpap.util.FileService.writeFile;
import com.fasterxml.jackson.databind.JsonNode;
import java.net.NoRouteToHostException;
import java.net.UnknownHostException;
import java.util.Date;

public class CurveReport implements BasicReport {

    static CurveApiService curveApi;

    public boolean run() {
        boolean success = false;
        try {
            curveApi = new CurveApiService();
            String report = "printCurveDetails";
            JsonNode pools = curveApi.getPoolInfo();
            for (int i = 0; i < pools.size(); i++) {
                final JsonNode pool = pools.get(i);
                if (CURVE_POOL_IDS.contains("'" + pool.get("id").asText() + "'")) {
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
                }
            }
            writeFile("CurveDetails." + new Date().getTime() + ".report.txt", report);
            return true;
        } catch (UnknownHostException | NoRouteToHostException exception) {
            System.out.println("Network Failure");
            System.out.println(exception.getClass());
            return false;
        } catch (Exception exception) {
            exception.printStackTrace();
            return false;
        }
    }
}
