package com.alkemi.arpap;

import static com.alkemi.arpap.conf.Constants.ids;
import com.alkemi.arpap.service.CoinGeckoApiService;
import com.alkemi.arpap.service.CurveApiService;
import com.alkemi.arpap.util.FileService;
import static com.alkemi.arpap.util.FileService.writeFile;
import com.alkemi.arpap.service.YahooFinanceApiService;
import com.alkemi.arpap.service.ZapperApiService;
import com.fasterxml.jackson.databind.JsonNode;
import com.litesoftwares.coingecko.domain.Coins.CoinFullData;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.TimeZone;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Start {

    static CurveApiService curveApi;
    static CoinGeckoApiService geckoApi;
    static ZapperApiService zapperApi;
    static YahooFinanceApiService yahooApi;
    static FileService fs;
    static SimpleDateFormat sdf = new SimpleDateFormat("EEE, MMM d, yyyy hh:mm:ss a z");

    public static void main(String[] args) throws Exception {
        init();
        runReports();

        /*  still need
Bitcoin Price growth
Weighted top 10 crypto price change since Jan
Real Estate
Corporate Bonds */
    }

    private static void runReports() {
//        postSlackMessage("ARPAP reports running now");
        try {
//            printCoinGeckoReport();
//            printCrvCvxReport();
//            printCurveReport();
//            printZapperAccountBalancesReport();
            printYahooFinanceReport();
        } catch (IOException iOException) {
            Logger.getLogger(Start.class.getName()).log(Level.SEVERE, null, iOException);
        } catch (Exception ex) {
            Logger.getLogger(Start.class.getName()).log(Level.SEVERE, null, ex);
        } finally {
            geckoApi.shutdown();
        }

    }

    public static void init() {
        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
        curveApi = new CurveApiService();
        geckoApi = new CoinGeckoApiService();
        zapperApi = new ZapperApiService();
        yahooApi = new YahooFinanceApiService();
        fs = new FileService();
    }

    private static void printYahooFinanceReport() throws Exception {
        String report = "printYahooFinanceDetail";
        final Double balances = yahooApi.getSNP();
        report += "\r\n" + "S&P500:" + balances;
        final Double russel = yahooApi.getRussel2000();
        report += "\r\n" + "Russel2000:" + russel;
        final Double goldPriceInUsd = yahooApi.getGold();
        report += "\r\n" + "goldPriceInUSD:" + goldPriceInUsd;
        writeFile("YahooFinance." + new Date().getTime() + ".report.txt", report);
    }

    private static void printCrvCvxReport() throws Exception {
        String report = "CvXcrvPrices";
        final List<List<Double>> prices = zapperApi.getCrvCvxPrices();
        report += "\r\n" + (String.format("%40s %40s", "UTCcode", "USDPrice"));
        for (List<Double> list : prices) {
            report += "\r\n" + (String.format("%40s %40f", sdf.format(list.get(0)), list.get(1)));
        }
        writeFile("CvXcrvPrices." + new Date().getTime() + ".raw.txt", prices.toString());
        writeFile("CvXcrvPrices." + new Date().getTime() + ".report.txt", report);
    }

    private static void printZapperAccountBalancesReport() throws Exception {
        String report = "printZapperAccountSummary";
        final String balances = zapperApi.getBalances();
        report += "\r\n" + (balances);
        writeFile("ZapperAccountBalances." + new Date().getTime() + ".raw.txt", balances);

    }

    private static void printCurveReport() throws Exception {
        String report = "printCurveDetails";
        JsonNode pools = curveApi.getPoolInfo();
        for (int i = 0; i < pools.size(); i++) {
            report += "\r\n" + ("------------------------------------------------");
            final JsonNode pool = pools.get(i);
            final JsonNode name = pool.get("name");
            final JsonNode usdTotal = pool.get("usdTotal");
            report += "\r\n" + (pool.get("id").asText());
            if (name != null) {
                report += "\r\n" + ("Pool Name " + name);
            }
            report += "\r\n" + ("usdTotal " + usdTotal.asLong());
            report += "\r\n" + (pool.get("coins").size() + " coins in the pool;");
            for (int j = 0; j < pool.get("coins").size(); j++) {
                final JsonNode coinInfo = pool.get("coins").get(j);
                report += "\r\n" + (coinInfo.toString());
            }
        }
        writeFile("CurveDetails." + new Date().getTime() + ".report.txt", report);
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

    private static void printCoinGeckoReport() throws IOException, Exception {
        String report = "printCoinGeckoDetail";
        for (String id : ids) {
            CoinFullData coinById = null;
            try {
                coinById = geckoApi.getCoinById(id);
            } catch (Exception e) {
                e.printStackTrace();
                System.exit(-1);
            }
            report += printCoinDetails(coinById);
        }
        writeFile("CoinGeckoDetail." + new Date().getTime() + ".report.txt", report);
        report = "printCoinGecko";
        final Double allCryptoMarketCap = geckoApi.getAllCryptoMarketCap();
        writeFile("AllCryptoMarketCap." + new Date().getTime() + ".report.txt", "allCryptoMarketCapInUSD:" + allCryptoMarketCap);

    }

    private static String printCoinDetails(CoinFullData ci) {
        String report = "";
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
        return report;
    }

}
