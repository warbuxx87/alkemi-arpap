package com.alkemi.arpap.reports;

import static com.alkemi.arpap.util.FileService.writeFile;
import com.alkemi.arpap.service.YahooFinanceApiService;
import java.util.Date;

public class YahooReport extends BasicReport {

    static YahooFinanceApiService yahooApi;

    public YahooReport() {
        yahooApi = new YahooFinanceApiService();
    }

    public static void run() {
        try {
            String report = "printYahooFinanceDetail";
            report += "\r\nS&P500:              " + yahooApi.getSNP();
            report += "\r\nRussel2000:          " + yahooApi.getRussel2000();
            report += "\r\ngoldPriceInUSD:      " + yahooApi.getGold();
            report += "\r\nHighYieldBond500:    " + yahooApi.getHybIDX();
            report += "\r\nDowJonesUSRealEstate:" + yahooApi.getDJUSRE();
            writeFile("YahooFinance." + new Date().getTime() + ".report.txt", report);
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }
}
