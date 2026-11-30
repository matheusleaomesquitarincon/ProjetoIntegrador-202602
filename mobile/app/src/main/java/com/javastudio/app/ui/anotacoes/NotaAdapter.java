package com.javastudio.app.ui.anotacoes;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import com.javastudio.app.dados.rede.NotaResposta;
import com.javastudio.app.databinding.ItemNotaBinding;
import com.javastudio.app.ui.TextoExibicao;
import java.util.function.Consumer;

public class NotaAdapter extends ListAdapter<NotaResposta, NotaAdapter.NotaViewHolder> {

    private static final DiffUtil.ItemCallback<NotaResposta> COMPARADOR = new DiffUtil.ItemCallback<>() {
        @Override
        public boolean areItemsTheSame(@NonNull NotaResposta antiga, @NonNull NotaResposta nova) {
            return antiga.getId() == nova.getId();
        }

        @Override
        public boolean areContentsTheSame(@NonNull NotaResposta antiga, @NonNull NotaResposta nova) {
            return antiga.equals(nova);
        }
    };

    private final Consumer<NotaResposta> aoAbrir;

    public NotaAdapter(Consumer<NotaResposta> aoAbrir) {
        super(COMPARADOR);
        this.aoAbrir = aoAbrir;
    }

    @NonNull
    @Override
    public NotaViewHolder onCreateViewHolder(@NonNull ViewGroup pai, int tipo) {
        return new NotaViewHolder(ItemNotaBinding.inflate(LayoutInflater.from(pai.getContext()), pai, false));
    }

    @Override
    public void onBindViewHolder(@NonNull NotaViewHolder suporte, int posicao) {
        NotaResposta nota = getItem(posicao);
        suporte.visao.textoTitulo.setText(nota.getTitulo());
        suporte.visao.textoPrevia.setText(TextoExibicao.previa(nota.getConteudo()));
        suporte.visao.getRoot().setOnClickListener(clique -> aoAbrir.accept(nota));
    }

    static class NotaViewHolder extends RecyclerView.ViewHolder {

        final ItemNotaBinding visao;

        NotaViewHolder(ItemNotaBinding visao) {
            super(visao.getRoot());
            this.visao = visao;
        }
    }
}
