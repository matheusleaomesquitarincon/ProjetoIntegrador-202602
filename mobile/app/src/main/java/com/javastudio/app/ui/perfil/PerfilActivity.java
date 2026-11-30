package com.javastudio.app.ui.perfil;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.javastudio.app.JavaStudioApp;
import com.javastudio.app.R;
import com.javastudio.app.dados.rede.ChamadaApi;
import com.javastudio.app.dados.rede.PerfilResposta;
import com.javastudio.app.dados.rede.RetornoApi;
import com.javastudio.app.databinding.ActivityPerfilBinding;
import com.javastudio.app.ui.BarrasDoSistema;
import com.javastudio.app.ui.auth.LoginActivity;

public class PerfilActivity extends AppCompatActivity {

    private ActivityPerfilBinding visao;

    @Override
    protected void onCreate(Bundle estadoSalvo) {
        super.onCreate(estadoSalvo);
        visao = ActivityPerfilBinding.inflate(getLayoutInflater());
        setContentView(visao.getRoot());
        BarrasDoSistema.ajustar(this, visao.getRoot());

        JavaStudioApp app = JavaStudioApp.de(this);
        visao.barra.setNavigationOnClickListener(clique -> finish());
        visao.textoEmail.setText(app.sessao().email());
        visao.botaoSair.setOnClickListener(clique -> sair());
        carregarPerfil(app);
    }

    private void carregarPerfil(JavaStudioApp app) {
        visao.textoPontuacao.setText(R.string.perfil_carregando);
        ChamadaApi.executar(app.api().perfil(), new RetornoApi<>() {
            @Override
            public void sucesso(PerfilResposta perfil) {
                visao.textoEmail.setText(perfil.getEmail());
                visao.textoPontuacao.setText(getString(R.string.perfil_pontuacao, perfil.getPontuacaoTotal()));
            }

            @Override
            public void falha(String mensagem) {
                visao.textoPontuacao.setText(mensagem);
            }
        });
    }

    private void sair() {
        JavaStudioApp.de(this).sessao().limpar();
        startActivity(new Intent(this, LoginActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
        finish();
    }
}
