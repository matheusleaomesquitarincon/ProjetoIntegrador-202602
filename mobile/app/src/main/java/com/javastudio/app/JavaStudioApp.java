package com.javastudio.app;

import android.app.Application;
import android.content.Context;
import android.content.Intent;
import com.javastudio.app.dados.PreferenciasTema;
import com.javastudio.app.dados.SessaoArmazenamento;
import com.javastudio.app.dados.rede.ApiService;
import com.javastudio.app.dados.rede.ChamadaApi;
import com.javastudio.app.dados.rede.ClienteApi;
import com.javastudio.app.ui.auth.LoginActivity;

public class JavaStudioApp extends Application {

    private SessaoArmazenamento sessao;
    private PreferenciasTema tema;
    private ApiService api;

    public static JavaStudioApp de(Context contexto) {
        return (JavaStudioApp) contexto.getApplicationContext();
    }

    @Override
    public void onCreate() {
        super.onCreate();
        sessao = new SessaoArmazenamento(this);
        tema = new PreferenciasTema(this);
        tema.aplicar();
        api = ClienteApi.criar(BuildConfig.BASE_URL, sessao);
        ChamadaApi.definirAoExpirarSessao(this::encerrarSessaoExpirada);
    }

    public SessaoArmazenamento sessao() {
        return sessao;
    }

    public PreferenciasTema tema() {
        return tema;
    }

    public ApiService api() {
        return api;
    }

    private void encerrarSessaoExpirada() {
        sessao.limpar();
        Intent intencao = new Intent(this, LoginActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK)
                .putExtra(LoginActivity.EXTRA_SESSAO_EXPIRADA, true);
        startActivity(intencao);
    }
}
