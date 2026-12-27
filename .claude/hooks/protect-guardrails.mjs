// Stops the agent from editing the checks that judge its own work.
// This is quick local feedback. CODEOWNERS and the ruleset are the real control.
import { existsSync } from 'node:fs';

const PROTECTED = [
  /(^|\/)\.github\//,
  /(^|\/)\.claude\/(settings\.json|hooks\/|agents\/)/,
  /(^|\/)(AGENTS|CLAUDE)\.md$/,
  /(^|\/)docs\/standards\.md$/,
  /(^|\/)ArchitectureTest\.java$/,
  /(^|\/)frontend\/(eslint|stryker)\.config\.(js|json)$/,
  /(^|\/)scripts\/check-migrations\.sh$/,
];
const MIGRATION = /(^|\/)db\/migration\/.+\.sql$/;

let input = '';
for await (const chunk of process.stdin) input += chunk;

let file;
try {
  file = JSON.parse(input).tool_input?.file_path;
} catch {
  block('The hook could not read its input.');
}
if (typeof file === 'string') {
  const path = file.replaceAll('\\', '/');
  if (PROTECTED.some((pattern) => pattern.test(path))) {
    block(`${path} is a guardrail. Explain the change you need and let a human make it.`);
  }
  if (MIGRATION.test(path) && existsSync(file)) {
    block(`${path} already exists. Add a new migration. If this one is not on main yet, ask the user.`);
  }
}

function block(message) {
  console.error(message);
  process.exit(2); // Exit code 2 blocks the tool call and shows the message to the agent.
}
