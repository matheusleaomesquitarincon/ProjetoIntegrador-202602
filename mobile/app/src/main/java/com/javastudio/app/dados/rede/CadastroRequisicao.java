package com.javastudio.app.dados.rede;

public class CadastroRequisicao {

    private final String email;
    private final String senha;
    private final String confirmacao;

    public CadastroRequisicao(String email, String senha, String confirmacao) {
        this.email = email;
        this.senha = senha;
        this.confirmacao = confirmacao;
    }
}
