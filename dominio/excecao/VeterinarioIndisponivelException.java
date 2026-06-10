package dominio.excecao;

public class VeterinarioIndisponivelException extends RuntimeException {
    public VeterinarioIndisponivelException() {
        super("Veterinário indisponível para a data e horário selecionados.");
    }

    public VeterinarioIndisponivelException(String message) {
        super(message);
    }

}
