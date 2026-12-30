# Autores e obras

API REST em Java 21 e Spring Boot 4.2.1. A camada `controller` recebe HTTP e valida as entradas, `business` coordena regras e transações e `infrastructure` contém entidades, repositórios JPA e configuração de segurança.

## Execução local

No IntelliJ, configure o SDK 21 e defina a variável de ambiente `API_PASSWORD` na configuração de execução de `AutoresApiApplication`. Use uma senha privada de até 72 caracteres. Evite salvar a senha em arquivos versionados.

No PowerShell, com a variável definida, execute `.\mvnw.cmd spring-boot:run`. No Linux ou macOS, use `sh mvnw spring-boot:run`.

O H2 em memória começa vazio. Cada reinício remove os dados e invalida os tokens porque a aplicação gera uma nova chave de assinatura. Há uma única conta administrativa para o desafio. Para uso fora do ambiente local, configure HTTPS.

## Exemplo no PowerShell

Em outro terminal com a mesma variável definida, execute os comandos abaixo com a base vazia.

```powershell
$api = 'http://localhost:8080/api'
$login = @{username='admin'; password=$env:API_PASSWORD} | ConvertTo-Json
$token = Invoke-RestMethod "$api/auth/login" -Method Post -ContentType application/json -Body $login
$headers = @{Authorization="Bearer $($token.accessToken)"}
$author = '{"name":"Ana","country":"Chile","birthDate":"1985-07-03"}'
$a = Invoke-RestMethod "$api/authors" -Method Post -Headers $headers -ContentType application/json -Body $author
$work = @{details=@{name='Lua'; exhibitionDate='2025-03-01'}; authorIds=@($a.id)} | ConvertTo-Json
Invoke-RestMethod "$api/works" -Method Post -Headers $headers -ContentType application/json -Body $work
Invoke-RestMethod "$api/works" -Headers $headers
```

## Contrato HTTP

`POST /api/auth/login` retorna `accessToken` válido por uma hora. Envie `Authorization: Bearer <token>` nas demais rotas.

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
