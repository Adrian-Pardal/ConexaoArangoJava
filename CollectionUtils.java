package org.example;

import com.arangodb.ArangoDatabase;
import com.arangodb.entity.CollectionEntity;
import com.arangodb.entity.CollectionType;
import com.arangodb.model.CollectionCreateOptions;

// provável para driver 7.x (tente primeiro)
import com.arangodb.model.*;

public class CollectionUtils {


    /** Cria coleção de documento se não existir */
    public static void ensureDocumentCollection(ArangoDatabase db, String name) {
        if (!db.collection(name).exists()) {
            db.createCollection(
                    name,
                    new CollectionCreateOptions().type(CollectionType.DOCUMENT)
            );
            System.out.println("Criada coleção de documento: " + name);
        }
    }

    /** Cria coleção de aresta se não existir */
    public static void ensureEdgeCollection(ArangoDatabase db, String name) {
        if (!db.collection(name).exists()) {
            db.createCollection(
                    name,
                    new CollectionCreateOptions().type(CollectionType.EDGES)
            );
            System.out.println("Criada coleção de aresta: " + name);
        }
    }
}
