package com.javastudio.app.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputLayout;
import com.javastudio.app.JavaStudioApp;
import com.javastudio.app.R;
import com.javastudio.app.dados.rede.CadastroRequisicao;
import com.javastudio.app.dados.rede.ChamadaApi;
import com.javastudio.app.dados.rede.RetornoApi;
import com.javastudio.app.dados.rede.UsuarioResposta;
import com.javastudio.app.databinding.ActivityCadastroBinding;
import com.javastudio.app.ui.BarrasDoSistema;

public class CadastroActivity extends AppCompatActivity {

    private ActivityCadastroBinding visao;

    @Override
    protected void onCreate(Bundle estadoSalvo) {
        super.onCreate(estadoSalvo);
        visao = ActivityCadastroBinding.inflate(getLayoutInflater());
        setContentView(visao.getRoot());
        BarrasDoSistema.ajustar(this, visao.getRoot());

        visao.barra.setNavigationOnClickListener(clique -> finish());
        visao.botaoVoltarLogin.setOnClickListener(clique -> finish());
        visao.botaoCriarConta.setOnClickListener(clique -> cadastrar());
    }

    private void cadastrar() {
        String email = ValidadorCadastro.normalizarEmail(texto(visao.inputEmail.getText()));
        String senha = texto(visao.inputSenha.getText());
        String confirmacao = texto(visao.inputConfirmacao.getText());
        limparErros();

        ValidadorCadastro.Problema problema = ValidadorCadastro.validar(email, senha, confirmacao);
        if (problema != null) {
            campoDe(problema.campo()).setError(getString(problema.mensagem()));
            return;
        }

        definirCarregando(true);
        ChamadaApi.executar(JavaStudioApp.de(this).api().cadastrar(new CadastroRequisicao(email, senha, confirmacao)),
                new RetornoApi<>() {
                    @Override
                    public void sucesso(UsuarioResposta resposta) {
                        startActivity(new Intent(CadastroActivity.this, CadastroConcluidoActivity.class)
                                .putExtra(LoginActivity.EXTRA_EMAIL, resposta.getEmail()));
                        finish();
                    }

                    @Override
                    public void falha(String mensagem) {
                        definirCarregando(false);
                        visao.textoErro.setText(mensagem);
                        visao.textoErro.setVisibility(View.VISIBLE);
                    }
                });
    }

    private TextInputLayout campoDe(ValidadorCadastro.Campo campo) {
        return switch (campo) {
            case EMAIL -> visao.campoEmail;
            case SENHA -> visao.campoSenha;
            case CONFIRMACAO -> visao.campoConfirmacao;
        };
    }

    private void limparErros() {
        visao.campoEmail.setError(null);
        visao.campoSenha.setError(null);
        visao.campoConfirmacao.setError(null);
        visao.textoErro.setVisibility(View.GONE);
    }

    private void definirCarregando(boolean carregando) {
        visao.botaoCriarConta.setEnabled(!carregando);
        visao.botaoCriarConta.setText(carregando ? R.string.cadastro_criando : R.string.cadastro_criar);
    }

    private static String texto(CharSequence valor) {
        return valor == null ? "" : valor.toString();
    }
}
