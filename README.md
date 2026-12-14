<div align="center">

# ✂️ Corte Aqui

### Sistema de Agendamento para Barbeiros Autônomos

Plataforma para facilitar o agendamento de serviços em barbearias, permitindo que clientes consultem horários disponíveis e agendem atendimentos, enquanto barbeiros organizam sua agenda de trabalho.

![Status](https://img.shields.io/badge/Status-Em%20Desenvolvimento-orange?style=for-the-badge)
![Java](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0.8-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![Angular](https://img.shields.io/badge/Angular-22-DD0031?style=for-the-badge&logo=angular&logoColor=white)
![TypeScript](https://img.shields.io/badge/TypeScript-5.x-3178C6?style=for-the-badge&logo=typescript&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-Database-4169E1?style=for-the-badge&logo=postgresql&logoColor=white)

</div>

---

## 📜 Descrição

O **Corte Aqui** é um sistema de agendamento de serviços voltado para barbeiros autônomos que desejam organizar seus horários de atendimento e facilitar o agendamento por parte de seus clientes.

A proposta do sistema é centralizar o gerenciamento da agenda em uma plataforma digital, reduzindo a dependência de conversas por aplicativos de mensagens ou agendamentos realizados verbalmente.

Por meio do sistema, os clientes poderão consultar os horários disponíveis e realizar seus agendamentos de forma prática, enquanto os barbeiros poderão administrar seus horários de trabalho e acompanhar os atendimentos programados.

O projeto encontra-se em fase inicial de desenvolvimento, e suas funcionalidades estão sendo planejadas para implementação.

## 🎯 Objetivo

Simplificar o processo de agendamento de serviços de barbearia, proporcionando maior organização para os profissionais e mais autonomia para os clientes.

O sistema busca reduzir dificuldades relacionadas à disponibilidade de horários, aos cancelamentos e aos reagendamentos, tornando o gerenciamento dos atendimentos mais eficiente.

## 📌 Funcionalidades previstas

### 🗓️ Agendamentos e agenda

- Visualização dos horários disponíveis para atendimento.
- Realização de agendamentos pelos clientes.
- Cadastro, consulta, edição e exclusão dos horários de trabalho pelo barbeiro.
- Organização dos atendimentos agendados.
- Cancelamento e reagendamento de horários, conforme as funcionalidades previstas para o sistema.

### 👤 Clientes

- Cadastro de usuários com nome, e-mail e senha.
- Autenticação para acesso ao sistema.
- Consulta dos horários disponíveis.
- Agendamento de serviços.
- Recebimento de um token de confirmação por e-mail.
- Possibilidade de cancelamento de agendamentos.

### 💈 Barbeiros

- Autenticação para acesso ao sistema.
- Gerenciamento dos dias e horários de trabalho.
- Consulta da agenda de atendimentos.
- Cadastro e gerenciamento de categorias de serviços.
- Confirmação do comparecimento do cliente por meio de um token associado ao agendamento.

### 🔔 Notificações e organização dos atendimentos

- Geração de tokens de confirmação após a realização de um agendamento.
- Gerenciamento dos agendamentos por meio de uma fila de prioridades.
- Envio de notificações relacionadas à possibilidade de reagendamento.
- Sugestão de horários disponíveis para clientes que precisem reagendar seus atendimentos.

> **Observação:** as funcionalidades descritas representam o escopo planejado do projeto. Elas ainda não estão implementadas e poderão ser ajustadas durante o desenvolvimento.

## 🧰 Stack de Tecnologias

### Back-End

| Tecnologia | Versão | Finalidade |
|---|---|---|
| Java | 21 | Linguagem utilizada no desenvolvimento do back-end. |
| Spring Boot | 4.0.8 | Base para o desenvolvimento da aplicação e disponibilização dos serviços. |
| Spring Web | Compatível com a versão do Spring Boot | Desenvolvimento dos endpoints da API REST. |
| Spring Data JPA | Compatível com a versão do Spring Boot | Integração com a camada de persistência. |
| Hibernate | Gerenciada pelas dependências do projeto | Mapeamento objeto-relacional (ORM). |

### Front-End

| Tecnologia | Versão | Finalidade |
|---|---|---|
| Angular | 22 | Desenvolvimento da interface web. |
| TypeScript | Versão compatível com Angular 22 | Linguagem utilizada no desenvolvimento do front-end. |
| Node.js | Versão compatível com Angular 22 | Ambiente de execução utilizado pelas ferramentas de desenvolvimento. |

### Banco de Dados

| Tecnologia | Finalidade |
|---|---|
| PostgreSQL | Sistema gerenciador de banco de dados relacional para armazenamento das informações da aplicação. |

### Ferramentas de desenvolvimento

- **Maven:** gerenciamento de dependências e construção do back-end.
- **Angular CLI:** criação, configuração e execução do front-end.
- **Git e GitHub:** controle de versão e hospedagem do código-fonte.

*As versões exatas das dependências e das ferramentas auxiliares serão definidas nos respectivos arquivos de configuração durante a implementação.*

## 💻 Como Utilizar

Como o projeto ainda está em desenvolvimento, as instruções abaixo descrevem os requisitos e a forma prevista de utilização. Os comandos definitivos de execução serão adicionados após a configuração das aplicações.

### Pré-requisitos

Para preparar o ambiente de desenvolvimento, serão necessários:

- Java Development Kit (JDK) 21.
- Node.js em uma versão compatível com Angular 22.
- Angular CLI compatível com Angular 22.
- PostgreSQL instalado e configurado.
- Maven ou Maven Wrapper para o back-end.
- Git para obter o código-fonte do projeto.
- Docker
- Docker Compose

### 1. Obter o código-fonte

Clone o repositório e acesse o diretório do projeto:

```bash
git clone <URL_DO_REPOSITORIO>
cd <DIRETORIO_DO_PROJETO>
```

Substitua os valores entre os sinais de menor e maior pelas informações do repositório.

### 2. Configurar o banco de dados

Instale e inicie o PostgreSQL. Após a implementação da aplicação, configure as credenciais de acesso e os parâmetros de conexão no back-end, utilizando as configurações definidas para o ambiente de execução.

### 2.1 Executar docker compose para Base de dados
Caso seja preferido utilizar conteiners docker, essa seção irá deixar um link com a documentação necessaria para ser realizado a subida dos conteiners necessarios e acesso ao banco e ferramenta para manipulação dos dados.

[Documentação para realizar subida e configurações necessarias para o acesso e manipulação do banco de dados](./artefatos/documentacao_banco_de_dados.md)

### 3. Executar o back-end

Após a configuração do projeto Spring Boot e de suas dependências, a aplicação poderá ser iniciada com o Maven Wrapper:

```bash
./mvnw spring-boot:run
```

No Windows, utilize:

```bash
mvnw.cmd spring-boot:run
```

O endereço da API e as configurações necessárias para sua execução serão documentados após a implementação.

### 4. Executar o front-end

Após a criação e configuração do projeto Angular, instale as dependências:

```bash
npm install
```

Em seguida, inicie o servidor de desenvolvimento:

```bash
ng serve
```

O endereço local de acesso à interface será informado quando a aplicação estiver configurada.

## 🌱 Inicialização de Dados (Seed)

O back-end possui um mecanismo de inicialização automática de dados para facilitar os testes e a utilização dos principais cenários do sistema.

O seed é executado durante a inicialização da aplicação, quando habilitado nos perfis `dev` ou `test`.

### Ativação do seed

Por padrão, o seed permanece desativado. Para habilitá-lo, é necessário configurar as seguintes variáveis de ambiente:

| Variável | Finalidade |
|---|---|
| `SEED_ENABLED` | Habilita a execução do seed. |
| `SEED_CLIENTE_PASSWORD` | Senha do cliente inicial. |
| `SEED_ADMIN_PASSWORD` | Senha do administrador inicial. |
| `SEED_BARBEIRO01_PASSWORD` | Senha do primeiro barbeiro. |
| `SEED_BARBEIRO02_PASSWORD` | Senha do segundo barbeiro. |

### Executando no Windows (PowerShell)

A partir da raiz do projeto, execute:

```powershell
cd backend

$env:APP_PROFILE = "test"
$env:SEED_ENABLED = "true"
$env:SEED_CLIENTE_PASSWORD = "ClienteSeed@123"
$env:SEED_ADMIN_PASSWORD = "AdminSeed@123"
$env:SEED_BARBEIRO01_PASSWORD = "Barbeiro01@123"
$env:SEED_BARBEIRO02_PASSWORD = "Barbeiro02@123"

.\mvnw.cmd spring-boot:run
```

As senhas apresentadas são exemplos destinados exclusivamente ao ambiente local de testes.

O perfil `test` utiliza o banco de dados H2 em memória. O perfil `dev` utiliza PostgreSQL e deve ser configurado conforme a documentação do banco de dados.

**Atenção:** o perfil `dev` utiliza a configuração `ddl-auto=create-drop`, que pode recriar a estrutura do banco de dados. Não utilize essa configuração em bancos que contenham informações importantes.

### Usuários criados

| Usuário | Papel | E-mail |
|---|---|---|
| `cliente.seed` | CLIENTE | cliente.seed@teste.com |
| `admin.seed` | ADMIN | admin.seed@teste.com |
| `barbeiro01.seed` | BARBEIRO | pedro.seed@teste.com |
| `barbeiro02.seed` | BARBEIRO | lucas.seed@teste.com |

As senhas são armazenadas utilizando o mecanismo de criptografia BCrypt adotado pelo projeto.

### Serviços cadastrados

| Serviço | Barbeiro | Categoria | Preço |
|---|---|---|---:|
| Corte masculino | Pedro Almeida | Cabelo | R$ 35,00 |
| Barba tradicional | Pedro Almeida | Barba | R$ 25,00 |
| Corte degradê | Lucas Santos | Cabelo | R$ 45,00 |
| Design de sobrancelha | Lucas Santos | Sobrancelha | R$ 15,00 |

### Horários iniciais

São cadastrados três horários de atendimento com status `DISPONIVEL`, considerando a data e a hora da execução do seed.

| Horário | Barbeiro |
|---|---|
| Horário inicial | Pedro Almeida |
| Horário inicial + 30 minutos | Lucas Santos |
| Horário inicial + 60 minutos | Pedro Almeida |

A geração dos horários considera a mudança de data quando os intervalos ultrapassam a meia-noite.

### Segurança e prevenção de duplicidades

O mecanismo de inicialização realiza verificações antes de cadastrar os registros, evitando duplicidades em execuções consecutivas sobre a mesma base de dados.

- Verificação da existência dos usuários.
- Validação dos papéis e da titularidade dos e-mails.
- Preservação das senhas e dos cadastros existentes.
- Verificação da existência e da titularidade dos serviços.
- Controle persistente da criação dos horários iniciais.
- Execução transacional, permitindo rollback em caso de falha.
- Registro de informações e erros durante a execução.

Caso os dados existentes apresentem conflitos ou inconsistências, a execução poderá ser interrompida para evitar alterações indevidas.

O controle de duplicidades depende da preservação da base de dados entre as execuções. Bancos em memória ou configurações que recriam as tabelas não mantêm esse controle após a perda dos dados.

### Desativação do seed

Para iniciar a aplicação sem executar o seed, utilize:

```powershell
$env:SEED_ENABLED = "false"
```

### Testes automatizados

Foram desenvolvidos testes para validar a criação dos dados iniciais, autenticação, papéis dos usuários, prevenção de duplicidades, preservação dos registros, rollback e inicialização automática da aplicação.

Para executar os testes específicos do seed, acesse o diretório `backend` e utilize:

```powershell
.\mvnw.cmd test "-Dtest=SeedDadosIniciaisServiceTest,SeedRollbackIntegrationTest,SeedInicializacaoIntegrationTest,SeedDesativadoIntegrationTest"
```

Resultado da validação:

| Indicador | Resultado |
|---|---:|
| Testes executados | 23 |
| Testes aprovados | 23 |
| Falhas | 0 |
| Erros | 0 |
| Testes ignorados | 0 |

**Resultado: BUILD SUCCESS**

A validação acima corresponde aos testes específicos do seed. Durante o desenvolvimento, foram relatadas falhas na execução da suíte geral do back-end relacionadas à inicialização do `data.sql`, cuja origem não foi confirmada.

Implementação referente à atividade CorteAqui-023 (#77).

## 🗂️ Organização do Projeto

A estrutura definitiva dos diretórios será documentada conforme a implementação do back-end e do front-end.

A organização prevista contempla duas aplicações principais:

- **Back-end:** aplicação Java com Spring Boot, responsável pelos serviços e pelas operações relacionadas aos agendamentos.
- **Front-end:** aplicação Angular, responsável pela interface utilizada por clientes e barbeiros.

## 🚧 Status do Projeto

O Corte Aqui está em fase de planejamento e início de desenvolvimento.

As tecnologias principais foram definidas, e o escopo funcional contempla o gerenciamento de horários de trabalho, o agendamento de serviços, a confirmação de atendimentos e os recursos de cancelamento e reagendamento.

As instruções de instalação, configuração e utilização serão atualizadas à medida que as funcionalidades forem implementadas.

## 🤝 Contribuição

Durante o desenvolvimento, contribuições poderão ser realizadas por meio do fluxo habitual de colaboração com Git:

1. Faça um fork do repositório.
2. Crie uma branch para sua alteração.
3. Implemente a funcionalidade ou correção.
4. Envie suas alterações para o repositório remoto.
5. Abra um Pull Request para revisão.

## 📝 Licença

A licença do projeto será definida e documentada durante o desenvolvimento.
