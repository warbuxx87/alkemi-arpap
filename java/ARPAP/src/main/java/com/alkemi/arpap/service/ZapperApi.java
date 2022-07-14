package com.alkemi.arpap.service;

import static com.alkemi.arpap.conf.Constants.CVX_CRV_TOKEN_ADDRESS;
import static com.alkemi.arpap.conf.Constants.FUND_ADDRESS;
import static com.alkemi.arpap.conf.Constants.ZAPPER_API_URL;
import static com.alkemi.arpap.util.NetworkingUtil.getStringFromUrl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.litesoftwares.coingecko.impl.CoinGeckoApiClientImpl;
import java.util.List;

public class ZapperApi extends CoinGeckoApiClientImpl {

    final static ObjectMapper mapper = new ObjectMapper();

    public List<List<Double>> getPrices() throws Exception {
        String url = ZAPPER_API_URL + "prices/" + CVX_CRV_TOKEN_ADDRESS
                + "?network=ethereum&timeFrame=year&currency=USD";
        final String jsonString = getStringFromUrl(url);
        JsonNode map
                = mapper.readValue(jsonString, new TypeReference<JsonNode>() {
                }).get("prices");
        List<List<Double>> prices
                = mapper.readValue(map.toString(), new TypeReference<List<List<Double>>>() {
                });
        return prices;
    }

    public List<List<Double>> getBalances() throws Exception {
        String url = ZAPPER_API_URL + "balances?"
                + "addresses%5B%5D=" + FUND_ADDRESS + "&"
                + "networks%5B%5D=ethereum";
        final String jsonString = getStringFromUrl(url);
        List<List<Double>> map
                = mapper.readValue(jsonString, new TypeReference<List<List<Double>>>() {
                }
                );
        return map;
    }

}
