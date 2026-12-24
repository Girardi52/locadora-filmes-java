package locadora.excecao;

public class ClassificacaoIndevidaException extends LocadoraException {
    public ClassificacaoIndevidaException(String mensagem) { super(mensagem); }
}
// cria um erro herdado de LocadoraException