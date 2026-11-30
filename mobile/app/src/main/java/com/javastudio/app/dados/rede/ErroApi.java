package com.javastudio.app.dados.rede;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

public final class ErroApi {

    public static final String SEM_CONEXAO = "Sem conexão com o servidor. Verifique se o backend está rodando.";

    private ErroApi() {
    }

    public static String mensagem(int status, String corpo) {
        try {
            JsonObject json = JsonParser.parseString(corpo).getAsJsonObject();
            if (json.has("erro") && !json.get("erro").isJsonNull()) {
                return json.get("erro").getAsString();
            }
        } catch (RuntimeException ignorada) {
            return generica(status);
        }
        return generica(status);
    }

    private static String generica(int status) {
        return "Erro " + status + " ao falar com o servidor.";
    }
}
