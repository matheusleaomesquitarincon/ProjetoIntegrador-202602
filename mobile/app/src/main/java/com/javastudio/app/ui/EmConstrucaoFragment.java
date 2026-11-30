package com.javastudio.app.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.StringRes;
import androidx.fragment.app.Fragment;
import com.javastudio.app.databinding.FragmentEmConstrucaoBinding;

public class EmConstrucaoFragment extends Fragment {

    private static final String ARG_EYEBROW = "eyebrow";
    private static final String ARG_TITULO = "titulo";

    public static EmConstrucaoFragment criar(@StringRes int eyebrow, @StringRes int titulo) {
        Bundle argumentos = new Bundle();
        argumentos.putInt(ARG_EYEBROW, eyebrow);
        argumentos.putInt(ARG_TITULO, titulo);
        EmConstrucaoFragment fragmento = new EmConstrucaoFragment();
        fragmento.setArguments(argumentos);
        return fragmento;
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflador, ViewGroup recipiente, Bundle estadoSalvo) {
        FragmentEmConstrucaoBinding visao = FragmentEmConstrucaoBinding.inflate(inflador, recipiente, false);
        Bundle argumentos = requireArguments();
        visao.cabecalho.textoEyebrow.setText(argumentos.getInt(ARG_EYEBROW));
        visao.cabecalho.textoTitulo.setText(argumentos.getInt(ARG_TITULO));
        visao.cabecalho.textoSubtitulo.setVisibility(View.GONE);
        return visao.getRoot();
    }
}
