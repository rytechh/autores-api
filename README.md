# Autores e obras

API REST em Java 21 e Spring Boot 4.2.1. A camada `controller` recebe HTTP e valida as entradas, `business` coordena regras e transações e `infrastructure` contém entidades, repositórios JPA e configuração de segurança.

## Execução local

No IntelliJ, configure o SDK 21, recarregue o Maven e execute `AutoresApiApplication`. O Maven gera as implementações dos conversores MapStruct durante a compilação. Se a IDE não as encontrar, habilite o processamento de anotações.

No PowerShell, execute `.\mvnw.cmd spring-boot:run`. No Linux ou macOS, use `sh mvnw spring-boot:run`.

O H2 em memória começa vazio. Cada reinício remove usuários, autores e obras e invalida os tokens. Use HTTPS fora do ambiente local.

## Cadastro e login

Envie `POST /api/auth/register` com nome, e-mail único e senha de 8 a 128 caracteres. O cadastro retorna 201 com `id`, `name` e `email`. E-mails são normalizados para minúsculas. Duplicatas retornam 409. A aplicação armazena um hash PBKDF2 da senha.

```json
{"name":"Ana","email":"ana@example.org","password":"exemplo-local-123"}
```

Para entrar, envie `email` e `password` para `POST /api/auth/login`. O login por usuário fixo foi removido. Todos os usuários autenticados podem consultar e modificar o mesmo catálogo.

## Exemplo no PowerShell

Com a aplicação em execução, abra outro terminal. Se a conta já existir, pule a chamada de cadastro.

```powershell
$api = 'http://localhost:8080/api'
$credential = Get-Credential -UserName 'ana@example.org' -Message 'Informe uma senha de 8 a 128 caracteres'
$data = @{email=$credential.UserName; password=$credential.GetNetworkCredential().Password}
$login = $data | ConvertTo-Json
$data.name = 'Ana'
Invoke-RestMethod "$api/auth/register" -Method Post -ContentType application/json -Body ($data | ConvertTo-Json)
$token = Invoke-RestMethod "$api/auth/login" -Method Post -ContentType application/json -Body $login
$headers = @{Authorization="Bearer $($token.accessToken)"}
$author = '{"name":"Ana","country":"Chile","birthDate":"1985-07-03"}'
$a = Invoke-RestMethod "$api/authors" -Method Post -Headers $headers -ContentType application/json -Body $author
$work = @{details=@{name='Lua'; exhibitionDate='2025-03-01'}; authorIds=@($a.id)} | ConvertTo-Json
Invoke-RestMethod "$api/works" -Method Post -Headers $headers -ContentType application/json -Body $work
Invoke-RestMethod "$api/works" -Headers $headers
```

## Contrato HTTP

`POST /api/auth/login` retorna `accessToken` válido por uma hora. Envie `Authorization: Bearer <token>` nas rotas do catálogo.

| Operação | Autores | Obras | Sucesso |
| --- | --- | --- | --- |
| Criar | POST /api/authors | POST /api/works | 201 |
| Listar | GET /api/authors | GET /api/works | 200 |
| Consultar | GET /api/authors/{id} | GET /api/works/{id} | 200 |
| Substituir | PUT /api/authors/{id} | PUT /api/works/{id} | 200 |
| Excluir | DELETE /api/authors/{id} | DELETE /api/works/{id} | 204 |

POST e PUT recebem o mesmo formato. As respostas de consulta e gravação contêm `id` e `details`. Obras também retornam `authorIds`.

### Autor

```json
{
  "name": "Ana",
  "sex": "F",
  "email": "ana@example.org",
  "birthDate": "1985-07-03",
  "country": "Brasil",
  "cpf": "529.982.247-25"
}
```

Nome e país são obrigatórios. Brasil, Brazil, BR e BRA exigem CPF, independentemente de maiúsculas. O CPF deve ser válido e único, com ou sem máscara. O e-mail é opcional, validado e único após conversão para minúsculas. A data de nascimento deve ser anterior a hoje.

### Obra

```json
{
  "details": {
    "name": "Lua",
    "description": "Fotografias",
    "publicationDate": "2024-01-01",
    "exhibitionDate": null
  },
  "authorIds": [1, 2]
}
```

Informe nome, uma ou ambas as datas e pelo menos um autor existente. A descrição aceita até 240 caracteres. PUT substitui a lista de vínculos. Excluir uma obra preserva seus autores.

Erros comuns incluem 400 para dados inválidos, 401 para credenciais ou token inválidos, 404 para IDs inexistentes e 409 para duplicidade ou exclusão de autor vinculado. Para remover o autor, primeiro atualize ou exclua as obras relacionadas.

## Testes

Execute `.\mvnw.cmd test` ou `sh mvnw test`. Os testes unitários usam JUnit 5 e Mockito. O teste de integração inicia um servidor em porta aleatória com senha de teste e exercita as rotas contra H2.
