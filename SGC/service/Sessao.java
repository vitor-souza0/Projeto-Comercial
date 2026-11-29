
package service;

import model.Usuario;

public class Sessao {
    private static Usuario usuarioAtual;

    public static void iniciar(Usuario usuario) {
        usuarioAtual = usuario;
    }

    public static Usuario getUsuarioAtual() {
        return usuarioAtual;
    }

    public static int getUsuarioId() {
        return usuarioAtual == null ? 0 : usuarioAtual.getId();
    }

    public static void encerrar() {
        usuarioAtual = null;
    }
}
