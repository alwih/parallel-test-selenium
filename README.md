# Parallel Selenium Testing

[![UI tests](https://github.com/alwih/parallel-test-selenium/actions/workflows/ui-tests.yml/badge.svg)](https://github.com/alwih/parallel-test-selenium/actions/workflows/ui-tests.yml)
[![Lint](https://github.com/alwih/parallel-test-selenium/actions/workflows/lint.yml/badge.svg)](https://github.com/alwih/parallel-test-selenium/actions/workflows/lint.yml)

A UI test project in Java that runs **Cucumber** scenarios in parallel on **TestNG** with Selenium WebDriver, built with **Maven**. The site under test is [SauceDemo](https://www.saucedemo.com), a demo shop made for test automation.

Each scenario runs on its own TestNG thread with its own browser. A Cucumber hook starts the browser through `DriverManager`, which keeps one WebDriver per thread in a `ThreadLocal`, and quits it when the scenario ends, so scenarios never share a browser or depend on each other. Steps talk to the site through page objects that wait for elements explicitly. So far the scenarios cover login (a successful login, rejected logins, logout, and a page that needs a session) the product list (names and prices, sorting, and the product page) the cart (adding and removing products, keeping them across pages and reloads, and an empty cart) and the checkout (completing an order and checking its totals, required customer fields, and cancelling). Two known issues of the `problem_user` demo account are recorded as scenarios that fail on purpose and are left out of the default run. They run in Chrome, Firefox or Edge, with or without a visible window, and one extra suite runs all three browsers at the same time. The browsers can also run on a Selenium Grid in Docker instead of on your machine. GitHub Actions runs the suite on every pull request, and every night in all three browsers, then publishes one Allure report with the history of earlier nights on GitHub Pages. Every run also writes Allure results: the steps of each scenario, and a screenshot and the page URL when one fails. A scenario that fails on a browser error, such as a timeout, runs again once in a fresh browser, and a failed assertion is never run again. Six accessibility scenarios scan the pages with axe-core. They stay out of a default run and out of the pull request check, and run in the nightly run.

## Project Structure

```
parallel-test-selenium/
├── .mvn/wrapper/
│   └── maven-wrapper.properties           # Maven version used by ./mvnw (3.10.0)
├── .gitattributes                         # Line endings: LF everywhere, CRLF only for mvnw.cmd
├── mvnw, mvnw.cmd                         # Maven wrapper scripts (macOS/Linux, Windows)
├── pom.xml                                # Maven build: Selenium 4.52, TestNG 7.12, Cucumber 8.0, Allure 3.1, Java 17, Spotless format check, compiler warnings as errors
├── .github/workflows/
│   ├── ui-tests.yml                       # GitHub Actions: Firefox on every pull request, three browsers every night, then the Allure report on GitHub Pages
│   └── lint.yml                           # GitHub Actions: format check and compiler warnings, no browsers
├── allurerc.mjs                           # Allure 3 settings for the published report: name, history file, the allure2 plugin
├── docker-compose.yml                     # Selenium Grid: a hub with a Chrome and a Firefox node (Edge behind a profile)
├── testng.xml                             # Suite: unit tests, then the Cucumber scenarios (4 at a time), with the retry listener
├── testng-cross-browser.xml               # Suite: the Cucumber scenarios in Chrome, Firefox and Edge at once (2 each)
└── src/test/
    ├── resources/
    │   ├── config.properties              # Default run settings (browser, headless, site, wait timeout, password)
    │   ├── cucumber.properties            # Cucumber defaults (summary and Allure output, no publish banner, tags left out of a default run)
    │   ├── allure.properties              # Where Allure writes its results (target/allure-results)
    │   └── features/
    │       ├── accessibility.feature      # axe-core scans of the login, products, cart and checkout pages (left out of a default run)
    │       ├── login.feature              # Login, rejected logins, logout, session check
    │       ├── performance.feature        # Login time of performance_glitch_user against a limit (left out of a default run)
    │       ├── inventory.feature          # Product list, sorting, product page (standard_user)
    │       ├── cart.feature               # Add and remove products, cart across pages, empty cart and reload
    │       ├── checkout.feature           # Complete an order and check its totals, required customer fields, cancel
    │       └── inventory_problem_user.feature  # Known issues of problem_user (left out of a default run)
    └── java/io/github/alwih/selenium/
        ├── a11y/
        │   ├── AxeScan.java               # Runs axe-core with the WCAG A and AA tags on the current page, returns the failure text
        │   └── AxeScanTest.java           # Unit tests for that text (no browser)
        ├── config/
        │   ├── Config.java                # Reads a setting: -D option, then env var, then config.properties
        │   └── ConfigTest.java            # Unit tests for that order (no browser)
        ├── driver/
        │   ├── DriverFactory.java         # Creates Chrome, Firefox or Edge (headless or not, 1366×768); resolves each browser's driver once
        │   └── DriverManager.java         # One WebDriver per thread (ThreadLocal): start, get, quit
        ├── hooks/
        │   └── BrowserHooks.java          # Opens the browser the suite names before each scenario, logs one line, attaches a screenshot and the URL when it failed, quits it after
        ├── pages/
        │   ├── BasePage.java              # Explicit waits (one element, all elements, clickable), the current URL path, the cart badge, open the cart, reload, read a price
        │   ├── LoginPage.java             # Login form: open, log in, read the error
        │   ├── InventoryPage.java         # Products page: title, product names, prices and images, sort, add or remove a product, open a product, log out
        │   ├── ProductPage.java           # Product page: name, price, add or remove, back to the list
        │   ├── CartPage.java              # Cart page: title, product names and prices, remove, continue shopping, check out
        │   ├── CheckoutInfoPage.java      # Checkout step one: fill in the customer details, continue, cancel, read the error
        │   ├── CheckoutOverviewPage.java  # Checkout step two: products, item total, tax and total, finish, cancel
        │   └── CheckoutCompletePage.java  # Order confirmation: title, thank-you header, back home
        ├── retry/
        │   ├── RetryPolicy.java           # Which failures are worth a second run: a WebDriver error with no assertion in the cause chain
        │   ├── RetryPolicyTest.java       # Unit tests for that rule (no browser)
        │   ├── RetryOnWebDriverError.java # TestNG retry analyzer: one retry per scenario, prints a [retry] line
        │   └── ScenarioRetryListener.java # Attaches the analyzer to the Cucumber scenarios only
        ├── runner/
        │   └── CucumberRunner.java        # TestNG entry point: hands scenarios out to parallel threads
        └── steps/
            ├── AccessibilitySteps.java    # The step that scans the current page
            ├── LoginSteps.java            # Login page steps
            ├── PerformanceSteps.java      # Times a login and compares it with a limit
            ├── InventorySteps.java        # Products page, product list and product page steps
            ├── CartSteps.java             # Cart steps; records what the scenario added to compare with the cart page
            ├── CheckoutSteps.java         # Checkout steps; compares the overview and the totals with what was added
            └── ScenarioCart.java          # What the scenario added, shared by the step classes (PicoContainer builds one per scenario)
```

## Prerequisites

- **JDK 17 or later** (the build compiles for Java 17)
- **No Maven install needed**: the Maven wrapper (`./mvnw`) downloads Maven 3.10.0 on its first run
- **Google Chrome**, the default browser. Firefox and Microsoft Edge are only needed for `-Dbrowser=firefox`, `-Dbrowser=edge` or the cross-browser suite. Selenium Manager, part of Selenium 4, downloads the matching drivers, and also downloads a browser that isn't installed into `~/.cache/selenium` (Firefox and Edge together take about 1.5 GB)
- **Git** and an **internet connection** (the scenarios open saucedemo.com)
- **Docker**, only to run on a Selenium Grid (see step 4 below). Nothing else needs it

## Setup Instructions

### 1. Install a JDK

On macOS with Homebrew:

```bash
brew install --cask temurin@17
```

Check that Java 17 or later is the active version:

```bash
java -version
```

### 2. Clone the Repository

```bash
git clone https://github.com/alwih/parallel-test-selenium.git
cd parallel-test-selenium
```

### 3. Install Dependencies

The wrapper downloads Maven, then Maven downloads Selenium, TestNG and Cucumber:

```bash
./mvnw test-compile
```

On Windows, use `mvnw.cmd` instead of `./mvnw`.

### 4. Install Docker (only for Grid runs)

Skip this unless you want to run the browsers on a Selenium Grid. You need a Docker engine and the `docker compose` command. On macOS with Homebrew, Colima is a small way to get both:

```bash
brew install colima docker docker-compose
colima start --cpu 4 --memory 8
```

The default Colima VM has 2 GB of memory, which is too little for several browsers at once. The Grid images are about 1 GB each, so the first start downloads a few GB.

## Running the Tests

```bash
./mvnw test
```

Maven Surefire runs the suite in [testng.xml](testng.xml). It runs the settings unit tests first (they need no browser), then `CucumberRunner`, which runs every scenario in [src/test/resources/features](src/test/resources/features) except the ones tagged `@known_issue` or `@wip` (see Tags below). The runner hands scenarios to TestNG through a parallel DataProvider, so they run on separate threads, up to 4 at once (`data-provider-thread-count` in `testng.xml`). Each scenario opens its own browser before it starts and quits it when it ends, even when the scenario fails. At the end, Cucumber prints a summary: scenario and step counts (the before and after hooks count as steps), and the feature line and error of each failed scenario. A default run takes about a minute once the browser and driver are downloaded (times below).

After each scenario the hook prints one line, before it quits the browser:

```
[chrome] PASSED The standard user logs in and sees the products thread=TestNG-PoolService-1 session=0aa74f34a50df9ef43909eb386fccb43 4287 ms
```

It has the browser name reported by the running browser, the result, the scenario name, the thread, the WebDriver session id and the scenario's duration. Every scenario has its own session id, which is how you can check that no two scenarios shared a browser. A thread name proves nothing about that: TestNG reuses thread names across browsers.

### Tags

Every feature has an area tag (`@login`, `@inventory`, `@cart`, `@checkout`) and every scenario one intent tag (`@positive`, `@negative` or `@edge`). `@smoke` marks the main happy path of an area. Three more tags mark scenarios that are not part of a normal run:

- `@known_issue`: the site behaves wrongly. The scenario asserts the correct behavior, so it fails, and its description says what the site does instead.
- `@wip`: a scenario still being written.
- `@non_functional`: a check on how the site is built and not on what it does, such as the accessibility scans (also tagged `@a11y`) and the login time check (also tagged `@performance`). It passes or fails like any scenario, but it is kept out of the pull request check and the default run, and the nightly run includes it.

[cucumber.properties](src/test/resources/cucumber.properties) sets `cucumber.filter.tags=not @known_issue and not @wip and not @non_functional`, so a normal run skips all three. To run only the scenarios with a given [tag expression](https://cucumber.io/docs/cucumber/api/#tag-expressions), pass it with `-D`:

```bash
./mvnw test -Dcucumber.filter.tags="@smoke"
```

`-Dcucumber.filter.tags` **replaces** the expression in the file, it doesn't add to it. So `-Dcucumber.filter.tags=@inventory` also runs the known-issue scenarios, and they fail. To run an area and keep the exclusions, repeat them:

```bash
./mvnw test -Dcucumber.filter.tags="@inventory and not @known_issue and not @wip"
```

To run the known issues, which fail on purpose:

```bash
./mvnw test -Dcucumber.filter.tags="@known_issue"
```

Both fail every time, in Chrome and in Firefox, with these messages:

```
Product prices sorted by Price (low to high), expected [7.99, 9.99, 15.99, 15.99, 29.99, 49.99] but found [29.99, 9.99, 15.99, 49.99, 7.99, 15.99]: Lists differ at element [0]: 7.99 != 29.99 expected [7.99] but found [29.99]
Distinct images among the products, found [https://www.saucedemo.com/assets/sl-404-Cq1a9k9X.jpg, ... six times the same URL] expected [6] but found [1]
```

### Other options

To change how many scenarios run at once:

```bash
./mvnw test -Ddataproviderthreadcount=2
```

To choose the browser, or to run without opening browser windows, use a `-D` option or the matching environment variable:

```bash
./mvnw test -Dbrowser=firefox
```

```bash
./mvnw test -Dheadless=true
```

```bash
BROWSER=edge HEADLESS=true ./mvnw test
```

To run only the settings unit tests, or only the scenarios:

```bash
./mvnw test -Dtest=ConfigTest
```

```bash
./mvnw test -Dtest=CucumberRunner
```

`-Dtest` bypasses `testng.xml`, so its limit of 4 scenarios at once doesn't apply. Add `-Ddataproviderthreadcount=4` to keep it. The retry listener is registered in `testng.xml` too, so a `-Dtest` run doesn't retry anything.

### All three browsers at once

`-Dsuite` picks the TestNG suite file (`testng.xml` by default). [testng-cross-browser.xml](testng-cross-browser.xml) has one TestNG `<test>` per browser (Chrome, Firefox, Edge), each with a `browser` parameter and only `CucumberRunner`, and runs the three at the same time. Every browser runs all the default scenarios, so 36 scenarios become 108:

```bash
./mvnw test -Dsuite=testng-cross-browser.xml -Dheadless=true
```

- **Browsers open at once = browsers × scenarios per browser.** `data-provider-thread-count` counts per browser, not for the whole suite, so the default of 2 means 3 × 2 = 6 browsers at once. Change it with `-Ddataproviderthreadcount=N`; with `N=1` it is 3 at once. `thread-count="3"` in the suite must stay at or above the number of browsers, or some browsers wait for the others instead of running together.
- **The suite beats `-Dbrowser` here.** A `<test>` named Firefox runs Firefox whatever `-Dbrowser` or `BROWSER` says. The default `testng.xml` has no browser parameter, so it still uses the `browser` setting. A wrong value in the XML fails that browser's scenarios with `Unsupported browser`, and the other browsers still run.
- **Finding a failing browser.** Cucumber prints one summary block per browser, with no browser name, and a failure shows only `feature:line`. Search the output for `FAILED` lines instead: each one names the browser.
- **Use `-Dheadless=true`** unless you want to watch six windows open.
- `ConfigTest` is only in `testng.xml`, so this suite runs scenarios only.

Times on one laptop (10 cores, with other programs running), headless, with browsers and drivers already downloaded, for the 36 default scenarios. Each is the median of 3 runs after one discarded warm-up run (range in brackets) of Maven's `Time elapsed`, which includes the unit tests:

| Run | Scenarios | Time |
|---|---|---|
| Chrome, 1 scenario at a time (`-Ddataproviderthreadcount=1`) | 36 | 61.9 s (59.8–68.0 s) |
| Chrome, 4 at a time (`./mvnw test -Dheadless=true`) | 36 | 51.0 s (46.3–60.3 s) |
| Chrome, Firefox and Edge, 2 at a time each (6 browsers) | 108 | 213.4 s (201.7–231.5 s) |

Four at a time was only about 1.2 times faster than one at a time here. The laptop was busy with other work, and the same 4-at-a-time run took between 34 and 60 seconds on the same day, so don't read a precise factor from these numbers. The cross-browser run does three times the scenarios in about four times the time of the 4-at-a-time Chrome run, so it isn't a speedup. Its time is set by Firefox and Edge, which start more slowly than Chrome. Times change from run to run and depend on the machine and the network.

Every browser opens at 1366×768, headless or not, so pages lay out the same way in both modes. The after-scenario hook always runs and quits only a browser that actually started, so a browser that fails to start shows its real error.

### On a Selenium Grid

A [Selenium Grid](https://www.selenium.dev/documentation/grid/) is a hub that hands each new browser session to a node, a container with a browser in it. [docker-compose.yml](docker-compose.yml) starts a hub, a Chrome node (4 browsers at a time) and a Firefox node (2 at a time). The image versions are pinned. Start it and wait until it is ready:

```bash
docker compose up -d --wait
```

Run the same scenarios on it by giving the Grid's address:

```bash
./mvnw test -Dgrid.url=http://localhost:4444
```

```bash
./mvnw test -Dsuite=testng-cross-browser.xml -Dgrid.url=http://localhost:4444 -Dheadless=true
```

Stop it when you are done:

```bash
docker compose down
```

- **Nothing else changes.** The scenarios, the log line and the Allure results are the same. The `[browser]` in the log line is the browser the node reports, and the session id is the Grid's. `-Dheadless` still works; the nodes have a virtual display, so you never see a window either way.
- **How many browsers run at once = the smaller of your threads and the Grid's slots.** The Chrome node has 4 slots, the Firefox node 2. A scenario that finds no free slot waits at the hub; it doesn't fail. Add nodes with `docker compose up -d --scale chrome=2`.
- **Edge is off by default.** Microsoft publishes Edge for Linux on amd64 only. On an amd64 machine, `docker compose --profile edge up -d --wait` adds an Edge node. On Apple Silicon it runs under emulation and the browser exits as soon as a session starts, so the Edge part of the cross-browser suite doesn't work there.
- **A Grid on your laptop isn't faster than local browsers.** It uses the same CPU and memory. What it gives you is separation from your own browsers, and the way to add machines: nodes on other computers register with the same hub.
- **The Grid is open to anyone who can reach it.** It has no login, so the compose file publishes the hub only on `127.0.0.1`.
- To watch a node's browser, publish the node's port 7900 and open it in a browser (the noVNC password is `secret`). Add it only while debugging.

### Retries

A scenario that fails is run again once, but only when the failure is a browser problem and not a wrong result. This helps with a one-off error, such as a timeout that doesn't come back. It does not help when the browser misbehaves for minutes (see the click episode in Troubleshooting). [RetryPolicy](src/test/java/io/github/alwih/selenium/retry/RetryPolicy.java) looks at the whole chain of causes of the failure:

- **An `AssertionError` anywhere in the chain: no retry.** The page showed something wrong, and a second run would show the same.
- **Otherwise a Selenium `WebDriverException` in the chain: one retry.** That covers timeouts, stale elements, elements that can't be clicked and lost browser sessions.
- **Anything else: no retry**, for example an undefined step.

The second run starts a fresh browser. If it fails too, the scenario fails. A scenario is retried at most once, however many scenarios run at the same time.

- **A retry doesn't end a Chrome click episode.** The second run starts right after the first, inside the same episode. In one Chrome run during an episode, 17 scenarios were retried and 19 scenarios still ended red, while the same suite passed in Firefox. A red Chrome run with many `[retry]` lines is that problem, not a new bug. The scenario-level retry is only for failures that don't last.
- **A wrong locator is retried too.** `NoSuchElementException` is a `WebDriverException`, so a locator that matches nothing costs one extra run before the scenario fails. To skip it, treat that class like `AssertionError` in `RetryPolicy`.
- **Only the suites in `testng.xml` and `testng-cross-browser.xml` retry.** The listener is registered there (see the `-Dtest` note above).
- **What you see:** the first attempt prints its `[chrome] FAILED ...` line, then a line `[retry] <scenario> after <exception>: <message> thread=<thread>`, then the second attempt's `PASSED` or `FAILED` line. In Allure the scenario is one test: the last attempt is its result, and the first attempt sits under its retries with the error message. In GitHub Actions the job summary lists retried scenarios in their own block, with a warning annotation, and keeps only scenarios that ended red under the failures.
- **The counts include both attempts.** TestNG marks the failed first attempt as skipped, so a green build can print `Skipped: 1` for one retried scenario. Cucumber counts the two attempts as two scenarios, for example `5 scenarios (4 passed, 1 failed)` for 4 scenarios with 1 retried.

### Accessibility checks

[accessibility.feature](src/test/resources/features/accessibility.feature) scans six pages with [axe-core](https://github.com/dequelabs/axe-core) (library `axe-core:selenium` 4.14.0, which bundles axe-core 4.14.0 and needs no network): login, products, cart, checkout information, order overview and order confirmation. Run them on their own with:

```bash
./mvnw test -Dcucumber.filter.tags="@a11y"
```

- **What fails a scenario:** any violation of a WCAG 2.0 or 2.1 level A or AA rule, whatever its impact, and also a scan that errored (axe reports that as an error, not as a clean page). The failure text lists each violation as `rule (impact) help-URL`, then the CSS target and HTML of each element. The page is named by the scenario, and the hook attaches the URL.
- **What doesn't:** axe's best-practice rules, and its "incomplete" results (things it can't decide, such as a colour contrast over a pseudo-element). SauceDemo has two best-practice findings that the site isn't likely to fix: no `h1` on any page (`page-has-heading-one`) and the login logo outside a landmark (`region`). They are not asserted.
- **State today:** all six pages pass in Chrome, Firefox and Edge, with no violation of any impact. The scans add about 8 seconds to a Chrome run and about 13 to a Firefox run.
- **Where they run:** not in the default run and not in the pull request check (see Tags). The nightly run and a manual run with an empty `tags` field include them, so the Allure report has them next to the other scenarios.
- **An accessibility failure isn't retried**, because it is an assertion (see Retries).
- **A scan covers what the page shows at that moment.** The scenario waits for the page first, but a menu or a dialog that is closed isn't scanned.

### Performance checks

[performance.feature](src/test/resources/features/performance.feature) (tagged `@non_functional @performance`) logs in as `performance_glitch_user` and checks that the products page appears within 8 seconds. Run it on its own with:

```bash
./mvnw test -Dcucumber.filter.tags="@performance"
```

- **What it measures:** the time from the start of the login (the click) until the products page is shown, read with a clock in the test, because the login doesn't load a new page that the browser could time. Chrome sometimes returns from the click at once and Firefox waits for the page, so the step times the whole action and not the click.
- **Why 8 seconds:** this demo user has a fixed delay of about 5 seconds on the products page (5.04 to 5.15 s in Chrome and Firefox over 6 runs each, against 0.03 to 0.13 s for `standard_user`). 8 seconds leaves about 3 seconds for a slow runner. It stays under the 10-second wait timeout (`timeout.seconds`), so a slower login fails the check with `Login took N ms, the limit is 8 s` and not with a timeout. The limit is the number in the feature text.
- **What it catches:** a login that takes much longer than the known delay. It doesn't catch a small slowdown: the limit is generous on purpose, because SauceDemo is a public site and the runners' speed varies.
- **Only the login:** the product page, the cart and the checkout pages took 0.02 to 0.07 s for this user. Its checkout in headless Chrome often loses the last name and postal code while it types, so a full-order scenario for this user would fail at random.
- **Where it runs:** like the accessibility scans (see Tags and the nightly run above): not in the default run and not in the pull request check, in the nightly run and in a manual run with an empty `tags` field.
- **A slow login fails the check and isn't retried**, because it is an assertion (see Retries).

### Code style

The build checks the format of the Java code and treats compiler warnings as errors, so `./mvnw test` stops before any browser starts when either fails.

```bash
./mvnw spotless:apply
```

- **Format:** [Spotless](https://github.com/diffplug/spotless/tree/main/plugin-maven) checks the code against google-java-format 1.28.0 in its AOSP style (4-space indent) at the start of every build, before anything compiles. When the check fails, it lists the files and shows the diff. `spotless:apply` rewrites them, then commit the result. 1.28.0 is the newest version that runs on Java 17. To skip the check for one run, add `-Dspotless.check.skip=true`.
- **Warnings:** the compiler runs with `-Xlint:all -Werror`, so any warning fails the build. The `classfile` category is off, because it only fires on the Selenium jars. A warning you can't fix gets a `@SuppressWarnings` with a one-line reason, like `CucumberRunner` has for the deprecated `cucumber-testng`.
- **Line endings:** [.gitattributes](.gitattributes) keeps every text file as LF, so a checkout on Windows doesn't show whole files as changed. Only `mvnw.cmd` is checked out with CRLF.

### In GitHub Actions

[lint.yml](.github/workflows/lint.yml) is a separate, fast workflow without browsers. On every pull request and every push to `main` it runs `./mvnw test-compile`: the format check first, then the compile with warnings as errors. A red lint run means `spotless:apply` or a warning to fix, never a flaky test.

[ui-tests.yml](.github/workflows/ui-tests.yml) runs the suite on GitHub's `ubuntu-latest` machines, which already have Chrome, Firefox and Edge. It needs no secrets.

- **On every pull request and every push to `main`:** one job, `test (firefox)`: the unit tests and the default scenarios in headless Firefox. The same as `./mvnw test -Dbrowser=firefox -Dheadless=true`. A newer push to the same pull request cancels the older run. It is Firefox and not Chrome because headless Chrome sometimes has windows of a few minutes in which its clicks do nothing (see the troubleshooting entry below), and a pull request would turn red for no reason. Chrome still runs every night.
- **Every night (20:17 UTC, 03:17 in Jakarta) and on demand:** one job per browser, `test (chrome)`, `test (firefox)` and `test (edge)`, each on its own machine. A failing browser doesn't stop the others. On demand means the **Run workflow** button on the Actions tab. Its optional `tags` field takes a Cucumber tag expression, for example `@smoke`. The scenarios tagged `@known_issue` or `@wip` stay out, whatever you type. The nightly run, and a manual run with an empty `tags` field, also run the `@non_functional` scenarios (the accessibility scans and the login time check); a pull request or a push doesn't. Type `@non_functional` to run only those.
- **Why one job per browser and not the cross-browser suite:** each browser gets a whole machine, and a failure names its job. `testng-cross-browser.xml` would put six browsers on one runner. That suite is for your own machine.
- **Results:** every job uploads an artifact `results-<browser>` (kept 14 days) with the Allure results, the surefire reports and the Maven output. A failed scenario's screenshot and page URL are in the Allure results. The job summary shows the Cucumber summary, the `[browser] FAILED` lines and the browser versions of that machine. Failed scenarios also show as annotations on the run page.
- **The report:** after the nightly run, and after a manual run with an empty `tags` field, the `report` job builds one Allure report from the results of all browsers and the `publish` job deploys it (see Published report below). A pull request, a push or a manual run with a tag never publishes, because a partial run would spoil the history. The report job also runs when a browser failed, since the failures are what you want to read.
- **A red run isn't run again as a whole.** Only a single scenario that failed on a browser error is retried (see Retries). Read the summary first, then the artifact. The runner's browsers update every week or so, so a nightly failure with no code change can be a new browser version.
- **Edge needs one setting on the runner.** Ubuntu 24.04 blocks the sandbox Edge uses, so the workflow turns that block off (`sysctl`) before the tests. The browsers keep their sandbox.

### Reports

Every run writes [Allure](https://allurereport.org/) results to `target/allure-results`: one `*-result.json` per scenario, with its Gherkin steps as Allure steps, plus a few container files for the hooks. To read them as a report, install the [Allure command line](https://allurereport.org/docs/install/) and run:

```bash
allure serve target/allure-results
```

- **A failed scenario carries a screenshot and the page URL**, attached by the after-scenario hook (the report shows them under "Tear down"). A passing scenario has no attachments.
- **Every result has a `browser` parameter** (`chrome`, `firefox` or `edge`), so in a cross-browser run the same scenario from each browser is its own entry in the report instead of three runs collapsed into one.
- **Results pile up.** A run adds to `target/allure-results` and never clears it, so a report built after several runs mixes them. Run `./mvnw clean test` (clean deletes `target/`) to start from an empty folder.
- **Results are written with `-Dcucumber.filter.tags` too**, so a partial run gives a partial report.

### Published report

After the nightly run the report is at <https://alwih.github.io/parallel-test-selenium/>. It holds the scenarios of all three browsers, each browser as its own entry, with the screenshot and page URL of every failure. The same report is also an artifact `allure-report` on the run (kept 14 days).

- **History:** the report folder carries `history.jsonl`. The next run downloads it from the site, builds the new report on top of it and publishes it again, keeping the last 30 runs. The first run, or a missing or damaged file, starts a new history instead of failing.
- **Only the status trend uses the history.** The report is built with Allure's `allure2` plugin (set in [allurerc.mjs](allurerc.mjs)), and in the version pinned here that plugin keeps the duration, retry and category trends from older Allure metadata, not from `history.jsonl`.
- **Why that plugin:** Allure 3's default report always loads a Google Analytics tag, with no setting to turn it off. The `allure2` plugin leaves it out when `ALLURE_NO_ANALYTICS=true`, which the workflow sets. The published files contain no tag; what a visitor's browser sends was not captured.
- **To look at a report on your machine**, serve the folder over HTTP (it doesn't open from `file://`), for example `npx allure@3.33.0 generate target/allure-results --output allure-report` with an `allurerc.mjs` like this one, then `python3 -m http.server --directory allure-report`.
- **One-time repository settings (in the browser):** Settings → Pages → Source: **GitHub Actions**, and Settings → Environments → `github-pages` → deployment branches: only `main`. Until then the publish job fails. Only a run on `main` publishes.

## What Gets Tested

**Run settings** (`ConfigTest`, 6 unit tests, no browser): a `-D` option beats an environment variable, which beats `config.properties`; `base.url` is looked up as the env var `BASE_URL`; a missing setting fails with its name; and `config.properties` provides `headless`.

**Retry rule** (`RetryPolicyTest`, 11 unit tests, no browser): an assertion anywhere in the cause chain is never retried; a timeout, or a WebDriver error inside any wrapper, is; a locator that matches nothing is (it is a WebDriver error); plain Java errors, TestNG skips and `null` are not; and a cause chain that loops ends.

**Login** ([login.feature](src/test/resources/features/login.feature), tagged `@login`, 9 scenarios). Every scenario starts on the login page and checks the URL path before what's on the page:

- `@smoke @positive`: `standard_user` logs in and lands on the products page (`/inventory.html`, title "Products").
- `@negative`, one Scenario Outline with 5 rows: a locked-out user, a wrong password, an unknown user, an empty username and an empty password. Each stays on the login page with the form visible and shows its own error, e.g. "Epic sadface: Sorry, this user has been locked out.".
- `@edge`: a username with spaces around it is rejected; the site doesn't trim it.
- `@positive`: logging out from the menu returns to the login page, and opening the products page afterwards sends you back to login with "You can only access '/inventory.html' when you are logged in.".
- `@edge`: opening the products page without logging in shows the same redirect and error.

**Product list** ([inventory.feature](src/test/resources/features/inventory.feature), tagged `@inventory`, 7 scenarios). Every scenario logs in as `standard_user` first:

- `@smoke @positive`: the products page lists products, every product has a price, no name is blank and every price is above zero. The number of products isn't asserted, because the demo shop's catalog is data, not a rule.
- `@positive`, one Scenario Outline with 4 rows: sorting by name from A to Z, name from Z to A, price from low to high and price from high to low. The test reads the list before sorting and sorts a copy itself to get the expected order. The A to Z row first sorts the other way, because A to Z is the site's default order. Price sorts compare prices, not names, because two products cost the same.
- `@positive`: opening the first product shows the name and price the list showed, then "Back to products" returns to the products page with the list.
- `@edge`: sort by price from high to low, open the first product and go back: the same products are listed as before. The order isn't asserted, because SauceDemo goes back to its default order when the list is shown again.

**Cart** ([cart.feature](src/test/resources/features/cart.feature), tagged `@cart`, 13 scenarios). Every scenario logs in as `standard_user` first. The test remembers which products it added, with the price the list showed, and compares them with the cart page, in the order they were added:

- `@smoke @positive`: adding the first 2 products from the list shows the badge "2", and the cart page lists exactly those products with those prices.
- `@positive`, one Scenario Outline with 2 rows: adding a product from the product list or from its own page puts it in the cart.
- `@positive`, one Scenario Outline with 2 rows: after adding 2 products, removing one from the product list or from its own page leaves the other one in the cart and the badge at "1".
- `@positive`: removing a product on the cart page drops it from the cart and the badge.
- `@positive`: the cart keeps its products after opening a product and going back, and after "Continue Shopping".
- `@positive`: a product in the cart shows "Remove" instead of "Add to cart" on its own page.
- `@edge`: a new cart is empty (no badge, no products), and so is a cart after its last product is removed.
- `@edge`, 2 scenarios: the cart keeps its products and badge after reloading the products page or the cart page.

**Checkout** ([checkout.feature](src/test/resources/features/checkout.feature), tagged `@checkout`, 7 scenarios). Every scenario logs in as `standard_user` and adds products first. Expected prices and totals come from the prices the list showed, never from fixed numbers:

- `@smoke @positive`: adding 2 products and finishing an order goes through the information page, the overview and the confirmation ("Thank you for your order!"). The overview lists exactly the products and prices added, the item total is the sum of those prices, and the total is the item total plus tax. Afterwards the badge is gone and the cart is empty. The tax rate isn't asserted.
- `@positive`: "Back Home" after an order returns to the products page with an empty cart.
- `@negative`, one Scenario Outline with 3 rows: a missing first name, last name or postal code. Each stays on the information page and shows its own error, e.g. "Error: Last Name is required". The postal code format isn't asserted, because the site accepts anything.
- `@positive`, 2 scenarios: cancelling on the information page returns to the cart with its products, and cancelling on the overview returns to the products page with the cart kept.

Checking out with an empty cart isn't asserted: the site lets it through, which is leniency, not a rule.

**Known issues** ([inventory_problem_user.feature](src/test/resources/features/inventory_problem_user.feature), `@inventory`, 2 scenarios tagged `@known_issue @negative`, not part of a default run). Both log in as `problem_user` and assert the correct behavior, so they fail until the site is fixed:

- Sorting by price reorders the products. Actual: no sort changes the list, and the sort dropdown goes back to "Name (A to Z)".
- Every product shows its own image. Actual: all products show the same placeholder image.

Opening a product as `problem_user` also misbehaves (often nothing happens, and sometimes another product opens), but that is random, so it isn't a scenario. Checkout as `problem_user` or `error_user` isn't recorded either: in headless Chrome, Selenium's clicks and typing had no effect on the pages of these two users, so a scenario can't get as far as the checkout.

**Accessibility** ([accessibility.feature](src/test/resources/features/accessibility.feature), tagged `@non_functional @a11y`, 6 scenarios, not part of a default run, see Accessibility checks above). Each one reaches its page with the steps of the other features, checks that it is on that page, and scans it. `AxeScanTest` (4 unit tests, no browser) covers the failure text: a clean page, one violation, long HTML cut short, and a scan that errored.

**Performance** ([performance.feature](src/test/resources/features/performance.feature), tagged `@non_functional @performance`, 1 scenario, not part of a default run, see Performance checks above). It logs in as `performance_glitch_user` and fails when the products page takes longer than 8 seconds.

**Counts.** A default run has 36 scenarios: 21 `@positive`, 8 `@negative` and 7 `@edge`, plus the 21 unit tests, 57 TestNG tests in all. The 6 accessibility scenarios and the 1 performance scenario come on top in the nightly run, 43 scenarios in all, or when asked for with `-Dcucumber.filter.tags=@non_functional`. The 2 known-issue scenarios come on top when asked for with `-Dcucumber.filter.tags=@known_issue`. With `-Dsuite=testng-cross-browser.xml` the 36 scenarios run in each of the 3 browsers, 108 in all.

## Modifying Test Data

- **Scenarios** are Gherkin `.feature` files in [src/test/resources/features](src/test/resources/features). Their steps are Java methods in the [steps](src/test/java/io/github/alwih/selenium/steps) package. A new `.feature` file in that folder runs without any other change. Tag each feature with its area (`@login`, `@inventory`, `@cart`, `@checkout`) and each scenario with its intent (`@positive`, `@negative` or `@edge`). To record a site bug, assert the correct behavior, add `@known_issue` and put what the site does instead in the scenario description.
- **Rejected logins** are rows in the `Examples` table of [login.feature](src/test/resources/features/login.feature): add a row with the username, password, expected error and a short note. Cucumber trims spaces around table cells, which is why the username-with-spaces case is its own scenario.
- **Sort options** are rows in the `Examples` table of [inventory.feature](src/test/resources/features/inventory.feature): the option text exactly as the dropdown shows it, and a note for the scenario title.
- **Required checkout fields** are rows in the `Examples` table of [checkout.feature](src/test/resources/features/checkout.feature): the three customer details (empty where one is missing), the expected error and a note. The customer details of the other checkout scenarios are written in their steps.
- **Locators** live in the page objects in the [pages](src/test/java/io/github/alwih/selenium/pages) package, as `data-test` attributes where the site has them. Steps never find elements themselves.
- **Run settings** live in [config.properties](src/test/resources/config.properties). Each one can be overridden without editing the file, and the first match wins:
  1. a `-D` option on the Maven command, e.g. `-Dbrowser=firefox`
  2. an environment variable named after the key in upper case, with dots as underscores (`browser` → `BROWSER`, `base.url` → `BASE_URL`)
  3. the value in `config.properties`
- **Grid**: the `grid.url` setting, empty by default. Empty runs the browsers on this machine. A URL such as `http://localhost:4444` runs them on that Selenium Grid; `GRID_URL` does the same.
- **Browser**: the `browser` setting, `chrome` by default; `firefox` and `edge` also work. Any other value fails every scenario with `Unsupported browser`. Safari isn't supported: it runs one session at a time and has no headless mode.
- **Site under test**: the `base.url` setting, `https://www.saucedemo.com`.
- **Headless mode**: the `headless` setting, `false` by default (browsers open in a window). Any value other than `true` means a visible window, so a typo runs headed.
- **Wait timeout**: the `timeout.seconds` setting, `10` by default. Page objects wait up to this long for an element before failing.
- **Password**: the `sauce.password` setting, used by the "I log in as" step. It is kept in `config.properties` because it isn't a secret: SauceDemo prints it on its login page for every demo user.
- **Scenarios at once**: `data-provider-thread-count` in [testng.xml](testng.xml). `-Ddataproviderthreadcount=N` overrides it for one run. In [testng-cross-browser.xml](testng-cross-browser.xml) it is per browser.
- **Which suite runs**: `-Dsuite=testng-cross-browser.xml` (default `testng.xml`), set by the `suite` property in [pom.xml](pom.xml).
- **Window size** is set in [DriverFactory.java](src/test/java/io/github/alwih/selenium/driver/DriverFactory.java).
- **Cucumber output**: the `cucumber.plugin` line in [cucumber.properties](src/test/resources/cucumber.properties) lists the console summary and the Allure plugin. The `cucumber.filter.tags` line there decides which tags a default run skips.
- **Allure results folder**: the `allure.results.directory` line in [allure.properties](src/test/resources/allure.properties). Without that file Allure writes to `allure-results/` in the project root.

## Troubleshooting

**`error: release version 17 not supported`?**
- Maven is running on a JDK older than 17. Check with `./mvnw -v`, then install JDK 17 or later and point `JAVA_HOME` at it.

**`The following files had format violations` from `spotless:check`?**
- The code doesn't match the format. Run `./mvnw spotless:apply` and commit the change. See Code style above.

**`warnings found and -Werror specified`?**
- The compiler printed a warning, and warnings fail the build. Read the warning above this line and fix its cause. For a deprecation you can't avoid, add `@SuppressWarnings` with a one-line reason.

**`NoSuchDriverException: Unable to obtain: geckodriver` (or `msedgedriver`)?**
- Selenium Manager couldn't download Firefox or Edge, or its driver. Check the internet connection, or install the browser yourself.

**The first run of a browser takes minutes, or some scenarios fail while downloading?**
- Selenium Manager downloads a browser or driver that is missing or newer than the cached one, and the first scenarios of that browser wait for it. A slow connection can time out the download and fail a few scenarios. Run once with `-Dbrowser=firefox` (and `edge`) to warm the cache before a cross-browser run, then run again.

**`SessionNotCreatedException ... Connection error (POST http://localhost:4444/session)`?**
- Nothing is listening at `grid.url`. Start the Grid with `docker compose up -d --wait`, and start Colima or Docker first if `docker` says it can't reach the daemon. Leave `grid.url` empty to run locally.

**A Grid run hangs, or the scenarios start but nothing finishes?**
- Open `http://localhost:4444` and look at the slots. The hub queues a session until a slot is free, for up to 300 seconds, and also queues one that no node can ever serve (for example `edge` with no Edge node). Add nodes, lower `-Ddataproviderthreadcount`, or start the node you need.

**Grid sessions crash or the browsers vanish when many run at once?**
- The Docker VM is out of memory. Give Colima more (`colima stop`, then `colima start --cpu 4 --memory 8` or more), or run fewer at once.

**A GitHub Actions run is red?**
- Open the run, then the job summary: the `[browser] FAILED` lines name the scenarios. Download `results-<browser>` for the screenshot. If the failures are cart or checkout scenarios in Chrome (a nightly run) that click on something that doesn't react, it is probably the click problem described in the entry about a click that did nothing, and Firefox passes in the same minutes. Wait a few minutes and use **Re-run all jobs**. A red `test (firefox)` on a pull request is not that problem: look at the failing scenario.

**The publish job fails, or the report site shows "404"?**
- Pages isn't switched on for the repository, or the `github-pages` environment doesn't allow `main`. Do the two settings under Published report, then use **Run workflow** with an empty `tags` field.

**The published report has one run only, or the trend is short?**
- The history is read from the site at the start of each run. A run that finds no usable `history.jsonl` (first run, site down, damaged file) starts again with one entry. Look for the notice "No usable history on the site" in the report job.

**The build is green, but the log says `Skipped: 1` or Cucumber counts a failed scenario?**
- A scenario failed on a browser error and passed on its retry. Look for a `[retry]` line in the log. The first attempt counts as skipped in TestNG and as failed in Cucumber. If the same scenario shows up in the retried block often, look at that scenario or at the site before trusting a green build.

**An accessibility scenario fails?**
- Read the failure text: each block is `rule (impact) help-URL`, followed by the CSS target and HTML of the elements. Open the help URL for what the rule wants. The scenario name says which page, and the Allure result carries the URL and a screenshot. If the text starts with `The axe scan failed`, the scan itself broke (for example a selector that matches nothing), and nothing was checked.

**A scenario failed but has no `[browser] FAILED` line?**
- The log line needs a running browser. When a browser fails to start, the scenario fails with the start error (for example `NoSuchDriverException`) and prints no line.

**Warning `Unable to find an exact match for CDP version ...`?**
- The installed Chrome is newer than the Selenium release. These tests don't use Chrome DevTools, so it's harmless.

**Warning `SLF4J(W): No SLF4J providers were found` at the start of a run?**
- Allure logs through SLF4J and the project has no logging library, so SLF4J falls back to a no-op logger. It is harmless.

**The Allure report shows scenarios from an earlier run?**
- Allure results are never cleared by a normal run. Run `./mvnw clean test` to delete `target/` first.

**`IllegalStateException: Missing setting 'x'`?**
- The code asked for a setting that isn't in `config.properties` and wasn't passed as `-Dx=...` or an environment variable. Add it to the file or pass it on the command line.

**`IllegalArgumentException: Unsupported browser 'x'`?**
- The `browser` setting (from `-Dbrowser`, `BROWSER` or `config.properties`) isn't `chrome`, `firefox` or `edge`. Fix the value.

**`TimeoutException` waiting for `[data-test='username']`?**
- The login form didn't appear within `timeout.seconds` (10 by default). Check the internet connection, and check that `base.url` (or `BASE_URL`) points at SauceDemo. On a slow connection, raise it for one run with `-Dtimeout.seconds=20`.

**A scenario fails on a click that did nothing, for example the logout scenario with `logout-sidebar-link ... to be clickable, but the element was not visible` or `Login page path expected [/] but found [/inventory.html]`, or a cart or checkout scenario with a wrong badge count or a page that never opens?**
- It has failed in a stretch of consecutive runs, while headless Chrome stopped reacting to clicks after login for several minutes (Firefox kept working at the same time), and then passed again with no change. The cause isn't known; it looks like the site, not the test code. Retrying the clicks inside the scenario didn't help during such a stretch, and the scenario retry (see Retries) didn't help either, since its second run starts right after the first. Run it again a few minutes later.

**A deleted feature file or step class still runs?**
- Its compiled copy is still in `target/test-classes`. Run `./mvnw clean test`.

## Next Steps

Nothing is planned. Ideas, none of them started:

- Page-load checks for the pages after the login, if the site ever gets slow there

## Learning Resources

- [Selenium Documentation](https://www.selenium.dev/documentation/)
- [Selenium Manager](https://www.selenium.dev/documentation/selenium_manager/)
- [Selenium browser options](https://www.selenium.dev/documentation/webdriver/browsers/) (arguments such as `--headless`)
- [Selenium waits](https://www.selenium.dev/documentation/webdriver/waits/) (explicit waits)
- [Cucumber Documentation](https://cucumber.io/docs/cucumber/)
- [Gherkin reference](https://cucumber.io/docs/gherkin/reference/) (Background, Scenario Outline and Examples)
- [Page object models](https://www.selenium.dev/documentation/test_practices/encouraged/page_object_models/)
- [Cucumber with TestNG](https://github.com/cucumber/cucumber-jvm/tree/main/cucumber-testng) (running scenarios in parallel)
- [TestNG Documentation](https://testng.org/) (see the sections on parallel running and data providers)
- [Maven Surefire with TestNG](https://maven.apache.org/surefire/maven-surefire-plugin/examples/testng.html)
- [Allure Report](https://allurereport.org/docs/) (reading the results, the command line)
- [Maven Wrapper](https://maven.apache.org/tools/wrapper/)
- [Setting `--release` in the Maven Compiler Plugin](https://maven.apache.org/plugins/maven-compiler-plugin/examples/set-compiler-release.html)
- [Java `ThreadLocal`](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/lang/ThreadLocal.html)
- [Java `Properties`](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/Properties.html) (the `config.properties` file format)
