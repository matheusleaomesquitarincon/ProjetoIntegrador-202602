package com.javastudio.app.dados.rede;

import java.io.IOException;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public final class ChamadaApi {

    private static final int NAO_AUTORIZADO = 401;
    private static Runnable aoExpirarSessao = () -> { };

    private ChamadaApi() {
    }

    public static void definirAoExpirarSessao(Runnable acao) {
        aoExpirarSessao = acao;
    }

    public static <T> void executar(Call<T> chamada, RetornoApi<T> retorno) {
        chamada.enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<T> chamadaFeita, Response<T> resposta) {
                if (resposta.isSuccessful()) {
                    retorno.sucesso(resposta.body());
                    return;
                }
                boolean enviouToken = resposta.raw().request().header("Authorization") != null;
                if (resposta.code() == NAO_AUTORIZADO && enviouToken) {
                    aoExpirarSessao.run();
                    return;
                }
                retorno.falha(ErroApi.mensagem(resposta.code(), lerCorpo(resposta.errorBody())));
            }

            @Override
            public void onFailure(Call<T> chamadaFeita, Throwable erro) {
                if (chamadaFeita.isCanceled()) {
                    return;
                }
                retorno.falha(erro instanceof IOException ? ErroApi.SEM_CONEXAO : "Erro inesperado: " + erro.getMessage());
            }
        });
    }

    private static String lerCorpo(ResponseBody corpo) {
        if (corpo == null) {
            return "";
        }
        try {
            return corpo.string();
        } catch (IOException excecao) {
            return "";
        }
    }
}
