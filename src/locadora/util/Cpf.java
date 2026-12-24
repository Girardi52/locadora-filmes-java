package locadora.util;

public class Cpf {
    /** Remove tudo que não for dígito. */
    public static String limpar(String s) { return s == null ? "" : s.replaceAll("\\D", ""); }

    public static boolean isValido(String entrada) {
        String cpf = limpar(entrada);
        if (cpf.length() != 11 || cpf.chars().distinct().count() == 1) return false;
        return digito(cpf, 9) == cpf.charAt(9) - '0' && digito(cpf, 10) == cpf.charAt(10) - '0';
    }

    private static int digito(String cpf, int tamanho) {
        int soma = 0;
        for (int i = 0; i < tamanho; i++) soma += (cpf.charAt(i) - '0') * (tamanho + 1 - i);
        int resto = (soma * 10) % 11;
        return resto == 10 ? 0 : resto;
    }

    public static String formatar(String cpf) {
        String c = limpar(cpf);
        return c.length() != 11 ? cpf : c.substring(0, 3) + "." + c.substring(3, 6) + "." + c.substring(6, 9) + "-" + c.substring(9);
    }
}
