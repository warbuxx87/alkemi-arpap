package com.alkemi.arpap;

import com.alkemi.arpap.reports.DeltaReport;

public class Start {

    public static void main(String[] args) throws Exception {

//        postSlackMessage("ARPAP reports running now");

// fill DB with latest DB (and write to FS)
//        new CurveReport().run();
//        new ZapperReport().run();
//        new YahooReport().run();
//        new CoinGeckoReport().run();

// write delta reports to FS (from data in DB)
        new DeltaReport().run("July 31 2022", "Aug 17 2022");
        
        // add top10crypto

// zip up reports 
// post in slack
    }
}
