package com.alkemi.arpap.reports;

import static com.alkemi.arpap.conf.Constants.ids;
import static com.alkemi.arpap.reports.BasicReport.writeMetricToDB;
import com.alkemi.arpap.service.CoinGeckoApiService;
import static com.alkemi.arpap.util.FileService.writeFile;
import com.litesoftwares.coingecko.domain.Coins.CoinFullData;
import java.net.NoRouteToHostException;
import java.net.UnknownHostException;
import java.util.Date;
import java.util.List;

public class CoinGeckoReport implements BasicReport {

    static CoinGeckoApiService geckoApi;

    public boolean run() {
        geckoApi = new CoinGeckoApiService();
        Double allCryptoMarketCap = null;
        boolean success = true;
        try {
            allCryptoMarketCap = geckoApi.getAllCryptoMarketCap();
            writeAllCryptoMarketCapToFS(allCryptoMarketCap);
            writeMetricToDB("allCryptoMarketCap", allCryptoMarketCap);
        } catch (UnknownHostException | NoRouteToHostException exception) {
            System.out.println("Network Failure");
            System.out.println(exception.getClass());
            return false;            
        } catch (Exception exception) {
            exception.printStackTrace();
            success = false;
        }
        try {
            writeCoinGeckoDetailToFS();
        } catch (Exception e) {
            e.printStackTrace();
            success = false;
        }
        return success;
    }

    private static void writeAllCryptoMarketCapToFS(Double allCryptoMarketCap) {
        try {
            String report = "printCoinGecko"
                    + "\r\nallCryptoMarketCapInUSD:" + allCryptoMarketCap;
            writeFile("AllCryptoMarketCap." + new Date().getTime() + ".report.txt", report);
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    private static void writeCoinGeckoDetailToFS() {
        try {
            String report = "printCoinGeckoDetail";
            for (String id : ids) {
                CoinFullData ci = null;
                try {
                    ci = geckoApi.getCoinById(id, false, false, true, false, false, false);
                    if (id.equals("bitcoin")) {
                        final Double bitcoinPrice = ci.getMarketData().getCurrentPrice().get("usd");
                        writeMetricToDB("BitcoinPrice", bitcoinPrice);
                    }
                    Thread.sleep(10000);
                } catch (Exception e) {
                    System.out.println(e.getLocalizedMessage());
                }
                if (ci != null) {
                    report += printCoinDetails(ci);
                } else {
                    System.out.println("problem with " + id);
                }
            }
            writeFile("CoinGeckoDetail." + new Date().getTime() + ".report.txt", report);
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    private static double getVolatility(CoinFullData ci, int days) {
        try {
            final List<List<Double>> dailyData = geckoApi.getOHLC(ci.getId(), days);
            double totalVariance = 0;
            int c = 0;
            for (List<Double> dd : dailyData) {
                //take avg of 4 data points per day
                final Double open = dd.get(1);
                final Double high = dd.get(2);
                final Double low = dd.get(3);
                final Double close = dd.get(4);
                final Double avg = (open + close + high + low) / 4d;
                // calc 4 variances + avg variance
                final Double dOpen = Math.pow((open - avg) / open * 100d, 2d);
                final Double dHigh = Math.pow((high - avg) / open * 100d, 2d);
                final Double dLow = Math.pow((low - avg) / open * 100d, 2d);
                final Double dClose = Math.pow((close - avg) / open * 100d, 2d);
                final Double avgD = dOpen + dHigh + dLow + dClose / 4d;
                // sum avg variance per day
                totalVariance += avgD;
            }
            // take avg of daily avg variances
            final double avgVariance = totalVariance / (dailyData.size());
            // sqrt of this is Beta aka Volatility
            final double volatility = Math.sqrt(avgVariance);
            return volatility;
        } catch (Exception exception) {
            exception.printStackTrace();
            return 0d;
        }
    }

    private static String printCoinDetails(CoinFullData ci) {
        String report = "";
        try {
            report += "\r\n" + ("--------------------------------------------------------------");
            report += "\r\n" + (String.format("%30s %30s", "LastUpdated", ci.getMarketData().getLastUpdated()));
            report += "\r\n" + (String.format("%30s %30s", "Name", ci.getName()));
            report += "\r\n" + (String.format("%30s %30s", "Rank", ci.getCoingeckoRank()));
            report += "\r\n" + (String.format("%30s %30s", "getCategories", ci.getCategories().size()));
            report += "\r\n" + (String.format("%30s %30f", "CurrentPrice", ci.getMarketData().getCurrentPrice().get("usd")));
            report += "\r\n" + (String.format("%30s %30f", "AllTimeHigh", ci.getMarketData().getAth().get("usd")));
            report += "\r\n" + (String.format("%30s %30f", "AllTimeHigh%", ci.getMarketData().getAthChangePercentage().get("usd")));
            report += "\r\n" + (String.format("%30s %30f", "MarketCap", ci.getMarketData().getMarketCap().get("usd")));
            report += "\r\n" + (String.format("%30s %30f", "TotalSupply", ci.getMarketData().getTotalSupply()));
            report += "\r\n" + (String.format("%30s %30s", "TotalVolume", ci.getMarketData().getTotalVolume().get("usd")));
            report += "\r\n" + (String.format("%30s %30f", "CirculatingSupply", ci.getMarketData().getCirculatingSupply()));
            report += "\r\n" + (String.format("%30s %30f", "PriceDltaOver200d", ci.getMarketData().getPriceChangePercentage200d()));
            report += "\r\n" + (String.format("%30s %30f", "365DayVolatility", getVolatility(ci, 365)));
            report += "\r\n" + (String.format("%30s %30f", "30DayVolatility", getVolatility(ci, 30)));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return report;
    }
}
