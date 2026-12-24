package locadora.excecao;

/** Exceção base do sistema (checada, para forçar o tratamento na interface). */
public class LocadoraException extends Exception {
    public LocadoraException(String mensagem) { super(mensagem); }
}
