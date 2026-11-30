package com.javastudio.app.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.snackbar.Snackbar;
import com.javastudio.app.JavaStudioApp;
import com.javastudio.app.R;
import com.javastudio.app.dados.rede.ChamadaApi;
import com.javastudio.app.dados.rede.LoginRequisicao;
import com.javastudio.app.dados.rede.LoginResposta;
import com.javastudio.app.dados.rede.RetornoApi;
import com.javastudio.app.databinding.ActivityLoginBinding;
import com.javastudio.app.ui.BarrasDoSistema;
import com.javastudio.app.ui.principal.PrincipalActivity;

public class LoginActivity extends AppCompatActivity {

    public static final String EXTRA_EMAIL = "email";
    public static final String EXTRA_SESSAO_EXPIRADA = "sessao_expirada";

    private ActivityLoginBinding visao;

    @Override
    protected void onCreate(Bundle estadoSalvo) {
        super.onCreate(estadoSalvo);
        visao = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(visao.getRoot());
        BarrasDoSistema.ajustar(this, visao.getRoot());

        visao.botaoEntrar.setOnClickListener(clique -> entrar());
        visao.botaoCriarCadastro.setOnClickListener(clique -> startActivity(new Intent(this, CadastroActivity.class)));
        visao.inputSenha.setOnEditorActionListener((campo, acao, evento) -> {
            if (acao == EditorInfo.IME_ACTION_DONE) {
                entrar();
                return true;
            }
            return false;
        });
        tratarIntencao(getIntent());
    }

    @Override
    protected void onNewIntent(Intent intencao) {
        super.onNewIntent(intencao);
        tratarIntencao(intencao);
    }

    private void tratarIntencao(Intent intencao) {
        String email = intencao.getStringExtra(EXTRA_EMAIL);
        if (email != null) {
            visao.inputEmail.setText(email);
            visao.inputSenha.setText("");
            visao.inputSenha.requestFocus();
        }
        if (intencao.getBooleanExtra(EXTRA_SESSAO_EXPIRADA, false)) {
            Snackbar.make(visao.getRoot(), R.string.login_sessao_expirada, Snackbar.LENGTH_LONG).show();
        }
    }

    private void entrar() {
        String email = ValidadorCadastro.normalizarEmail(texto(visao.inputEmail.getText()));
        String senha = texto(visao.inputSenha.getText());
        if (email.isEmpty() || senha.isEmpty()) {
            mostrarErro(getString(R.string.login_preencha));
            return;
        }
        mostrarErro(null);
        definirCarregando(true);
        JavaStudioApp app = JavaStudioApp.de(this);
        ChamadaApi.executar(app.api().entrar(new LoginRequisicao(email, senha)), new RetornoApi<>() {
            @Override
            public void sucesso(LoginResposta resposta) {
                app.sessao().salvar(resposta.getToken(), resposta.getEmail());
                startActivity(new Intent(LoginActivity.this, PrincipalActivity.class)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
                finish();
            }

            @Override
            public void falha(String mensagem) {
                definirCarregando(false);
                mostrarErro(mensagem);
            }
        });
    }

    private void definirCarregando(boolean carregando) {
        visao.botaoEntrar.setEnabled(!carregando);
        visao.botaoEntrar.setText(carregando ? R.string.login_entrando : R.string.login_entrar);
    }

    private void mostrarErro(String mensagem) {
        visao.textoErro.setText(mensagem);
        visao.textoErro.setVisibility(mensagem == null ? View.GONE : View.VISIBLE);
    }

    private static String texto(CharSequence valor) {
        return valor == null ? "" : valor.toString();
    }
}
