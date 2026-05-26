package dominio.excecao;

public class VeterinarioIndisponivelException extends Exception {
    public VeterinarioIndisponivelException() {
        super("Veterinário indisponível para a data e horário selecionados.");
    }

    public VeterinarioIndisponivelException(String message) {
        super(message);
    }

}
