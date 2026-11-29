
package view;

import javax.swing.*;
import java.awt.*;
import service.Sessao;
import model.Usuario;

public class TelaPrincipal extends JFrame {
    private JPanel conteudo;
    private CardLayout layout;

    public TelaPrincipal() {
        setTitle("SGC - Sistema de Gestão Comercial");
        setSize(1000, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel menu = new JPanel();
        menu.setBackground(new Color(35, 39, 47));
        menu.setPreferredSize(new Dimension(210, 0));
        menu.setLayout(new GridLayout(10, 1, 5, 5));

        JLabel titulo = new JLabel("  SGC", SwingConstants.CENTER);
        titulo.setForeground(Color.WHITE);
        titulo.setFont(new Font("Arial", Font.BOLD, 25));
        menu.add(titulo);

        adicionarBotao(menu, "Início", "inicio");
        adicionarBotao(menu, "Produtos", "produtos");
        adicionarBotao(menu, "Categorias", "categorias");
        adicionarBotao(menu, "Estoque", "estoque");
        adicionarBotao(menu, "Vendas", "vendas");
        adicionarBotao(menu, "Histórico", "historico");
        adicionarBotao(menu,"Histórico de vendas", "historicoVendas");
        adicionarBotao(menu, "Usuários", "usuarios");
        adicionarBotao(menu, "Sair", "sair");

        layout = new CardLayout();
        conteudo = new JPanel(layout);
        conteudo.setBackground(new Color(245, 246, 248));

        adicionarPainel("inicio", "Bem-vindo ao Sistema de Gestão Comercial");
        conteudo.add(new PainelProdutos(), "produtos");
        conteudo.add(new PainelCategorias(), "categorias");
        conteudo.add(new PainelEstoque(), "estoque");
        conteudo.add(new PainelVendas(), "vendas");
        conteudo.add(new PainelHistoricoEstoque(), "historico");
        conteudo.add(new PainelHistoricoVendas(), "historicoVendas");
        conteudo.add(new PainelUsuarios(), "usuarios");

        add(menu, BorderLayout.WEST);
        add(conteudo, BorderLayout.CENTER);

        layout.show(conteudo, "inicio");
    }

    
private void adicionarBotao(JPanel menu, String texto, String painel) {
    JButton botao = new JButton(texto);
    botao.setFocusPainted(false);
    botao.setForeground(Color.WHITE);
    botao.setBackground(new Color(52, 58, 68));
    botao.setFont(new Font("Arial", Font.PLAIN, 14));
    botao.setBorderPainted(false);

    Usuario usuario = Sessao.getUsuarioAtual();

    if (painel.equals("usuarios")) {
        botao.setVisible(
            usuario != null &&
            "ADMIN".equalsIgnoreCase(usuario.getPerfil())
        );
    }

    botao.addActionListener(e -> {
        if (painel.equals("usuarios")) {
            Usuario atual = Sessao.getUsuarioAtual();

            if (atual == null ||
                !"ADMIN".equalsIgnoreCase(atual.getPerfil())) {
                JOptionPane.showMessageDialog(
                    this,
                    "Acesso permitido somente para administradores."
                );
                return;
            }
        }

        if (painel.equals("sair")) {
            int resposta = JOptionPane.showConfirmDialog(
                this,
                "Deseja realmente sair?",
                "Encerrar sistema",
                JOptionPane.YES_NO_OPTION
            );

            if (resposta == JOptionPane.YES_OPTION) {
                Sessao.encerrar();
                dispose();
            }
        } else {
            layout.show(conteudo, painel);
        }
    });

    menu.add(botao);
}


    private void adicionarPainel(String nome, String texto) {
        JPanel painel = new JPanel(new GridBagLayout());
        painel.setBackground(new Color(245, 246, 248));

        JLabel titulo = new JLabel(texto);
        titulo.setFont(new Font("Arial", Font.BOLD, 23));
        titulo.setForeground(new Color(40, 45, 55));

        painel.add(titulo);
        conteudo.add(painel, nome);
    }

    public static void main(String[] args) {
    SwingUtilities.invokeLater(() ->
    new TelaLogin().setVisible(true));
}
}
