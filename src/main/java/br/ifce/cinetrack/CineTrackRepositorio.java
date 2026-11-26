package br.ifce.cinetrack;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Reúne as consultas e alterações feitas no banco MySQL. */
public class CineTrackRepositorio {
    private final Connection conexao;

    public CineTrackRepositorio(Connection conexao) {
        this.conexao = conexao;
    }

    private int alterar(String sql, Object... valores) throws SQLException {
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            for (int i = 0; i < valores.length; i++) stmt.setObject(i + 1, valores[i]);
            return stmt.executeUpdate();
        }
    }

    private List<Object[]> consultar(String sql, Object... valores) throws SQLException {
        List<Object[]> linhas = new ArrayList<>();
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            for (int i = 0; i < valores.length; i++) stmt.setObject(i + 1, valores[i]);
            try (ResultSet rs = stmt.executeQuery()) {
                int colunas = rs.getMetaData().getColumnCount();
                while (rs.next()) {
                    Object[] linha = new Object[colunas];
                    for (int i = 0; i < colunas; i++) linha[i] = rs.getObject(i + 1);
                    linhas.add(linha);
                }
            }
        }
        return linhas;
    }

    private List<Item> consultarOpcoes(String sql) throws SQLException {
        List<Item> itens = new ArrayList<>();
        for (Object[] linha : consultar(sql)) {
            itens.add(new Item(((Number) linha[0]).intValue(), (String) linha[1]));
        }
        return itens;
    }

    private Object[] consultarUm(String sql, int id) throws SQLException {
        List<Object[]> linhas = consultar(sql, id);
        return linhas.isEmpty() ? null : linhas.get(0);
    }

    public List<Object[]> listarGeneros(String busca) throws SQLException {
        return consultar("SELECT id_genero, nome FROM generos WHERE nome LIKE ? ORDER BY id_genero DESC", "%" + busca + "%");
    }

    public List<Object[]> listarUsuarios(String busca) throws SQLException {
        return consultar("SELECT id_usuario, nome FROM usuarios WHERE nome LIKE ? ORDER BY id_usuario DESC", "%" + busca + "%");
    }

    public List<Object[]> listarFilmes(String busca) throws SQLException {
        return consultar("SELECT f.id_filme, f.titulo, f.ano, g.nome " +
                "FROM filmes f JOIN generos g ON f.id_genero = g.id_genero " +
                "WHERE CONCAT_WS(' ', f.titulo, g.nome) LIKE ? ORDER BY f.id_filme DESC", "%" + busca + "%");
    }

    public List<Object[]> listarAvaliacoes(String busca) throws SQLException {
        return consultar("SELECT a.id_avaliacao, u.nome, f.titulo, a.nota, a.comentario " +
                "FROM avaliacoes a JOIN usuarios u ON a.id_usuario = u.id_usuario " +
                "JOIN filmes f ON a.id_filme = f.id_filme " +
                "WHERE CONCAT_WS(' ', u.nome, f.titulo, a.comentario) LIKE ? ORDER BY a.id_avaliacao DESC", "%" + busca + "%");
    }

    public List<Item> opcoesGeneros() throws SQLException {
        return consultarOpcoes("SELECT id_genero, nome FROM generos ORDER BY nome");
    }

    public List<Item> opcoesUsuarios() throws SQLException {
        return consultarOpcoes("SELECT id_usuario, nome FROM usuarios ORDER BY nome");
    }

    public List<Item> opcoesFilmes() throws SQLException {
        return consultarOpcoes("SELECT id_filme, titulo FROM filmes ORDER BY titulo");
    }

    public Object[] obterFilme(int id) throws SQLException {
        return consultarUm("SELECT titulo, ano, id_genero FROM filmes WHERE id_filme = ?", id);
    }

    public Object[] obterAvaliacao(int id) throws SQLException {
        return consultarUm("SELECT id_usuario, id_filme, nota, comentario FROM avaliacoes WHERE id_avaliacao = ?", id);
    }

    public int cadastrarGenero(String nome) throws SQLException {
        return alterar("INSERT INTO generos (nome) VALUES (?)", nome);
    }

    public int cadastrarUsuario(String nome) throws SQLException {
        return alterar("INSERT INTO usuarios (nome) VALUES (?)", nome);
    }

    public int cadastrarFilme(String titulo, int ano, int idGenero) throws SQLException {
        return alterar("INSERT INTO filmes (titulo, ano, id_genero) VALUES (?, ?, ?)", titulo, ano, idGenero);
    }

    public int cadastrarAvaliacao(double nota, String comentario, int idUsuario, int idFilme) throws SQLException {
        return alterar("INSERT INTO avaliacoes (nota, comentario, id_usuario, id_filme) VALUES (?, ?, ?, ?)",
                nota, comentario, idUsuario, idFilme);
    }

    public int editarNome(String tabela, int id, String novoNome) throws SQLException {
        // Só tabelas conhecidas são aceitas nesta escolha.
        if ("generos".equals(tabela)) {
            return alterar("UPDATE generos SET nome = ? WHERE id_genero = ?", novoNome, id);
        }
        if ("usuarios".equals(tabela)) {
            return alterar("UPDATE usuarios SET nome = ? WHERE id_usuario = ?", novoNome, id);
        }
        throw new IllegalArgumentException("Tabela inválida: " + tabela);
    }

    public int editarFilme(int id, String titulo, int ano, int idGenero) throws SQLException {
        return alterar("UPDATE filmes SET titulo = ?, ano = ?, id_genero = ? WHERE id_filme = ?",
                titulo, ano, idGenero, id);
    }

    public int editarAvaliacao(int id, int idUsuario, int idFilme, double nota, String comentario) throws SQLException {
        return alterar("UPDATE avaliacoes SET id_usuario = ?, id_filme = ?, nota = ?, comentario = ? " +
                "WHERE id_avaliacao = ?", idUsuario, idFilme, nota, comentario, id);
    }

    public int excluir(String tabela, int id) throws SQLException {
        switch (tabela) {
            case "generos": return alterar("DELETE FROM generos WHERE id_genero = ?", id);
            case "usuarios": return alterar("DELETE FROM usuarios WHERE id_usuario = ?", id);
            case "filmes": return alterar("DELETE FROM filmes WHERE id_filme = ?", id);
            case "avaliacoes": return alterar("DELETE FROM avaliacoes WHERE id_avaliacao = ?", id);
            default: throw new IllegalArgumentException("Tabela inválida: " + tabela);
        }
    }

    public void fechar() throws SQLException {
        conexao.close();
    }
}
