package com.alkemi.arpap;

import com.alkemi.arpap.service.CoinGeckoApi;
import com.alkemi.arpap.service.CurveApi;
import com.alkemi.arpap.service.ZapperApi;
import com.fasterxml.jackson.databind.JsonNode;
import com.litesoftwares.coingecko.domain.Coins.CoinFullData;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.TimeZone;

public class Start {

    static CurveApi curveApi;
    static CoinGeckoApi geckoApi;
    static ZapperApi zapperApi;
    static String[] ids;

    static SimpleDateFormat sdf = new SimpleDateFormat("EEE, MMM d, yyyy hh:mm:ss a z");

    public static void main(String[] args) throws Exception {
        init();
        printAllCoinsDetail();
        printPoolDetails();
        printZapperAccountSummary();
        geckoApi.shutdown();
    }

    public static void init() {
        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
        curveApi = new CurveApi();
        geckoApi = new CoinGeckoApi();
        zapperApi = new ZapperApi();
        ids = new String[]{
            //"tile-coin aka  XTC ??

            // OG crypto
            "bitcoin", "ethereum",
            // Stable Coins
            "usd-coin", "dai", "mim", "true-usd", "neutrino", "usdp", "tether",
            // Altcoins
            "dogecoin"
        };
    }

    private static void printZapperAccountSummary() throws Exception {
        final List<List<Double>> prices = zapperApi.getPrices();
        System.out.println(String.format("%40s %40s", "UTCcode", "USDPrice"));
        for (List<Double> list : prices) {
            System.out.println(String.format("%40s %40f", sdf.format(list.get(0)), list.get(1)));
        }
    }

    private static void printPoolDetails() throws Exception {
        JsonNode pools = curveApi.getPoolInfo();
        for (int i = 0; i < pools.size(); i++) {
            System.out.println("------------------------------------------------");
            final JsonNode pool = pools.get(i);
            final JsonNode name = pool.get("name");
            final JsonNode usdTotal = pool.get("usdTotal");
            if (name != null) {
                System.out.println("Pool Name " + name);
            } else {
                System.out.println(pool.get("id"));
            }
            System.out.println("usdTotal " + usdTotal.asLong());
            System.out.println(pool.get("coins").size() + " coins in the pool;");
            for (int j = 0; j < pool.get("coins").size(); j++) {
                final JsonNode coinInfo = pool.get("coins").get(j);
                System.out.println(coinInfo);
            }
        }
    }

    private static void printAllCoinsDetail() {
        for (String id : ids) {
            printCoinDetails(geckoApi.getCoinById(id));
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

    private static void printCoinDetails(CoinFullData ci) {
        System.out.println("--------------------------------------------------------------");
        System.out.println(String.format("%30s %30s", "LastUpdated", ci.getMarketData().getLastUpdated()));
        System.out.println(String.format("%30s %30s", "Name", ci.getName()));
        System.out.println(String.format("%30s %30s", "Rank", ci.getCoingeckoRank()));
        System.out.println(String.format("%30s %30s", "getCategories", ci.getCategories().size()));
        System.out.println(String.format("%30s %30f", "CurrentPrice", ci.getMarketData().getCurrentPrice().get("usd")));
        System.out.println(String.format("%30s %30f", "AllTimeHigh", ci.getMarketData().getAth().get("usd")));
        System.out.println(String.format("%30s %30f", "AllTimeHigh%", ci.getMarketData().getAthChangePercentage().get("usd")));
        System.out.println(String.format("%30s %30f", "MarketCap", ci.getMarketData().getMarketCap().get("usd")));
        System.out.println(String.format("%30s %30f", "TotalSupply", ci.getMarketData().getTotalSupply()));
        System.out.println(String.format("%30s %30s", "TotalVolume", ci.getMarketData().getTotalVolume().get("usd")));
        System.out.println(String.format("%30s %30f", "CirculatingSupply", ci.getMarketData().getCirculatingSupply()));
        System.out.println(String.format("%30s %30f", "PriceDltaOver200d", ci.getMarketData().getPriceChangePercentage200d()));
        System.out.println(String.format("%30s %30f", "365DayVolatility", getVolatility(ci, 365)));
        System.out.println(String.format("%30s %30f", "30DayVolatility", getVolatility(ci, 30)));
    }

}
