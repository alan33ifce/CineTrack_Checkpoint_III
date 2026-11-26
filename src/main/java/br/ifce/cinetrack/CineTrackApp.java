package br.ifce.cinetrack;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.*;

/** Aplicação desktop simples para o banco CineTrack. */
public class CineTrackApp extends JFrame {
    private final Connection conn;
    private final JComboBox<Item> comboGeneros = new JComboBox<>();
    private final JComboBox<Item> comboFilmes = new JComboBox<>();
    private final JComboBox<Item> comboUsuarios = new JComboBox<>();
    private final JTable tabelaGeneros = novaTabela("ID", "Gênero");
    private final JTable tabelaUsuarios = novaTabela("ID", "Usuário");
    private final JTable tabelaFilmes = novaTabela("ID", "Título", "Ano", "Gênero");
    private final JTable tabelaAvaliacoes = novaTabela("Usuário", "Filme", "Nota", "Comentário");

    private static class Item {
        final int id;
        final String nome;
        Item(int id, String nome) { this.id = id; this.nome = nome; }
        @Override public String toString() { return nome; }
    }

    private CineTrackApp(Connection conn) {
        super("CineTrack | Avaliação de Filmes");
        this.conn = conn;
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(930, 600);
        setMinimumSize(new Dimension(760, 500));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        add(cabecalho(), BorderLayout.NORTH);

        JTabbedPane abas = new JTabbedPane();
        abas.addTab("Gêneros", abaGeneros());
        abas.addTab("Usuários", abaUsuarios());
        abas.addTab("Filmes", abaFilmes());
        abas.addTab("Avaliações (JOIN)", abaAvaliacoes());
        add(abas, BorderLayout.CENTER);

        addWindowListener(new WindowAdapter() {
            @Override public void windowClosed(WindowEvent e) {
                try { conn.close(); } catch (SQLException ignored) { }
            }
        });
        atualizarTudo();
    }

