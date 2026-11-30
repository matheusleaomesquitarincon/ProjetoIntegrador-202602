package com.javastudio.app.dados.rede;

public interface RetornoApi<T> {

    void sucesso(T resposta);

    void falha(String mensagem);
}
