package dominio.porta.saida;

import dominio.modelo.Animal;
import dominio.modelo.Consulta;

public interface PortaNotificacaoTutor {
    void notificarAgendamento(String tutor, Animal animal, Consulta consulta);
    void notificarCancelamento(String tutor, Animal animal, String motivo);
}
