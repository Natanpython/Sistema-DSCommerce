import { readFileSync } from 'node:fs';
import { pathToFileURL } from 'node:url';

// Project policy based on Conventional Commits; only the subject is checked.
export function validateSubject(subject) {
  if (typeof subject !== 'string' || /[\r\n]/u.test(subject)) return false;
  return subject.length <= 100 &&
    /^(feat|fix|docs|style|refactor|perf|test|build|ci|chore|revert)(\([a-z0-9]+(?:[./-][a-z0-9]+)*\))?!?: \S(?:.*\S)?$/u.test(subject);
}

export function main(args) {
  let subject;
  if (args.length === 2 && args[0] === '--file') {
    subject = readFileSync(args[1], 'utf8').split(/\r?\n/u)[0];
  } else if (args.length === 2 && args[0] === '--event') {
    const event = JSON.parse(readFileSync(args[1], 'utf8'));
    subject = event.pull_request?.title;
  } else if (args.length === 1) {
    [subject] = args;
  }
  if (!validateSubject(subject)) {
    console.error('Invalid subject. Use type(scope): description, up to 100 characters.');
    console.error('Types: feat, fix, docs, style, refactor, perf, test, build, ci, chore, revert.');
    return 1;
  }
  console.log('Conventional Commit subject accepted.');
  return 0;
}

if (process.argv[1] && import.meta.url === pathToFileURL(process.argv[1]).href) {
  try {
    process.exitCode = main(process.argv.slice(2));
  } catch (error) {
    console.error(`Could not validate subject: ${error.message}`);
    process.exitCode = 1;
  }
}
