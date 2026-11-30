// No `import { defineConfig } from "allure"`: the workflow runs the CLI through npx, so that package is not installed here.
export default {
  name: "UI tests",
  // Outside the report folder: Allure warns when the output folder is not empty. The workflow copies the file in afterwards.
  historyPath: "./allure-history/history.jsonl",
  // One entry per nightly run, about 110 KB each.
  historyLimit: 30,
  // The default plugin (awesome) always embeds a Google Analytics tag; allure2 skips it when ALLURE_NO_ANALYTICS=true.
  plugins: { allure2: { options: { reportName: "UI tests" } } },
};
