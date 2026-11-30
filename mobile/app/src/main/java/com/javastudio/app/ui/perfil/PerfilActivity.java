package com.javastudio.app.ui.perfil;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.javastudio.app.JavaStudioApp;
import com.javastudio.app.R;
import com.javastudio.app.dados.rede.ChamadaApi;
import com.javastudio.app.dados.rede.PerfilResposta;
import com.javastudio.app.dados.rede.RetornoApi;
import com.javastudio.app.databinding.ActivityPerfilBinding;
import com.javastudio.app.ui.BarrasDoSistema;
import com.javastudio.app.ui.TextoExibicao;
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
        String email = app.sessao().email();
        visao.barra.setNavigationOnClickListener(clique -> finish());
        visao.textoAvatar.setText(TextoExibicao.inicial(email));
        visao.textoEmail.setText(email);
        visao.chaveModoEscuro.setChecked(app.tema().modoEscuro());
        visao.chaveModoEscuro.setOnCheckedChangeListener((chave, ligado) -> {
            if (ligado != app.tema().modoEscuro()) {
                app.tema().alternar();
            }
        });
        visao.botaoSair.setOnClickListener(clique -> confirmarSaida());
        visao.botaoTentarNovamente.setOnClickListener(clique -> carregarPerfil());
        carregarPerfil();
    }

    private void carregarPerfil() {
        visao.carregandoPontuacao.setVisibility(View.VISIBLE);
        visao.textoPontuacao.setVisibility(View.GONE);
        visao.estadoErro.setVisibility(View.GONE);
        ChamadaApi.executar(JavaStudioApp.de(this).api().perfil(), new RetornoApi<>() {
            @Override
            public void sucesso(PerfilResposta perfil) {
                visao.carregandoPontuacao.setVisibility(View.GONE);
                visao.textoPontuacao.setVisibility(View.VISIBLE);
                visao.textoPontuacao.setText(getString(R.string.quiz_pontos, perfil.getPontuacaoTotal()));
                visao.textoEmail.setText(perfil.getEmail());
            }

            @Override
            public void falha(String mensagem) {
                visao.carregandoPontuacao.setVisibility(View.GONE);
                visao.textoPontuacao.setVisibility(View.VISIBLE);
                visao.textoPontuacao.setText("—");
                visao.textoErro.setText(mensagem);
                visao.estadoErro.setVisibility(View.VISIBLE);
            }
        });
    }

    private void confirmarSaida() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.perfil_sair_titulo)
                .setMessage(R.string.perfil_sair_texto)
                .setNegativeButton(R.string.perfil_cancelar, null)
                .setPositiveButton(R.string.perfil_sair_confirmar, (dialogo, botao) -> sair())
                .show();
    }

    private void sair() {
        JavaStudioApp.de(this).sessao().limpar();
        startActivity(new Intent(this, LoginActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
        finish();
    }
}
