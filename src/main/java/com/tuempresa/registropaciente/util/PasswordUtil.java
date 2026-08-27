package com.tuempresa.registropaciente.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.HexFormat;

/**
 * Genera y verifica hashes de contraseñas. Nunca se debe guardar una
 * contraseña en texto plano.
 */
public final class PasswordUtil {

    private static final int LARGO_SAL_BYTES = 16;

    private PasswordUtil() {
    }

    public static String hashearConSalNueva(String passwordPlano) {
        byte[] sal = new byte[LARGO_SAL_BYTES];
        new SecureRandom().nextBytes(sal);
        String hash = hashear(passwordPlano, sal);
        return HexFormat.of().formatHex(sal) + ":" + hash;
    }

    public static boolean coincide(String passwordPlano, String almacenado) {
        String[] partes = almacenado.split(":", 2);
        if (partes.length != 2) {
            return false;
        }
        byte[] sal = HexFormat.of().parseHex(partes[0]);
        String hashCalculado = hashear(passwordPlano, sal);
        return constantTimeEquals(hashCalculado, partes[1]);
    }

    private static String hashear(String passwordPlano, byte[] sal) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            digest.update(sal);
            byte[] hash = digest.digest(passwordPlano.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Algoritmo de hash no disponible", e);
        }
    }

    // Comparacion en tiempo constante: evita filtrar informacion por timing.
    private static boolean constantTimeEquals(String a, String b) {
        if (a.length() != b.length()) {
            return false;
        }
        int resultado = 0;
        for (int i = 0; i < a.length(); i++) {
            resultado |= a.charAt(i) ^ b.charAt(i);
        }
        return resultado == 0;
    }
}