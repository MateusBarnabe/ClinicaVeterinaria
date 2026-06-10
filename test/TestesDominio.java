package test;
 
import dominio.excecao.AnimalNaoEncontradoException;
import dominio.excecao.VeterinarioIndisponivelException;
import dominio.modelo.*;
import dominio.porta.entrada.PortaAgendaConsulta;
import dominio.porta.saida.*;
import dominio.servico.ServicoAgendaConsulta;
 
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
 
public class TestesDominio {
 
    public static void main(String[] args) {
        System.out.println("=== INICIANDO TESTES DO DOMÍNIO COM FAKES ===\n");
 
        testAgendamentoBemSucedido();
        testVeterinarioIndisponivel();
        testAnimalNaoEncontrado();
        testTransicaoInvalidaRealizarCancelada();
        testCancelamentoLiberaVeterinario();
 
        System.out.println("\n=== TODOS OS TESTES PASSARAM COM SUCESSO! ===");
    }
 
    // Fakes das Portas de Saída
    static class FakeAnimalRepositorio implements PortaAnimalRepositorio {
        private final Map<Long, Animal> store = new HashMap<>();
        private long proximoId = 1L;
 
        @Override
        public void salvar(Animal animal) {
            if (animal.getId() == null) {
                animal.setId(proximoId++);
            }
            store.put(animal.getId(), animal);
        }
 
        @Override
        public Optional<Animal> buscarPorId(Long id) {
            return Optional.ofNullable(store.get(id));
        }
 
        @Override
        public List<Animal> listarPorTutor(String tutor) {
            List<Animal> result = new ArrayList<>();
            for (Animal a : store.values()) {
                if (a.getTutor().equalsIgnoreCase(tutor)) {
                    result.add(a);
                }
            }
            return result;
        }
 
        @Override
        public List<Animal> listarTodos() {
            return new ArrayList<>(store.values());
        }
 
        @Override
        public void remover(Long id) {
            store.remove(id);
        }
    }
 
    static class FakeVeterinarioRepositorio implements PortaVeterinarioRepositorio {
        private final Map<Long, Veterinario> store = new HashMap<>();
        private long proximoId = 1L;
 
        @Override
        public void salvar(Veterinario vet) {
            if (vet.getId() == null) {
                vet.setId(proximoId++);
            }
            store.put(vet.getId(), vet);
        }
 
        @Override
        public Optional<Veterinario> buscarPorId(Long id) {
            return Optional.ofNullable(store.get(id));
        }
 
        @Override
        public List<Veterinario> buscarDisponiveis() {
            List<Veterinario> result = new ArrayList<>();
            for (Veterinario v : store.values()) {
                if (v.estaDisponivel()) {
                    result.add(v);
                }
            }
            return result;
        }
 
        @Override
        public List<Veterinario> buscarPorEspecialidade(String especialidade) {
            List<Veterinario> result = new ArrayList<>();
            for (Veterinario v : store.values()) {
                if (v.getEspecialidade().equalsIgnoreCase(especialidade)) {
                    result.add(v);
                }
            }
            return result;
        }
    }
 
    static class FakeConsultaRepositorio implements PortaConsultaRepositorio {
        private final Map<Long, Consulta> store = new HashMap<>();
        private long proximoId = 1L;
 
        @Override
        public void salvar(Consulta consulta) {
            if (consulta.getId() == null) {
                consulta.setId(proximoId++);
            }
            store.put(consulta.getId(), consulta);
        }
 
        @Override
        public Optional<Consulta> buscarPorId(Long id) {
            return Optional.ofNullable(store.get(id));
        }
 
        @Override
        public List<Consulta> buscarPorAnimal(Long animalId) {
            List<Consulta> result = new ArrayList<>();
            for (Consulta c : store.values()) {
                if (c.getAnimal() != null && c.getAnimal().getId().equals(animalId)) {
                    result.add(c);
                }
            }
            return result;
        }
 
        @Override
        public List<Consulta> buscarPorVeterinario(Long vetId) {
            List<Consulta> result = new ArrayList<>();
            for (Consulta c : store.values()) {
                if (c.getVeterinario() != null && c.getVeterinario().getId().equals(vetId)) {
                    result.add(c);
                }
            }
            return result;
        }
 
