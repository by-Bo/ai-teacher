# AI Teacher · 智课共生

Java 17 · [MIT License](LICENSE) · [Citation](CITATION.cff)

**A lesson publication system with role-specific access and a reproducible student response boundary.**

```mermaid
flowchart LR
    Teacher["Teacher workspace"] --> Publish["Role-checked publication"]
    Publish --> View["Student lesson view"]
    View --> Student["Student reader"]
```

## Overview

A teacher's course project can contain lesson material, learning records, diagnostic logs, and private lab cases. A student needs a released view of the same project, with different fields for catalog and lesson-detail requests. AI Teacher connects both roles through a shared project identifier and projects the published record into a student-facing response. The public artifact exercises three behaviors from the original Java implementation using synthetic fixtures. The related unpublished study examines how courseware question answering uses the active lesson and supplementary evidence. [Research overview](research/README.md)

## My contributions

- Led the AI Teacher project and worked on the Java/Spring Boot workflow connecting instructor materials, course publication, and student learning.
- Integrated the teacher publish action with the student lesson link and lookup. [Teacher source](original/teacher-publication.md) · [Student source](original/student-lesson.md)
- Worked on role-aware publication and the student-facing response boundary. [Original backend](original/publication-backend.md) · [Executable Java source](publication-artifact/src/main/java/com/contest/ProjectService.java)

## Repository structure

| Path | What to review |
| --- | --- |
| [`publication-artifact/`](publication-artifact/) | Original Java publication view, supporting data types, and three executable JUnit tests. |
| [`research/`](research/) | Research question and evaluation criteria from the unpublished work. |
| [`original/`](original/) | Source excerpts for the teacher action, student loader, and Spring Boot endpoints. The source notes locate the Vue portal within the fused application. |
| [`index.html`](index.html), [`src/`](src/) | Standalone reader adapted from the course reader. It uses a synthetic lesson and local browser progress. |
| [`test/`](test/) | Tests for the standalone reader's state logic. |

## Reproduce the checks

Install **JDK 17** and Maven, then run from the repository root. Verified on macOS 26.2 (arm64) with OpenJDK 17.0.20.1 and Maven 3.9.14.

```sh
mvn -B -f publication-artifact/pom.xml test
```

The Java artifact requires only JUnit at test time. The fixtures are included in the repository. The tests run without model services, a database, or a web server.

| Original Java check | Expected behavior |
| --- | --- |
| Catalog response | Omit lesson content, resources, and learning records. |
| Lesson detail response | Keep ordinary learning resources and suppress raw error-log text and learning records. |
| Lab task response | Return the count of hidden cases with the published task. |

See the [test methods](publication-artifact/src/test/java/com/contest/PublishedLessonViewTest.java) and [artifact notes](publication-artifact/README.md) for the exact scope.

To run the standalone reader, use Python 3 and Node.js 18 or newer. The state tests were verified with Node.js 25.9.0.

```sh
node --test
python3 -m http.server 8000 --bind 127.0.0.1
```

Open [http://127.0.0.1:8000/](http://127.0.0.1:8000/). Move between sections and reload to verify learning progress. Narration uses browser text-to-speech when available.

## Citation and acknowledgments

Use the [software citation](CITATION.cff) to cite this artifact. The repository is available under the [MIT License](LICENSE). The original backend uses Spring Boot. The isolated Java artifact uses JUnit for verification.
