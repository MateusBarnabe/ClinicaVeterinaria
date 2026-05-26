package dominio.modelo;

import java.time.LocalDate;
import java.time.LocalTime;


public class Consulta {

    private Long id;
    private Animal animal;
    private Veterinario veterinario;
    private LocalDate data;
    private LocalTime hora;
    private TipoConsulta tipoConsulta;
    private SituacaoConsulta situacaoConsulta;
    private String observacoes;

    public Consulta(Long id, Animal animal, Veterinario veterinario, LocalDate data, LocalTime hora,
            TipoConsulta tipoConsulta, SituacaoConsulta situacaoConsulta, String observacoes) {
        this.id = id;
        this.animal = animal;
        this.veterinario = veterinario;
        this.data = data;
        this.hora = hora;
        this.tipoConsulta = tipoConsulta;
        this.situacaoConsulta = situacaoConsulta;
        this.observacoes = observacoes;
    }

    public Consulta() {
    
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Animal getAnimal() {
        return animal;
    }

    public void setAnimal(Animal animal) {
        this.animal = animal;
    }

    public Veterinario getVeterinario() {
        return veterinario;
    }

    public void setVeterinario(Veterinario veterinario) {
        this.veterinario = veterinario;
    }

    public LocalDate getData() {
        return data;
    }

    public void setData(LocalDate data) {
        this.data = data;
    }

    public LocalTime getHora() {
        return hora;
    }

    public void setHora(LocalTime hora) {
        this.hora = hora;
    }

    public TipoConsulta getTipoConsulta() {
        return tipoConsulta;
    }

    public void setTipoConsulta(TipoConsulta tipoConsulta) {
        this.tipoConsulta = tipoConsulta;
    }

    public SituacaoConsulta getSituacaoConsulta() {
        return situacaoConsulta;
    }

    public void setSituacaoConsulta(SituacaoConsulta situacaoConsulta) {
        this.situacaoConsulta = situacaoConsulta;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
    }

    //Metodos adicionais

}
