package com.alkemi.arpap.service;

import static com.alkemi.arpap.conf.Constants.CURVE_POOL_URL;
import static com.alkemi.arpap.service.CoinGeckoApiService.mapper;
import static com.alkemi.arpap.util.NetworkingUtil.getStringFromUrl;
import com.fasterxml.jackson.databind.JsonNode;

public class CurveApiService {

    public JsonNode getPoolInfo() throws Exception {
        return mapper.readTree(getStringFromUrl(CURVE_POOL_URL)).get("data").get("poolData");
    }
}
