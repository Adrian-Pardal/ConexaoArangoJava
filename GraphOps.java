package org.example;

import com.arangodb.ArangoCollection;
import com.arangodb.ArangoCursor;
import com.arangodb.ArangoDatabase;
import com.arangodb.model.DocumentCreateOptions;
import org.example.models.*;

import java.util.HashMap;
import java.util.Map;
public class GraphOps {


    // ---------- INSERÇÃO DE DOCUMENTOS ----------
    public static void insertAluno(ArangoDatabase db, Aluno aluno) {
        ArangoCollection col = db.collection("Aluno");
        String key = aluno.get_key();
        if (key != null && col.documentExists(key)) {
            col.updateDocument(key, aluno);
            System.out.println("Aluno atualizado: " + key);
        } else {
            col.insertDocument(aluno);
            System.out.println("Aluno inserido: " + (key != null ? key : "(gerado)"));
        }
    }

    public static void insertProfessor(ArangoDatabase db, Professor professor) {
        ArangoCollection col = db.collection("Professor");
        String key = professor.get_key();
        if (key != null && col.documentExists(key)) {
            col.updateDocument(key, professor);
            System.out.println("Professor atualizado: " + key);
        } else {
            col.insertDocument(professor);
            System.out.println("Professor inserido: " + (key != null ? key : "(gerado)"));
        }
    }

    public static void insertTurma(ArangoDatabase db, Turma turma) {
        ArangoCollection col = db.collection("Turma");
        String key = turma.get_key();
        if (key != null && col.documentExists(key)) {
            col.updateDocument(key, turma);
            System.out.println("Turma atualizada: " + key);
        } else {
            col.insertDocument(turma);
            System.out.println("Turma inserida: " + (key != null ? key : "(gerado)"));
        }
    }

    // ---------- INSERÇÃO DE ARESTAS ----------
    public static void insertMatricula(ArangoDatabase db, Matricula m) {
        ArangoCollection col = db.collection("matriculado");
        col.insertDocument(m, new DocumentCreateOptions());
        System.out.println("Matricula inserida: " + m.getFrom() + " -> " + m.getTo());
    }

    public static void insertLeciona(ArangoDatabase db, Leciona l) {
        ArangoCollection col = db.collection("leciona");
        col.insertDocument(l, new DocumentCreateOptions());
        System.out.println("Leciona inserida: " + l.getFrom() + " -> " + l.getTo());
    }

    // ---------- QUERYS ----------

    // Buscar alunos de uma turma (INBOUND via aresta matriculado)
    public static ArangoCursor<Aluno> alunosDaTurma(ArangoDatabase db, String turmaKey) {
        String graph = "escolarGraph";
        String start = "Turma/" + turmaKey;

        String aql = """
                FOR v IN 1..1 INBOUND @start GRAPH @graph
                FILTER IS_SAME_COLLECTION('Aluno', v)
                RETURN v
                """;

        Map<String, Object> bind = new HashMap<>();
        bind.put("start", start);
        bind.put("graph", graph);

        return db.query(aql, Aluno.class, bind, null);
    }

    // Buscar professores que lecionam uma turma (INBOUND via aresta leciona)
    public static ArangoCursor<Professor> professoresDaTurma(ArangoDatabase db, String turmaKey) {
        String graph = "escolarGraph";
        String start = "Turma/" + turmaKey;

        String aql = """
                FOR v IN 1..1 INBOUND @start GRAPH @graph
                FILTER IS_SAME_COLLECTION('Professor', v)
                RETURN v
                """;

        Map<String, Object> bind = new HashMap<>();
        bind.put("start", start);
        bind.put("graph", graph);

        return db.query(aql, Professor.class, bind, null);
    }

    // Buscar turmas de um aluno (OUTBOUND via aresta matriculado)
    public static ArangoCursor<Turma> turmasDoAluno(ArangoDatabase db, String alunoKey) {
        String graph = "escolarGraph";
        String start = "Aluno/" + alunoKey;

        String aql = """
                FOR v IN 1..1 OUTBOUND @start GRAPH @graph
                FILTER IS_SAME_COLLECTION('Turma', v)
                RETURN v
                """;

        Map<String, Object> bind = new HashMap<>();
        bind.put("start", start);
        bind.put("graph", graph);

        return db.query(aql, Turma.class, bind, null);
    }

    // Buscar alunos de um professor (Professor -> Turma -> Aluno)
    public static ArangoCursor<Aluno> alunosDoProfessor(ArangoDatabase db, String professorKey) {
        String graph = "escolarGraph";
        String start = "Professor/" + professorKey;

        String aql = """
                FOR v, e, p IN 1..2 OUTBOUND @start GRAPH @graph
                FILTER IS_SAME_COLLECTION('Aluno', v)
                RETURN v
                """;

        Map<String, Object> bind = new HashMap<>();
        bind.put("start", start);
        bind.put("graph", graph);

        return db.query(aql, Aluno.class, bind, null);
    }
}

