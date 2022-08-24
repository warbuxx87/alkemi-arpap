package com.alkemi.arpap;

import com.alkemi.arpap.reports.BasicReport;
import com.alkemi.arpap.reports.CoinGeckoReport;
import com.alkemi.arpap.reports.CurveReport;
import com.alkemi.arpap.reports.DeltaReport;
import com.alkemi.arpap.reports.YahooReport;
import com.alkemi.arpap.reports.ZapperReport;
import java.util.Date;

public class Start {

    public static void main(String[] args) throws Exception {
        System.out.println("ARPAP reports running now");
//        postSlackMessage("ARPAP reports running now");
        process(new CurveReport());
        process(new ZapperReport());
        process(new YahooReport());
        process(new CoinGeckoReport());
        process(new DeltaReport());
        // add top10crypto
    }

    public static void process(BasicReport report) throws Exception {
        long start = new Date().getTime();
        System.out.println("Processing " + report);
        boolean success = false;
        while (!success) {
            success = report.run();
            if (!success) {
                System.out.println("Failed in " + (new Date().getTime() - start) + " ms.");
                Thread.sleep(10000);
            }
        }
        System.out.println("Succeeded in " + (new Date().getTime() - start) + " ms.");
    }
}
