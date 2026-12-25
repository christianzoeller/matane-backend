# Japanese dictionary backend

An experimental backend for the
[Japanese dictionary app](https://christianzoeller.com/showcase.html) I am
working on.

This experiment serves two purposes:
1. Have a backend implemented in Kotlin. The current implementation is built
   with Rust. While it works well, I am not that proficient in Rust. For extending
   and maintaining the project in the long-term, using a stack that I am more
   familiar with is crucial.
2. Try out a new approach for integrating agentic AI ("new" as in new to me):
   Instead of heavily relying on Markdown files, attempt to represent the
   specification in code as much as possible. Also set up guardrails in code, too.

For details regarding the approach, see [below](#workflow-and-ai-integration).

## Tech stack

- Ktor for everything related to the actual server.
- SQLDelight for persistency.
- Konsist for architecture and convention tests.

### Ktor plugins

| Name | Description |
|------|-------------|
| [kotlinx.serialization](https://start.ktor.io/p/io.ktor/server-kotlinx-serialization) | Handles JSON serialization using kotlinx.serialization library |
| [Content Negotiation](https://start.ktor.io/p/io.ktor/server-content-negotiation) | Provides automatic content conversion according to Content-Type and Accept headers |
| [Dependency Injection](https://start.ktor.io/p/io.ktor/server-di) | Enables dependency injection for your server |
| [Request Validation](https://start.ktor.io/p/io.ktor/server-request-validation) | Adds validation for incoming requests |

## Building & Running

To build or run the project, use one of the following tasks:

| Task | Description |
|------|-------------|
| `./gradlew test`    | Run the tests     |
| `./gradlew build`   | Build the project |
| `./gradlew run`     | Run the server    |

### HTTP acceptance tests

Run `./scripts/test-acceptance.sh` with Bash, Python 3.10+ with `venv`, and JDK 21.
The script installs pytest and HTTPX into a local virtual environment, starts a test
server with the same dictionary fixtures as the Kotlin tests, and stops it when
pytest exits. GitLab CI runs the same script and collects
`build/acceptance/TEST-http-acceptance.xml`.

## Dictionary data

The project makes use of the following public-domain projects as data sources:
- the [RADKFILE / KRADFILE project](https://www.edrdg.org/krad/kradinf.html)
  for data on radicals and kanji
- the [KANJIDIC project](http://www.edrdg.org/wiki/index.php/KANJIDIC_Project)
  for data on kanji
- the [JMDICT project](https://www.edrdg.org/jmdict/j_jmdict.html) for data on
  words.

## Workflow and AI integration

The motivation for trying out another approach when working with AI is that
even though models, harnesses and other tooling around LLMs continues to
improve, LLMs are non-deterministic by nature. Efforts are continuously being
made to improve the output. Often, the approach is to use Markdown in some way,
e.g. by applying different strategies in the AGENTS.md (or CLAUDE.md) file,
writing out specifications per feature etc.

Inspired by people like Dave Farley and Daniel Terhorst-North, I would like to
try out using acceptance tests to write out the specification. Please note that
while I could use a framework like Kotest for better integration of acceptance
tests in Kotlin, for now, I will go the simpler route of using comments to give
the tests the usual acceptance test structure. There might be cases where
important behavior of the system is not a great fit for an acceptance test. In
this case, I will go the pragmatic route of writing a regular unit test.

One issue that is often reported when heavily relying on agentic AI is that
there is a drift between architecture, project conventions, etc. and the actual
implementation. In order to address this issue, I want to make use of
Konsist's capabilities.

Since the overarching goal is to increase trust in AI-generated code and reduce
the risks resulting from the inherent non-deterministic nature of LLMs, the
following workflow has been chosen for this project:

1. Architecture tests and tests on conventions are written by a human.
2. Per feature, acceptance tests are written by a human.
3. Making the acceptance tests pass is the task of an AI agent.
4. Code review is performed by a human *and* an AI agent.

As it should always be, the human in this process is owner of the generated
code and thus also takes responsibility for it.