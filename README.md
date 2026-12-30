# Autores e obras

API REST para manter um catálogo de obras e seus autores. Uma obra pode ter vários autores, e cada autor pode participar de várias obras. Uma fotografia em exposição, por exemplo, pode entrar no catálogo mesmo sem data de publicação.

O usuário é quem acessa o sistema. O autor é quem assina uma obra. Criar uma conta dá acesso ao catálogo compartilhado e não cria um autor.

## Como executar

Com o JDK 21 instalado, abra o projeto no IntelliJ, recarregue o Maven e execute `AutoresApiApplication`. Pelo terminal, use o Maven Wrapper na raiz do projeto.

| Ambiente | Iniciar a API | Rodar os testes |
| --- | --- | --- |
| Windows (PowerShell) | `.\mvnw.cmd spring-boot:run` | `.\mvnw.cmd test` |
| Linux ou macOS | `sh mvnw spring-boot:run` | `sh mvnw test` |

A API atende em `http://localhost:8080`. O Spring Boot 4 usa Spring Data JPA e um banco H2 em memória. **Ao reiniciar a aplicação, o catálogo e as contas são apagados e os tokens deixam de valer.**

## Da primeira conta à primeira obra

Os exemplos usam caminhos relativos a `http://localhost:8080`. Envie os corpos com `Content-Type: application/json`.

### 1. Crie uma conta e faça login

Envie `POST /api/auth/register` com nome, e-mail único e senha de 8 a 128 caracteres.

```json
{
  "name": "Clara",
  "email": "clara@example.org",
  "password": "exemplo-local-123"
}
```

O cadastro retorna `201` com o ID, o nome e o e-mail. Para obter o token, envie `POST /api/auth/login`.

```json
{
  "email": "clara@example.org",
  "password": "exemplo-local-123"
}
```

Copie o valor de `accessToken` da resposta e use o cabeçalho abaixo em todas as chamadas de autores e obras. O token vale por uma hora. Quando expirar, faça login novamente.

```http
Authorization: Bearer <accessToken>
```

### 2. Cadastre os autores

Faça duas chamadas a `POST /api/authors`, uma para cada pessoa.

```json
{
  "name": "Ana Costa",
  "sex": "F",
  "email": "ana@example.org",
  "birthDate": "1985-07-03",
  "country": "Brasil",
  "cpf": "529.982.247-25"
}
```

```json
{
  "name": "Tomás Ríos",
  "country": "Chile"
}
```

Guarde o `id` de cada resposta. Os exemplos usam `1` para Ana e `2` para Tomás. Substitua esses valores pelos IDs que a API devolver.

Nome e país são obrigatórios. Para Brasil, Brazil, BR ou BRA, o CPF também é obrigatório. A API aceita CPF com ou sem máscara e verifica os dígitos. CPF e e-mail, quando informados, devem ser únicos entre os autores. O e-mail passa por validação e é salvo em minúsculas. A data de nascimento precisa ser anterior ao dia atual.

### 3. Registre uma obra em coautoria

Envie `POST /api/works`. Os dados da obra ficam em `details` e os IDs dos autores ficam em `authorIds`.

```json
{
  "details": {
    "name": "Maré baixa",
    "description": "Ensaio fotográfico sobre a Baía de Todos-os-Santos.",
    "exhibitionDate": "2025-03-01"
  },
  "authorIds": [1, 2]
}
```

A obra precisa de nome, ao menos um autor cadastrado e uma data de publicação (`publicationDate`) ou exposição (`exhibitionDate`). É possível informar ambas. A descrição é opcional e aceita até 240 caracteres.

A resposta `201` inclui o ID da obra. Use esse valor em `GET /api/works/{id}` para conferir a ficha e os dois vínculos.

### 4. Corrija a autoria ou exclua um cadastro

Se apenas Ana assina a obra, envie `PUT /api/works/{id}` com o mesmo corpo do cadastro e altere `authorIds` para `[1]`. **O PUT substitui os dados do cadastro.** Reenvie os campos que quiser manter, inclusive a lista completa de autores.

Tentar excluir Tomás enquanto ele ainda estiver vinculado a uma obra retorna `409`. Depois de remover o último vínculo, `DELETE /api/authors/2` retorna `204`. Excluir uma obra também remove seus vínculos e preserva os autores.

## Rotas do catálogo

| Operação | Autores | Obras | Sucesso |
| --- | --- | --- | --- |
| Criar | POST /api/authors | POST /api/works | 201 |
| Listar | GET /api/authors | GET /api/works | 200 |
| Consultar | GET /api/authors/{id} | GET /api/works/{id} | 200 |
| Substituir | PUT /api/authors/{id} | PUT /api/works/{id} | 200 |
| Excluir | DELETE /api/authors/{id} | DELETE /api/works/{id} | 204 |

Para autores, envie os campos diretamente no corpo do POST ou PUT. Na resposta, a API agrupa esses campos em `details`, ao lado de `id`. Para obras, a resposta inclui também `authorIds`.

| Código | O que conferir |
| --- | --- |
| 400 | Campos obrigatórios, datas, e-mail, CPF e tamanho dos textos. |
| 401 | Credenciais de login ou token ausente, inválido ou expirado. |
| 404 | ID do recurso solicitado ou de algum autor informado na obra. |
| 409 | E-mail ou CPF repetido, ou tentativa de excluir um autor vinculado. |

## Desenvolvimento

Os testes unitários usam JUnit 5 e Mockito. O teste de integração sobe a API em uma porta aleatória e percorre o fluxo de autenticação e manutenção do catálogo com H2.

O [contexto do projeto usuario](docs/contexto-usuario.md) registra a organização dos pacotes e as decisões de implementação que orientam a manutenção desta API.
