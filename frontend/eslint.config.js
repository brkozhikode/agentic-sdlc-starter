import js from '@eslint/js';
import boundaries from 'eslint-plugin-boundaries';
import jsxA11y from 'eslint-plugin-jsx-a11y';
import reactHooks from 'eslint-plugin-react-hooks';
import globals from 'globals';
import tseslint from 'typescript-eslint';

// Rule IDs match docs/standards.md. Changing this file needs an architect's approval.
export default tseslint.config(
  { ignores: ['dist', 'coverage', 'reports', '.stryker-tmp'] },
  js.configs.recommended,
  {
    files: ['src/**/*.{ts,tsx}'],
    extends: [...tseslint.configs.strictTypeChecked, jsxA11y.flatConfigs.strict],
    languageOptions: {
      globals: globals.browser,
      parserOptions: { projectService: true, tsconfigRootDir: import.meta.dirname },
    },
    plugins: { 'react-hooks': reactHooks, boundaries },
    settings: {
      'import/resolver': { typescript: true },
      'boundaries/include': ['src/**/*'],
      'boundaries/elements': [
        { type: 'app', pattern: 'src/app' },
        { type: 'feature', pattern: 'src/features/*', capture: ['name'] },
        { type: 'shared', pattern: 'src/shared' },
      ],
    },
    rules: {
      ...reactHooks.configs.recommended.rules,
      // UI-01: app -> features -> shared. Features never import each other.
      'boundaries/dependencies': [
        'error',
        {
          default: 'disallow',
          policies: [
            {
              from: { element: { type: 'app' } },
              allow: { to: { element: { type: ['app', 'feature', 'shared'] } } },
            },
            {
              from: { element: { type: 'feature' } },
              allow: { to: { element: { type: 'shared' } } },
            },
            {
              from: { element: { type: 'shared' } },
              allow: { to: { element: { type: 'shared' } } },
            },
          ],
        },
      ],
      // UI-02: import a feature through its index.ts only.
      'no-restricted-imports': [
        'error',
        {
          patterns: [
            {
              regex: 'features/[^/]+/.+',
              message: 'UI-02: import the feature through its index.ts.',
            },
          ],
        },
      ],
      // UI-03: one HTTP client, so that errors and headers are handled in one place.
      'no-restricted-globals': [
        'error',
        { name: 'fetch', message: 'UI-03: use request() from shared/api/client.' },
      ],
      'no-console': 'error',
    },
  },
  { files: ['src/shared/api/client.ts'], rules: { 'no-restricted-globals': 'off' } },
);
