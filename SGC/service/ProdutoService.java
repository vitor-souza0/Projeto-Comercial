
package service;

import dao.ProdutoDAO;
import dao.MovimentacaoEstoqueDAO;
import model.Produto;
import model.MovimentacaoEstoque;
import java.time.LocalDateTime;
import java.util.List;

public class ProdutoService {

    private ProdutoDAO produtoDAO = new ProdutoDAO();
    private MovimentacaoEstoqueDAO movimentacaoDAO = new MovimentacaoEstoqueDAO();

    public boolean cadastrar(Produto produto) {
        if (produto == null || produto.getNome() == null
            || produto.getNome().trim().isEmpty()
            || produto.getCodigo() == null
            || produto.getCodigo().trim().isEmpty()
            || produto.getPreco() < 0) {
            return false;
        }

        if ("SERVICO".equals(produto.getTipo())) {
            produto.setControlaEstoque(false);
            produto.setQuantidade(0);
        } else if ("PRODUTO".equals(produto.getTipo())) {
            produto.setControlaEstoque(true);
        } else {
            return false;
        }

        return produtoDAO.cadastrar(produto);
    }

    public Produto buscarPorId(int id) {
        return produtoDAO.buscarPorId(id);
    }

    public List<Produto> listarAtivos() {
        return produtoDAO.listarAtivos();
    }

    public boolean movimentarEstoque(int produtoId, int usuarioId,
            String tipo, double quantidade, String motivo) {

        Produto produto = produtoDAO.buscarPorId(produtoId);

        if (produto == null || !produto.isAtivo()
            || !produto.isControlaEstoque() || usuarioId <= 0) {
            return false;
        }

        if (quantidade <= 0 && !"AJUSTE".equals(tipo)) {
            return false;
        }

        if (!"ENTRADA".equals(tipo) && !"SAIDA".equals(tipo)
            && !"AJUSTE".equals(tipo)) {
            return false;
        }

        double anterior = produto.getQuantidade();
        double novaQuantidade;

        if ("ENTRADA".equals(tipo)) {
            novaQuantidade = anterior + quantidade;
        } else if ("SAIDA".equals(tipo)) {
            if (quantidade > anterior) return false;
            novaQuantidade = anterior - quantidade;
        } else {
            if (quantidade < 0) return false;
            novaQuantidade = quantidade;
        }

        if (novaQuantidade < 0) return false;

        double movimentacao = "AJUSTE".equals(tipo)
            ? novaQuantidade - anterior : quantidade;

        if (movimentacao == 0) return false;

        if (!produtoDAO.atualizarQuantidade(produtoId, novaQuantidade)) {
            return false;
        }

        MovimentacaoEstoque registro = new MovimentacaoEstoque(
            0, produtoId, usuarioId, tipo, movimentacao,
            motivo, LocalDateTime.now()
        );

        if (!movimentacaoDAO.registrar(registro)) {
            produtoDAO.atualizarQuantidade(produtoId, anterior);
            return false;
        }

        return true;
    }
}
