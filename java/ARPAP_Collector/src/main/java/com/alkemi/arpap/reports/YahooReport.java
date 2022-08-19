package com.alkemi.arpap.reports;

import static com.alkemi.arpap.util.FileService.writeFile;
import com.alkemi.arpap.service.YahooFinanceApiService;
import java.util.Date;
import org.bson.Document;

public class YahooReport extends BasicReport {

    static YahooFinanceApiService yahooApi;

    public YahooReport() {
        yahooApi = new YahooFinanceApiService();
        init();
    }

    public Double[] getValues(String metric, String firstDateString, String secondDateString) {
        final Double snp1 = ms.getLastValueOnDate(firstDateString, metric);
        final Double snp2 = ms.getLastValueOnDate(secondDateString, metric);
        return new Double[]{snp1, snp2, snp2 - snp1, (snp2 - snp1) / snp2 * 100};
    }

    public void runDeltaReport(String firstDateString, String secondDateString) {
        try {
            String[] metrics = new String[]{"S&P500", "GoldPriceInUSD", "Russel2000", "HighYieldBond500", "DowJonesUSRealEstate"};
            String report = "printYahooFinanceDetail Deltas"
                    + String.format("\r\n%22s %18s %18s %18s %18s", "Metric", firstDateString, secondDateString, "Difference", "Growth%");
            for (String metric : metrics) {
                final Double[] values = getValues(metric, firstDateString, secondDateString);
                report += String.format("\r\n%22s %18f %18f %18f %18f", metric, values[0], values[1], values[2], values[3]);
            }
            writeFile("YahooFinance." + new Date().getTime() + ".delta.txt", report);
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    public void run() {
        try {
            final Double snp = yahooApi.getSNP();
            final Double gold = yahooApi.getGold();
            final Double russel2000 = yahooApi.getRussel2000();
            final Double hybIDX = yahooApi.getHybIDX();
            final Double djusre = yahooApi.getDJUSRE();
            try {
                String report = "printYahooFinanceDetail";
                report += "\r\nS&P500:               " + snp;
                report += "\r\nRussel2000:           " + russel2000;
                report += "\r\ngoldPriceInUSD:       " + gold;
                report += "\r\nHighYieldBond500:     " + hybIDX;
                report += "\r\nDowJonesUSRealEstate: " + djusre;
                writeFile("YahooFinance." + new Date().getTime() + ".report.txt", report);
            } catch (Exception exception) {
                exception.printStackTrace();
            }
            try {
                Document reportDocument = new Document("timestamp", new Date().getTime())
                        .append("S&P500", snp)
                        .append("Russel2000", russel2000)
                        .append("GoldPriceInUSD", gold)
                        .append("HighYieldBond500", hybIDX)
                        .append("DowJonesUSRealEstate", djusre);
                ms.write(reportDocument);
            } catch (Exception exception) {
                exception.printStackTrace();
            }
        } catch (Exception exception) {
            exception.printStackTrace();
        }

    }

}
