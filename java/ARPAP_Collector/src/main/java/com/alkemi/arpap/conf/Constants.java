package com.alkemi.arpap.conf;

public class Constants {

    public static final int OFFSET = 100;
    public static final double TEN_TO_18 = Math.pow(10, 18);
    public static final int BLOCK_OF_FIRST_DEPOSIT = 11560575;

    public static final String DIVIDER = "=======================================================================================";

    //ETH Addresses
    public static final String ALK_CONTRACT_ADDRESS = "0x6c16119b20fa52600230f074b349da3cb861a7e3";
    public static final String WETH_CONTRACT_ADDRESS = "0x1f52453b32bfab737247114d56d756a6c37dd9ef";
    public static final String USDC_CONTRACT_ADDRESS = "0xa0b86991c6218b36c1d19d4a2e9eb0ce3606eb48";
    public static final String DAI_CONTRACT_ADDRESS = "0x6b175474e89094c44da98b954eedeac495271d0f";
    public static final String WBTC_CONTRACT_ADDRESS = "0x2260fac5e5542a773aa44fbcfedf7c193bc2c599";
    public static final String FUND_ADDRESS = "0xe618222a146f6a6e77efddfcabb9b0b8fdd88a93";
    public static final String CVX_CRV_TOKEN_ADDRESS = "***REMOVED***";

    //URLS
    public static final String COINGECKO_OLCH_URL = "https://api.coingecko.com/api/v3/coins/{0}/ohlc?vs_currency={1}&days={2}";
    public static final String COINGECKO_GLOBAL_URL = "https://api.coingecko.com/api/v3/global";
    public static final String COINGECKO__URL = "https://api.coingecko.com/api/v3/global";
    public static final String CURVE_POOL_URL = "https://api.curve.fi/api/getPools/ethereum/main";
    public static final String ZAPPER_API_URL = "https://api.zapper.fi/v2/";
    public static final String YAHOO_FINANCE_API_URL = "https://query2.finance.yahoo.com";
    public static final String YAHOO_FINANCE_CHART_URL = "/v8/finance/chart/%5E";
    public static final String YAHOO_FINANCE_GOLD_URL = "/v10/finance/quoteSummary/GC=F?modules=price";

    // Assets for Yahoo Finance
    public static final String SNP_500_IDX = "GSPC";
    public static final String RUSSEL2000_IDX = "RUT";
    public static final String SNP_HIGH_BOND_IDX = "SP500BDT"; // better LF98TRUU:IND
    public static final String DJUSRE_IDX = "DJUSRE";

    // API Keys
    public static final String ZAPPER_API_KEY = "***REMOVED***";
    public static final String SLACK_ARKANA_TOKEN_ID = "***REMOVED***";
    public static final String ZAPPER_PUBLIC_KEY = "0x123ceac83c6d5110671f09e96c0f8076ce4bc839"; // not used - but free

    // Coins
    public static final String ALK_COIN_NAME = "alkemi-network-dao-token";
    public static final String[] ids = new String[]{
        "usd-coin", "dai", "mim", "true-usd", "neutrino", "paxos-standard",
        "tether", "pusd", "usdd", "dola-usd", "frax"
    };

    // Curve Pools
    public static final String CURVE_POOL_IDS = "'0','25'";

    // DB
    public static final String MONGO_DB_NAME = "mongo-alkemi-arpap";
    public static final String MONGO_URL = "mongodb://localhost:27017";

}
