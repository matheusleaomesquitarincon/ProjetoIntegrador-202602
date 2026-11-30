package com.javastudio.app.dados.rede;

import java.util.List;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface ApiService {

    @POST("api/auth/cadastro")
    Call<UsuarioResposta> cadastrar(@Body CadastroRequisicao requisicao);

    @POST("api/auth/login")
    Call<LoginResposta> entrar(@Body LoginRequisicao requisicao);

    @GET("api/auth/me")
    Call<PerfilResposta> perfil();

    @GET("api/notas")
    Call<List<NotaResposta>> listarNotas();

    @POST("api/notas")
    Call<NotaResposta> criarNota(@Body NotaRequisicao requisicao);

    @PUT("api/notas/{id}")
    Call<NotaResposta> atualizarNota(@Path("id") long id, @Body NotaRequisicao requisicao);

    @DELETE("api/notas/{id}")
    Call<Void> apagarNota(@Path("id") long id);

    @GET("api/materiais/{topico}/{dificuldade}")
    Call<MaterialResposta> material(@Path("topico") String topico, @Path("dificuldade") String dificuldade);

    @GET("api/materiais/{topico}/{dificuldade}/md")
    Call<ResponseBody> baixarMaterial(@Path("topico") String topico, @Path("dificuldade") String dificuldade);

    @GET("api/quiz/pontuacao")
    Call<PontuacaoResposta> pontuacao();

    @GET("api/quiz/{topico}/{dificuldade}")
    Call<List<PerguntaResposta>> perguntas(@Path("topico") String topico, @Path("dificuldade") String dificuldade);

    @POST("api/quiz/{topico}/{dificuldade}/corrigir")
    Call<CorrecaoResposta> corrigir(@Path("topico") String topico, @Path("dificuldade") String dificuldade,
                                    @Body CorrecaoRequisicao requisicao);
}
