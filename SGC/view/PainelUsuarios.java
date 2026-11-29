
package view;

import dao.UsuarioDAO;
import model.Usuario;
import service.UsuarioService;
import service.Sessao;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class PainelUsuarios extends JPanel {
    private UsuarioDAO dao;
    private UsuarioService service;
    private DefaultTableModel modelo;
    private JTable tabela;

    public PainelUsuarios() {
        dao = new UsuarioDAO();
        service = new UsuarioService();

        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(245, 246, 248));

        JLabel titulo = new JLabel("Gerenciamento de Funcionários");
        titulo.setFont(new Font("Arial", Font.BOLD, 22));
        titulo.setBorder(BorderFactory.createEmptyBorder(15, 15, 5, 15));
        add(titulo, BorderLayout.NORTH);

        modelo = new DefaultTableModel(
            new String[]{"ID", "Nome", "Login", "Perfil", "Ativo"}, 0
        ) {
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };

        tabela = new JTable(modelo);
        add(new JScrollPane(tabela), BorderLayout.CENTER);

        JButton cadastrar = new JButton("Novo funcionário");
        JButton desativar = new JButton("Desativar selecionado");
        JButton atualizar = new JButton("Atualizar lista");

        cadastrar.addActionListener(e -> cadastrarUsuario());
        desativar.addActionListener(e -> desativarUsuario());
        atualizar.addActionListener(e -> {
            if (somenteAdministrador()) {
                carregarUsuarios();
            }
        });

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botoes.add(cadastrar);
        botoes.add(desativar);
        botoes.add(atualizar);

        add(botoes, BorderLayout.SOUTH);

        Usuario usuarioAtual = Sessao.getUsuarioAtual();

        if (usuarioAtual != null &&
            "ADMIN".equalsIgnoreCase(usuarioAtual.getPerfil())) {
            carregarUsuarios();
        }
    }

    private void carregarUsuarios() {
        modelo.setRowCount(0);

        List<Usuario> usuarios = dao.listarTodos();

        for (Usuario u : usuarios) {
            modelo.addRow(new Object[]{
                u.getId(),
                u.getNome(),
                u.getLogin(),
                u.getPerfil(),
                u.isAtivo() ? "Sim" : "Não"
            });
        }
    }

    private void cadastrarUsuario() {
        if (!somenteAdministrador()) return;

        String nome = JOptionPane.showInputDialog(this, "Nome do funcionário:");
        if (nome == null || nome.trim().isEmpty()) return;

        String login = JOptionPane.showInputDialog(this, "Login:");
        if (login == null || login.trim().isEmpty()) return;

        String[] perfis = {"FUNCIONARIO", "ADMIN"};
        String perfil = (String) JOptionPane.showInputDialog(
            this, "Selecione o perfil:", "Perfil",
            JOptionPane.QUESTION_MESSAGE, null, perfis, perfis[0]
        );

        if (perfil == null) return;

        JPasswordField campoSenha = new JPasswordField();

        int opcao = JOptionPane.showConfirmDialog(
            this, campoSenha, "Senha (mínimo 6 caracteres)",
            JOptionPane.OK_CANCEL_OPTION
        );

        if (opcao != JOptionPane.OK_OPTION) return;

        String senha = new String(campoSenha.getPassword());

        Usuario usuario = new Usuario(
            0, nome.trim(), login.trim(), "", perfil, true
        );

        if (service.cadastrar(usuario, senha)) {
            JOptionPane.showMessageDialog(this, "Funcionário cadastrado!");
            carregarUsuarios();
        } else {
            JOptionPane.showMessageDialog(
                this, "Não foi possível cadastrar. Verifique os dados e se o login já existe."
            );
        }
    }

    private void desativarUsuario() {
        if (!somenteAdministrador()) return;

        int linha = tabela.getSelectedRow();

        if (linha == -1) {
            JOptionPane.showMessageDialog(this, "Selecione um funcionário.");
            return;
        }

        int id = (int) modelo.getValueAt(linha, 0);

        if (id == Sessao.getUsuarioId()) {
            JOptionPane.showMessageDialog(
                this, "Você não pode desativar sua própria conta."
            );
            return;
        }

        int confirmacao = JOptionPane.showConfirmDialog(
            this, "Deseja realmente desativar este funcionário?",
            "Confirmar", JOptionPane.YES_NO_OPTION
        );

        if (confirmacao == JOptionPane.YES_OPTION) {
            if (dao.desativar(id)) {
                JOptionPane.showMessageDialog(this, "Funcionário desativado!");
                carregarUsuarios();
            } else {
                JOptionPane.showMessageDialog(this, "Não foi possível desativar.");
            }
        }
    }

    private boolean somenteAdministrador() {
        Usuario usuario = Sessao.getUsuarioAtual();

        if (usuario == null ||
            !"ADMIN".equalsIgnoreCase(usuario.getPerfil())) {

            JOptionPane.showMessageDialog(
                this, "Acesso permitido somente para administradores."
            );

            return false;
        }

        return true;
    }
}
