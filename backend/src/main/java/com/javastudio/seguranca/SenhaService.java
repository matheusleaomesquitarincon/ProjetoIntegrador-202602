package com.javastudio.seguranca;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import org.springframework.stereotype.Service;

@Service
public class SenhaService {

    private static final int ITERACOES = 120_000;
    private static final int TAMANHO_SALT = 16;
    private static final int TAMANHO_HASH_EM_BITS = 256;
    private static final String ALGORITMO = "PBKDF2WithHmacSHA256";

    private final SecureRandom random = new SecureRandom();
    private final String hashParaComparacaoSemUsuario = gerarHash("senha-inexistente");

    public String gerarHash(String senha) {
        byte[] salt = new byte[TAMANHO_SALT];
        random.nextBytes(salt);
        return ITERACOES + ":" + codificar(salt) + ":" + codificar(derivar(senha, salt, ITERACOES));
    }

    public boolean verificar(String senha, String armazenado) {
        try {
            String[] partes = armazenado.split(":");
            byte[] salt = decodificar(partes[1]);
            byte[] esperado = decodificar(partes[2]);
            byte[] atual = derivar(senha, salt, Integer.parseInt(partes[0]));
            return MessageDigest.isEqual(esperado, atual);
        } catch (RuntimeException excecao) {
            return false;
        }
    }

    public void simularVerificacao(String senha) {
        verificar(senha, hashParaComparacaoSemUsuario);
    }

    private byte[] derivar(String senha, byte[] salt, int iteracoes) {
        try {
            PBEKeySpec especificacao = new PBEKeySpec(senha.toCharArray(), salt, iteracoes, TAMANHO_HASH_EM_BITS);
            return SecretKeyFactory.getInstance(ALGORITMO).generateSecret(especificacao).getEncoded();
        } catch (GeneralSecurityException excecao) {
            throw new IllegalStateException("Não foi possível proteger a senha.", excecao);
        }
    }

    private String codificar(byte[] valor) {
        return Base64.getEncoder().encodeToString(valor);
    }

    private byte[] decodificar(String valor) {
        return Base64.getDecoder().decode(valor);
    }
}
