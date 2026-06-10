package apresentacao;
 
import dominio.excecao.AnimalNaoEncontradoException;
import dominio.excecao.VeterinarioIndisponivelException;
import dominio.modelo.*;
import dominio.porta.entrada.PortaAgendaConsulta;
import dominio.porta.saida.*;
import dominio.servico.ServicoAgendaConsulta;
import infraestrutura.adaptador.notificacao.NotificacaoConsole;
import infraestrutura.adaptador.notificacao.NotificacaoCsv;
import infraestrutura.adaptador.persistencia.AnimalRepositorioMemoria;
import infraestrutura.adaptador.persistencia.ConsultaRepositorioMemoria;
import infraestrutura.adaptador.persistencia.VeterinarioRepositorioMemoria;
 
import java.io.File;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
 
public class Main {
    public static void main(String[] args) {
        // Limpar arquivo CSV anterior se existir
        File csvFile = new File("notificacoes.csv");
        if (csvFile.exists()) {
            csvFile.delete();
        }
 
        // Inicialização dos Repositórios (Compartilhados)
        PortaAnimalRepositorio animaisRepo = new AnimalRepositorioMemoria();
        PortaVeterinarioRepositorio vetsRepo = new VeterinarioRepositorioMemoria();
        PortaConsultaRepositorio consultasRepo = new ConsultaRepositorioMemoria();
 
        // 1. Cadastrar dois animais com tutores distintos.
        Animal animal1 = new Animal(null, "Thor", "Cachorro", "Labrador", LocalDate.of(2020, 5, 10), "João Silva");
        Animal animal2 = new Animal(null, "Luna", "Gato", "Siamês", LocalDate.of(2021, 8, 15), "Maria Souza");
        animaisRepo.salvar(animal1);
        animaisRepo.salvar(animal2);
 
        // 2. Cadastrar dois veterinários com especialidades diferentes.
        Veterinario vet1 = new Veterinario(null, "Dra. Beatriz", "1234", "Clínica Geral", Situacao.DISPONIVEL);
        Veterinario vet2 = new Veterinario(null, "Dr. Marcos", "5678", "Pediatria", Situacao.DISPONIVEL);
        vetsRepo.salvar(vet1);
        vetsRepo.salvar(vet2);
 
        // 3. Agendar uma consulta de ROTINA utilizando NotificacaoConsole.
        PortaNotificacaoTutor notifConsole = new NotificacaoConsole();
        PortaAgendaConsulta agendaConsole = new ServicoAgendaConsulta(
            animaisRepo, vetsRepo, consultasRepo, notifConsole);
 
        Consulta consulta1 = agendaConsole.agendarConsulta(
            animal1.getId(),
            vet1.getId(),
            LocalDate.of(2025, 7, 15),
            LocalTime.of(14, 30),
            TipoConsulta.ROTINA
        );
 
        // 4. Agendar uma consulta de EMERGENCIA utilizando NotificacaoCsv.
        PortaNotificacaoTutor notifCsv = new NotificacaoCsv("notificacoes.csv");
        PortaAgendaConsulta agendaCsv = new ServicoAgendaConsulta(
            animaisRepo, vetsRepo, consultasRepo, notifCsv);
 
        Consulta consulta2 = agendaCsv.agendarConsulta(
            animal2.getId(),
            vet2.getId(),
            LocalDate.of(2025, 7, 16),
            LocalTime.of(10, 0),
            TipoConsulta.EMERGENCIA
        );
 
        // 5. Realizar a primeira consulta, registrando observações clínicas.
        agendaConsole.realizarConsulta(consulta1.getId(), "Exame de rotina sem alterações.");
        System.out.println("[CONSULTA REALIZADA] Animal: " + consulta1.getAnimal().getNome() + 
                           " | Obs.: " + consulta1.getObservacoes());
 
        // 6. Cancelar a segunda consulta e verificar a liberação do veterinário.
        agendaCsv.cancelarConsulta(consulta2.getId());
        System.out.println("[CANCELAMENTO] Tutor: " + animal2.getTutor() + 
                           " | Animal: " + animal2.getNome() + 
                           " | Motivo: Cancelamento solicitado.");
 
        // 7. Exibir o histórico de consultas do primeiro animal.
        System.out.println("\n=== Histórico de " + animal1.getNome() + " ===");
        List<Consulta> historico = agendaConsole.obterHistoricoAnimal(animal1.getId());
        for (int i = 0; i < historico.size(); i++) {
            Consulta c = historico.get(i);
            String dataStr = c.getData().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            String horaStr = c.getHora().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"));
            System.out.println(" Consulta #" + (i + 1) + " — " + dataStr + " " + horaStr + " | " + c.getTipoConsulta() + " | " + c.getSituacaoConsulta());
        }
 
        // 8. Exibir a agenda do primeiro veterinário após os eventos anteriores.
        System.out.println("\n=== Agenda de " + vet1.getNome() + " ===");
        List<Consulta> agenda = agendaConsole.obterAgendaVeterinario(vet1.getId());
        for (int i = 0; i < agenda.size(); i++) {
            Consulta c = agenda.get(i);
            String dataStr = c.getData().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            String horaStr = c.getHora().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"));
            System.out.println(" Consulta #" + (i + 1) + " — " + dataStr + " " + horaStr + " | " + c.getTipoConsulta() + " | " + c.getSituacaoConsulta());
        }
    }
}
