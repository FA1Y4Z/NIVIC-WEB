# NIVIC — Sistema de Gerenciamento Financeiro Pessoal

Aplicação web para organização de receitas, despesas e metas financeiras, desenvolvida como Projeto Final Interdisciplinar do curso Técnico em Desenvolvimento de Sistemas.

## Arquitetura e tecnologias

O sistema possui três partes:

- **Front-end:** HTML5, CSS3 e JavaScript.
- **Back-end:** Java 17, Spring Boot e API REST.
- **Banco de dados:** PostgreSQL, acessado por JDBC/JdbcTemplate.

Também são utilizados Maven para dependências e JWT para autenticação.

## Funcionalidades

- Cadastro e autenticação de usuários.
- Consulta do perfil e gerenciamento da foto.
- Cadastro, consulta, edição e exclusão de receitas.
- Cadastro, consulta, edição e exclusão de despesas.
- Cadastro, consulta, edição e exclusão de metas financeiras.
- Dashboard com resumo financeiro.

## Modelo de dados

O banco PostgreSQL possui quatro tabelas principais:

| Tabela | Campos principais |
|---|---|
| `usuarios` | id, nome, email, senha, foto_perfil |
| `receitas` | id, descricao, valor, tipo, data, usuario_id |
| `despesas` | id, descricao, valor, categoria, data, usuario_id |
| `metas` | id, nome, valor_objetivo, valor_atual, data_limite, usuario_id |

Relacionamentos (1:N):

- `usuarios.id` → `receitas.usuario_id`
- `usuarios.id` → `despesas.usuario_id`
- `usuarios.id` → `metas.usuario_id`

O script de criação está em `backend/banco.sql`. A migração de foto de perfil está em `backend/migrations/001_foto_perfil_postgresql.sql`.

## Estrutura do repositório

```text
NIVIC-WEB/
├── backend/
│   ├── src/main/java/com/nivic/
│   │   ├── controller/
│   │   ├── dto/
│   │   ├── security/
│   │   └── service/
│   ├── src/main/resources/
│   ├── migrations/
│   ├── banco.sql
│   ├── pom.xml
│   └── Dockerfile
├── frontend/
│   ├── index.html
│   ├── styles.css
│   ├── script.js
│   ├── privacidade.html
│   └── termos.html
└── README.md
```

## Configuração local

Requisitos: Java JDK 17, Maven, PostgreSQL, Git e navegador atualizado.

1. Clone o repositório:
   ```bash
   git clone https://github.com/FA1Y4Z/NIVIC-WEB.git
   cd NIVIC-WEB
   ```
2. Crie o banco PostgreSQL `nivic` e execute:
   ```bash
   psql -U postgres -d nivic -f backend/banco.sql
   ```
3. Configure as variáveis de ambiente. Exemplo para Linux/macOS:
   ```bash
   export DB_URL="jdbc:postgresql://localhost:5432/nivic"
   export DB_USERNAME="postgres"
   export DB_PASSWORD="SUA_SENHA"
   export JWT_SECRET="UMA_CHAVE_SECRETA_COM_PELO_MENOS_32_CARACTERES"
   ```
   O valor real de `JWT_SECRET` deve ser privado e não deve ser enviado ao Git.
4. Inicie o back-end:
   ```bash
   cd backend
   mvn clean package
   java -jar target/nivic-1.0.0.jar
   ```
5. Sirva a pasta `frontend` por um servidor HTTP local. A API local utiliza a porta 8080, salvo configuração diferente.

A configuração de exemplo em `src/main/resources/application.properties.example` usa o mesmo PostgreSQL do script SQL. A aplicação lê `DB_URL`, `DB_USERNAME` e `DB_PASSWORD`; a autenticação também exige `JWT_SECRET`.

## Endpoints da API

Os endpoints abaixo foram conferidos nos controllers do projeto. Exceto cadastro e login, as rotas da API passam pelo filtro JWT e exigem o cabeçalho `Authorization: Bearer <token>`.

| Método | Endpoint | Descrição |
|---|---|---|
| POST | `/api/auth/login` | Autenticar e obter token |
| GET | `/api/auth/me` | Consultar dados da autenticação atual |
| POST | `/api/usuarios` | Cadastrar usuário |
| GET | `/api/usuarios/me` | Consultar perfil do usuário |
| POST | `/api/usuarios/me/avatar` | Atualizar foto de perfil |
| DELETE | `/api/usuarios/me/avatar` | Remover foto de perfil |
| GET | `/api/receitas` | Listar receitas do usuário |
| GET | `/api/receitas/{id}` | Consultar uma receita |
| POST | `/api/receitas` | Cadastrar receita |
| PUT | `/api/receitas/{id}` | Atualizar receita |
| DELETE | `/api/receitas/{id}` | Excluir receita |
| GET | `/api/despesas` | Listar despesas do usuário |
| GET | `/api/despesas/{id}` | Consultar uma despesa |
| POST | `/api/despesas` | Cadastrar despesa |
| PUT | `/api/despesas/{id}` | Atualizar despesa |
| DELETE | `/api/despesas/{id}` | Excluir despesa |
| GET | `/api/metas` | Listar metas do usuário |
| GET | `/api/metas/{id}` | Consultar uma meta |
| POST | `/api/metas` | Cadastrar meta |
| PUT | `/api/metas/{id}` | Atualizar meta |
| DELETE | `/api/metas/{id}` | Excluir meta |
| GET | `/api` | Verificar resposta básica da API |
| GET | `/api/database` | Verificar conexão e listar tabelas PostgreSQL |

## Segurança e validações observadas no código

- Senhas são armazenadas usando BCrypt.
- O token JWT tem validade configurada de uma hora.
- Receitas, despesas e metas são consultadas e alteradas considerando o identificador do usuário autenticado.
- DTOs validam campos obrigatórios, tamanhos e valores monetários.
- O endpoint de foto valida formato e tamanho da imagem.

## Testes

O repositório contém dependência de testes do Spring Boot, mas a presença da dependência não comprova a execução de testes. Os testes de CRUD, autenticação, validação, persistência e isolamento entre usuários ainda precisam ser executados e registrados com evidências (requisições e respostas, além de consultas ao banco). **Não declarar os testes como aprovados antes de executá-los.**

## Hospedagem

- Front-end: https://nivic.onrender.com/
- Back-end: https://nivic-web.onrender.com/
- Repositório: https://github.com/FA1Y4Z/NIVIC-WEB

A disponibilidade dos serviços hospedados pode variar.

## Equipe e finalidade

Projeto educacional do curso Técnico em Desenvolvimento de Sistemas — ETEC. Desenvolvido para fins acadêmicos.