        @Override
        public List<Consulta> listarAgendadas() {
            List<Consulta> result = new ArrayList<>();
            for (Consulta c : store.values()) {
                if (c.getSituacaoConsulta() == SituacaoConsulta.AGENDADA) {
                    result.add(c);
                }
            }
            return result;
        }
    }
 
    static class FakeNotificacao implements PortaNotificacaoTutor {
        @Override
        public void notificarAgendamento(String tutor, Animal animal, Consulta consulta) {
            // No-op para testes
        }
 
        @Override
        public void notificarCancelamento(String tutor, Animal animal, String motivo) {
            // No-op para testes
        }
    }
 
    // 1. Agendamento bem-sucedido
    private static void testAgendamentoBemSucedido() {
        FakeAnimalRepositorio animalRepo = new FakeAnimalRepositorio();
        FakeVeterinarioRepositorio vetRepo = new FakeVeterinarioRepositorio();
        FakeConsultaRepositorio consultaRepo = new FakeConsultaRepositorio();
        FakeNotificacao notificacao = new FakeNotificacao();
 
        PortaAgendaConsulta agenda = new ServicoAgendaConsulta(animalRepo, vetRepo, consultaRepo, notificacao);
 
        Animal animal = new Animal(null, "Thor", "Cachorro", "Labrador", LocalDate.of(2020, 5, 10), "João Silva");
        animalRepo.salvar(animal);
 
        Veterinario vet = new Veterinario(null, "Dra. Beatriz", "1234", "Clínica Geral", Situacao.DISPONIVEL);
        vetRepo.salvar(vet);
 
        Consulta consulta = agenda.agendarConsulta(animal.getId(), vet.getId(), LocalDate.now(), LocalTime.of(10, 0), TipoConsulta.ROTINA);
 
        assert consulta.getSituacaoConsulta() == SituacaoConsulta.AGENDADA : "A consulta deveria estar AGENDADA";
        assert !vet.estaDisponivel() : "O veterinário deveria estar OCUPADO";
        System.out.println("[PASSOU] testAgendamentoBemSucedido");
    }
 
    // 2. Veterinário indisponível
    private static void testVeterinarioIndisponivel() {
        FakeAnimalRepositorio animalRepo = new FakeAnimalRepositorio();
        FakeVeterinarioRepositorio vetRepo = new FakeVeterinarioRepositorio();
        FakeConsultaRepositorio consultaRepo = new FakeConsultaRepositorio();
        FakeNotificacao notificacao = new FakeNotificacao();
 
        PortaAgendaConsulta agenda = new ServicoAgendaConsulta(animalRepo, vetRepo, consultaRepo, notificacao);
 
        Animal animal1 = new Animal(null, "Thor", "Cachorro", "Labrador", LocalDate.of(2020, 5, 10), "João Silva");
        Animal animal2 = new Animal(null, "Luna", "Gato", "Siamês", LocalDate.of(2021, 8, 15), "Maria Souza");
        animalRepo.salvar(animal1);
        animalRepo.salvar(animal2);
 
        Veterinario vet = new Veterinario(null, "Dra. Beatriz", "1234", "Clínica Geral", Situacao.DISPONIVEL);
        vetRepo.salvar(vet);
 
        // Primeiro agendamento ocupa o veterinário
        agenda.agendarConsulta(animal1.getId(), vet.getId(), LocalDate.now(), LocalTime.of(10, 0), TipoConsulta.ROTINA);
 
        // Segundo agendamento deve falhar
        try {
            agenda.agendarConsulta(animal2.getId(), vet.getId(), LocalDate.now(), LocalTime.of(11, 0), TipoConsulta.ROTINA);
            assert false : "Deveria ter lançado VeterinarioIndisponivelException.";
        } catch (VeterinarioIndisponivelException e) {
            System.out.println("[PASSOU] testVeterinarioIndisponivel - Exceção capturada: " + e.getMessage());
        }
    }
 
