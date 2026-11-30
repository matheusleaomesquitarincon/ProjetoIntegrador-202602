package com.javastudio.app.ui.quiz;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.javastudio.app.JavaStudioApp;
import com.javastudio.app.R;
import com.javastudio.app.dados.Catalogo;
import com.javastudio.app.dados.rede.AlternativaResposta;
import com.javastudio.app.dados.rede.ChamadaApi;
import com.javastudio.app.dados.rede.CorrecaoRequisicao;
import com.javastudio.app.dados.rede.CorrecaoResposta;
import com.javastudio.app.dados.rede.DetalheCorrecao;
import com.javastudio.app.dados.rede.PerguntaResposta;
import com.javastudio.app.dados.rede.RetornoApi;
import com.javastudio.app.databinding.ActivityQuizBinding;
import com.javastudio.app.databinding.ItemAlternativaBinding;
import com.javastudio.app.databinding.ItemPerguntaBinding;
import com.javastudio.app.ui.BarrasDoSistema;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class QuizActivity extends AppCompatActivity {

    private static final String EXTRA_TOPICO = "topico";
    private static final String EXTRA_DIFICULDADE = "dificuldade";
    private static final String ESTADO_PERGUNTAS = "perguntas";
    private static final String ESTADO_RESPOSTAS = "respostas";
    private static final String ESTADO_RESULTADO = "resultado";
    private static final Type TIPO_PERGUNTAS = new TypeToken<List<PerguntaResposta>>() { }.getType();
    private static final Type TIPO_RESPOSTAS = new TypeToken<HashMap<Long, String>>() { }.getType();

    private final Gson gson = new Gson();
    private final RespostasQuiz respostas = new RespostasQuiz();
    private final Map<Long, List<ItemAlternativaBinding>> alternativasPorPergunta = new HashMap<>();

    private ActivityQuizBinding visao;
    private String topico;
    private String dificuldade;
    private List<PerguntaResposta> perguntas = new ArrayList<>();
    private CorrecaoResposta resultado;

    public static Intent abrir(Context contexto, String topico, String dificuldade) {
        return new Intent(contexto, QuizActivity.class)
                .putExtra(EXTRA_TOPICO, topico)
                .putExtra(EXTRA_DIFICULDADE, dificuldade);
    }

    @Override
    protected void onCreate(Bundle estadoSalvo) {
        super.onCreate(estadoSalvo);
        visao = ActivityQuizBinding.inflate(getLayoutInflater());
        setContentView(visao.getRoot());
        BarrasDoSistema.ajustar(this, visao.getRoot());

        topico = getIntent().getStringExtra(EXTRA_TOPICO);
        dificuldade = getIntent().getStringExtra(EXTRA_DIFICULDADE);
        visao.barra.setNavigationOnClickListener(clique -> sair());
        visao.botaoCancelar.setOnClickListener(clique -> sair());
        visao.botaoTentarNovamente.setOnClickListener(clique -> carregarPerguntas());
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                sair();
            }
        });

        if (estadoSalvo != null && estadoSalvo.containsKey(ESTADO_RESULTADO)) {
            resultado = gson.fromJson(estadoSalvo.getString(ESTADO_RESULTADO), CorrecaoResposta.class);
            mostrarResultado();
        } else if (estadoSalvo != null && estadoSalvo.containsKey(ESTADO_PERGUNTAS)) {
            perguntas = gson.fromJson(estadoSalvo.getString(ESTADO_PERGUNTAS), TIPO_PERGUNTAS);
            respostas.restaurar(gson.fromJson(estadoSalvo.getString(ESTADO_RESPOSTAS), TIPO_RESPOSTAS));
            mostrarPerguntas();
        } else {
            carregarPerguntas();
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle estado) {
        super.onSaveInstanceState(estado);
        if (resultado != null) {
            estado.putString(ESTADO_RESULTADO, gson.toJson(resultado));
        } else if (!perguntas.isEmpty()) {
            estado.putString(ESTADO_PERGUNTAS, gson.toJson(perguntas));
            estado.putString(ESTADO_RESPOSTAS, gson.toJson(respostas.paraEnvio()));
        }
    }

    private void carregarPerguntas() {
        mostrarCarregando();
        ChamadaApi.executar(JavaStudioApp.de(this).api().perguntas(topico, dificuldade), new RetornoApi<>() {
            @Override
            public void sucesso(List<PerguntaResposta> recebidas) {
                perguntas = recebidas;
                mostrarPerguntas();
            }

            @Override
            public void falha(String mensagem) {
                visao.carregando.setVisibility(View.GONE);
                visao.textoErro.setText(mensagem);
                visao.estadoErro.setVisibility(View.VISIBLE);
            }
        });
    }

    private void mostrarCarregando() {
        visao.barra.setTitle(getString(R.string.quiz_barra, getString(Catalogo.topico(topico).nome())));
        visao.carregando.setVisibility(View.VISIBLE);
        visao.estadoErro.setVisibility(View.GONE);
        visao.rolagem.setVisibility(View.GONE);
        visao.botaoPrincipal.setEnabled(false);
    }

    private void mostrarPerguntas() {
        visao.barra.setTitle(getString(R.string.quiz_barra, getString(Catalogo.topico(topico).nome())));
        visao.carregando.setVisibility(View.GONE);
        visao.estadoErro.setVisibility(View.GONE);
        visao.rolagem.setVisibility(View.VISIBLE);
        visao.listaPerguntas.removeAllViews();
        alternativasPorPergunta.clear();
        LayoutInflater inflador = getLayoutInflater();
        int numero = 1;
        for (PerguntaResposta pergunta : perguntas) {
            ItemPerguntaBinding item = inflarPergunta(inflador, numero++, pergunta.getEnunciado());
            List<ItemAlternativaBinding> itens = new ArrayList<>();
            for (AlternativaResposta alternativa : pergunta.getAlternativas()) {
                ItemAlternativaBinding opcao = inflarAlternativa(inflador, item, alternativa);
                opcao.getRoot().setOnClickListener(clique -> escolher(pergunta.getId(), alternativa.getLetra()));
                itens.add(opcao);
            }
            alternativasPorPergunta.put(pergunta.getId(), itens);
            pintar(pergunta.getId());
        }
        visao.botaoPrincipal.setText(R.string.quiz_corrigir);
        visao.botaoPrincipal.setOnClickListener(clique -> corrigir());
        atualizarProgresso();
    }

    private void escolher(long perguntaId, String letra) {
        respostas.marcar(perguntaId, letra);
        pintar(perguntaId);
        atualizarProgresso();
    }

    private void pintar(long perguntaId) {
        String escolhida = respostas.escolhida(perguntaId);
        for (ItemAlternativaBinding opcao : alternativasPorPergunta.get(perguntaId)) {
            boolean marcada = opcao.textoLetra.getText().toString().equals(escolhida);
            aplicar(opcao, marcada ? EstadoAlternativa.MARCADA : EstadoAlternativa.NORMAL);
            opcao.getRoot().setSelected(marcada);
        }
    }

    private void atualizarProgresso() {
        int total = perguntas.size();
        int respondidas = respostas.respondidas();
        visao.textoProgresso.setText(getString(R.string.quiz_progresso, respondidas, total));
        visao.barraProgresso.setProgressCompat(total == 0 ? 0 : respondidas * 100 / total, true);
        visao.botaoPrincipal.setEnabled(respostas.completas(perguntas.stream().map(PerguntaResposta::getId).collect(Collectors.toList())));
    }

    private void corrigir() {
        visao.botaoPrincipal.setEnabled(false);
        visao.botaoPrincipal.setText(R.string.quiz_corrigindo);
        ChamadaApi.executar(JavaStudioApp.de(this).api().corrigir(topico, dificuldade,
                new CorrecaoRequisicao(respostas.paraEnvio())), new RetornoApi<>() {
            @Override
            public void sucesso(CorrecaoResposta correcao) {
                resultado = correcao;
                mostrarResultado();
            }

            @Override
            public void falha(String mensagem) {
                visao.botaoPrincipal.setText(R.string.quiz_corrigir);
                atualizarProgresso();
                new MaterialAlertDialogBuilder(QuizActivity.this)
                        .setMessage(mensagem)
                        .setPositiveButton(android.R.string.ok, null)
                        .show();
            }
        });
    }

    private void mostrarResultado() {
        visao.barra.setTitle(R.string.quiz_resultado_barra);
        visao.barraProgresso.setProgressCompat(100, false);
        visao.carregando.setVisibility(View.GONE);
        visao.estadoErro.setVisibility(View.GONE);
        visao.rolagem.setVisibility(View.VISIBLE);
        visao.textoProgresso.setVisibility(View.GONE);
        visao.cartaoResultado.setVisibility(View.VISIBLE);
        visao.textoPlacar.setText(getString(R.string.quiz_resultado_placar, resultado.getAcertos(), resultado.getTotal()));
        visao.textoGanhos.setText(getString(R.string.quiz_resultado_ganhos, resultado.getPontosGanhos()));
        visao.textoTotal.setText(getString(R.string.quiz_resultado_total, resultado.getPontuacaoTotal()));

        visao.listaPerguntas.removeAllViews();
        LayoutInflater inflador = getLayoutInflater();
        int numero = 1;
        for (DetalheCorrecao detalhe : resultado.getDetalhes()) {
            ItemPerguntaBinding item = inflarPergunta(inflador, numero++, detalhe.getEnunciado());
            for (AlternativaResposta alternativa : detalhe.getAlternativas()) {
                ItemAlternativaBinding opcao = inflarAlternativa(inflador, item, alternativa);
                aplicar(opcao, EstadoAlternativa.naCorrecao(alternativa.getLetra(), detalhe.getRespostaCorreta(),
                        detalhe.getRespostaDada()));
            }
            item.textoStatus.setVisibility(View.VISIBLE);
            item.textoStatus.setText(status(detalhe));
            item.textoStatus.setTextColor(ContextCompat.getColor(this, detalhe.isCorreta() ? R.color.verde_texto : R.color.erro));
            item.textoExplicacao.setVisibility(View.VISIBLE);
            item.textoExplicacao.setText(detalhe.getExplicacao());
        }

        visao.botaoCancelar.setVisibility(View.GONE);
        visao.botaoPrincipal.setEnabled(true);
        visao.botaoPrincipal.setText(R.string.quiz_outro);
        visao.botaoPrincipal.setOnClickListener(clique -> finish());
        visao.rolagem.scrollTo(0, 0);
    }

    private String status(DetalheCorrecao detalhe) {
        if (detalhe.isCorreta()) {
            return getString(R.string.quiz_acertou);
        }
        if (detalhe.getRespostaDada() == null) {
            return getString(R.string.quiz_nao_respondeu, detalhe.getRespostaCorreta());
        }
        return getString(R.string.quiz_errou, detalhe.getRespostaCorreta());
    }

    private ItemPerguntaBinding inflarPergunta(LayoutInflater inflador, int numero, String enunciado) {
        ItemPerguntaBinding item = ItemPerguntaBinding.inflate(inflador, visao.listaPerguntas, true);
        item.textoNumero.setText(getString(R.string.quiz_numero, numero));
        item.textoEnunciado.setText(enunciado);
        return item;
    }

    private ItemAlternativaBinding inflarAlternativa(LayoutInflater inflador, ItemPerguntaBinding pergunta,
                                                     AlternativaResposta alternativa) {
        ItemAlternativaBinding opcao = ItemAlternativaBinding.inflate(inflador, pergunta.listaAlternativas, true);
        opcao.textoLetra.setText(alternativa.getLetra());
        opcao.textoAlternativa.setText(alternativa.getTexto());
        opcao.getRoot().setContentDescription(alternativa.getLetra() + ", " + alternativa.getTexto());
        return opcao;
    }

    private void aplicar(ItemAlternativaBinding opcao, EstadoAlternativa estado) {
        opcao.getRoot().setBackgroundResource(estado.fundo);
        opcao.textoLetra.setBackgroundResource(estado.circulo);
        opcao.textoLetra.setTextColor(ContextCompat.getColor(this, estado.corLetra));
    }

    private void sair() {
        if (resultado != null || respostas.respondidas() == 0) {
            finish();
            return;
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.quiz_sair_titulo)
                .setMessage(R.string.quiz_sair_texto)
                .setNegativeButton(R.string.quiz_continuar, null)
                .setPositiveButton(R.string.quiz_sair, (dialogo, botao) -> finish())
                .show();
    }
}
