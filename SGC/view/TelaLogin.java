
package view;

import model.Usuario;
import dao.UsuarioDAO;
import service.UsuarioService;
import service.Sessao;
import javax.swing.*;
import java.awt.*;

public class TelaLogin extends JFrame {
    private UsuarioService service;
    private UsuarioDAO usuarioDAO;
    private JTextField campoLogin;
    private JPasswordField campoSenha;
    private JButton botaoEntrar;
    private JButton botaoCriarAdmin;

    public TelaLogin() {
        service = new UsuarioService();
        usuarioDAO = new UsuarioDAO();

        setTitle("SGC - Acesso ao Sistema");
        setSize(400, 280);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel painel = new JPanel(new GridLayout(5, 1, 8, 8));
        painel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        JLabel titulo = new JLabel("Sistema de Gestão Comercial", SwingConstants.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 18));

        campoLogin = new JTextField();
        campoSenha = new JPasswordField();

        botaoEntrar = new JButton("Entrar");
        botaoCriarAdmin = new JButton("Criar administrador inicial");

        painel.add(titulo);
        painel.add(new JLabel("Login:"));
        painel.add(campoLogin);
        painel.add(new JLabel("Senha:"));
        painel.add(campoSenha);

        JPanel botoes = new JPanel(new GridLayout(1, 2, 8, 8));
        botoes.add(botaoEntrar);
        botoes.add(botaoCriarAdmin);

        add(painel, BorderLayout.CENTER);
        add(botoes, BorderLayout.SOUTH);

        botaoEntrar.addActionListener(e -> entrar());
        botaoCriarAdmin.addActionListener(e -> criarAdmin());

        atualizarEstado();
    }

    private void atualizarEstado() {
        boolean bancoVazio = usuarioDAO.listarTodos().isEmpty();
        botaoEntrar.setEnabled(!bancoVazio);
        botaoCriarAdmin.setVisible(bancoVazio);
    }

    private void criarAdmin() {
        String nome = JOptionPane.showInputDialog(this, "Nome do administrador:");
        if (nome == null || nome.trim().isEmpty()) return;

        String login = JOptionPane.showInputDialog(this, "Login do administrador:");
        if (login == null || login.trim().isEmpty()) return;

        JPasswordField senhaCampo = new JPasswordField();
        int opcao = JOptionPane.showConfirmDialog(
            this, senhaCampo, "Crie uma senha (mínimo 6 caracteres)",
            JOptionPane.OK_CANCEL_OPTION
        );

        if (opcao != JOptionPane.OK_OPTION) return;

        String senha = new String(senhaCampo.getPassword());

        Usuario usuario = new Usuario(
            0, nome.trim(), login.trim(), "", "ADMIN", true
        );

        if (service.cadastrar(usuario, senha)) {
            JOptionPane.showMessageDialog(this, "Administrador criado com sucesso!");
            atualizarEstado();
        } else {
            JOptionPane.showMessageDialog(this, "Não foi possível criar o administrador.");
        }
    }

    private void entrar() {
        String login = campoLogin.getText().trim();
        String senha = new String(campoSenha.getPassword());

        Usuario usuario = service.autenticar(login, senha);

        if (usuario == null || !usuario.isAtivo()) {
            JOptionPane.showMessageDialog(this, "Login ou senha inválidos.");
            return;
        }

        Sessao.iniciar(usuario);
        dispose();

        TelaPrincipal principal = new TelaPrincipal();
        principal.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TelaLogin().setVisible(true));
    }
}
