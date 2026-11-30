package com.javastudio.app.ui.principal;

import android.content.Intent;
import android.os.Bundle;
import androidx.annotation.IdRes;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import com.javastudio.app.JavaStudioApp;
import com.javastudio.app.R;
import com.javastudio.app.databinding.ActivityPrincipalBinding;
import com.javastudio.app.ui.BarrasDoSistema;
import com.javastudio.app.ui.EmConstrucaoFragment;
import com.javastudio.app.ui.TextoExibicao;
import com.javastudio.app.ui.anotacoes.AnotacoesFragment;
import com.javastudio.app.ui.inicio.InicioFragment;
import com.javastudio.app.ui.perfil.PerfilActivity;

public class PrincipalActivity extends AppCompatActivity implements NavegacaoPrincipal {

    private ActivityPrincipalBinding visao;

    @Override
    protected void onCreate(Bundle estadoSalvo) {
        super.onCreate(estadoSalvo);
        visao = ActivityPrincipalBinding.inflate(getLayoutInflater());
        setContentView(visao.getRoot());
        BarrasDoSistema.ajustarSemBase(this, visao.getRoot());

        JavaStudioApp app = JavaStudioApp.de(this);
        visao.botaoAvatar.setText(TextoExibicao.inicial(app.sessao().email()));
        visao.botaoAvatar.setOnClickListener(clique -> startActivity(new Intent(this, PerfilActivity.class)));
        visao.botaoTema.setText(app.tema().modoEscuro() ? R.string.topo_modo_claro : R.string.topo_modo_escuro);
        visao.botaoTema.setOnClickListener(clique -> app.tema().alternar());

        visao.navegacao.setOnItemSelectedListener(item -> {
            mostrarAba(item.getItemId());
            return true;
        });
        visao.navegacao.setOnItemReselectedListener(item -> { });
        if (estadoSalvo == null) {
            mostrarAba(R.id.aba_inicio);
        }
    }

    @Override
    public void abrirAba(@IdRes int aba) {
        visao.navegacao.setSelectedItemId(aba);
    }

    private void mostrarAba(@IdRes int aba) {
        FragmentManager gerenciador = getSupportFragmentManager();
        String etiqueta = String.valueOf(aba);
        FragmentTransaction transacao = gerenciador.beginTransaction().setReorderingAllowed(true);
        for (Fragment fragmento : gerenciador.getFragments()) {
            if (!etiqueta.equals(fragmento.getTag())) {
                transacao.hide(fragmento);
            }
        }
        Fragment existente = gerenciador.findFragmentByTag(etiqueta);
        if (existente == null) {
            transacao.add(R.id.conteudo, criarFragmento(aba), etiqueta);
        } else {
            transacao.show(existente);
        }
        transacao.commit();
    }

    private Fragment criarFragmento(@IdRes int aba) {
        if (aba == R.id.aba_anotacoes) {
            return new AnotacoesFragment();
        }
        if (aba == R.id.aba_materiais) {
            return EmConstrucaoFragment.criar(R.string.materiais_eyebrow, R.string.materiais_titulo);
        }
        if (aba == R.id.aba_quiz) {
            return EmConstrucaoFragment.criar(R.string.quiz_eyebrow, R.string.quiz_titulo);
        }
        return new InicioFragment();
    }
}
