package org.example;

import com.arangodb.ArangoDatabase;
import com.arangodb.entity.EdgeDefinition;
import com.arangodb.entity.CollectionType;
import com.arangodb.model.CollectionCreateOptions;

import java.util.Arrays;

public class GraphSetup {

    public static void createSchoolGraph(ArangoDatabase db) {

        // Nomes das coleções de vértices
        String alunoCol = "Aluno";
        String turmaCol = "Turma";
        String professorCol = "Professor";

        // Nomes das coleções de arestas
        String matriculadoEdge = "matriculado";
        String lecionaEdge = "leciona";

        // Nome do grafo
        String graphName = "escolarGraph";

        try {
            // 1️⃣ Criar/verificar coleções de vértices
            if (!db.collection(alunoCol).exists()) {
                db.createCollection(alunoCol, new CollectionCreateOptions().type(CollectionType.DOCUMENT));
                System.out.println("Criada coleção de documento: " + alunoCol);
            }

            if (!db.collection(turmaCol).exists()) {
                db.createCollection(turmaCol, new CollectionCreateOptions().type(CollectionType.DOCUMENT));
                System.out.println("Criada coleção de documento: " + turmaCol);
            }

            if (!db.collection(professorCol).exists()) {
                db.createCollection(professorCol, new CollectionCreateOptions().type(CollectionType.DOCUMENT));
                System.out.println("Criada coleção de documento: " + professorCol);
            }

            // 2️⃣ Criar/verificar coleções de arestas
            if (!db.collection(matriculadoEdge).exists()) {
                db.createCollection(matriculadoEdge, new CollectionCreateOptions().type(CollectionType.EDGES));
                System.out.println("Criada edge collection: " + matriculadoEdge);
            }

            if (!db.collection(lecionaEdge).exists()) {
                db.createCollection(lecionaEdge, new CollectionCreateOptions().type(CollectionType.EDGES));
                System.out.println("Criada edge collection: " + lecionaEdge);
            }

            // 3️⃣ Definir arestas do grafo
            EdgeDefinition edMat = new EdgeDefinition()
                    .collection(matriculadoEdge)
                    .from(alunoCol)
                    .to(turmaCol);

            EdgeDefinition edLec = new EdgeDefinition()
                    .collection(lecionaEdge)
                    .from(professorCol)
                    .to(turmaCol);

            // 4️⃣ Criar o grafo se não existir
            if (!db.graph(graphName).exists()) {
                db.createGraph(graphName, Arrays.asList(edMat, edLec));
                System.out.println("✔ Grafo criado: " + graphName);
            } else {
                System.out.println("✔ Grafo já existe: " + graphName);
            }

        } catch (Exception e) {
            System.err.println("Erro ao criar/verificar grafo: " + e.getMessage());
        }
    }
}
