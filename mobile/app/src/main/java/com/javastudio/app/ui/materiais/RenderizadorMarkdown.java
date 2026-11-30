package com.javastudio.app.ui.materiais;

import android.content.Context;
import android.graphics.Typeface;
import android.util.TypedValue;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;
import com.javastudio.app.R;
import io.noties.markwon.AbstractMarkwonPlugin;
import io.noties.markwon.Markwon;
import io.noties.markwon.core.MarkwonTheme;
import io.noties.markwon.ext.tables.TablePlugin;
import io.noties.markwon.ext.tables.TableTheme;

public final class RenderizadorMarkdown {

    private static final float[] ESCALA_TITULOS = {1.55F, 1.3F, 1.12F, 1F, 0.92F, 0.85F};
    private static final float TAMANHO_CODIGO_SP = 13F;
    private static final float TAMANHO_BLOCO_CODIGO_SP = 12F;

    private RenderizadorMarkdown() {
    }

    public static Markwon criar(Context contexto) {
        int densidade = Math.round(contexto.getResources().getDisplayMetrics().density);
        Typeface titulo = ResourcesCompat.getFont(contexto, R.font.manrope_extrabold);
        Typeface mono = ResourcesCompat.getFont(contexto, R.font.dm_mono_regular);
        int tinta = ContextCompat.getColor(contexto, R.color.tinta);
        int verde = ContextCompat.getColor(contexto, R.color.verde);
        int verdeClaro = ContextCompat.getColor(contexto, R.color.verde_claro);
        int linha = ContextCompat.getColor(contexto, R.color.linha);
        int tamanhoCodigo = sp(contexto, TAMANHO_CODIGO_SP);
        int tamanhoBlocoCodigo = sp(contexto, TAMANHO_BLOCO_CODIGO_SP);

        TableTheme temaTabela = TableTheme.buildWithDefaults(contexto)
                .tableBorderColor(linha)
                .tableBorderWidth(densidade)
                .tableCellPadding(5 * densidade)
                .tableHeaderRowBackgroundColor(verdeClaro)
                .tableOddRowBackgroundColor(0)
                .tableEvenRowBackgroundColor(0)
                .build();

        return Markwon.builder(contexto)
                .usePlugin(TablePlugin.create(temaTabela))
                .usePlugin(new AbstractMarkwonPlugin() {
                    @Override
                    public void configureTheme(@NonNull MarkwonTheme.Builder tema) {
                        tema.headingTypeface(titulo)
                                .headingTextSizeMultipliers(ESCALA_TITULOS)
                                .headingBreakHeight(0)
                                .codeTypeface(mono)
                                .codeBlockTypeface(mono)
                                .codeTextColor(tinta)
                                .codeBackgroundColor(verdeClaro)
                                .codeBlockTextColor(ContextCompat.getColor(contexto, R.color.codigo_texto))
                                .codeBlockBackgroundColor(ContextCompat.getColor(contexto, R.color.codigo_fundo))
                                .codeBlockMargin(12 * densidade)
                                .codeTextSize(tamanhoCodigo)
                                .codeBlockTextSize(tamanhoBlocoCodigo)
                                .linkColor(ContextCompat.getColor(contexto, R.color.verde_botao))
                                .blockQuoteColor(verde)
                                .listItemColor(verde)
                                .bulletWidth(5 * densidade)
                                .thematicBreakColor(linha);
                    }
                })
                .build();
    }

    private static int sp(Context contexto, float valor) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, valor,
                contexto.getResources().getDisplayMetrics()));
    }
}
