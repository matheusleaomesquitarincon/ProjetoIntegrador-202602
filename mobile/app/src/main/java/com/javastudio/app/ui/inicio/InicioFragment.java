package com.javastudio.app.ui.inicio;

import android.os.Bundle;
import android.text.Html;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.IdRes;
import androidx.annotation.NonNull;
import androidx.annotation.StringRes;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import com.javastudio.app.R;
import com.javastudio.app.databinding.FragmentInicioBinding;
import com.javastudio.app.databinding.ItemCaminhoBinding;
import com.javastudio.app.ui.principal.NavegacaoPrincipal;

public class InicioFragment extends Fragment {

    private record Caminho(String numero, @StringRes int titulo, @StringRes int texto, @StringRes int acao, @IdRes int aba) {
    }

    private static final Caminho[] CAMINHOS = {
        new Caminho("01", R.string.caminho_anotacoes_titulo, R.string.caminho_anotacoes_texto,
                R.string.caminho_anotacoes_acao, R.id.aba_anotacoes),
        new Caminho("02", R.string.caminho_materiais_titulo, R.string.caminho_materiais_texto,
                R.string.caminho_materiais_acao, R.id.aba_materiais),
        new Caminho("03", R.string.caminho_quiz_titulo, R.string.caminho_quiz_texto,
                R.string.caminho_quiz_acao, R.id.aba_quiz),
    };

    @Override
    public View onCreateView(@NonNull LayoutInflater inflador, ViewGroup recipiente, Bundle estadoSalvo) {
        FragmentInicioBinding visao = FragmentInicioBinding.inflate(inflador, recipiente, false);
        visao.textoCodigo.setText(codigoComDestaque());
        visao.textoJavaIntro.setText(html(R.string.inicio_java_intro));
        visao.textoJvmTitulo.setText(html(R.string.inicio_jvm_titulo));
        visao.textoJvmTexto.setText(html(R.string.inicio_jvm_texto));
        visao.textoJvmPassos.setText(html(R.string.inicio_jvm_passos));
        visao.botaoComecar.setOnClickListener(clique -> navegar(R.id.aba_anotacoes));
        for (Caminho caminho : CAMINHOS) {
            ItemCaminhoBinding item = ItemCaminhoBinding.inflate(inflador, visao.listaCaminho, true);
            item.textoNumero.setText(caminho.numero());
            item.textoTitulo.setText(caminho.titulo());
            item.textoDescricao.setText(caminho.texto());
            item.botaoAcao.setText(caminho.acao());
            item.botaoAcao.setOnClickListener(clique -> navegar(caminho.aba()));
        }
        return visao.getRoot();
    }

    private CharSequence codigoComDestaque() {
        String codigo = getString(R.string.inicio_codigo);
        String classe = getString(R.string.inicio_codigo_classe);
        SpannableString texto = new SpannableString(codigo);
        int inicio = codigo.indexOf(classe);
        texto.setSpan(new ForegroundColorSpan(ContextCompat.getColor(requireContext(), R.color.codigo_destaque)),
                inicio, inicio + classe.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return texto;
    }

    private CharSequence html(@StringRes int recurso) {
        return Html.fromHtml(getString(recurso), Html.FROM_HTML_MODE_COMPACT);
    }

    private void navegar(@IdRes int aba) {
        ((NavegacaoPrincipal) requireActivity()).abrirAba(aba);
    }
}
