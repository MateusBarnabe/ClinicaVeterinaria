package dominio.excecao;

public class AnimalNaoEncontradoException extends RuntimeException {
    public AnimalNaoEncontradoException() {
        super("Animal não encontrado.");
    }

    public AnimalNaoEncontradoException(String message) {
        super(message);
    }
}
