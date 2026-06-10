package dominio.modelo;

import java.time.LocalDate;

public class Animal {

    private Long id;
    private String nome;
    private String especie;
    private String raca;
    private LocalDate dataNascimento;
    private String tutor;


     public Animal(String nome, String especie, String tutor) {
        // Validação de nulo ou vazio para nome
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("O nome não pode ser nulo ou vazio.");
        }
        
        // Validação de nulo ou vazio para espécie
        if (especie == null || especie.trim().isEmpty()) {
            throw new IllegalArgumentException("A espécie não pode ser nula ou vazia.");
        }
        
        // Validação de nulo ou vazio para tutor
        if (tutor == null || tutor.trim().isEmpty()) {
            throw new IllegalArgumentException("O tutor não pode ser nulo ou vazio.");
        }

        this.nome = nome;
        this.especie = especie;
        this.tutor = tutor;
    }

    public Animal(Long id, String nome, String especie, String raca, LocalDate dataNascimento, String tutor) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("O nome não pode ser nulo ou vazio.");
        }
        if (especie == null || especie.trim().isEmpty()) {
            throw new IllegalArgumentException("A espécie não pode ser nula ou vazia.");
        }
        if (tutor == null || tutor.trim().isEmpty()) {
            throw new IllegalArgumentException("O tutor não pode ser nulo ou vazio.");
        }
        this.id = id;
        this.nome = nome;
        this.especie = especie;
        this.raca = raca;
        this.dataNascimento = dataNascimento;
        this.tutor = tutor;
    }

    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }
    public String getNome() {
        return nome;
    }
    public void setNome(String nome) {
        this.nome = nome;
    }
    public String getEspecie() {
        return especie;
    }
    public void setEspecie(String especie) {
        this.especie = especie;
    }
    public String getRaca() {
        return raca;
    }
    public void setRaca(String raca) {
        this.raca = raca;
    }
    public LocalDate getDataNascimento() {
        return dataNascimento;
    }
    public void setDataNascimento(LocalDate dataNascimento) {
        this.dataNascimento = dataNascimento;
    }
    public String getTutor() {
        return tutor;
    }
    public void setTutor(String tutor) {
        this.tutor = tutor;
    }

    //Metodos adicionais 

    public int calcularIdadeEmAnos(){
        if (this.dataNascimento == null) {
            return 0;
        }
        return java.time.Period.between(this.dataNascimento, LocalDate.now()).getYears();
    }


}
