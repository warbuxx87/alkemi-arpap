package com.alkemi.arpap.reports;

import static com.alkemi.arpap.util.FileService.writeFile;
import com.alkemi.arpap.service.YahooFinanceApiService;
import java.util.Date;
import org.bson.Document;

public class YahooReport implements BasicReport {

    static YahooFinanceApiService yahooApi;

    public boolean run() {
        try {
            yahooApi = new YahooFinanceApiService();
            final Double snp = yahooApi.getSNP();
            final Double gold = yahooApi.getGold();
            final Double russel2000 = yahooApi.getRussel2000();
            final Double hybIDX = yahooApi.getHybIDX();
            final Double djusre = yahooApi.getDJUSRE();
            writeToFS(snp, russel2000, gold, hybIDX, djusre);
            writeToDB(snp, russel2000, gold, hybIDX, djusre);
            return true;
        } catch (Exception exception) {
            exception.printStackTrace();
            return false;
        }
    }

    private static void writeToDB(final Double snp, final Double russel2000, final Double gold, final Double hybIDX, final Double djusre) {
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
    }

    private static void writeToFS(final Double snp, final Double russel2000, final Double gold, final Double hybIDX, final Double djusre) {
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
    }

}
