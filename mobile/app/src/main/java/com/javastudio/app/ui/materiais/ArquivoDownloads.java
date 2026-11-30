package com.javastudio.app.ui.materiais;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;

public final class ArquivoDownloads {

    private static final String TIPO_MARKDOWN = "text/markdown";

    private ArquivoDownloads() {
    }

    public static boolean precisaPermissao() {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.Q;
    }

    public static String salvar(Context contexto, String nome, byte[] conteudo) throws IOException {
        if (precisaPermissao()) {
            return salvarLegado(contexto, nome, conteudo);
        }
        ContentResolver resolvedor = contexto.getContentResolver();
        ContentValues valores = new ContentValues();
        valores.put(MediaStore.MediaColumns.DISPLAY_NAME, nome);
        valores.put(MediaStore.MediaColumns.MIME_TYPE, TIPO_MARKDOWN);
        valores.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
        valores.put(MediaStore.MediaColumns.IS_PENDING, 1);
        Uri destino = resolvedor.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, valores);
        if (destino == null) {
            throw new IOException("Não foi possível criar o arquivo em Downloads.");
        }
        try (OutputStream saida = resolvedor.openOutputStream(destino)) {
            if (saida == null) {
                throw new IOException("Não foi possível abrir o arquivo em Downloads.");
            }
            saida.write(conteudo);
        } catch (IOException excecao) {
            resolvedor.delete(destino, null, null);
            throw excecao;
        }
        ContentValues concluido = new ContentValues();
        concluido.put(MediaStore.MediaColumns.IS_PENDING, 0);
        resolvedor.update(destino, concluido, null, null);
        return nomeGravado(resolvedor, destino, nome);
    }

    private static String nomeGravado(ContentResolver resolvedor, Uri destino, String padrao) {
        try (Cursor cursor = resolvedor.query(destino, new String[] {MediaStore.MediaColumns.DISPLAY_NAME}, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                return cursor.getString(0);
            }
        }
        return padrao;
    }

    @SuppressWarnings("deprecation")
    private static String salvarLegado(Context contexto, String nome, byte[] conteudo) throws IOException {
        File pasta = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
        if (!pasta.exists() && !pasta.mkdirs()) {
            throw new IOException("Pasta Downloads indisponível.");
        }
        File arquivo = nomeLivre(pasta, nome);
        try (FileOutputStream saida = new FileOutputStream(arquivo)) {
            saida.write(conteudo);
        }
        MediaScannerConnection.scanFile(contexto, new String[] {arquivo.getAbsolutePath()}, new String[] {TIPO_MARKDOWN}, null);
        return arquivo.getName();
    }

    private static File nomeLivre(File pasta, String nome) {
        File arquivo = new File(pasta, nome);
        int ponto = nome.lastIndexOf('.');
        String base = ponto > 0 ? nome.substring(0, ponto) : nome;
        String extensao = ponto > 0 ? nome.substring(ponto) : "";
        for (int numero = 1; arquivo.exists(); numero++) {
            arquivo = new File(pasta, base + " (" + numero + ")" + extensao);
        }
        return arquivo;
    }
}
