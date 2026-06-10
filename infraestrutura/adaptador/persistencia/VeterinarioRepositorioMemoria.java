package infraestrutura.adaptador.persistencia;

import dominio.modelo.Veterinario;
import dominio.porta.saida.PortaVeterinarioRepositorio;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class VeterinarioRepositorioMemoria implements PortaVeterinarioRepositorio {
    private final Map<Long, Veterinario> veterinarios = new HashMap<>();
    private long proximoId = 1L;

    @Override
    public Optional<Veterinario> buscarPorId(Long id) {
        return Optional.ofNullable(veterinarios.get(id));
    }

    @Override
    public void salvar(Veterinario vet) {
        if (vet.getId() == null) {
            vet.setId(proximoId++);
        }
        veterinarios.put(vet.getId(), vet);
    }

    @Override
    public List<Veterinario> buscarDisponiveis() {
        return veterinarios.values().stream()
                .filter(Veterinario::estaDisponivel)
                .collect(Collectors.toList());
    }

    @Override
    public List<Veterinario> buscarPorEspecialidade(String especialidade) {
        return veterinarios.values().stream()
                .filter(v -> v.getEspecialidade() != null && v.getEspecialidade().equalsIgnoreCase(especialidade))
                .collect(Collectors.toList());
    }
}
