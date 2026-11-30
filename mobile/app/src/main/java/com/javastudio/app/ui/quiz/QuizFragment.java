package com.javastudio.app.ui.quiz;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import com.javastudio.app.JavaStudioApp;
import com.javastudio.app.R;
import com.javastudio.app.dados.Catalogo;
import com.javastudio.app.dados.rede.ChamadaApi;
import com.javastudio.app.dados.rede.PontuacaoResposta;
import com.javastudio.app.dados.rede.RetornoApi;
import com.javastudio.app.dados.rede.TentativaResposta;
import com.javastudio.app.databinding.FragmentQuizBinding;
import com.javastudio.app.databinding.ItemTentativaBinding;
import com.javastudio.app.ui.conteudo.SeletorConteudo;
import java.util.Locale;

public class QuizFragment extends Fragment {

    private static final String ESTADO_TOPICO = "topico";
    private static final String ESTADO_DIFICULDADE = "dificuldade";
    private static final Locale PORTUGUES = Locale.forLanguageTag("pt-BR");

    private FragmentQuizBinding visao;
    private SeletorConteudo seletor;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflador, ViewGroup recipiente, Bundle estadoSalvo) {
        visao = FragmentQuizBinding.inflate(inflador, recipiente, false);
        visao.cabecalho.textoEyebrow.setText(R.string.quiz_eyebrow);
        visao.cabecalho.textoTitulo.setText(R.string.quiz_titulo);
        visao.cabecalho.textoSubtitulo.setText(R.string.quiz_subtitulo);
        visao.textoPontuacao.setText("…");

        String topico = Catalogo.TOPICOS.get(0).chave();
        String dificuldade = Catalogo.DIFICULDADES.get(0).chave();
        if (estadoSalvo != null) {
            topico = estadoSalvo.getString(ESTADO_TOPICO, topico);
            dificuldade = estadoSalvo.getString(ESTADO_DIFICULDADE, dificuldade);
        }
        seletor = new SeletorConteudo(visao.seletor, inflador, topico, dificuldade, (novoTopico, novaDificuldade) -> { });
        visao.botaoComecar.setOnClickListener(clique ->
                startActivity(QuizActivity.abrir(requireContext(), seletor.topico(), seletor.dificuldade())));
        return visao.getRoot();
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle estado) {
        super.onSaveInstanceState(estado);
        if (seletor != null) {
            estado.putString(ESTADO_TOPICO, seletor.topico());
            estado.putString(ESTADO_DIFICULDADE, seletor.dificuldade());
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if (!isHidden()) {
            carregarPontuacao();
        }
    }

    @Override
    public void onHiddenChanged(boolean oculto) {
        super.onHiddenChanged(oculto);
        if (!oculto) {
            carregarPontuacao();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        visao = null;
    }

    private void carregarPontuacao() {
        ChamadaApi.executar(JavaStudioApp.de(requireContext()).api().pontuacao(), new RetornoApi<>() {
            @Override
            public void sucesso(PontuacaoResposta pontuacao) {
                if (visao == null) {
                    return;
                }
                visao.textoErro.setVisibility(View.GONE);
                visao.textoPontuacao.setText(getString(R.string.quiz_pontos, pontuacao.getPontuacaoTotal()));
                mostrarHistorico(pontuacao);
            }

            @Override
            public void falha(String mensagem) {
                if (visao == null) {
                    return;
                }
                visao.textoErro.setText(mensagem);
                visao.textoErro.setVisibility(View.VISIBLE);
            }
        });
    }

    private void mostrarHistorico(PontuacaoResposta pontuacao) {
        visao.listaHistorico.removeAllViews();
        visao.textoHistoricoVazio.setVisibility(pontuacao.getTentativas().isEmpty() ? View.VISIBLE : View.GONE);
        LayoutInflater inflador = getLayoutInflater();
        for (TentativaResposta tentativa : pontuacao.getTentativas()) {
            ItemTentativaBinding linha = ItemTentativaBinding.inflate(inflador, visao.listaHistorico, true);
            String topico = getString(Catalogo.topico(tentativa.getTopico()).nomeCurto());
            String nivel = getString(Catalogo.dificuldade(tentativa.getDificuldade()).nome()).toLowerCase(PORTUGUES);
            linha.textoNome.setText(getString(R.string.quiz_tentativa_nome, topico, nivel));
            linha.textoAcertos.setText(getString(R.string.quiz_tentativa_acertos, tentativa.getAcertos(), tentativa.getTotal()));
            linha.textoPontos.setText(getString(R.string.quiz_tentativa_pontos, tentativa.getPontosGanhos()));
        }
    }
}
