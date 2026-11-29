
package model;

import java.time.LocalDateTime;

public class MovimentacaoEstoque {
    private int id;
    private int produtoId;
    private int usuarioId;
    private String tipo;
    private double quantidade;
    private String motivo;
    private LocalDateTime dataMovimentacao;

    public MovimentacaoEstoque(int id, int produtoId, int usuarioId,
                               String tipo, double quantidade,
                               String motivo, LocalDateTime dataMovimentacao) {
        this.id = id;
        this.produtoId = produtoId;
        this.usuarioId = usuarioId;
        this.tipo = tipo;
        this.quantidade = quantidade;
        this.motivo = motivo;
        this.dataMovimentacao = dataMovimentacao;
    }

    public int getId() {
        return id;
    }

    public int getProdutoId() {
        return produtoId;
    }

    public int getUsuarioId() {
        return usuarioId;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public double getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(double quantidade) {
        this.quantidade = quantidade;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    public LocalDateTime getDataMovimentacao() {
        return dataMovimentacao;
    }

    public void setDataMovimentacao(LocalDateTime dataMovimentacao) {
        this.dataMovimentacao = dataMovimentacao;
    }
}
