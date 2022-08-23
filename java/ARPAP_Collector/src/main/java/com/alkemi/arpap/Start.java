package com.alkemi.arpap;

import com.alkemi.arpap.reports.CoinGeckoReport;
import com.alkemi.arpap.reports.CurveReport;
import com.alkemi.arpap.reports.DeltaReport;
import com.alkemi.arpap.reports.YahooReport;
import com.alkemi.arpap.reports.ZapperReport;
import static com.alkemi.arpap.util.SlackService.postSlackMessage;

public class Start {

    public static void main(String[] args) throws Exception {


// fill DB with latest DB (and write to FS)
//        postSlackMessage("ARPAP reports running now");


//        new CurveReport().run();
//        new ZapperReport().run();
//        new YahooReport().run();
//        new CoinGeckoReport().run();

// write delta reports to FS (from data in DB)
        new DeltaReport().run("July 31 2022", "Aug 17 2022");
        // add all cryptomarketcap
        // add top10crypto
        // add bitcoin
        // add Arkana
// zip up reports 
// post in slack
    }
}
