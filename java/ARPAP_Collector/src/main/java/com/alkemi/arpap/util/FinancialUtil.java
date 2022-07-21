package com.alkemi.arpap.util;

import com.litesoftwares.coingecko.domain.Coins.CoinFullData;
import java.util.List;

public class FinancialUtil {

    public static double getVolatility(List<List<Double>> dailyData, CoinFullData ci, int days) {
        try {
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
}
