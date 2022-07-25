package com.alkemi.arpap.service;

import static com.alkemi.arpap.conf.Constants.YAHOO_FINANCE_API_URL;
import static com.alkemi.arpap.service.CoinGeckoApiService.mapper;
import static com.alkemi.arpap.util.NetworkingUtil.getStringFromUrl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.litesoftwares.coingecko.impl.CoinGeckoApiClientImpl;
import java.util.List;

public class YahooFinanceApiService extends CoinGeckoApiClientImpl {

    final static ObjectMapper mapper = new ObjectMapper();

    public JsonNode getSNP() throws Exception {
        JsonNode json = mapper.readTree(getStringFromUrl(YAHOO_FINANCE_API_URL));
        List<JsonNode> map = mapper.readValue(json.get("chart").get("result").toString(), new TypeReference<List<JsonNode>>() {
        });
        return map.get(0).get("meta");
    }

}
