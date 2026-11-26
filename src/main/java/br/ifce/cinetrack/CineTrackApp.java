package br.ifce.cinetrack;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.SQLException;

/** Aplicação desktop para o banco CineTrack. */
public class CineTrackApp extends JFrame {
    private final CineTrackRepositorio repositorio;
    private final JComboBox<Item> comboGeneros = new JComboBox<>();
    private final JComboBox<Item> comboFilmes = new JComboBox<>();
    private final JComboBox<Item> comboUsuarios = new JComboBox<>();
    private final JTable tabelaGeneros = novaTabela("ID", "Gênero");
    private final JTable tabelaUsuarios = novaTabela("ID", "Usuário");
    private final JTable tabelaFilmes = novaTabela("ID", "Título", "Ano", "Gênero");
    private final JTable tabelaAvaliacoes = novaTabela("ID", "Usuário", "Filme", "Nota", "Comentário");

    // O texto digitado em cada campo será usado na consulta SQL.
    private final JTextField buscaGeneros = new JTextField(22);
    private final JTextField buscaUsuarios = new JTextField(22);
    private final JTextField buscaFilmes = new JTextField(22);
    private final JTextField buscaAvaliacoes = new JTextField(22);

    public CineTrackApp(CineTrackRepositorio repositorio) {
        super("CineTrack | Avaliação de Filmes");
        this.repositorio = repositorio;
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
                try { repositorio.fechar(); } catch (SQLException ignored) { }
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

    private JPanel baseAba(String titulo, String descricao, JPanel form, JTable tabela,
                           String tabelaBanco, JTextField campoBusca) {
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

        // A pesquisa é opcional: texto vazio mostra todos os registros.
        JPanel busca = new JPanel(new FlowLayout(FlowLayout.LEFT, 9, 5));
        busca.add(new JLabel("Pesquisar"));
        busca.add(campoBusca);
        JButton pesquisar = new JButton("Buscar");
        pesquisar.addActionListener(e -> atualizarTudo());
        campoBusca.addActionListener(e -> atualizarTudo());
        busca.add(pesquisar);
        JButton limpar = new JButton("Limpar busca");
        limpar.addActionListener(e -> {
            campoBusca.setText("");
            atualizarTudo();
        });
        busca.add(limpar);

        JPanel campos = new JPanel();
        campos.setLayout(new BoxLayout(campos, BoxLayout.Y_AXIS));
        form.setAlignmentX(Component.LEFT_ALIGNMENT);
        busca.setAlignmentX(Component.LEFT_ALIGNMENT);
        campos.add(form);
        campos.add(busca);
        centro.add(campos, BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(tabela);
        centro.add(scroll, BorderLayout.CENTER);
        raiz.add(centro, BorderLayout.CENTER);

        JButton editar = new JButton("Editar selecionado");
        editar.setToolTipText("Selecione uma linha da tabela para alterar os dados");
        editar.addActionListener(e -> editarSelecionado(tabela, tabelaBanco));

        JButton excluir = new JButton("Excluir selecionado");
        excluir.setForeground(new Color(155, 38, 38));
        excluir.setToolTipText("Selecione uma linha da tabela e clique para excluir");
        excluir.addActionListener(e -> excluirSelecionado(tabela, tabelaBanco));

        JButton atualizar = new JButton("Atualizar dados");
        atualizar.addActionListener(e -> atualizarTudo());
        JPanel rodape = new JPanel(new BorderLayout());
        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        acoes.add(editar);
        acoes.add(excluir);
        rodape.add(acoes, BorderLayout.WEST);
        rodape.add(atualizar, BorderLayout.EAST);
        raiz.add(rodape, BorderLayout.SOUTH);
        return raiz;
    }

    private JPanel abaGeneros() {
        JTextField nome = new JTextField(25);
        JButton adicionar = new JButton("Cadastrar gênero");
        adicionar.addActionListener(e -> {
            if (nome.getText().trim().isEmpty()) { aviso("Informe o nome do gênero."); return; }
            inserir(() -> repositorio.cadastrarGenero(nome.getText().trim()));
            nome.setText("");
        });
        JPanel form = linha("Nome", nome, adicionar);
        return baseAba("Gêneros", "Ex.: Ação, Drama e Ficção Científica", form, tabelaGeneros, "generos", buscaGeneros);
    }

    private JPanel abaUsuarios() {
        JTextField nome = new JTextField(25);
        JButton adicionar = new JButton("Cadastrar usuário");
        adicionar.addActionListener(e -> {
            if (nome.getText().trim().isEmpty()) { aviso("Informe o nome do usuário."); return; }
            inserir(() -> repositorio.cadastrarUsuario(nome.getText().trim()));
            nome.setText("");
        });
        JPanel form = linha("Nome", nome, adicionar);
        return baseAba("Usuários", "Usuários que podem avaliar os filmes", form, tabelaUsuarios, "usuarios", buscaUsuarios);
    }

    private JPanel abaFilmes() {
        JTextField titulo = new JTextField(17);
        JSpinner ano = new JSpinner(new SpinnerNumberModel(2024, 1888, 2100, 1));
        JButton adicionar = new JButton("Cadastrar filme");
        adicionar.addActionListener(e -> {
            if (titulo.getText().trim().isEmpty()) { aviso("Informe o título do filme."); return; }
            Item genero = (Item) comboGeneros.getSelectedItem();
            if (genero == null) { aviso("Cadastre um gênero primeiro."); return; }
            inserir(() -> repositorio.cadastrarFilme(titulo.getText().trim(), (Integer) ano.getValue(), genero.id));
            titulo.setText("");
        });
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 9, 7));
        form.add(new JLabel("Título")); form.add(titulo);
        form.add(new JLabel("Ano")); form.add(ano);
        form.add(new JLabel("Gênero")); form.add(comboGeneros);
        form.add(adicionar);
        return baseAba("Filmes", "Um gênero principal por filme, conforme o modelo do Checkpoint II", form, tabelaFilmes, "filmes", buscaFilmes);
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
            inserir(() -> repositorio.cadastrarAvaliacao(
                    (Double) nota.getValue(), comentario.getText().trim(), usuario.id, filme.id));
            comentario.setText("");
        });
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 9, 7));
        form.add(new JLabel("Usuário")); form.add(comboUsuarios);
        form.add(new JLabel("Filme")); form.add(comboFilmes);
        form.add(new JLabel("Nota")); form.add(nota);
        form.add(new JLabel("Comentário")); form.add(comentario);
        form.add(registrar);
        return baseAba("Avaliações", "Esta consulta usa JOIN para mostrar usuário, filme e nota em uma só tabela", form, tabelaAvaliacoes, "avaliacoes", buscaAvaliacoes);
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
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.setAutoCreateRowSorter(true);
        tabela.setFillsViewportHeight(true);
        return tabela;
    }


    // Uma operacao é uma chamada ao repositório que pode gerar erro SQL.
    @FunctionalInterface
    private interface Operacao {
        int executar() throws SQLException;
    }

    private void inserir(Operacao operacao) {
        try {
            operacao.executar();
            atualizarTudo();
            JOptionPane.showMessageDialog(this, "Cadastro realizado com sucesso!");
        } catch (SQLException e) { erro(e); }
    }

    private void editarSelecionado(JTable tabela, String tabelaBanco) {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            aviso("Selecione uma linha na tabela antes de editar.");
            return;
        }
        int indice = tabela.convertRowIndexToModel(linha);
        DefaultTableModel modelo = (DefaultTableModel) tabela.getModel();
        int id = ((Number) modelo.getValueAt(indice, 0)).intValue();

        try {
            switch (tabelaBanco) {
                case "generos":
                case "usuarios": {
                    JTextField nome = new JTextField(String.valueOf(modelo.getValueAt(indice, 1)), 23);
                    if (!confirmarEdicao("Editar " + (tabelaBanco.equals("generos") ? "gênero" : "usuário"),
                            "Nome", nome)) return;
                    if (nome.getText().trim().isEmpty()) { aviso("Informe o nome."); return; }
                    executarEdicao(() -> repositorio.editarNome(tabelaBanco, id, nome.getText().trim()));
                    break;
                }
                case "filmes": {
                    Object[] dados = repositorio.obterFilme(id);
                    if (dados == null) { aviso("Filme não encontrado."); return; }
                    JTextField titulo = new JTextField((String) dados[0], 23);
                    JSpinner ano = new JSpinner(new SpinnerNumberModel(((Number) dados[1]).intValue(), 1888, 2100, 1));
                    JComboBox<Item> genero = new JComboBox<>();
                    preencherCombo(genero, repositorio.opcoesGeneros());
                    selecionarId(genero, ((Number) dados[2]).intValue());
                    if (!confirmarEdicao("Editar filme", "Título", titulo, "Ano", ano, "Gênero", genero)) return;
                    if (titulo.getText().trim().isEmpty()) { aviso("Informe o título."); return; }
                    Item escolhido = (Item) genero.getSelectedItem();
                    if (escolhido == null) { aviso("Cadastre um gênero antes."); return; }
                    executarEdicao(() -> repositorio.editarFilme(id, titulo.getText().trim(),
                            (Integer) ano.getValue(), escolhido.id));
                    break;
                }
                case "avaliacoes": {
                    Object[] dados = repositorio.obterAvaliacao(id);
                    if (dados == null) { aviso("Avaliação não encontrada."); return; }
                    JComboBox<Item> usuario = new JComboBox<>();
                    JComboBox<Item> filme = new JComboBox<>();
                    preencherCombo(usuario, repositorio.opcoesUsuarios());
                    preencherCombo(filme, repositorio.opcoesFilmes());
                    selecionarId(usuario, ((Number) dados[0]).intValue());
                    selecionarId(filme, ((Number) dados[1]).intValue());
                    JSpinner nota = new JSpinner(new SpinnerNumberModel(((Number) dados[2]).doubleValue(), 0.0, 10.0, 0.5));
                    JTextField comentario = new JTextField(dados[3] == null ? "" : (String) dados[3], 23);
                    if (!confirmarEdicao("Editar avaliação", "Usuário", usuario,
                            "Filme", filme, "Nota", nota, "Comentário", comentario)) return;
                    Item u = (Item) usuario.getSelectedItem();
                    Item f = (Item) filme.getSelectedItem();
                    if (u == null || f == null) { aviso("Selecione um usuário e um filme."); return; }
                    executarEdicao(() -> repositorio.editarAvaliacao(id, u.id, f.id,
                            (Double) nota.getValue(), comentario.getText().trim()));
                    break;
                }
                default: aviso("Não foi possível editar esse registro.");
            }
        } catch (SQLException e) { erro(e); }
    }

    private void selecionarId(JComboBox<Item> combo, int id) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (combo.getItemAt(i).id == id) { combo.setSelectedIndex(i); return; }
        }
    }

    private boolean confirmarEdicao(String titulo, Object... campos) {
        JPanel painel = new JPanel(new GridLayout(0, 2, 8, 8));
        for (int i = 0; i < campos.length; i += 2) {
            painel.add(new JLabel((String) campos[i]));
            painel.add((Component) campos[i + 1]);
        }
        return JOptionPane.showConfirmDialog(this, painel, titulo,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION;
    }

    private void executarEdicao(Operacao operacao) throws SQLException {
        int alterados = operacao.executar();
        atualizarTudo();
        if (alterados > 0) JOptionPane.showMessageDialog(this, "Registro atualizado com sucesso!");
        else aviso("Nenhum registro foi alterado. Verifique se os dados já estavam iguais.");
    }

    private void excluirSelecionado(JTable tabela, String tabelaBanco) {
        int linha = tabela.getSelectedRow();
        if (linha < 0) { aviso("Selecione uma linha na tabela antes de excluir."); return; }
        int indice = tabela.convertRowIndexToModel(linha);
        DefaultTableModel modelo = (DefaultTableModel) tabela.getModel();
        int id = ((Number) modelo.getValueAt(indice, 0)).intValue();
        String descricao = String.valueOf(modelo.getValueAt(indice, 1));

        int confirmacao = JOptionPane.showConfirmDialog(this,
                "Deseja excluir \"" + descricao + "\" (ID " + id + ")?\nEssa ação não pode ser desfeita.",
                "Confirmar exclusão", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirmacao != JOptionPane.YES_OPTION) return;
        try {
            int removidos = repositorio.excluir(tabelaBanco, id);
            atualizarTudo();
            if (removidos == 1) JOptionPane.showMessageDialog(this, "Registro excluído com sucesso!");
            else aviso("Esse registro já não existe no banco de dados.");
        } catch (SQLException e) {
            if (e.getErrorCode() == 1451 || "23000".equals(e.getSQLState())) {
                aviso("Não foi possível excluir: existem registros vinculados a este item.\n" +
                      "Remova primeiro as avaliações ou os filmes que dependem dele.");
            } else erro(e);
        }
    }

    private void preencherTabela(JTable tabela, java.util.List<Object[]> linhas) {
        DefaultTableModel modelo = (DefaultTableModel) tabela.getModel();
        modelo.setRowCount(0);
        for (Object[] linha : linhas) modelo.addRow(linha);
    }

    private void preencherCombo(JComboBox<Item> combo, java.util.List<Item> itens) {
        Item anterior = (Item) combo.getSelectedItem();
        int idAnterior = anterior == null ? -1 : anterior.id;
        combo.removeAllItems();
        for (Item item : itens) combo.addItem(item);
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (combo.getItemAt(i).id == idAnterior) { combo.setSelectedIndex(i); break; }
        }
    }

    private void atualizarTudo() {
        try {
            preencherTabela(tabelaGeneros, repositorio.listarGeneros(buscaGeneros.getText().trim()));
            preencherTabela(tabelaUsuarios, repositorio.listarUsuarios(buscaUsuarios.getText().trim()));
            preencherTabela(tabelaFilmes, repositorio.listarFilmes(buscaFilmes.getText().trim()));
            preencherTabela(tabelaAvaliacoes, repositorio.listarAvaliacoes(buscaAvaliacoes.getText().trim()));
            preencherCombo(comboGeneros, repositorio.opcoesGeneros());
            preencherCombo(comboUsuarios, repositorio.opcoesUsuarios());
            preencherCombo(comboFilmes, repositorio.opcoesFilmes());
        } catch (SQLException e) { erro(e); }
    }

    private void aviso(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Atenção", JOptionPane.WARNING_MESSAGE);
    }

    private void erro(SQLException e) {
        JOptionPane.showMessageDialog(this, "Erro no banco de dados:\n" + e.getMessage(),
                "Erro MySQL", JOptionPane.ERROR_MESSAGE);
    }
}
