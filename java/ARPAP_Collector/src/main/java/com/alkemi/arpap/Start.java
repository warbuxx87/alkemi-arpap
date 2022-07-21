package com.alkemi.arpap;

import static com.alkemi.arpap.conf.Constants.ids;
import com.alkemi.arpap.service.CoinGeckoApi;
import com.alkemi.arpap.service.CurveApi;
import com.alkemi.arpap.service.ZapperApi;
import com.fasterxml.jackson.databind.JsonNode;
import com.litesoftwares.coingecko.domain.Coins.CoinFullData;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.TimeZone;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Start {

    static CurveApi curveApi;
    static CoinGeckoApi geckoApi;
    static ZapperApi zapperApi;
    static Logger logger = LoggerFactory.getLogger(Start.class);
    static SimpleDateFormat sdf = new SimpleDateFormat("EEE, MMM d, yyyy hh:mm:ss a z");

    public static void main(String[] args) throws Exception {
        init();
        printAllCoinsDetail();
//        printPoolDetails();
//        printZapperAccountSummary();
        geckoApi.shutdown();
    }

    public static void init() {
        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
        curveApi = new CurveApi();
        geckoApi = new CoinGeckoApi();
        zapperApi = new ZapperApi();
    }

    private static void printZapperAccountSummary() throws Exception {
        final String balances = zapperApi.getBalances();
        logger.info(balances);

        final List<List<Double>> prices = zapperApi.getPrices();
        logger.info(String.format("%40s %40s", "UTCcode", "USDPrice"));
        for (List<Double> list : prices) {
            logger.info(String.format("%40s %40f", sdf.format(list.get(0)), list.get(1)));
        }
    }

    private static void printPoolDetails() throws Exception {
        JsonNode pools = curveApi.getPoolInfo();
        for (int i = 0; i < pools.size(); i++) {
            logger.info("------------------------------------------------");
            final JsonNode pool = pools.get(i);
            final JsonNode name = pool.get("name");
            final JsonNode usdTotal = pool.get("usdTotal");
            if (name != null) {
                logger.info("Pool Name " + name);
            } else {
                logger.info(pool.get("id").asText());
            }
            logger.info("usdTotal " + usdTotal.asLong());
            logger.info(pool.get("coins").size() + " coins in the pool;");
            for (int j = 0; j < pool.get("coins").size(); j++) {
                final JsonNode coinInfo = pool.get("coins").get(j);
                logger.info(coinInfo.toString());
            }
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

    private static void printAllCoinsDetail() {
        for (String id : ids) {
            CoinFullData coinById = null;
            try {
                coinById = geckoApi.getCoinById(id);
            } catch (Exception e) {
                e.printStackTrace();
                System.exit(-1);
            }
            printCoinDetails(coinById);
        }
    }

    private static void printCoinDetails(CoinFullData ci) {
        logger.info("--------------------------------------------------------------");
        logger.info(String.format("%30s %30s", "LastUpdated", ci.getMarketData().getLastUpdated()));
        logger.info(String.format("%30s %30s", "Name", ci.getName()));
        logger.info(String.format("%30s %30s", "Rank", ci.getCoingeckoRank()));
        logger.info(String.format("%30s %30s", "getCategories", ci.getCategories().size()));
        logger.info(String.format("%30s %30f", "CurrentPrice", ci.getMarketData().getCurrentPrice().get("usd")));
        logger.info(String.format("%30s %30f", "AllTimeHigh", ci.getMarketData().getAth().get("usd")));
        logger.info(String.format("%30s %30f", "AllTimeHigh%", ci.getMarketData().getAthChangePercentage().get("usd")));
        logger.info(String.format("%30s %30f", "MarketCap", ci.getMarketData().getMarketCap().get("usd")));
        logger.info(String.format("%30s %30f", "TotalSupply", ci.getMarketData().getTotalSupply()));
        logger.info(String.format("%30s %30s", "TotalVolume", ci.getMarketData().getTotalVolume().get("usd")));
        logger.info(String.format("%30s %30f", "CirculatingSupply", ci.getMarketData().getCirculatingSupply()));
        logger.info(String.format("%30s %30f", "PriceDltaOver200d", ci.getMarketData().getPriceChangePercentage200d()));
        logger.info(String.format("%30s %30f", "365DayVolatility", getVolatility(ci, 365)));
        logger.info(String.format("%30s %30f", "30DayVolatility", getVolatility(ci, 30)));
    }

}
