package com.javastudio.app.ui.anotacoes;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.javastudio.app.JavaStudioApp;
import com.javastudio.app.R;
import com.javastudio.app.dados.rede.ChamadaApi;
import com.javastudio.app.dados.rede.NotaResposta;
import com.javastudio.app.dados.rede.RetornoApi;
import com.javastudio.app.databinding.FragmentAnotacoesBinding;
import java.util.List;

public class AnotacoesFragment extends Fragment {

    private FragmentAnotacoesBinding visao;
    private NotaAdapter adaptador;
    private boolean jaCarregou;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflador, ViewGroup recipiente, Bundle estadoSalvo) {
        visao = FragmentAnotacoesBinding.inflate(inflador, recipiente, false);
        visao.cabecalho.textoEyebrow.setText(R.string.anotacoes_eyebrow);
        visao.cabecalho.textoTitulo.setText(R.string.anotacoes_titulo);
        visao.cabecalho.textoSubtitulo.setText(R.string.anotacoes_subtitulo);

        adaptador = new NotaAdapter(nota -> startActivity(NotaEditorActivity.editar(requireContext(), nota)));
        visao.listaNotas.setLayoutManager(new LinearLayoutManager(requireContext()));
        visao.listaNotas.setAdapter(adaptador);
        visao.botaoNovaNota.setOnClickListener(clique -> startActivity(NotaEditorActivity.nova(requireContext())));
        visao.botaoTentarNovamente.setOnClickListener(clique -> carregar());
        return visao.getRoot();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (!isHidden()) {
            carregar();
        }
    }

    @Override
    public void onHiddenChanged(boolean oculto) {
        super.onHiddenChanged(oculto);
        if (!oculto) {
            carregar();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        visao = null;
    }

    private void carregar() {
        if (!jaCarregou) {
            mostrarEstado(Estado.CARREGANDO);
        }
        ChamadaApi.executar(JavaStudioApp.de(requireContext()).api().listarNotas(), new RetornoApi<>() {
            @Override
            public void sucesso(List<NotaResposta> notas) {
                if (visao == null) {
                    return;
                }
                jaCarregou = true;
                adaptador.submitList(notas);
                mostrarEstado(notas.isEmpty() ? Estado.VAZIO : Estado.LISTA);
            }

            @Override
            public void falha(String mensagem) {
                if (visao == null) {
                    return;
                }
                jaCarregou = false;
                visao.textoErro.setText(mensagem);
                mostrarEstado(Estado.ERRO);
            }
        });
    }

    private enum Estado { CARREGANDO, VAZIO, LISTA, ERRO }

    private void mostrarEstado(Estado estado) {
        visao.carregando.setVisibility(estado == Estado.CARREGANDO ? View.VISIBLE : View.GONE);
        visao.estadoVazio.setVisibility(estado == Estado.VAZIO ? View.VISIBLE : View.GONE);
        visao.estadoErro.setVisibility(estado == Estado.ERRO ? View.VISIBLE : View.GONE);
        visao.listaNotas.setVisibility(estado == Estado.LISTA ? View.VISIBLE : View.GONE);
        visao.botaoNovaNota.setVisibility(estado == Estado.ERRO || estado == Estado.CARREGANDO ? View.GONE : View.VISIBLE);
    }
}
