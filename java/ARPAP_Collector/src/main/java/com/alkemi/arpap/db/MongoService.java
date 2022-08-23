package com.alkemi.arpap.db;

import static com.alkemi.arpap.conf.Constants.MONGO_DB_NAME;
import static com.alkemi.arpap.conf.Constants.MONGO_URL;
import com.mongodb.client.FindIterable;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import static com.mongodb.client.model.Filters.and;
import static com.mongodb.client.model.Filters.exists;
import static com.mongodb.client.model.Filters.gte;
import static com.mongodb.client.model.Filters.lte;
import java.util.Date;
import org.bson.Document;
import org.bson.conversions.Bson;

public final class MongoService {

    public MongoClient client;
    MongoDatabase database;
    public MongoCollection<Document> collection;

    public MongoService() {
        init();
    }

    public void init() {
        client = MongoClients.create(MONGO_URL);
        database = client.getDatabase(MONGO_DB_NAME);
        collection = database.getCollection(COLLECTION_NAME);
    }
    private static final String COLLECTION_NAME = "YahooFinancialResponses";

    public void write(Document doc) {
        collection.insertOne(doc).getInsertedId().asObjectId().getValue();
    }

    public Document readFirst(String searchParamName, String searchParamValue) {
        return collection.find(new Document(searchParamName, searchParamValue)).first();
    }

    public FindIterable<Document> readAll(String searchParamName, String searchParamValue) {
        return collection.find(new Document(searchParamName, searchParamValue));
    }

    public Double getLastValueOnDate(String dateString, String metric) {
        Bson filter = and(
                and(
                        gte("timestamp", new Date(dateString + " 00:00").getTime()),
                        lte("timestamp", new Date(dateString + " 23:59").getTime())
                ),
                exists(metric)
        );
        return collection.find(filter)
                .sort(new Document("timestamp", -1)).first().getDouble(metric);
    }
}
