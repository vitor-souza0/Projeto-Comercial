package model;

public class ItemVenda {
    private int id;
    private int vendaId;
    private int produtoId;
    private String nomeItem;
    private double quantidade;
    private double precoUnitario;
    private double subtotal;

    public ItemVenda(int id, int vendaId, int produtoId,
                     String nomeItem, double quantidade,
                     double precoUnitario, double subtotal) {
        this.id = id;
        this.vendaId = vendaId;
        this.produtoId = produtoId;
        this.nomeItem = nomeItem;
        this.quantidade = quantidade;
        this.precoUnitario = precoUnitario;
        this.subtotal = subtotal;
    }

    public int getId() {
        return id;
    }

    public int getVendaId() {
        return vendaId;
    }

    public int getProdutoId() {
        return produtoId;
    }

    public String getNomeItem() {
        return nomeItem;
    }

    public void setNomeItem(String nomeItem) {
        this.nomeItem = nomeItem;
    }

    public double getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(double quantidade) {
        this.quantidade = quantidade;
    }

    public double getPrecoUnitario() {
        return precoUnitario;
    }

    public void setPrecoUnitario(double precoUnitario) {
        this.precoUnitario = precoUnitario;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(double subtotal) {
        this.subtotal = subtotal;
    }
}