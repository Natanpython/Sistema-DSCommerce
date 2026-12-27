## O que mudou e por quê

<!-- Título: tipo(escopo): descrição. Exemplo: fix(products): corrigir paginação -->

## Validação

- [ ] `node --test scripts/validate-commit.test.mjs`
- [ ] `node scripts/validate-commit.mjs "tipo: descrição"` com o título desta PR
- [ ] `./mvnw -B -ntp verify` (Windows: `.\mvnw.cmd -B -ntp verify`)
- [ ] Frontend: `npm ci`, `npm run build` e `npm run test:e2e` em `front end/` (Chrome instalado)
- [ ] Testes relevantes para o comportamento alterado

## Mudanças incompatíveis

<!-- Se houver, explique o impacto e a migração necessária. -->
