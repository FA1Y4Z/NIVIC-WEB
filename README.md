# ◈ NIVIC — Sistema de Gerenciamento Financeiro Pessoal

> Organize suas receitas, acompanhe suas despesas e transforme seus objetivos financeiros em metas.

O **NIVIC** é uma aplicação web de gerenciamento financeiro pessoal desenvolvida para auxiliar usuários no controle de suas movimentações financeiras. O sistema permite registrar receitas, despesas e metas, oferecendo uma visão centralizada das informações financeiras.

## 📌 Sobre o projeto

O projeto foi desenvolvido como parte do Projeto Final Interdisciplinar do curso Técnico em Desenvolvimento de Sistemas, integrando conhecimentos de Programação Web e Banco de Dados.

A aplicação utiliza uma arquitetura composta por três camadas principais:

- **Front-end:** interface responsável pela interação com o usuário.
- **Back-end:** API responsável pelo processamento das requisições e regras de negócio.
- **Banco de dados:** armazenamento persistente das informações.

## 🚀 Funcionalidades

### Autenticação e usuários
- Cadastro de usuários.
- Login com autenticação JWT.
- Gerenciamento de informações da conta.
- Foto de perfil.

### Receitas
- Cadastro de receitas.
- Consulta de registros.
- Atualização de informações.
- Exclusão de registros.
- Classificação por tipo.

### Despesas
- Cadastro de despesas.
- Consulta de registros.
- Atualização de informações.
- Exclusão de registros.
- Classificação por categoria.

### Metas financeiras
- Criação de metas.
- Definição de valores objetivos.
- Acompanhamento do valor acumulado.
- Definição de prazos.
- Atualização e exclusão de metas.

### Dashboard
- Visualização do resumo financeiro.
- Cálculo de saldo.
- Acompanhamento de receitas e despesas.
- Visualização de movimentações.
- Acompanhamento das metas.

## 🛠️ Tecnologias utilizadas

| Tecnologia | Aplicação |
|---|---|
| HTML5 | Estrutura das páginas |
| CSS3 | Estilização e responsividade |
| JavaScript | Interatividade e integração com a API |
| Java 17 | Desenvolvimento do back-end |
| Spring Boot 3.5.16 | Framework da API |
| Maven | Gerenciamento de dependências |
| PostgreSQL | Banco de dados relacional |
| JDBC / JdbcTemplate | Comunicação com o banco |
| JWT | Autenticação |
| Git e GitHub | Versionamento |
| Render | Hospedagem da aplicação |

## 🗄️ Estrutura do banco de dados

O banco de dados utiliza PostgreSQL e possui quatro tabelas principais:

| Tabela | Finalidade |
|---|---|
| `usuarios` | Armazenamento dos dados dos usuários |
| `receitas` | Registro das entradas financeiras |
| `despesas` | Registro das saídas financeiras |
| `metas` | Armazenamento dos objetivos financeiros |

### Relacionamentos

- `usuarios.id` → `receitas.usuario_id`
- `usuarios.id` → `despesas.usuario_id`
- `usuarios.id` → `metas.usuario_id`

Os relacionamentos utilizam chaves primárias (PK) e chaves estrangeiras (FK), garantindo a associação dos registros aos respectivos usuários.

O script de criação das tabelas está disponível em:

`backend/banco.sql`

## 🏗️ Arquitetura

O funcionamento do NIVIC segue o seguinte fluxo:

```text
       USUÁRIO
          |
          v
      FRONT-END
   HTML / CSS / JS
          |
     Requisições HTTP
          |
          v
       BACK-END
   Java / Spring Boot
          |
     JDBC / SQL
          |
          v
      POSTGRESQL
          |
     Persistência
          |
          v
    Resposta da API
          |
          v
      FRONT-END
```

O front-end envia requisições HTTP para a API. O back-end recebe os dados, realiza as validações necessárias e executa as operações no banco de dados. Em seguida, retorna uma resposta para a interface.

## 📂 Organização do projeto

