package dominio.servico;

import dominio.excecao.AnimalNaoEncontradoException;
import dominio.excecao.VeterinarioIndisponivelException;
import dominio.modelo.Animal;
import dominio.modelo.Consulta;
import dominio.modelo.SituacaoConsulta;
import dominio.modelo.TipoConsulta;
import dominio.modelo.Veterinario;
import dominio.porta.entrada.PortaAgendaConsulta;
import dominio.porta.saida.PortaAnimalRepositorio;
import dominio.porta.saida.PortaConsultaRepositorio;
import dominio.porta.saida.PortaNotificacaoTutor;
import dominio.porta.saida.PortaVeterinarioRepositorio;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class ServicoAgendaConsulta implements PortaAgendaConsulta {

    private final PortaAnimalRepositorio animalRepo;
    private final PortaVeterinarioRepositorio vetRepo;
    private final PortaConsultaRepositorio consultaRepo;
    private final PortaNotificacaoTutor notificacao;

    public ServicoAgendaConsulta(
            PortaAnimalRepositorio animalRepo,
            PortaVeterinarioRepositorio vetRepo,
            PortaConsultaRepositorio consultaRepo,
            PortaNotificacaoTutor notificacao) {
        this.animalRepo = animalRepo;
        this.vetRepo = vetRepo;
        this.consultaRepo = consultaRepo;
        this.notificacao = notificacao;
    }

    @Override
    public Consulta agendarConsulta(Long animalId, Long veterinarioId,
                                    LocalDate data, LocalTime hora,
                                    TipoConsulta tipo) {
        
        Animal animal = animalRepo.buscarPorId(animalId)
                .orElseThrow(() -> new AnimalNaoEncontradoException("Animal com ID " + animalId + " não encontrado."));

        Veterinario veterinario = vetRepo.buscarPorId(veterinarioId)
                .orElseThrow(() -> new VeterinarioIndisponivelException("Veterinário com ID " + veterinarioId + " não encontrado."));

        if (!veterinario.estaDisponivel()) {
            throw new VeterinarioIndisponivelException("Veterinário " + veterinario.getNome() + " está indisponível.");
        }

        veterinario.ocupar();
        vetRepo.salvar(veterinario);

        Consulta consulta = new Consulta(null, animal, veterinario, data, hora, tipo, SituacaoConsulta.AGENDADA, null);
        consultaRepo.salvar(consulta);

        notificacao.notificarAgendamento(animal.getTutor(), animal, consulta);

        return consulta;
    }

    @Override
    public Consulta realizarConsulta(Long consultaId, String observacoes) {
        Consulta consulta = consultaRepo.buscarPorId(consultaId)
                .orElseThrow(() -> new RuntimeException("Consulta com ID " + consultaId + " não encontrada."));

        consulta.realizar(observacoes);

        Veterinario veterinario = consulta.getVeterinario();
        if (veterinario != null) {
            veterinario.liberar();
            vetRepo.salvar(veterinario);
        }

        consultaRepo.salvar(consulta);

        return consulta;
    }

    @Override
    public void cancelarConsulta(Long consultaId) {
        Consulta consulta = consultaRepo.buscarPorId(consultaId)
                .orElseThrow(() -> new RuntimeException("Consulta com ID " + consultaId + " não encontrada."));

        consulta.cancelar();

        Veterinario veterinario = consulta.getVeterinario();
        if (veterinario != null) {
            veterinario.liberar();
            vetRepo.salvar(veterinario);
        }

        consultaRepo.salvar(consulta);

        notificacao.notificarCancelamento(consulta.getAnimal().getTutor(), consulta.getAnimal(), "Cancelamento solicitado.");
    }

    @Override
    public List<Consulta> obterHistoricoAnimal(Long animalId) {
        return consultaRepo.buscarPorAnimal(animalId);
    }

    @Override
    public List<Consulta> obterAgendaVeterinario(Long vetId) {
        return consultaRepo.buscarPorVeterinario(vetId);
    }
}
