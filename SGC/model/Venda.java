
package model;

import java.time.LocalDateTime;

public class Venda {
    private int id;
    private int usuarioId;
    private LocalDateTime dataVenda;
    private double subtotal;
    private double desconto;
    private double total;
    private String formaPagamento;
    private String status;

    public Venda(int id, int usuarioId, LocalDateTime dataVenda,
                 double subtotal, double desconto, double total,
                 String formaPagamento, String status) {
        this.id = id;
        this.usuarioId = usuarioId;
        this.dataVenda = dataVenda;
        this.subtotal = subtotal;
        this.desconto = desconto;
        this.total = total;
        this.formaPagamento = formaPagamento;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public int getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(int usuarioId) {
        this.usuarioId = usuarioId;
    }

    public LocalDateTime getDataVenda() {
        return dataVenda;
    }

    public void setDataVenda(LocalDateTime dataVenda) {
        this.dataVenda = dataVenda;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(double subtotal) {
        this.subtotal = subtotal;
    }

    public double getDesconto() {
        return desconto;
    }

    public void setDesconto(double desconto) {
        this.desconto = desconto;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    public String getFormaPagamento() {
        return formaPagamento;
    }

    public void setFormaPagamento(String formaPagamento) {
        this.formaPagamento = formaPagamento;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
