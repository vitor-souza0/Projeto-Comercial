
package service;

import dao.VendaDAO;
import dao.ProdutoDAO;
import model.Venda;
import model.ItemVenda;
import model.Produto;
import java.util.List;

public class VendaService {

    private VendaDAO vendaDAO = new VendaDAO();
    private ProdutoDAO produtoDAO = new ProdutoDAO();
    
    public int finalizarVenda(Venda venda, List<ItemVenda> itens) {
        if (venda == null || itens == null || itens.isEmpty()
            || venda.getUsuarioId() <= 0) {
            return -1;
        }

        if (venda.getDesconto() < 0 || venda.getSubtotal() < 0) {
            return -1;
        }

        double subtotalCalculado = 0;

        for (ItemVenda item : itens) {
            if (item.getQuantidade() <= 0 || item.getPrecoUnitario() < 0) {
                return -1;
            }

            Produto produto = produtoDAO.buscarPorId(item.getProdutoId());

            if (produto == null || !produto.isAtivo()) return -1;

            if ("PRODUTO".equals(produto.getTipo()) && produto.isControlaEstoque()) {
                if (produto.getQuantidade() < item.getQuantidade()) return -1;
            }

            if (!"PRODUTO".equals(produto.getTipo())
                && !"SERVICO".equals(produto.getTipo())) {
                return -1;
            }

            item.setNomeItem(produto.getNome());
            item.setPrecoUnitario(produto.getPreco());
            item.setSubtotal(item.getQuantidade() * produto.getPreco());
            subtotalCalculado += item.getSubtotal();
        }

        if (venda.getDesconto() > subtotalCalculado) return -1;

        venda.setSubtotal(subtotalCalculado);
        venda.setTotal(subtotalCalculado - venda.getDesconto());
        venda.setStatus("CONCLUIDA");

        int vendaId = vendaDAO.registrarVenda(venda, itens);

        if (vendaId <= 0) return -1;

        return vendaId;
    }

    public List<Venda> listarVendas() {
        return vendaDAO.listarTodas();
    }

    public List<ItemVenda> listarItens(int vendaId) {
        return vendaDAO.listarItens(vendaId);
    }
}
