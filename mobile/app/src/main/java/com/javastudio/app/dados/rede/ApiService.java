package com.javastudio.app.dados.rede;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;

public interface ApiService {

    @POST("api/auth/cadastro")
    Call<UsuarioResposta> cadastrar(@Body CadastroRequisicao requisicao);

    @POST("api/auth/login")
    Call<LoginResposta> entrar(@Body LoginRequisicao requisicao);

    @GET("api/auth/me")
    Call<PerfilResposta> perfil();
}
