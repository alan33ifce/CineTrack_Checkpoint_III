package br.ifce.cinetrack;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Entrada do programa: solicita credenciais e abre a janela principal. */
public class Main {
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
                new CineTrackApp(new CineTrackRepositorio(conexao)).setVisible(true);
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null,
                        "Não foi possível conectar ao MySQL. Verifique se o servidor está ligado, " +
                        "se o banco cinetrack existe e se a senha está correta.\n\nDetalhe: " + e.getMessage(),
                        "Falha de conexão", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
