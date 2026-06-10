package infraestrutura.adaptador.notificacao;

import dominio.modelo.Animal;
import dominio.modelo.Consulta;
import dominio.porta.saida.PortaNotificacaoTutor;
import java.time.format.DateTimeFormatter;

public class NotificacaoConsole implements PortaNotificacaoTutor {
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    @Override
    public void notificarAgendamento(String tutor, Animal animal, Consulta consulta) {
        String dataStr = consulta.getData() != null ? consulta.getData().format(DATE_FORMATTER) : "N/A";
        String horaStr = consulta.getHora() != null ? consulta.getHora().format(TIME_FORMATTER) : "N/A";
        String racaStr = animal.getRaca() != null ? " (" + animal.getRaca() + ")" : "";
        String vetNome = consulta.getVeterinario() != null ? consulta.getVeterinario().getNome() : "N/A";
        String vetEsp = consulta.getVeterinario() != null && consulta.getVeterinario().getEspecialidade() != null 
                ? " (" + consulta.getVeterinario().getEspecialidade() + ")" : "";

        System.out.println("[AGENDAMENTO] Tutor: " + tutor + " | Animal: " + animal.getNome() + racaStr);
        System.out.println("              Veterinário: " + vetNome + vetEsp);
        System.out.println("              Data: " + dataStr + " às " + horaStr + " | Tipo: " + consulta.getTipoConsulta());
    }

    @Override
    public void notificarCancelamento(String tutor, Animal animal, String motivo) {
        String racaStr = animal.getRaca() != null ? " (" + animal.getRaca() + ")" : "";
        System.out.println("[CANCELAMENTO] Tutor: " + tutor + " | Animal: " + animal.getNome() + racaStr);
        System.out.println("               Motivo: " + motivo);
    }
}