    private JPanel cabecalho() {
        JPanel painel = new JPanel(new BorderLayout());
        painel.setBackground(new Color(26, 31, 43));
        painel.setBorder(new EmptyBorder(18, 24, 18, 24));
        JLabel titulo = new JLabel("CINETRACK");
        titulo.setForeground(Color.WHITE);
        titulo.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 25));
        JLabel subtitulo = new JLabel("Cadastro de filmes e avaliações  •  Java + MySQL");
        subtitulo.setForeground(new Color(215, 220, 230));
        painel.add(titulo, BorderLayout.WEST);
        painel.add(subtitulo, BorderLayout.EAST);
        return painel;
    }

    private JPanel baseAba(String titulo, String descricao, JPanel form, JTable tabela) {
        JPanel raiz = new JPanel(new BorderLayout(12, 12));
        raiz.setBorder(new EmptyBorder(18, 20, 20, 20));

        JPanel topo = new JPanel(new BorderLayout(6, 6));
        topo.setLayout(new BoxLayout(topo, BoxLayout.Y_AXIS));
        JLabel nome = new JLabel(titulo);
        nome.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 19));
        JLabel detalhe = new JLabel(descricao);
        detalhe.setForeground(new Color(86, 93, 102));
        nome.setAlignmentX(Component.LEFT_ALIGNMENT);
        detalhe.setAlignmentX(Component.LEFT_ALIGNMENT);
        topo.add(nome);
        topo.add(Box.createVerticalStrut(6));
        topo.add(detalhe);
        raiz.add(topo, BorderLayout.NORTH);

        JPanel centro = new JPanel(new BorderLayout(8, 8));
        centro.add(form, BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(tabela);
        centro.add(scroll, BorderLayout.CENTER);
        raiz.add(centro, BorderLayout.CENTER);

        JButton atualizar = new JButton("Atualizar dados");
        atualizar.addActionListener(e -> atualizarTudo());
        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rodape.add(atualizar);
        raiz.add(rodape, BorderLayout.SOUTH);
        return raiz;
    }

    private JPanel abaGeneros() {
        JTextField nome = new JTextField(25);
        JButton adicionar = new JButton("Cadastrar gênero");
        adicionar.addActionListener(e -> {
            if (nome.getText().trim().isEmpty()) { aviso("Informe o nome do gênero."); return; }
            inserir("INSERT INTO generos (nome) VALUES (?)", nome.getText().trim());
            nome.setText("");
        });
        JPanel form = linha("Nome", nome, adicionar);
        return baseAba("Gêneros", "Ex.: Ação, Drama e Ficção Científica", form, tabelaGeneros);
    }

    private JPanel abaUsuarios() {
        JTextField nome = new JTextField(25);
        JButton adicionar = new JButton("Cadastrar usuário");
        adicionar.addActionListener(e -> {
            if (nome.getText().trim().isEmpty()) { aviso("Informe o nome do usuário."); return; }
            inserir("INSERT INTO usuarios (nome) VALUES (?)", nome.getText().trim());
            nome.setText("");
        });
        JPanel form = linha("Nome", nome, adicionar);
        return baseAba("Usuários", "Usuários que podem avaliar os filmes", form, tabelaUsuarios);
    }

    private JPanel abaFilmes() {
        JTextField titulo = new JTextField(17);
        JSpinner ano = new JSpinner(new SpinnerNumberModel(2024, 1888, 2100, 1));
        JButton adicionar = new JButton("Cadastrar filme");
        adicionar.addActionListener(e -> {
            if (titulo.getText().trim().isEmpty()) { aviso("Informe o título do filme."); return; }
            Item genero = (Item) comboGeneros.getSelectedItem();
            if (genero == null) { aviso("Cadastre um gênero primeiro."); return; }
            inserir("INSERT INTO filmes (titulo, ano, id_genero) VALUES (?, ?, ?)",
                    titulo.getText().trim(), ano.getValue(), genero.id);
            titulo.setText("");
        });
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 9, 7));
        form.add(new JLabel("Título")); form.add(titulo);
        form.add(new JLabel("Ano")); form.add(ano);
        form.add(new JLabel("Gênero")); form.add(comboGeneros);
        form.add(adicionar);
        return baseAba("Filmes", "Um gênero principal por filme, conforme o modelo do Checkpoint II", form, tabelaFilmes);
    }

    private JPanel abaAvaliacoes() {
        JSpinner nota = new JSpinner(new SpinnerNumberModel(8.0, 0.0, 10.0, 0.5));
        JTextField comentario = new JTextField(18);
        JButton registrar = new JButton("Registrar avaliação");
        registrar.addActionListener(e -> {
            Item usuario = (Item) comboUsuarios.getSelectedItem();
            Item filme = (Item) comboFilmes.getSelectedItem();
            if (usuario == null || filme == null) {
                aviso("Cadastre pelo menos um usuário e um filme antes de avaliar.");
                return;
            }
            inserir("INSERT INTO avaliacoes (nota, comentario, id_usuario, id_filme) VALUES (?, ?, ?, ?)",
                    nota.getValue(), comentario.getText().trim(), usuario.id, filme.id);
            comentario.setText("");
        });
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 9, 7));
        form.add(new JLabel("Usuário")); form.add(comboUsuarios);
        form.add(new JLabel("Filme")); form.add(comboFilmes);
        form.add(new JLabel("Nota")); form.add(nota);
        form.add(new JLabel("Comentário")); form.add(comentario);
        form.add(registrar);
        return baseAba("Avaliações", "Esta consulta usa JOIN para mostrar usuário, filme e nota em uma só tabela", form, tabelaAvaliacoes);
    }

    private static JPanel linha(String rotulo, JTextField campo, JButton botao) {
        JPanel painel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        painel.add(new JLabel(rotulo));
        painel.add(campo);
        painel.add(botao);
        return painel;
    }

    private static JTable novaTabela(String... colunas) {
        JTable tabela = new JTable(new DefaultTableModel(colunas, 0) {
            @Override public boolean isCellEditable(int linha, int coluna) { return false; }
        });
        tabela.setRowHeight(27);
        tabela.setAutoCreateRowSorter(true);
        tabela.setFillsViewportHeight(true);
        return tabela;
    }

    private void inserir(String sql, Object... valores) {
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            for (int i = 0; i < valores.length; i++) stmt.setObject(i + 1, valores[i]);
            stmt.executeUpdate();
            atualizarTudo();
            JOptionPane.showMessageDialog(this, "Cadastro realizado com sucesso!");
        } catch (SQLException e) { erro(e); }
    }

    private void preencherTabela(JTable tabela, String sql) throws SQLException {
        DefaultTableModel modelo = (DefaultTableModel) tabela.getModel();
        modelo.setRowCount(0);
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            ResultSetMetaData md = rs.getMetaData();
            while (rs.next()) {
                Object[] linha = new Object[md.getColumnCount()];
                for (int i = 0; i < linha.length; i++) linha[i] = rs.getObject(i + 1);
                modelo.addRow(linha);
            }
        }
    }

    private void preencherCombo(JComboBox<Item> combo, String sql) throws SQLException {
        Item anterior = (Item) combo.getSelectedItem();
        int idAnterior = anterior == null ? -1 : anterior.id;
        combo.removeAllItems();
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) combo.addItem(new Item(rs.getInt(1), rs.getString(2)));
        }
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (combo.getItemAt(i).id == idAnterior) { combo.setSelectedIndex(i); break; }
        }
    }

    private void atualizarTudo() {
        try {
            preencherTabela(tabelaGeneros, "SELECT id_genero, nome FROM generos ORDER BY id_genero DESC");
            preencherTabela(tabelaUsuarios, "SELECT id_usuario, nome FROM usuarios ORDER BY id_usuario DESC");
            preencherTabela(tabelaFilmes,
                    "SELECT f.id_filme, f.titulo, f.ano, g.nome " +
                    "FROM filmes f JOIN generos g ON f.id_genero = g.id_genero ORDER BY f.id_filme DESC");
            preencherTabela(tabelaAvaliacoes,
                    "SELECT u.nome, f.titulo, a.nota, a.comentario " +
                    "FROM avaliacoes a " +
                    "JOIN usuarios u ON a.id_usuario = u.id_usuario " +
                    "JOIN filmes f ON a.id_filme = f.id_filme " +
                    "ORDER BY a.id_avaliacao DESC");
            preencherCombo(comboGeneros, "SELECT id_genero, nome FROM generos ORDER BY nome");
            preencherCombo(comboUsuarios, "SELECT id_usuario, nome FROM usuarios ORDER BY nome");
            preencherCombo(comboFilmes, "SELECT id_filme, titulo FROM filmes ORDER BY titulo");
        } catch (SQLException e) { erro(e); }
    }

    private void aviso(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Atenção", JOptionPane.WARNING_MESSAGE);
    }

    private void erro(SQLException e) {
        JOptionPane.showMessageDialog(this, "Erro no banco de dados:\n" + e.getMessage(),
                "Erro MySQL", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JTextField usuario = new JTextField("root");
            JPasswordField senha = new JPasswordField();
            JPanel painel = new JPanel(new GridLayout(0, 1, 5, 5));
            painel.add(new JLabel("Usuário do MySQL (servidor local):"));
            painel.add(usuario);
            painel.add(new JLabel("Senha do MySQL:"));
            painel.add(senha);
            int resposta = JOptionPane.showConfirmDialog(null, painel,
                    "Conectar ao banco CineTrack", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (resposta != JOptionPane.OK_OPTION) return;
            String url = "jdbc:mysql://localhost:3306/cinetrack?useSSL=false&allowPublicKeyRetrieval=true";
            try {
                Connection conexao = DriverManager.getConnection(url, usuario.getText().trim(),
                        new String(senha.getPassword()));
                new CineTrackApp(conexao).setVisible(true);
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null,
                    "Não foi possível conectar ao MySQL. Verifique se o servidor está ligado, " +
                    "se o banco cinetrack existe e se a senha está correta.\n\nDetalhe: " + e.getMessage(),
                    "Falha de conexão", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
