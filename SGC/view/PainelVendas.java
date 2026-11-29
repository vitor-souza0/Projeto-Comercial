
package view;

import dao.ProdutoDAO;
import model.Produto;
import model.Venda;
import model.ItemVenda;
import service.VendaService;
import service.Sessao;
import java.awt.*;
import java.time.LocalDateTime;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public class PainelVendas extends JPanel {

    private ProdutoDAO produtoDAO = new ProdutoDAO();
    private VendaService vendaService = new VendaService();

    private List<Produto> produtosDisponiveis = new ArrayList<>();
    private List<ItemVenda> carrinho = new ArrayList<>();

    private JComboBox<String> comboProdutos;
    private JTextField campoQuantidade;
    private JTextField campoDesconto;
    private JComboBox<String> comboPagamento;
    private JLabel labelSubtotal;
    private JLabel labelTotal;
    private DefaultTableModel modeloTabela;

    private NumberFormat moeda =
        NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));

    public PainelVendas() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel titulo = new JLabel("Registro de Vendas");
        titulo.setFont(new Font("Arial", Font.BOLD, 22));
        add(titulo, BorderLayout.NORTH);

        JPanel centro = new JPanel(new BorderLayout(10, 10));

        JPanel formulario = new JPanel(new FlowLayout(FlowLayout.LEFT));

        comboProdutos = new JComboBox<>();
        comboProdutos.setPreferredSize(new Dimension(300, 28));

        campoQuantidade = new JTextField("1", 6);

        JButton botaoAdicionar = new JButton("Adicionar item");
        JButton botaoRemover = new JButton("Remover item");

        formulario.add(new JLabel("Produto/Serviço:"));
        formulario.add(comboProdutos);
        formulario.add(new JLabel("Quantidade:"));
        formulario.add(campoQuantidade);
        formulario.add(botaoAdicionar);
        formulario.add(botaoRemover);

        modeloTabela = new DefaultTableModel(
            new Object[]{"Código", "Item", "Quantidade", "Preço unitário", "Subtotal"}, 0
        ) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable tabela = new JTable(modeloTabela);
        tabela.setRowHeight(25);

        centro.add(formulario, BorderLayout.NORTH);
        centro.add(new JScrollPane(tabela), BorderLayout.CENTER);

        add(centro, BorderLayout.CENTER);

        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        campoDesconto = new JTextField("0", 8);

        comboPagamento = new JComboBox<>(new String[]{
            "DINHEIRO", "PIX", "CARTAO_CREDITO", "CARTAO_DEBITO"
        });

        labelSubtotal = new JLabel("Subtotal: R$ 0,00");
        labelTotal = new JLabel("Total: R$ 0,00");
        labelTotal.setFont(new Font("Arial", Font.BOLD, 16));

        JButton botaoFinalizar = new JButton("Finalizar venda");

        rodape.add(new JLabel("Desconto (R$):"));
        rodape.add(campoDesconto);
        rodape.add(new JLabel("Pagamento:"));
        rodape.add(comboPagamento);
        rodape.add(labelSubtotal);
        rodape.add(labelTotal);
        rodape.add(botaoFinalizar);

        add(rodape, BorderLayout.SOUTH);

        botaoAdicionar.addActionListener(e -> adicionarItem());
        botaoRemover.addActionListener(e -> removerItem(tabela));
        botaoFinalizar.addActionListener(e -> finalizarVenda());

        campoDesconto.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) {
                atualizarTotais();
            }

            public void removeUpdate(DocumentEvent e) {
                atualizarTotais();
            }

            public void changedUpdate(DocumentEvent e) {
                atualizarTotais();
            }
        });

        carregarProdutos();
    }

    private void carregarProdutos() {
        produtosDisponiveis = produtoDAO.listarAtivos();
        comboProdutos.removeAllItems();

        for (Produto p : produtosDisponiveis) {
            comboProdutos.addItem(
                p.getCodigo() + " - " + p.getNome()
                + " (" + p.getTipo() + ") - " + moeda.format(p.getPreco())
            );
        }
    }

    private void adicionarItem() {
        int indice = comboProdutos.getSelectedIndex();

        if (indice < 0 || indice >= produtosDisponiveis.size()) {
            JOptionPane.showMessageDialog(this, "Selecione um produto ou serviço.");
            return;
        }

        Produto produto = produtosDisponiveis.get(indice);

        try {
            double quantidade = Double.parseDouble(
                campoQuantidade.getText().trim().replace(",", ".")
            );

            if (quantidade <= 0) {
                JOptionPane.showMessageDialog(this, "Informe uma quantidade válida.");
                return;
            }

            double quantidadeCarrinho = 0;

            for (ItemVenda item : carrinho) {
                if (item.getProdutoId() == produto.getId()) {
                    quantidadeCarrinho += item.getQuantidade();
                }
            }

            if ("PRODUTO".equals(produto.getTipo())
                && produto.isControlaEstoque()
                && quantidadeCarrinho + quantidade > produto.getQuantidade()) {
                JOptionPane.showMessageDialog(
                    this,
                    "Estoque insuficiente. Disponível: " + produto.getQuantidade()
                );
                return;
            }

            double subtotal = quantidade * produto.getPreco();

            ItemVenda item = new ItemVenda(
                0, 0, produto.getId(), produto.getNome(),
                quantidade, produto.getPreco(), subtotal
            );

            carrinho.add(item);

            modeloTabela.addRow(new Object[]{
                produto.getCodigo(),
                produto.getNome(),
                quantidade,
                moeda.format(produto.getPreco()),
                moeda.format(subtotal)
            });

            campoQuantidade.setText("1");
            atualizarTotais();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Quantidade inválida.");
        }
    }

    private void removerItem(JTable tabela) {
        int linha = tabela.getSelectedRow();

        if (linha < 0) {
            JOptionPane.showMessageDialog(this, "Selecione um item do carrinho.");
            return;
        }

        carrinho.remove(linha);
        modeloTabela.removeRow(linha);
        atualizarTotais();
    }

    private double calcularSubtotal() {
        double subtotal = 0;

        for (ItemVenda item : carrinho) {
            subtotal += item.getQuantidade() * item.getPrecoUnitario();
        }

        return subtotal;
    }

    private double lerDesconto() {
        String texto = campoDesconto.getText().trim().replace(",", ".");

        if (texto.isEmpty()) return 0;

        return Double.parseDouble(texto);
    }

    private void atualizarTotais() {
        double subtotal = calcularSubtotal();

        try {
            double desconto = lerDesconto();

            labelSubtotal.setText("Subtotal: " + moeda.format(subtotal));
            labelTotal.setText("Total: " + moeda.format(subtotal - desconto));

        } catch (NumberFormatException e) {
            labelSubtotal.setText("Subtotal: " + moeda.format(subtotal));
            labelTotal.setText("Total: valor inválido");
        }
    }

    private void finalizarVenda() {
        if (carrinho.isEmpty()) {
            JOptionPane.showMessageDialog(this, "O carrinho está vazio.");
            return;
        }

        try {
            double desconto = lerDesconto();
            double subtotal = calcularSubtotal();

            if (desconto < 0 || desconto > subtotal) {
                JOptionPane.showMessageDialog(this, "Desconto inválido.");
                return;
            }

            int usuarioId = Sessao.getUsuarioId();

            if (usuarioId <= 0) {
                JOptionPane.showMessageDialog(this, "Usuário não identificado.");
                return;
            }

            List<ItemVenda> itensVenda = new ArrayList<>();

            for (ItemVenda item : carrinho) {
                itensVenda.add(new ItemVenda(
                    0, 0, item.getProdutoId(), item.getNomeItem(),
                    item.getQuantidade(), item.getPrecoUnitario(),
                    item.getSubtotal()
                ));
            }

            Venda venda = new Venda(
                0, usuarioId, LocalDateTime.now(),
                subtotal, desconto, subtotal - desconto,
                (String) comboPagamento.getSelectedItem(),
                "CONCLUIDA"
            );

            int vendaId = vendaService.finalizarVenda(venda, itensVenda);

            if (vendaId > 0) {
                JOptionPane.showMessageDialog(
                    this,
                    "Venda #" + vendaId + " registrada com sucesso!"
                );

                carrinho.clear();
                modeloTabela.setRowCount(0);
                campoDesconto.setText("0");
                campoQuantidade.setText("1");

                carregarProdutos();
                atualizarTotais();

            } else {
                JOptionPane.showMessageDialog(
                    this,
                    "Não foi possível registrar a venda. Verifique os produtos e o estoque."
                );
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Valor de desconto inválido.");
        }
    }
}
