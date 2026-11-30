package com.javastudio.app.dados.rede;

import com.javastudio.app.dados.SessaoArmazenamento;
import java.util.concurrent.TimeUnit;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public final class ClienteApi {

    private static final long TEMPO_LIMITE_SEGUNDOS = 15;

    private ClienteApi() {
    }

    public static ApiService criar(String urlBase, SessaoArmazenamento sessao) {
        OkHttpClient cliente = new OkHttpClient.Builder()
                .connectTimeout(TEMPO_LIMITE_SEGUNDOS, TimeUnit.SECONDS)
                .readTimeout(TEMPO_LIMITE_SEGUNDOS, TimeUnit.SECONDS)
                .addInterceptor(corrente -> {
                    String token = sessao.token();
                    Request original = corrente.request();
                    if (token == null) {
                        return corrente.proceed(original);
                    }
                    return corrente.proceed(original.newBuilder()
                            .header("Authorization", "Bearer " + token)
                            .build());
                })
                .build();
        return new Retrofit.Builder()
                .baseUrl(urlBase)
                .client(cliente)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(ApiService.class);
    }
}
