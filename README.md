# Java Test Automation: Selenium, REST Assured, JMeter

I built this project in 2025 as a take-home task for a QA interview, and cleaned it up afterwards. It has three parts:

| Part | Target | Status |
| --- | --- | --- |
| API tests (REST Assured, TestNG) | [Swagger Petstore](https://github.com/swagger-api/swagger-petstore), run locally in Docker | Runs in CI |
| Load test (JMeter) | The same local Petstore | Runs in CI |
| UI tests (Selenium, Page Object Model) | The careers pages of useinsider.com, as they were in 2025 | Archived, see [UI tests](#ui-tests-archived) |

## Run it

You need Java 11 or later, Maven and Docker.

```bash
docker compose up -d        # starts Petstore on http://localhost:8080
mvn test                    # API tests
mvn clean verify -Pload           # load test
docker compose down
```

## API tests

`PetStoreApiTest` covers create, read, update, delete and find by status. It also covers invalid IDs, malformed JSON and int64 limits. The main suite has 13 test runs.

Two more tests describe behaviour that I expect from the API but that Petstore does not have. They are in the `known-issue` group and run as a separate suite, so that a red main build always means a new problem:

| Test | Expected | Actual |
| --- | --- | --- |
| Create a pet without the required `photoUrls` field | 400 | 200 |
| Update a pet that does not exist | 404 | 200, and the pet is created |

```bash
mvn test -Dsuite.file=src/test/resources/testng-known-issues.xml
```

To use another Petstore server, add `-Dapi.base.url=<url>`.

## Load test

`src/test/jmeter/petstore-load-test.jmx` runs against the local container, so it puts no load on anyone else's system. Each virtual user finds pets by status, then creates, reads and deletes a pet, with a 100 to 400 ms pause before each request. Every request should return 200 within one second, and the build fails if more than 1% do not.

The default is 10 users with a 5 second ramp-up and 10 loops, which makes 400 requests. To change it:

```bash
mvn clean verify -Pload -Dload.users=50 -Dload.rampup=10 -Dload.loops=20
```

The load test found a real defect in Petstore: `GET /pet/findByStatus` sometimes returns 500 while other users create and delete pets. The same requests do not fail when they run one at a time. This is why the build allows 1% errors instead of none.

The HTML report is in `target/jmeter/reports`.

## UI tests (archived)

`InsiderCareersTest` opens the careers page, filters the QA jobs by location, checks each job and follows the link to the application form. The site has since been rebranded, and the QA jobs page that the tests need now redirects to a general careers page without that job list. I kept the code to show the page objects and the driver setup. It is not part of the default suite or CI, and it is not expected to pass.

## Structure

```
docker-compose.yml               Local Petstore
.github/workflows/tests.yml      CI: API tests and load test
src/test/java/com/iskender/
  pages/                         Page objects
  tests/api/                     API tests
  tests/ui/                      UI tests (archived)
  tests/TestBase.java            Shared setup, teardown and assertions
  utils/                         Driver, configuration, reporting
src/test/jmeter/                 Load test and its data
src/test/resources/              TestNG suites, config.properties, log4j2.xml
```

Each run writes an ExtentReports HTML report to `test-output/reports` and logs to `test-output/logs`.

## Author

Iskender Kara
