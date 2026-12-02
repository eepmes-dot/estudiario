package com.estudiario.seguridad;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;

// La contraseña NO se guarda en claro.
// Se guarda un hash (PBKDF2) + una sal aleatoria.
public final class HashContrasena {

    static final int ITERACIONES = 120_000;
    private static final int LONGITUD_BITS = 256;
    private static final int LONGITUD_SAL = 16;
    private static final SecureRandom ALEATORIO = new SecureRandom();
    private static final String HASH_FICTICIO = generar("estudiario-tiempo-constante");

    private HashContrasena() {
    }

    // --- al registrarse ---
    // resultado: iteraciones$sal$hash  (tres trozos separados por $)
    public static String generar(String contrasena) {
        byte[] sal = new byte[LONGITUD_SAL];
        ALEATORIO.nextBytes(sal);
        byte[] hash = derivar(contrasena.toCharArray(), sal, ITERACIONES);
        return ITERACIONES + "$"
                + Base64.getEncoder().encodeToString(sal) + "$"
                + Base64.getEncoder().encodeToString(hash);
    }

    // --- al entrar ---
    public static boolean verificar(String contrasena, String almacenado) {
        try {
            String[] partes = almacenado.split("\\$");
            if (partes.length != 3) {
                return false;
            }
            int iteraciones = Integer.parseInt(partes[0]);
            byte[] sal = Base64.getDecoder().decode(partes[1]);
            byte[] esperado = Base64.getDecoder().decode(partes[2]);
            byte[] actual = derivar(contrasena.toCharArray(), sal, iteraciones);
            return MessageDigest.isEqual(esperado, actual);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    // Si el correo no existe, igual hacemos un hash para no responder más rápido
    public static void consumirMismoTiempo(String contrasena) {
        verificar(contrasena, HASH_FICTICIO);
    }

    private static byte[] derivar(char[] contrasena, byte[] sal, int iteraciones) {
        PBEKeySpec spec = new PBEKeySpec(contrasena, sal, iteraciones, LONGITUD_BITS);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec)
                    .getEncoded();
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalStateException("No se pudo cifrar la contraseña", e);
        } finally {
            spec.clearPassword();
        }
    }
}