```text
NIVIC-WEB/
│
├── backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   │   └── com/nivic/
│   │   │   │       ├── controller/
│   │   │   │       ├── dto/
│   │   │   │       ├── security/
│   │   │   │       └── ...
│   │   │   └── resources/
│   │   └── test/
│   │
│   ├── banco.sql
│   ├── pom.xml
│   └── Dockerfile
│
├── frontend/
│   ├── index.html
│   ├── styles.css
│   ├── script.js
│   ├── privacidade.html
│   └── termos.html
│
└── README.md
```

*Estrutura ilustrativa dos principais diretórios e arquivos.*

## ⚙️ Requisitos para execução

Antes de executar o projeto, é necessário possuir:

- Java JDK 17.
- Apache Maven.
- PostgreSQL.
- Git.
- Navegador atualizado.

## 💻 Instalação e execução

### 1. Clonar o repositório

```bash
git clone https://github.com/FA1Y4Z/NIVIC-WEB.git

cd NIVIC-WEB
```

### 2. Configurar o banco de dados

Crie um banco de dados PostgreSQL e execute o script:

```bash
psql -U postgres -d nivic -f backend/banco.sql
```

O script cria as tabelas necessárias caso ainda não existam.

### 3. Configurar as variáveis de ambiente

Configure as credenciais de conexão com o banco:

```bash
export DB_URL="jdbc:postgresql://localhost:5432/nivic"
export DB_USERNAME="postgres"
export DB_PASSWORD="SUA_SENHA"
```

Configure também as demais variáveis exigidas pelo projeto, incluindo a chave secreta JWT, conforme a configuração do back-end.

Não compartilhe senhas, tokens ou chaves secretas no GitHub.

### 4. Executar o back-end

```bash
cd backend

mvn clean package

java -jar target/nivic-1.0.0.jar
```

A API será disponibilizada na porta 8080, conforme a configuração local.

### 5. Executar o front-end

O front-end pode ser servido por um servidor HTTP local, como a extensão Live Server do Visual Studio Code.

A API local utiliza a porta 8080.

## 🌐 Endereços da aplicação

- Front-end: https://nivic.onrender.com/
- Back-end: https://nivic-web.onrender.com/
- Repositório: https://github.com/FA1Y4Z/NIVIC-WEB

*Os endereços de hospedagem estão sujeitos à disponibilidade dos serviços.*

## 🔌 API REST

A API disponibiliza endpoints para autenticação, usuários e gerenciamento financeiro.

| Método | Endpoint | Finalidade |
|---|---|---|
| POST | `/api/auth/login` | Autenticação |
| POST | `/api/usuarios` | Cadastro de usuário |
| GET | `/api/usuarios/me` | Consulta do usuário autenticado |
| GET | `/api/receitas` | Listagem de receitas |
| POST | `/api/receitas` | Cadastro de receita |
| PUT | `/api/receitas/{id}` | Atualização de receita |
| DELETE | `/api/receitas/{id}` | Exclusão de receita |
| GET | `/api/despesas` | Listagem de despesas |
| POST | `/api/despesas` | Cadastro de despesa |
| PUT | `/api/despesas/{id}` | Atualização de despesa |
| DELETE | `/api/despesas/{id}` | Exclusão de despesa |
| GET | `/api/metas` | Listagem de metas |
| POST | `/api/metas` | Cadastro de meta |
| PUT | `/api/metas/{id}` | Atualização de meta |
| DELETE | `/api/metas/{id}` | Exclusão de meta |
| GET | `/api` | Verificação de funcionamento da API |

As operações de gerenciamento utilizam autenticação por token JWT.

## 🧪 Testes

Os testes devem verificar:

- Cadastro e autenticação de usuários.
- Inserção de receitas, despesas e metas.
- Consulta dos registros cadastrados.
- Atualização dos dados.
- Exclusão dos registros.
- Validação dos campos obrigatórios.
- Persistência das informações no PostgreSQL.
- Isolamento dos registros entre usuários.

As operações podem ser verificadas utilizando Postman ou outra ferramenta de requisições HTTP, além da própria interface web.

## 👥 Equipe

**Desenvolvimento:** equipe NIVIC.

**Instituição:** ETEC.

**Curso:** Técnico em Desenvolvimento de Sistemas.

**Disciplinas:** Programação Web II e Banco de Dados II.

## 📄 Licença

Projeto desenvolvido para fins educacionais, como parte das atividades do curso Técnico em Desenvolvimento de Sistemas.