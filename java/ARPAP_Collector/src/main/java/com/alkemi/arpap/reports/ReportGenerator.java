package com.alkemi.arpap.reports;

public class ReportGenerator {

    public static void run() throws Exception {

//        postSlackMessage("ARPAP reports running now");
//        new CoinGeckoReport().run();
//        new CurveReport().run();
//        new ZapperReport().run();
//        new YahooReport().run();
        new YahooReport().runDeltaReport("July 31 2022", "Aug17 2022");
    }

}
