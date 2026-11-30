package com.javastudio.app.ui.materiais;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import com.google.android.material.chip.Chip;
import com.javastudio.app.JavaStudioApp;
import com.javastudio.app.R;
import com.javastudio.app.dados.Catalogo;
import com.javastudio.app.dados.rede.ChamadaApi;
import com.javastudio.app.dados.rede.MaterialResposta;
import com.javastudio.app.dados.rede.RetornoApi;
import com.javastudio.app.databinding.FragmentMateriaisBinding;
import com.javastudio.app.ui.Aviso;
import io.noties.markwon.Markwon;
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import okhttp3.ResponseBody;
import retrofit2.Call;

public class MateriaisFragment extends Fragment {

    private static final String ESTADO_TOPICO = "topico";
    private static final String ESTADO_DIFICULDADE = "dificuldade";
    private static final Map<Integer, String> BOTOES_DIFICULDADE = Map.of(
            R.id.botaoIniciante, "iniciante",
            R.id.botaoIntermediario, "intermediario",
            R.id.botaoAvancado, "avancado");

    private final ExecutorService gravacao = Executors.newSingleThreadExecutor();
    private final Handler principal = new Handler(Looper.getMainLooper());

    private FragmentMateriaisBinding visao;
    private Markwon markwon;
    private String topico = Catalogo.TOPICOS.get(0).chave();
    private String dificuldade = Catalogo.DIFICULDADES.get(0).chave();
    private Call<MaterialResposta> chamadaAtual;

    private final ActivityResultLauncher<String> pedirPermissao = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(), concedida -> {
                if (concedida) {
                    baixar();
                } else if (visao != null) {
                    Aviso.mostrar(visao.getRoot(), R.string.materiais_permissao_negada, null);
                }
            });

    @Override
    public View onCreateView(@NonNull LayoutInflater inflador, ViewGroup recipiente, Bundle estadoSalvo) {
        visao = FragmentMateriaisBinding.inflate(inflador, recipiente, false);
        markwon = RenderizadorMarkdown.criar(requireContext());
        if (estadoSalvo != null) {
            topico = estadoSalvo.getString(ESTADO_TOPICO, topico);
            dificuldade = estadoSalvo.getString(ESTADO_DIFICULDADE, dificuldade);
        }

        visao.cabecalho.textoEyebrow.setText(R.string.materiais_eyebrow);
        visao.cabecalho.textoTitulo.setText(R.string.materiais_titulo);
        visao.cabecalho.textoSubtitulo.setText(R.string.materiais_subtitulo);
        montarTopicos(inflador);
        montarDificuldades();
        visao.botaoBaixar.setOnClickListener(clique -> solicitarDownload());
        visao.botaoTentarNovamente.setOnClickListener(clique -> carregar());
        carregar();
        return visao.getRoot();
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle estado) {
        super.onSaveInstanceState(estado);
        estado.putString(ESTADO_TOPICO, topico);
        estado.putString(ESTADO_DIFICULDADE, dificuldade);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (chamadaAtual != null) {
            chamadaAtual.cancel();
        }
        visao = null;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        gravacao.shutdown();
    }

    private void montarTopicos(LayoutInflater inflador) {
        for (Catalogo.Topico item : Catalogo.TOPICOS) {
            Chip chip = (Chip) inflador.inflate(R.layout.chip_topico, visao.grupoTopicos, false);
            chip.setId(View.generateViewId());
            chip.setText(item.nome());
            chip.setTag(item.chave());
            visao.grupoTopicos.addView(chip);
            if (item.chave().equals(topico)) {
                chip.setChecked(true);
            }
        }
        visao.grupoTopicos.setOnCheckedStateChangeListener((grupo, marcados) -> {
            if (marcados.isEmpty()) {
                return;
            }
            String escolhido = (String) grupo.findViewById(marcados.get(0)).getTag();
            if (!escolhido.equals(topico)) {
                topico = escolhido;
                carregar();
            }
        });
    }

    private void montarDificuldades() {
        BOTOES_DIFICULDADE.forEach((id, chave) -> {
            if (chave.equals(dificuldade)) {
                visao.grupoDificuldade.check(id);
            }
        });
        visao.grupoDificuldade.addOnButtonCheckedListener((grupo, id, marcado) -> {
            String escolhida = BOTOES_DIFICULDADE.get(id);
            if (marcado && escolhida != null && !escolhida.equals(dificuldade)) {
                dificuldade = escolhida;
                carregar();
            }
        });
    }

    private void carregar() {
        if (chamadaAtual != null) {
            chamadaAtual.cancel();
        }
        mostrarCarregando();
        visao.textoNivel.setText(dificuldade);
        chamadaAtual = JavaStudioApp.de(requireContext()).api().material(topico, dificuldade);
        ChamadaApi.executar(chamadaAtual, new RetornoApi<>() {
            @Override
            public void sucesso(MaterialResposta material) {
                if (visao == null) {
                    return;
                }
                visao.carregando.setVisibility(View.GONE);
                visao.textoMaterial.setVisibility(View.VISIBLE);
                visao.botaoBaixar.setEnabled(true);
                markwon.setMarkdown(visao.textoMaterial, material.getConteudo());
            }

            @Override
            public void falha(String mensagem) {
                if (visao == null) {
                    return;
                }
                visao.carregando.setVisibility(View.GONE);
                visao.textoErro.setText(mensagem);
                visao.estadoErro.setVisibility(View.VISIBLE);
            }
        });
    }

    private void mostrarCarregando() {
        visao.carregando.setVisibility(View.VISIBLE);
        visao.estadoErro.setVisibility(View.GONE);
        visao.textoMaterial.setVisibility(View.GONE);
        visao.botaoBaixar.setEnabled(false);
    }

    private void solicitarDownload() {
        if (ArquivoDownloads.precisaPermissao() && ContextCompat.checkSelfPermission(requireContext(),
                Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            pedirPermissao.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE);
            return;
        }
        baixar();
    }

    private void baixar() {
        String nome = topico + "-" + dificuldade + ".md";
        definirBaixando(true);
        ChamadaApi.executar(JavaStudioApp.de(requireContext()).api().baixarMaterial(topico, dificuldade),
                new RetornoApi<>() {
                    @Override
                    public void sucesso(ResponseBody corpo) {
                        gravar(nome, corpo);
                    }

                    @Override
                    public void falha(String mensagem) {
                        definirBaixando(false);
                        if (visao != null) {
                            Aviso.mostrar(visao.getRoot(), mensagem, null);
                        }
                    }
                });
    }

    private void gravar(String nome, ResponseBody corpo) {
        Context contexto = requireContext().getApplicationContext();
        gravacao.execute(() -> {
            String mensagem;
            try (ResponseBody conteudo = corpo) {
                String salvo = ArquivoDownloads.salvar(contexto, nome, conteudo.bytes());
                mensagem = contexto.getString(R.string.materiais_salvo, salvo);
            } catch (IOException excecao) {
                mensagem = contexto.getString(R.string.materiais_erro_salvar);
            }
            String resultado = mensagem;
            principal.post(() -> {
                definirBaixando(false);
                if (visao != null) {
                    Aviso.mostrar(visao.getRoot(), resultado, null);
                }
            });
        });
    }

    private void definirBaixando(boolean baixando) {
        if (visao == null) {
            return;
        }
        visao.botaoBaixar.setEnabled(!baixando);
        visao.botaoBaixar.setText(baixando ? R.string.materiais_baixando : R.string.materiais_baixar);
    }
}
