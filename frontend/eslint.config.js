import js from '@eslint/js';
import globals from 'globals';

/** The recommended rules of ESLint, and limits that match the Java code in backend/config/checkstyle.xml. */
export default [
  js.configs.recommended,
  {
    files: ['src/**/*.js'],
    languageOptions: { globals: globals.browser },
  },
  {
    files: ['test/**/*.js'],
    languageOptions: { globals: globals.node },
  },
  {
    rules: {
      eqeqeq: 'error',
      'no-var': 'error',
      'prefer-const': 'error',
      'no-shadow': 'error',
      'no-console': 'error',
      camelcase: 'error',
      complexity: ['error', 10],
      'max-depth': ['error', 2],
      'max-params': ['error', 4],
    },
  },
];
