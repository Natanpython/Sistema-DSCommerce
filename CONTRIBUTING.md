# Contribuindo

## Commits e títulos de PR

Usamos [Conventional Commits](https://www.conventionalcommits.org/pt-br/v1.0.0/):

```text
tipo(escopo): descrição
```

Escopo opcional, em minúsculas (ex.: `products`, `auth`, `deps`). O título deve ter
até 100 caracteres, descrição não vazia e nenhum espaço extra nas extremidades.
A descrição pode estar em português. Essas restrições são a política deste projeto.

| Tipo | Uso |
| --- | --- |
| feat | Nova funcionalidade |
| fix | Correção de defeito |
| docs | Documentação |
| style | Formatação sem alteração de comportamento |
| refactor | Reestruturação sem nova funcionalidade ou correção |
| perf | Desempenho |
| test | Testes |
| build | Dependências e build |
| ci | Integração contínua |
| chore | Manutenção |
| revert | Reversão |

```text
feat(products): adicionar busca por categoria
fix(auth): corrigir validação de credenciais
ci: adicionar validação de PRs
feat(api)!: alterar formato da resposta de pedidos
```

Use `!` para mudanças incompatíveis e explique a migração no corpo com
`BREAKING CHANGE: ...`. O validador verifica somente o título, não a semântica
da alteração nem os rodapés. Faça commits pequenos com uma intenção clara.

## Verificação local

Requisitos: Java 21 e Node.js 24. O Node executa o validador sem npm ou dependências.

```powershell
node --test scripts/validate-commit.test.mjs
node scripts/validate-commit.mjs "fix(products): corrigir paginação"
.\mvnw.cmd -B -ntp verify
```

Em Linux/macOS, use `bash ./mvnw -B -ntp verify`. Para validar uma mensagem salva,
use `node scripts/validate-commit.mjs --file caminho/COMMIT_EDITMSG`.
Mensagem inválida retorna código 1; válida retorna 0.

## PRs e proteção da branch

A CI testa o validador, verifica o título da PR e executa Maven `verify` em um job
independente. Editar o título dispara nova validação. O histórico antigo e os
commits intermediários não são bloqueados: o fluxo previsto é **Squash and merge**,
usando o título validado da PR como título do commit final.

O administrador deve configurar no GitHub (não é feito pelo arquivo de workflow):

1. Em Settings > General > Pull Requests, habilitar squash merge e escolher o
   título da PR como mensagem padrão. Desabilitar os outros métodos se quiser
   garantir esse fluxo. Conferir o título final ao concluir o merge.
2. Criar uma regra para a branch principal exigindo PR e os checks `Commit policy`
   e `Build and tests`, depois que aparecerem na primeira execução da CI.
3. Exigir branch atualizada antes do merge e restringir bypass/push direto conforme
   a política da equipe.

Referência: [mensagens de squash merge no GitHub](https://docs.github.com/en/pull-requests/reference/pull-request-merges).

Uma mensagem correta não garante código correto. Testes de comportamento devem
acompanhar as mudanças. Atualmente a suíte Java contém um teste de inicialização
do contexto; isso não cobre todas as regras de negócio. O POM usa Spring Boot
`4.1.1-SNAPSHOT`, portanto o build também depende da disponibilidade de artefatos
mutáveis no repositório de snapshots. Fixar uma versão estável compatível deve ser
tratado e validado em uma alteração de dependências própria.
