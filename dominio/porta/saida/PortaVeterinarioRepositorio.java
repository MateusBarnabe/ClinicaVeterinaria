package dominio.porta.saida;

import dominio.modelo.Veterinario;
import java.util.List;
import java.util.Optional;

public interface PortaVeterinarioRepositorio {
    void salvar(Veterinario vet);
    Optional<Veterinario> buscarPorId(Long id);
    List<Veterinario> buscarDisponiveis();
    List<Veterinario> buscarPorEspecialidade(String especialidade);
}
