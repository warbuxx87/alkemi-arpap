package com.alkemi.arpap.db;

import static com.mongodb.client.model.Filters.and;
import static com.mongodb.client.model.Filters.eq;
import static com.mongodb.client.model.Filters.gte;
import static com.mongodb.client.model.Filters.lt;
import static com.mongodb.client.model.Filters.lte;
import java.util.ArrayList;
import java.util.Date;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.junit.jupiter.api.Test;

public class MongoServiceTest {

    MongoService ms = new MongoService();

    @Test
    public void testListDatabases() {
        ms.client.listDatabases().into(new ArrayList<>())
                .forEach(db -> System.out.println(db.toJson()));
    }

    @Test
    public void testYahooGetFirst() {
        System.out.println(ms.collection.find().first());
    }

    @Test
    public void testYahooGetAll() {
        ms.collection.find()
                .forEach(doc -> System.out.println(doc.toJson()));
    }

    @Test
    public void testYahooAfterDate() {
        ms.collection.find(gte("timestamp", 1660323897719d))
                .forEach(doc -> System.out.println(doc.toJson()));
    }

    @Test
    public void testYahooAfterDateAndAnd() {
        Bson filter = and(eq("source", "YahooFinancialAPI"), lt("timestamp", 1660323897719d));
        ms.collection.find(filter).forEach(doc -> System.out.println(doc.toJson()));
    }

    @Test
    public void testYahooAndAndDeepLink() {
        Bson filter = and(eq("source", "YahooFinancialAPI"), eq("response.GoldPriceInUSD", 1813.2d));
        ms.collection.find(filter).forEach(doc -> System.out.println(doc.toJson()));
    }

    @Test
    public void testMaxDate() {
        ms.collection.find().sort(new Document("timestamp", -1)).limit(1)
                .forEach(doc -> System.out.println(doc.toJson()));
    }

    @Test
    public void testRussel2000Diff() {
        final Double julyValue = ms.getLastValueOnDate("July 31 2022", "Russel2000");
        final Double Aug17Value = ms.getLastValueOnDate("Aug 17 2022", "Russel2000");
        System.out.println(julyValue);
        System.out.println(Aug17Value);
        final double diff = Aug17Value - julyValue;
        assert (diff == -11.054900000000089d);
    }

    @Test
    public void testGetLastReportOnDate() {
        final Double julyValue = ms.getLastValueOnDate("July 31 2022", "allCryptoMarketCapInUSD");
        final Double Aug17Value = ms.getLastValueOnDate("Aug 17 2022", "allCryptoMarketCapInUSD");
        System.out.println(julyValue);
        System.out.println(Aug17Value);
        final double diff = Aug17Value - julyValue;
        assert (diff == -30000d);
    }

}
