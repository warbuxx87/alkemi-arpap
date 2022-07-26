package com.alkemi.arpap.service;

import static com.alkemi.arpap.conf.Constants.RUSSEL2000_NAME;
import static com.alkemi.arpap.conf.Constants.SNP_NAME;
import static com.alkemi.arpap.conf.Constants.YAHOO_FINANCE_API_URL;
import static com.alkemi.arpap.conf.Constants.YAHOO_FINANCE_CHART_URL;
import static com.alkemi.arpap.conf.Constants.YAHOO_FINANCE_GOLD_URL;
import static com.alkemi.arpap.util.NetworkingUtil.getStringFromUrl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.litesoftwares.coingecko.impl.CoinGeckoApiClientImpl;
import java.util.List;

public class YahooFinanceApiService extends CoinGeckoApiClientImpl {

    final static ObjectMapper mapper = new ObjectMapper();

    public Double getRussel2000() throws Exception {
        JsonNode json = mapper.readTree(getStringFromUrl(YAHOO_FINANCE_API_URL + YAHOO_FINANCE_CHART_URL + RUSSEL2000_NAME));
        Double map = mapper.readValue(json.get("chart").get("result").get(0).get("meta").get("regularMarketPrice").toString(), new TypeReference<Double>() {
        });
        return map;
    }

    public Double getSNP() throws Exception {
        JsonNode json = mapper.readTree(getStringFromUrl(YAHOO_FINANCE_API_URL + YAHOO_FINANCE_CHART_URL + SNP_NAME));
        Double map = mapper.readValue(json.get("chart").get("result").get(0).get("meta").get("regularMarketPrice").toString(), new TypeReference<Double>() {
        });
        return map;
    }

    public Double getGold() throws Exception {
        JsonNode json = mapper.readTree(getStringFromUrl(YAHOO_FINANCE_API_URL + YAHOO_FINANCE_GOLD_URL));
        JsonNode result = json.get("quoteSummary").get("result").get(0).get("price").get("regularMarketPrice").get("raw");
        Double map = mapper.readValue(result.toString(), new TypeReference<Double>() {
        });
        return map;
    }

}
