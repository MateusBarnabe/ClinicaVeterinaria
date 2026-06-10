package infraestrutura.adaptador.notificacao;

import dominio.modelo.Animal;
import dominio.modelo.Consulta;
import dominio.porta.saida.PortaNotificacaoTutor;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;

public class NotificacaoCsv implements PortaNotificacaoTutor {
    private final String caminhoArquivo;

    public NotificacaoCsv(String caminhoArquivo) {
        this.caminhoArquivo = caminhoArquivo;
        inicializarArquivo();
    }

    private void inicializarArquivo() {
        File arquivo = new File(caminhoArquivo);
        if (!arquivo.exists()) {
            try (FileWriter writer = new FileWriter(arquivo)) {
                writer.write("timestamp,tipo_evento,tutor,animal,veterinário,data_consulta\n");
            } catch (IOException e) {
                System.err.println("Erro ao inicializar o arquivo CSV: " + e.getMessage());
            }
        }
    }

    private static final java.time.format.DateTimeFormatter EVENT_FORMATTER = java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
    private static final java.time.format.DateTimeFormatter CONSULTA_FORMATTER = java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    @Override
    public void notificarAgendamento(String tutor, Animal animal, Consulta consulta) {
        String timestamp = LocalDateTime.now().format(EVENT_FORMATTER);
        String tipoEvento = "AGENDAMENTO";
        String vetNome = consulta.getVeterinario() != null ? consulta.getVeterinario().getNome() : "N/A";
        
        String dataConsultaStr = "N/A";
        if (consulta.getData() != null && consulta.getHora() != null) {
            dataConsultaStr = LocalDateTime.of(consulta.getData(), consulta.getHora()).format(CONSULTA_FORMATTER);
        }

        escreverLinha(timestamp, tipoEvento, tutor, animal.getNome(), vetNome, dataConsultaStr);
    }

    @Override
    public void notificarCancelamento(String tutor, Animal animal, String motivo) {
        String timestamp = LocalDateTime.now().format(EVENT_FORMATTER);
        String tipoEvento = "CANCELAMENTO";
        escreverLinha(timestamp, tipoEvento, tutor, animal.getNome(), "N/A", "N/A");
    }

    private synchronized void escreverLinha(String timestamp, String tipoEvento, String tutor, String animal, String vet, String dataConsulta) {
        try (FileWriter writer = new FileWriter(caminhoArquivo, true)) {
            writer.write(String.format("%s,%s,%s,%s,%s,%s\n", timestamp, tipoEvento, tutor, animal, vet, dataConsulta));
        } catch (IOException e) {
            System.err.println("Erro ao gravar no arquivo CSV: " + e.getMessage());
        }
    }
}
