package com.alkemi.arpap.reports;

import static com.alkemi.arpap.util.FileService.writeFile;
import java.util.Date;

public class DeltaReport extends BasicReport {

    public String[] metrics = new String[]{
        "S&P500",
        "GoldPriceInUSD",
        "Russel2000",
        "HighYieldBond500",
        "DowJonesUSRealEstate",
        "allCryptoMarketCapInUSD",
        "BitcoinPrice",
        "ArkanaBalance"
    };

    public DeltaReport() {
        super();
    }

    public void run(String firstDateString, String secondDateString) {
        try {
            String report = "printDeltaReport"
                    + String.format("\r\n%23s %23s %23s %23s %23s", "Metric", firstDateString, secondDateString, "Difference", "Growth%");
            for (String metric : metrics) {
                final Double[] values = getDeltaValues(metric, firstDateString, secondDateString);
                report += String.format("\r\n%23s %23f %23f %23f %23f", metric, values[0], values[1], values[2], values[3]);
            }
            writeFile("Deltas." + new Date().getTime() + ".report.txt", report);
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    public Double[] getDeltaValues(String metric, String firstDateString, String secondDateString) {
        Double snp1 = null;
        Double snp2 = null;
        try {
            snp1 = ms.getLastValueOnDate(firstDateString, metric);
            snp2 = ms.getLastValueOnDate(secondDateString, metric);
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println(metric);
            System.out.println(firstDateString);
            System.out.println(secondDateString);
        }
        return new Double[]{snp1, snp2, snp2 - snp1, (snp2 - snp1) / snp2 * 100};
    }

}
