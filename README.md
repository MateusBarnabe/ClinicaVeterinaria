# Controle de Atendimentos Veterinários — Arquitetura Hexagonal

Este projeto consiste em um sistema de controle de atendimentos para uma clínica veterinária de médio porte, desenvolvido em Java puro (sem frameworks como Spring ou Hibernate). O foco principal da atividade é a demonstração prática e rigorosa da **Arquitetura Hexagonal (Ports and Adapters)**, garantindo desacoplamento total entre o núcleo de negócios (domínio) e os detalhes de infraestrutura (banco de dados, console, sistema de arquivos).

---

## 1. Instruções de Compilação e Execução

### Pré-requisitos
- Java Development Kit (JDK) 11 ou superior instalado.
- Variáveis de ambiente `JAVA_HOME` e `PATH` devidamente configuradas.

### Compilação
A partir da raiz do projeto, execute o seguinte comando para compilar todas as classes do domínio, infraestrutura, apresentação e testes para o diretório `out`:

```bash
javac -d out apresentacao/Main.java test/TestesDominio.java dominio/modelo/*.java dominio/excecao/*.java dominio/porta/entrada/*.java dominio/porta/saida/*.java dominio/servico/*.java infraestrutura/adaptador/persistencia/*.java infraestrutura/adaptador/notificacao/*.java
```

### Execução da Demonstração Principal
Para rodar o fluxo principal do sistema contido em `Main.java` (que simula o cadastro de animais, veterinários, agendamentos, realização de consultas, cancelamentos e relatórios):

```bash
java -cp out apresentacao.Main
```

### Execução dos Testes Unitários de Domínio (com Fakes)
O domínio possui cobertura de testes automatizados rodando sobre fakes. Habilite as assertions (`-ea`) do Java ao executar os testes:

```bash
java -ea -cp out test.TestesDominio
```

---

## 2. Decisões Arquiteturais

A **Arquitetura Hexagonal** divide a aplicação em três regiões principais:
1. **Domínio (Inside)**: O coração da aplicação, contendo os modelos ricos (`Animal`, `Veterinario`, `Consulta`), exceções customizadas de negócio e as definições das interfaces que o domínio usa para interagir com o mundo exterior (Portas).
2. **Portas (Ports)**: Interfaces abstratas divididas em:
   - **Portas de Entrada (Inbound/Driving)**: Definem as APIs de casos de uso expostas pelo domínio para serem consumidas por atores externos (como a camada de apresentação).
   - **Portas de Saída (Outbound/Driven)**: Definem o que o domínio necessita do mundo externo (persistência, notificações, APIs de terceiros).
3. **Adaptadores (Adapters/Outside)**: Implementações técnicas e de infraestrutura que se conectam às portas. Eles traduzem dados entre o formato do domínio e a tecnologia externa específica.

### Regra de Isolamento Inviolável
O pacote `dominio` compila de forma totalmente autônoma. Ele possui **zero dependências** de bibliotecas externas ou dos pacotes de `infraestrutura` ou `apresentacao`. Isso é verificado pela total ausência de imports desses pacotes nas classes de domínio, garantindo que as regras de negócio possam evoluir independentemente de tecnologias de persistência ou comunicação.

---

## 3. Explicação de Portas e Adaptadores

Abaixo está o mapeamento completo das portas de domínio e seus respectivos adaptadores de infraestrutura:

### Portas de Entrada (Inbound Ports)
- **`PortaAgendaConsulta`**: Interface que declara os casos de uso essenciais do sistema: agendar consulta, realizar consulta, cancelar consulta, obter histórico de um animal e obter agenda de um veterinário.
  - *Implementada por:* `ServicoAgendaConsulta` (um serviço do domínio que orquestra a execução das regras de negócio injetando as portas de saída necessárias).

### Portas de Saída (Outbound Ports) e Adaptadores correspondentes
- **`PortaAnimalRepositorio`**: Abstrai as operações de persistência e consulta da entidade `Animal`.
  - *Adaptador:* `AnimalRepositorioMemoria` (infraestrutura de persistência fictícia que usa um `HashMap` para armazenar animais).
- **`PortaVeterinarioRepositorio`**: Abstrai as operações de persistência e consulta da entidade `Veterinario`.
  - *Adaptador:* `VeterinarioRepositorioMemoria` (infraestrutura de persistência em memória via `HashMap`).
- **`PortaConsultaRepositorio`**: Abstrai as operações de persistência e consulta da entidade `Consulta`.
  - *Adaptador:* `ConsultaRepositorioMemoria` (infraestrutura de persistência em memória via `HashMap`).
- **`PortaNotificacaoTutor`**: Abstrai o mecanismo de envio de alertas (agendamento, cancelamento) para os tutores dos animais.
  - *Adaptador 1:* `NotificacaoConsole` (envia mensagens estruturadas diretamente para o terminal do console).
  - *Adaptador 2:* `NotificacaoCsv` (grava as mensagens de log de forma estruturada em um arquivo físico separado por vírgulas `notificacoes.csv`).

A capacidade de alternar instantaneamente entre `NotificacaoConsole` e `NotificacaoCsv` no arquivo `Main.java` sem alterar uma única linha de código do pacote `dominio` demonstra a flexibilidade prática obtida com a aplicação do padrão hexagonal.