    // 3. Animal não encontrado
    private static void testAnimalNaoEncontrado() {
        FakeAnimalRepositorio animalRepo = new FakeAnimalRepositorio();
        FakeVeterinarioRepositorio vetRepo = new FakeVeterinarioRepositorio();
        FakeConsultaRepositorio consultaRepo = new FakeConsultaRepositorio();
        FakeNotificacao notificacao = new FakeNotificacao();
 
        PortaAgendaConsulta agenda = new ServicoAgendaConsulta(animalRepo, vetRepo, consultaRepo, notificacao);
 
        Veterinario vet = new Veterinario(null, "Dra. Beatriz", "1234", "Clínica Geral", Situacao.DISPONIVEL);
        vetRepo.salvar(vet);
 
        try {
            agenda.agendarConsulta(999L, vet.getId(), LocalDate.now(), LocalTime.of(10, 0), TipoConsulta.ROTINA);
            assert false : "Deveria ter lançado AnimalNaoEncontradoException.";
        } catch (AnimalNaoEncontradoException e) {
            System.out.println("[PASSOU] testAnimalNaoEncontrado - Exceção capturada: " + e.getMessage());
        }
    }
 
    // 4. Transição inválida (realizar consulta já cancelada)
    private static void testTransicaoInvalidaRealizarCancelada() {
        FakeAnimalRepositorio animalRepo = new FakeAnimalRepositorio();
        FakeVeterinarioRepositorio vetRepo = new FakeVeterinarioRepositorio();
        FakeConsultaRepositorio consultaRepo = new FakeConsultaRepositorio();
        FakeNotificacao notificacao = new FakeNotificacao();
 
        PortaAgendaConsulta agenda = new ServicoAgendaConsulta(animalRepo, vetRepo, consultaRepo, notificacao);
 
        Animal animal = new Animal(null, "Thor", "Cachorro", "Labrador", LocalDate.of(2020, 5, 10), "João Silva");
        animalRepo.salvar(animal);
 
        Veterinario vet = new Veterinario(null, "Dra. Beatriz", "1234", "Clínica Geral", Situacao.DISPONIVEL);
        vetRepo.salvar(vet);
 
        Consulta consulta = agenda.agendarConsulta(animal.getId(), vet.getId(), LocalDate.now(), LocalTime.of(10, 0), TipoConsulta.ROTINA);
        agenda.cancelarConsulta(consulta.getId());
 
        try {
            agenda.realizarConsulta(consulta.getId(), "Consulta cancelada mas tentando realizar.");
            assert false : "Deveria ter lançado IllegalStateException.";
        } catch (IllegalStateException e) {
            System.out.println("[PASSOU] testTransicaoInvalidaRealizarCancelada - Exceção capturada: " + e.getMessage());
        }
    }
 
    // 5. Cancelamento libera veterinário
    private static void testCancelamentoLiberaVeterinario() {
        FakeAnimalRepositorio animalRepo = new FakeAnimalRepositorio();
        FakeVeterinarioRepositorio vetRepo = new FakeVeterinarioRepositorio();
        FakeConsultaRepositorio consultaRepo = new FakeConsultaRepositorio();
        FakeNotificacao notificacao = new FakeNotificacao();
 
        PortaAgendaConsulta agenda = new ServicoAgendaConsulta(animalRepo, vetRepo, consultaRepo, notificacao);
 
        Animal animal = new Animal(null, "Thor", "Cachorro", "Labrador", LocalDate.of(2020, 5, 10), "João Silva");
        animalRepo.salvar(animal);
 
        Veterinario vet = new Veterinario(null, "Dra. Beatriz", "1234", "Clínica Geral", Situacao.DISPONIVEL);
        vetRepo.salvar(vet);
 
        Consulta consulta = agenda.agendarConsulta(animal.getId(), vet.getId(), LocalDate.now(), LocalTime.of(10, 0), TipoConsulta.ROTINA);
        assert !vet.estaDisponivel() : "Veterinário deveria estar ocupado";
 
        agenda.cancelarConsulta(consulta.getId());
        assert vet.estaDisponivel() : "Veterinário deveria estar disponível após o cancelamento";
        System.out.println("[PASSOU] testCancelamentoLiberaVeterinario");
    }
}
