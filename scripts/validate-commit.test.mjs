import { test } from 'node:test';
import assert from 'node:assert/strict';
import { mkdtempSync, writeFileSync, rmSync } from 'node:fs';
import { tmpdir } from 'node:os';
import { join } from 'node:path';
import { spawnSync } from 'node:child_process';
import { validateSubject } from './validate-commit.mjs';

test('accepts project types, optional scopes, breaking changes and Portuguese', () => {
  for (const type of ['feat', 'fix', 'docs', 'style', 'refactor', 'perf', 'test', 'build', 'ci', 'chore', 'revert']) {
    for (const suffix of ['', '(api)', '!', '(api)!']) {
      assert.equal(validateSubject(`${type}${suffix}: corrigir validação`), true);
    }
  }
  assert.equal(validateSubject(`fix: ${'a'.repeat(95)}`), true);
});

test('rejects malformed subjects and enforces length', () => {
  for (const subject of [undefined, '', 'update code', 'Feat: change', 'other: change',
    'fix:no space', 'fix:  extra space', 'fix: ', 'fix(): change', 'fix(API): change',
    'fix: trailing ', 'fix: first\nsecond', 'fix: first\rsecond', `fix: ${'a'.repeat(96)}`]) {
    assert.equal(validateSubject(subject), false, String(subject));
  }
});

test('CLI validates real event files and commit bodies, failing closed', () => {
  const directory = mkdtempSync(join(tmpdir(), 'dscommerce-commit-'));
  const file = join(directory, 'input.json');
  const run = (...args) => spawnSync(process.execPath, ['scripts/validate-commit.mjs', ...args], { encoding: 'utf8' });
  try {
    writeFileSync(file, JSON.stringify({ pull_request: { title: 'ci: validar PR' } }));
    assert.equal(run('--event', file).status, 0);
    writeFileSync(file, JSON.stringify({ pull_request: { title: 'invalid $(echo injected)' } }));
    assert.equal(run('--event', file).status, 1);
    writeFileSync(file, '{}');
    assert.equal(run('--event', file).status, 1);
    writeFileSync(file, '{broken');
    assert.equal(run('--event', file).status, 1);
    writeFileSync(file, 'feat(api)!: alterar contrato\r\n\r\nBREAKING CHANGE: novo formato\r\n');
    assert.equal(run('--file', file).status, 0);
    assert.equal(run('--file', join(directory, 'missing')).status, 1);
    assert.equal(run().status, 1);
    assert.equal(run('fix: corrigir pedido').status, 0);
    assert.equal(run('mensagem incorreta').status, 1);
  } finally {
    rmSync(directory, { recursive: true, force: true });
  }
});
