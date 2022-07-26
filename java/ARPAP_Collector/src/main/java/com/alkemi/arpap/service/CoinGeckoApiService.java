package com.alkemi.arpap.service;

import com.alkemi.arpap.conf.Constants;
import static com.alkemi.arpap.util.NetworkingUtil.getStringFromUrl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.litesoftwares.coingecko.impl.CoinGeckoApiClientImpl;
import java.math.BigDecimal;
import java.text.MessageFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import static com.alkemi.arpap.conf.Constants.COINGECKO_OLCH_URL;

public class CoinGeckoApiService extends CoinGeckoApiClientImpl {

    Map<String, BigDecimal> coinPrices = new HashMap<>();
    final static ObjectMapper mapper = new ObjectMapper();

    public Double getAllCryptoMarketCap() throws Exception {
        final String format = Constants.COINGECKO_GLOBAL_URL;
        final String jsonString = getStringFromUrl(format);
        JsonNode json = mapper.readTree(jsonString).get("data").get("total_market_cap").get("usd");
        Double map
                = mapper.readValue(json.toString(), new TypeReference<Double>() {
                }
                );
        return map;
    }

    public List<List<Double>> getOHLC(String id, int days) throws Exception {
        final String format = MessageFormat.format(COINGECKO_OLCH_URL, id, "usd", days);
        final String jsonString = getStringFromUrl(format);
        JsonNode json = mapper.readTree(jsonString);
        List<List<Double>> map
                = mapper.readValue(json.toString(), new TypeReference<List<List<Double>>>() {
                }
                );
        return map;
    }

}
