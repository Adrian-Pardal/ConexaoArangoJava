package org.example;

import org.example.models.*;
import com.arangodb.ArangoDatabase;

public class Main {

    public static void main(String[] args) {

        // Conexão com o banco "escolarDB"
        ArangoDatabase db = ArangoConnection.getDataBase("escolarDB");

        // ---------- DROP DO GRAFO E COLEÇÕES (limpeza) ----------
        String graphName = "escolarGraph";
        String[] vertexCols = {"Aluno", "Turma", "Professor"};
        String[] edgeCols = {"matriculado", "leciona"}; // ⚠️ corrigido

        try {
            // Remove o grafo, se existir
            if (db.graph(graphName).exists()) {
                db.graph(graphName).drop();
                System.out.println("✔ Grafo removido: " + graphName);
            }

            // Remove collections de vértices
            for (String col : vertexCols) {
                if (db.collection(col).exists()) {
                    db.collection(col).drop();
                    System.out.println("✔ Collection removida: " + col);
                }
            }

            // Remove collections de arestas
            for (String col : edgeCols) {
                if (db.collection(col).exists()) {
                    db.collection(col).drop();
                    System.out.println("✔ Edge collection removida: " + col);
                }
            }

        } catch (Exception e) {
            System.err.println("Erro ao dropar grafo/coleções: " + e.getMessage());
        }

        // ---------- DROP E CRIA GRAFO ----------
        GraphSetup.createSchoolGraph(db);

        // ---------- PROFESSOR ----------
        Professor p1 = new Professor();
        p1.set_key("prof1");
        p1.setNome("Dr. Silva");
        p1.setTitulacao("MSc");
        GraphOps.insertProfessor(db, p1);

        // ---------- TURMAS ----------
        Turma t1 = new Turma();
        t1.set_key("turma1");
        t1.setCodigo("MAT101");
        t1.setDisciplina("Matemática");
        GraphOps.insertTurma(db, t1);

        Turma t2 = new Turma();
        t2.set_key("turma2");
        t2.setCodigo("MAT102");
        t2.setDisciplina("Física");
        GraphOps.insertTurma(db, t2);

        // ---------- ALUNOS E MATRÍCULAS ----------
        for (int i = 1; i <= 10; i++) {
            // Turma 1
            Aluno a = new Aluno();
            a.set_key("aluno1_" + i);
            a.setNome("Aluno T1 #" + i);
            a.setIdade(16 + i % 3);
            GraphOps.insertAluno(db, a);

            Matricula m = new Matricula();
            m.setFrom("Aluno/" + a.get_key());
            m.setTo("Turma/turma1");
            m.setSemestre("2025.1");
            GraphOps.insertMatricula(db, m);

            // Turma 2
            Aluno b = new Aluno();
            b.set_key("aluno2_" + i);
            b.setNome("Aluno T2 #" + i);
            b.setIdade(16 + i % 3);
            GraphOps.insertAluno(db, b);

            Matricula m2 = new Matricula();
            m2.setFrom("Aluno/" + b.get_key());
            m2.setTo("Turma/turma2");
            m2.setSemestre("2025.1");
            GraphOps.insertMatricula(db, m2);
        }

        // ---------- PROFESSOR LECIONA AMBAS AS TURMAS ----------
        Leciona l1 = new Leciona();
        l1.setFrom("Professor/prof1");
        l1.setTo("Turma/turma1");
        l1.setAno("2025");
        GraphOps.insertLeciona(db, l1);

        Leciona l2 = new Leciona();
        l2.setFrom("Professor/prof1");
        l2.setTo("Turma/turma2");
        l2.setAno("2025");
        GraphOps.insertLeciona(db, l2);

        System.out.println("✔ Inserção de 2 turmas, 10 alunos cada e professor concluída!");
    }
}
