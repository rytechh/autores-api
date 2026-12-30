# Contexto do projeto `usuario`

Este documento registra o que foi aproveitado do projeto `usuario` na API de autores. Consulte-o antes de criar pacotes, alterar a autenticação ou mudar a forma de atualizar entidades. O [README](../README.md) descreve o contrato HTTP do catálogo.

## Onde procurar

O projeto de referência usa o pacote base `com.rytech.usuario`. Neste repositório, o pacote base é [com.rytechh.autoresapi](../src/main/java/com/rytechh/autoresapi). Os nomes abaixo são relativos a essas raízes.

| Pacote | Exemplo em `usuario` | Responsabilidade em `autores-api` |
| --- | --- | --- |
| `controller` | `UsuarioController`, `GlobalExceptionHandler` | Receber DTOs, acionar a validação e definir a resposta HTTP. Centralizar o tratamento das exceções. |
| `business` | `UsuarioService` | Coordenar regras, consultas, conversões e transações. |
| `business.dto.in` | `UsuarioDTORequest` | Representar e validar entradas como `RegisterRequest` e `AuthorRequest`. |
| `business.dto.out` | `UsuarioDTOResponse` | Definir os campos públicos da resposta. Senha e hash ficam fora dos DTOs de saída. |
| `business.converter` | `UsuarioConverter` | Converter entre DTOs e entidades. A busca de dados relacionados cabe ao serviço. |
| `infrastructure.entity` | `Usuario`, `Endereco`, `Telefone` | Manter o mapeamento JPA de `UserAccount`, `Author` e `Work`. |
| `infrastructure.repository` | `UsuarioRepository` | Declarar os repositórios Spring Data e suas consultas. |
| `infrastructure.exceptions` | `ConflictException`, `ResourceNotFoundException`, `UnauthorizedException` | Representar conflitos, recursos ausentes e falhas de autenticação. |
| `infrastructure.security` | `SecurityConfig`, `UserDetailsServiceImpl`, `JwtUtil`, `JwtRequestFilter` | Separar autorização de rotas, busca da conta, emissão e validação de tokens. |

Mantenha `entity` e `repository` no singular, em diretórios separados. A referência também tem `infrastructure.clients` para o ViaCEP e `infrastructure.exceptions.dto` para `ErrorResponseDTO`. O catálogo usa `ProblemDetail` e não consulta CEP. Endereços e telefones pertencem ao domínio de `usuario`.

## Cadastro e autenticação

Em `usuario`, o cadastro passa por `UsuarioService.salvaUsuario`. O serviço verifica o e-mail, aplica o `PasswordEncoder`, converte o DTO, salva e devolve um DTO de saída. O login usa `AuthenticationManager` e devolve uma string com o prefixo `Bearer`. O `JwtRequestFilter` processa o token nas chamadas protegidas.

Em `autores-api`, acompanhe o fluxo a partir de [AuthController](../src/main/java/com/rytechh/autoresapi/controller/AuthController.java).

1. `RegisterRequest` normaliza o e-mail. `UserService.register` gera o hash PBKDF2 e persiste `UserAccount`. A restrição de unicidade no banco impede duas contas com o mesmo e-mail. `UserConverter` monta a resposta.
2. `UserService.login` chama o `AuthenticationManager`. `UserDetailsServiceImpl` busca a conta pelo e-mail. Após a autenticação, `JwtUtil` emite o JWT. A resposta contém o token em `accessToken`. O cliente acrescenta `Bearer` uma única vez.
3. `SecurityConfig` libera os POSTs de cadastro e login e configura o Resource Server sem sessão. `JwtConfig` fornece chave, encoder e decoder. O filtro Bearer do Spring valida o token com o decoder, e `JwtUserConverter` carrega a conta e suas permissões. Um segundo filtro repetiria esse processamento.

## Atualizações e vínculos

Em `usuario`, `UsuarioConverter.updateUsuario` usa um builder, preserva o ID e mantém os valores anteriores quando recebe campos nulos. Também conserva as listas de endereços e telefones.

O catálogo usa MapStruct com `@MappingTarget`. O PUT recebe a representação completa. Campos opcionais omitidos podem ser apagados. Essa diferença importa ao adaptar o código de referência.

Para acompanhar uma alteração de autoria, leia [WorkService](../src/main/java/com/rytechh/autoresapi/business/WorkService.java) e [WorkConverter](../src/main/java/com/rytechh/autoresapi/business/converter/WorkConverter.java).

1. O serviço localiza a obra pelo ID e busca os autores com `findAllById`.
2. Se faltar algum autor, lança `ResourceNotFoundException` antes de modificar a obra.
3. O conversor aplica os detalhes e substitui os vínculos na entidade carregada. O serviço salva e converte o resultado em `WorkResponse`.
4. Na exclusão de um autor, `AuthorService` consulta `existsByAuthors_Id`. Um vínculo ativo gera `ConflictException`. A exclusão de uma obra preserva seus autores.

## Convenções de manutenção

- Escreva código e commits em inglês e documentação em português. Declare tipos explícitos, inclusive nos testes.
- Mantenha os serviços sem estado por requisição. Entidades e respostas de cada chamada ficam em variáveis locais.
- Edite as interfaces dos conversores em `business.converter`. O Maven recria as implementações em `target/generated-sources/annotations`.
- Execute `.\mvnw.cmd clean test` no PowerShell ou `sh mvnw clean test` em Linux ou macOS. Confira os testes dos serviços e o fluxo HTTP em `AutoresApiApplicationTests`.
- Crie a branch de trabalho a partir de `develop`, use Conventional Commits e integre as mudanças validadas em `develop`. A publicação na `main` fica para a entrega final.
- Atualize este arquivo quando uma decisão de arquitetura mudar e ajuste o README quando a mudança afetar quem consome a API.
