
package view;

import dao.MovimentacaoEstoqueDAO;
import dao.ProdutoDAO;
import dao.UsuarioDAO;
import model.MovimentacaoEstoque;
import model.Produto;
import model.Usuario;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class PainelHistoricoEstoque extends JPanel {
    private MovimentacaoEstoqueDAO movimentacaoDAO;
    private ProdutoDAO produtoDAO;
    private UsuarioDAO usuarioDAO;
    private DefaultTableModel modelo;

    public PainelHistoricoEstoque() {
        movimentacaoDAO = new MovimentacaoEstoqueDAO();
        produtoDAO = new ProdutoDAO();
        usuarioDAO = new UsuarioDAO();

        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(245, 246, 248));

        JLabel titulo = new JLabel("Histórico de Movimentações");
        titulo.setFont(new Font("Arial", Font.BOLD, 22));
        titulo.setBorder(BorderFactory.createEmptyBorder(15, 15, 5, 15));
        add(titulo, BorderLayout.NORTH);

        modelo = new DefaultTableModel(
            new String[]{"Data", "Produto", "Funcionário", "Tipo", "Quantidade", "Motivo"}, 0
        ) {
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };

        JTable tabela = new JTable(modelo);
        add(new JScrollPane(tabela), BorderLayout.CENTER);

        JButton atualizar = new JButton("Atualizar histórico");
        atualizar.addActionListener(e -> carregarHistorico());

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botoes.add(atualizar);
        add(botoes, BorderLayout.SOUTH);

        carregarHistorico();
    }

    private void carregarHistorico() {
        modelo.setRowCount(0);

        List<MovimentacaoEstoque> movimentacoes = movimentacaoDAO.listarTodas();
        List<Produto> produtos = produtoDAO.listarTodos();
        List<Usuario> usuarios = usuarioDAO.listarTodos();

        DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

        for (MovimentacaoEstoque m : movimentacoes) {
            String nomeProduto = "Produto #" + m.getProdutoId();
            String nomeUsuario = "Usuário #" + m.getUsuarioId();

            for (Produto p : produtos) {
                if (p.getId() == m.getProdutoId()) {
                    nomeProduto = p.getNome();
                    break;
                }
            }

            for (Usuario u : usuarios) {
                if (u.getId() == m.getUsuarioId()) {
                    nomeUsuario = u.getNome();
                    break;
                }
            }

            modelo.addRow(new Object[]{
                m.getDataMovimentacao().format(formato),
                nomeProduto,
                nomeUsuario,
                m.getTipo(),
                m.getQuantidade(),
                m.getMotivo()
            });
        }
    }
}
