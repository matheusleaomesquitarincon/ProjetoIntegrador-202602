package com.javastudio.app.ui.anotacoes;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.javastudio.app.JavaStudioApp;
import com.javastudio.app.R;
import com.javastudio.app.dados.rede.ApiService;
import com.javastudio.app.dados.rede.ChamadaApi;
import com.javastudio.app.dados.rede.NotaRequisicao;
import com.javastudio.app.dados.rede.NotaResposta;
import com.javastudio.app.dados.rede.RetornoApi;
import com.javastudio.app.databinding.ActivityNotaEditorBinding;
import com.javastudio.app.ui.Aviso;
import com.javastudio.app.ui.BarrasDoSistema;

public class NotaEditorActivity extends AppCompatActivity {

    private static final String EXTRA_ID = "id";
    private static final String EXTRA_TITULO = "titulo";
    private static final String EXTRA_CONTEUDO = "conteudo";
    private static final String ESTADO_ID = "id";
    private static final long SEM_ID = -1;

    private ActivityNotaEditorBinding visao;
    private long notaId = SEM_ID;

    public static Intent nova(Context contexto) {
        return new Intent(contexto, NotaEditorActivity.class);
    }

    public static Intent editar(Context contexto, NotaResposta nota) {
        return new Intent(contexto, NotaEditorActivity.class)
                .putExtra(EXTRA_ID, nota.getId())
                .putExtra(EXTRA_TITULO, nota.getTitulo())
                .putExtra(EXTRA_CONTEUDO, nota.getConteudo());
    }

    @Override
    protected void onCreate(Bundle estadoSalvo) {
        super.onCreate(estadoSalvo);
        visao = ActivityNotaEditorBinding.inflate(getLayoutInflater());
        setContentView(visao.getRoot());
        BarrasDoSistema.ajustar(this, visao.getRoot());

        if (estadoSalvo != null) {
            notaId = estadoSalvo.getLong(ESTADO_ID, SEM_ID);
        } else {
            notaId = getIntent().getLongExtra(EXTRA_ID, SEM_ID);
            visao.inputTitulo.setText(getIntent().getStringExtra(EXTRA_TITULO));
            visao.inputConteudo.setText(getIntent().getStringExtra(EXTRA_CONTEUDO));
        }
        atualizarModo();

        visao.barra.setNavigationOnClickListener(clique -> finish());
        visao.botaoSalvar.setOnClickListener(clique -> salvar());
        visao.botaoApagar.setOnClickListener(clique -> confirmarExclusao());
    }

    @Override
    protected void onSaveInstanceState(Bundle estado) {
        super.onSaveInstanceState(estado);
        estado.putLong(ESTADO_ID, notaId);
    }

    private boolean editando() {
        return notaId != SEM_ID;
    }

    private void atualizarModo() {
        visao.barra.setTitle(editando() ? R.string.anotacoes_editar : R.string.anotacoes_nova);
        visao.botaoApagar.setVisibility(editando() ? View.VISIBLE : View.GONE);
    }

    private void salvar() {
        String titulo = texto(visao.inputTitulo.getText()).trim();
        String conteudo = texto(visao.inputConteudo.getText()).trim();
        visao.campoTitulo.setError(null);
        visao.campoConteudo.setError(null);
        mostrarErro(null);
        if (titulo.isEmpty()) {
            visao.campoTitulo.setError(getString(R.string.anotacoes_erro_titulo));
            return;
        }
        if (conteudo.isEmpty()) {
            visao.campoConteudo.setError(getString(R.string.anotacoes_erro_conteudo));
            return;
        }

        definirOcupado(true);
        ApiService api = JavaStudioApp.de(this).api();
        NotaRequisicao requisicao = new NotaRequisicao(titulo, conteudo);
        ChamadaApi.executar(editando() ? api.atualizarNota(notaId, requisicao) : api.criarNota(requisicao),
                new RetornoApi<>() {
                    @Override
                    public void sucesso(NotaResposta nota) {
                        definirOcupado(false);
                        notaId = nota.getId();
                        atualizarModo();
                        Aviso.mostrar(visao.getRoot(), R.string.anotacoes_salva, visao.rodape);
                    }

                    @Override
                    public void falha(String mensagem) {
                        definirOcupado(false);
                        mostrarErro(mensagem);
                    }
                });
    }

    private void confirmarExclusao() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.anotacoes_confirmar_titulo)
                .setMessage(R.string.anotacoes_confirmar_texto)
                .setNegativeButton(R.string.anotacoes_cancelar, null)
                .setPositiveButton(R.string.anotacoes_apagar, (dialogo, botao) -> apagar())
                .show();
    }

    private void apagar() {
        definirOcupado(true);
        ChamadaApi.executar(JavaStudioApp.de(this).api().apagarNota(notaId), new RetornoApi<>() {
            @Override
            public void sucesso(Void resposta) {
                finish();
            }

            @Override
            public void falha(String mensagem) {
                definirOcupado(false);
                mostrarErro(mensagem);
            }
        });
    }

    private void definirOcupado(boolean ocupado) {
        visao.botaoSalvar.setEnabled(!ocupado);
        visao.botaoApagar.setEnabled(!ocupado);
        visao.botaoSalvar.setText(ocupado ? R.string.anotacoes_salvando : R.string.anotacoes_salvar);
    }

    private void mostrarErro(String mensagem) {
        visao.textoErro.setText(mensagem);
        visao.textoErro.setVisibility(mensagem == null ? View.GONE : View.VISIBLE);
    }

    private static String texto(CharSequence valor) {
        return valor == null ? "" : valor.toString();
    }
}
