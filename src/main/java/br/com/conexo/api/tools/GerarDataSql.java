package br.com.conexo.api.tools;

import br.com.conexo.api.util.CpfUtils;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public final class GerarDataSql {
    private GerarDataSql() {
    }

    public static void main(String[] args) {
        if (args.length != 6) {
            System.err.println("Uso: GerarDataSql \"<nome resp>\" <cpf resp> <senha resp> "
                    + "\"<nome admin>\" <cpf admin> <senha admin>");
            System.exit(1);
        }
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        System.out.println(merge(1, args[0], args[1], args[2], "RESPONSAVEL", encoder));
        System.out.println(merge(2, args[3], args[4], args[5], "ADMIN", encoder));
    }

    private static String merge(int id, String nome, String cpf, String senha,
                                String perfil, BCryptPasswordEncoder encoder) {
        String cpfNormalizado = CpfUtils.normalizar(cpf);
        if (cpfNormalizado == null || cpfNormalizado.length() != 11) {
            throw new IllegalArgumentException("CPF deve ter 11 dígitos: " + cpf);
        }
        if (senha == null || senha.isBlank()) {
            throw new IllegalArgumentException("Senha não pode ser vazia (usuário " + id + ")");
        }
        return "MERGE INTO usuario (id, nome, cpf, senha_hash, perfil) KEY (id)%nVALUES (%d, '%s', '%s', '%s', '%s');%n"
                .formatted(id, nome.replace("'", "''"), cpfNormalizado, encoder.encode(senha), perfil);
    }
}
