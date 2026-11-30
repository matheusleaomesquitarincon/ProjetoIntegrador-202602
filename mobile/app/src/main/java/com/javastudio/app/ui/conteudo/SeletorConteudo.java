package com.javastudio.app.ui.conteudo;

import android.view.LayoutInflater;
import android.view.View;
import com.google.android.material.chip.Chip;
import com.javastudio.app.R;
import com.javastudio.app.dados.Catalogo;
import com.javastudio.app.databinding.SeletorConteudoBinding;
import java.util.Map;

public class SeletorConteudo {

    public interface AoMudar {
        void selecionado(String topico, String dificuldade);
    }

    private static final Map<Integer, String> BOTOES_DIFICULDADE = Map.of(
            R.id.botaoIniciante, "iniciante",
            R.id.botaoIntermediario, "intermediario",
            R.id.botaoAvancado, "avancado");

    private String topico;
    private String dificuldade;

    public SeletorConteudo(SeletorConteudoBinding visao, LayoutInflater inflador, String topicoInicial,
                           String dificuldadeInicial, AoMudar aoMudar) {
        topico = topicoInicial;
        dificuldade = dificuldadeInicial;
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
        BOTOES_DIFICULDADE.forEach((id, chave) -> {
            if (chave.equals(dificuldade)) {
                visao.grupoDificuldade.check(id);
            }
        });
        visao.grupoTopicos.setOnCheckedStateChangeListener((grupo, marcados) -> {
            if (marcados.isEmpty()) {
                return;
            }
            String escolhido = (String) grupo.findViewById(marcados.get(0)).getTag();
            if (!escolhido.equals(topico)) {
                topico = escolhido;
                aoMudar.selecionado(topico, dificuldade);
            }
        });
        visao.grupoDificuldade.addOnButtonCheckedListener((grupo, id, marcado) -> {
            String escolhida = BOTOES_DIFICULDADE.get(id);
            if (marcado && escolhida != null && !escolhida.equals(dificuldade)) {
                dificuldade = escolhida;
                aoMudar.selecionado(topico, dificuldade);
            }
        });
    }

    public String topico() {
        return topico;
    }

    public String dificuldade() {
        return dificuldade;
    }
}
