# SIGA API

API REST em Java (Spring Boot) com autenticação JWT, níveis de acesso **admin** e **user**, e banco SQLite local.

## Requisitos

- Java 17+
- Maven 3.9+

## Executar

```bash
mvn spring-boot:run
```

A API sobe em `http://localhost:8080`.

## Banco de dados

- SQLite salvo em `./data/siga.db` (servidor local)
- Backups locais em `./data/backups/`
- Caminho configurável via `siga.database.path`

## Autenticação

### Níveis de acesso

| Nível | Spring Security | Perfis vinculados        |
|-------|-----------------|--------------------------|
| ADMIN | `ROLE_ADMIN`    | ADMINISTRADOR            |
| USER  | `ROLE_USER`     | ATENDENTE, PROFISSIONAL  |

Os perfis **Administrador**, **Atendente** e **Profissional** já estão modelados no enum `PerfilUsuario` e na tabela `usuarios`, prontos para evolução futura.

### Usuário padrão (primeira execução)

| Campo    | Valor              |
|----------|--------------------|
| E-mail   | admin@siga.local   |
| Senha    | admin123           |
| Perfil   | ADMINISTRADOR      |

Altere via variáveis de ambiente: `SIGA_ADMIN_EMAIL`, `SIGA_ADMIN_PASSWORD`, `SIGA_JWT_SECRET`.

## Endpoints

### Públicos

| Método | Rota            | Descrição        |
|--------|-----------------|------------------|
| GET    | /api/health     | Status da API    |
| POST   | /api/auth/login | Login (retorna JWT) |

### Autenticados

| Método | Rota      | Acesso | Descrição              |
|--------|-----------|--------|------------------------|
| GET    | /api/me   | Qualquer usuário | Dados do usuário logado |

### Apenas ADMIN

| Método | Rota                          | Descrição                    |
|--------|-------------------------------|------------------------------|
| POST   | /api/usuarios                 | Criar usuário                |
| GET    | /api/usuarios                 | Listar usuários              |
| GET    | /api/usuarios/{id}            | Buscar usuário               |
| PATCH  | /api/usuarios/{id}/perfil      | Alterar perfil               |
| DELETE | /api/usuarios/{id}            | Desativar usuário            |
| POST   | /api/backup                   | Criar backup local do SQLite |
| GET    | /api/backup                   | Listar backups locais        |
| POST   | /api/backup/restaurar/{arquivo} | Restaurar backup           |

## Exemplos

### Login

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d "{\"email\":\"admin@siga.local\",\"senha\":\"admin123\"}"
```

### Criar atendente (admin)

```bash
curl -X POST http://localhost:8080/api/usuarios \
  -H "Authorization: Bearer SEU_TOKEN" \
  -H "Content-Type: application/json" \
  -d "{\"nome\":\"Maria\",\"email\":\"maria@siga.local\",\"senha\":\"senha123\",\"perfil\":\"ATENDENTE\"}"
```

### Backup local

```bash
curl -X POST http://localhost:8080/api/backup \
  -H "Authorization: Bearer SEU_TOKEN"
```

## Backup em nuvem

A estrutura de backup local está pronta. Para nuvem, integre o `BackupService` com S3, Google Drive ou outro provedor após o backup local ser gerado.

## Build

```bash
mvn clean package
java -jar target/siga-api-0.0.1-SNAPSHOT.jar
```
