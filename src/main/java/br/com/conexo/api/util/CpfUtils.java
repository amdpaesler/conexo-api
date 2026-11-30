package br.com.conexo.api.util;

public final class CpfUtils {
    private CpfUtils() {
    }

    public static String normalizar(String cpf) {
        return cpf == null ? null : cpf.replaceAll("\\D", "");
    }
}
