package com.alkemi.arpap.reports;

import static com.alkemi.arpap.reports.BasicReport.writeMetricToDB;
import static com.alkemi.arpap.util.FileService.writeFile;
import com.alkemi.arpap.service.ZapperApiService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.Date;
import java.util.List;
import java.util.Scanner;

public class ZapperReport implements BasicReport {

    static ZapperApiService zapperApi;

    public boolean run() {
        String report = "printZapperAccountSummary";
        boolean success = true;
        try {
            zapperApi = new ZapperApiService();
            final String balancesString = zapperApi.getBalances();
            final String balances = balancesString;
            try ( Scanner scanner = new Scanner(balances)) {
                report += "\r\n" + (String.format("%40s %40s", "Type", "USDValue"));
                float totalBalance = 0;
                while (scanner.hasNextLine()) {
                    String line = scanner.nextLine();
                    if (line.startsWith("data:")) {
                        final String jsonEventString = line.substring(5);
                        JsonNode json = mapper.readTree(jsonEventString).get("totals");
                        if (json != null) {
                            List<JsonNode> totals
                                    = mapper.readValue(json.toString(), new TypeReference<List<JsonNode>>() {
                                    });
                            for (JsonNode total : totals) {
                                final Double balance = Double.valueOf(total.get("balanceUSD").toString());
                                totalBalance += balance;
                                report += "\r\n" + (String.format("%40s %40f", total.get("type"), balance));
                            }
                        }
                    }
                }
                report += "\r\n" + (String.format("%40s %40f", "Total", totalBalance));
                writeMetricToDB("ArkanaBalance", totalBalance);
            }
            writeFile("ZapperAccountBalances." + new Date().getTime() + ".report.txt", report);
            writeFile("ZapperAccountBalances." + new Date().getTime() + ".raw.txt", balancesString);
        } catch (Exception exception) {
            exception.printStackTrace();
            success = false;
        }
        try {
            report = "CvXcrvPrices";
            final List<List<Double>> prices = zapperApi.getCrvCvxPrices();
            report += "\r\n" + (String.format("%40s %40s", "UTCcode", "USDPrice"));
            for (List<Double> list : prices) {
                report += "\r\n" + (String.format("%40s %40f", sdf.format(list.get(0)), list.get(1)));
            }
            writeFile("CvXcrvPrices." + new Date().getTime() + ".raw.txt", prices.toString());
            writeFile("CvXcrvPrices." + new Date().getTime() + ".report.txt", report);
        } catch (Exception exception) {
            exception.printStackTrace();
            success = false;
        }
        return success;
    }
}
