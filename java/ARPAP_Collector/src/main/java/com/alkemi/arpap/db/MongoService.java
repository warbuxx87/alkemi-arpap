package com.alkemi.arpap.db;

import static com.alkemi.arpap.conf.Constants.MONGO_DB_NAME;
import static com.alkemi.arpap.conf.Constants.MONGO_URL;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

public class MongoService {

    static MongoClient client;
    static MongoDatabase database;
    static MongoCollection<Document> docs;

    public MongoService() {
        init();
    }

    public static void write(Document doc) {
        docs.insertOne(doc).getInsertedId().asObjectId().getValue();
    }

    public static Document read(String searchParamName, String searchParamValue) {
        return docs.find(new Document(searchParamName, searchParamValue)).first();
    }

    public static void init() {
        client = MongoClients.create(MONGO_URL);
        database = client.getDatabase(MONGO_DB_NAME);
        docs = database.getCollection("YahooFinancialResponses");
    }
}
