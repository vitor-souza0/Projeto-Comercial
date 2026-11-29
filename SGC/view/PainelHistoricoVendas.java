
package view;

import model.Venda;
import model.ItemVenda;
import model.Usuario;
import service.VendaService;
import dao.UsuarioDAO;

import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class PainelHistoricoVendas extends JPanel {

    private VendaService vendaService = new VendaService();
    private UsuarioDAO usuarioDAO = new UsuarioDAO();

    private DefaultTableModel modeloVendas;
    private DefaultTableModel modeloItens;

    private JTable tabelaVendas;
    private JTable tabelaItens;

    private NumberFormat moeda =
        NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));

    private DateTimeFormatter formatoData =
        DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public PainelHistoricoVendas() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel titulo = new JLabel("Histórico de Vendas");
        titulo.setFont(new Font("Arial", Font.BOLD, 22));

        JButton botaoAtualizar = new JButton("Atualizar");

        JPanel topo = new JPanel(new BorderLayout());
        topo.add(titulo, BorderLayout.WEST);
        topo.add(botaoAtualizar, BorderLayout.EAST);

        add(topo, BorderLayout.NORTH);

        modeloVendas = new DefaultTableModel(
            new Object[]{
                "Venda", "Data", "Funcionário",
                "Subtotal", "Desconto", "Total",
                "Pagamento", "Status"
            }, 0
        ) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        modeloItens = new DefaultTableModel(
            new Object[]{
                "Item", "Quantidade", "Preço unitário", "Subtotal"
            }, 0
        ) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabelaVendas = new JTable(modeloVendas);
        tabelaVendas.setRowHeight(24);

        tabelaItens = new JTable(modeloItens);
        tabelaItens.setRowHeight(24);

        JPanel painelItens = new JPanel(new BorderLayout(5, 5));
        painelItens.setBorder(
            BorderFactory.createTitledBorder("Itens da venda selecionada")
        );
        painelItens.add(new JScrollPane(tabelaItens), BorderLayout.CENTER);

        JSplitPane divisao = new JSplitPane(
            JSplitPane.VERTICAL_SPLIT,
            new JScrollPane(tabelaVendas),
            painelItens
        );

        divisao.setResizeWeight(0.65);

        add(divisao, BorderLayout.CENTER);

        tabelaVendas.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                carregarItensSelecionados();
            }
        });

        botaoAtualizar.addActionListener(e -> carregarVendas());

        carregarVendas();
    }

    private void carregarVendas() {
        modeloVendas.setRowCount(0);
        modeloItens.setRowCount(0);

        List<Venda> vendas = vendaService.listarVendas();
        List<Usuario> usuarios = usuarioDAO.listarTodos();

        for (Venda venda : vendas) {
            String nomeUsuario = "Desconhecido";

            for (Usuario usuario : usuarios) {
                if (usuario.getId() == venda.getUsuarioId()) {
                    nomeUsuario = usuario.getNome();
                    break;
                }
            }

            String data = venda.getDataVenda() == null
                ? "-"
                : venda.getDataVenda().format(formatoData);

            modeloVendas.addRow(new Object[]{
                venda.getId(),
                data,
                nomeUsuario,
                moeda.format(venda.getSubtotal()),
                moeda.format(venda.getDesconto()),
                moeda.format(venda.getTotal()),
                venda.getFormaPagamento(),
                venda.getStatus()
            });
        }
    }

    private void carregarItensSelecionados() {
        int linha = tabelaVendas.getSelectedRow();

        modeloItens.setRowCount(0);

        if (linha < 0) return;

        int vendaId = (int) modeloVendas.getValueAt(linha, 0);

        List<ItemVenda> itens = vendaService.listarItens(vendaId);

        for (ItemVenda item : itens) {
            modeloItens.addRow(new Object[]{
                item.getNomeItem(),
                item.getQuantidade(),
                moeda.format(item.getPrecoUnitario()),
                moeda.format(item.getSubtotal())
            });
        }
    }
}
