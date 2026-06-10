package dominio.modelo;

import dominio.excecao.VeterinarioIndisponivelException;

public class Veterinario {
    private Long id;
    private String nome;
    private String CRMV;
    private String especialidade;
    private Situacao situacao;

    public Veterinario() {
    }

    public Veterinario(Long id, String nome, String cRMV, String especialidade, Situacao situacao) {
        this.id = id;
        this.nome = nome;
        CRMV = cRMV;
        this.especialidade = especialidade;
        this.situacao = situacao;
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

    public String getCRMV() {
        return CRMV;
    }

    public void setCRMV(String cRMV) {
        CRMV = cRMV;
    }

    public String getEspecialidade() {
        return especialidade;
    }

    public void setEspecialidade(String especialidade) {
        this.especialidade = especialidade;
    }

    public Situacao getSituacao() {
        return situacao;
    }

    public void setSituacao(Situacao situacao) {
        this.situacao = situacao;
    }

    //metodos adicionais

    public boolean estaDisponivel(){
        return this.situacao == Situacao.DISPONIVEL;
    }

    public void ocupar() {
        if (!estaDisponivel()) {
            throw new VeterinarioIndisponivelException("Veterinário " + nome + " está indisponível.");
        }else{
            this.situacao = Situacao.OCUPADO;
        }
    }

    public void liberar(){
        this.situacao = Situacao.DISPONIVEL;
    }

}
