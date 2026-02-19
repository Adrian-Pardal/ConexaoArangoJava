package org.example;

import com.arangodb.ArangoDB;
import com.arangodb.ArangoDatabase;

public class ArangoConnection {

    private static final ArangoDB arango = new ArangoDB.Builder()
            .host("127.0.0.1" , 8529)
            .user("developerarango")
            .password("Dev$ArDB").build();

    public static ArangoDatabase getDataBase(String dbName){
        if(!arango.db(dbName).exists()){
            arango.createDatabase(dbName);
        }
        return arango.db(dbName);
    }

    public static void close(){
        arango.shutdown();
    }
}
