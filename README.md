# AI Teacher · 智课共生

![Java 17](https://img.shields.io/badge/Java-17-475569) [![License: MIT](https://img.shields.io/badge/License-MIT-475569)](LICENSE) [![Manuscript: unpublished](https://img.shields.io/badge/Manuscript-unpublished-475569)](research/README.md)

```mermaid
flowchart LR
    Teacher["Teacher workspace"] -->|"Publish project"| API["Role-checked publication"]
    API -->|"Released project"| View["Student response projection"]
    View -->|"Catalog or lesson detail"| Student["Student workspace"]
```

[中文项目说明与运行步骤](docs/lesson-workflow.zh-CN.md) · [Publication and Q&A tests](publication-artifact/README.md)

## Abstract / Overview

Instructor-authored course projects combine lesson materials, learning records, and diagnostic data. Returning the original project record would make more fields available than the student catalog or lesson page needs. AI Teacher preserves the project identifier across publication and applies a different student response projection for each view. In the public synthetic fixture, the lesson-detail projection retains both lesson text fields while reducing exposed learner records and entries containing raw error-log text from one each to zero. These counts describe the software artifact. See the [unpublished study overview](research/README.md) for the courseware question-answering research.

## Key Contributions / My Role

- Led the project and worked on the Java/Spring Boot workflow connecting teacher-authored lessons, publication, and student access.
- Integrated the teacher's publishing action and generated lesson link with the student-side lookup for the matching project. [Teacher source](original/teacher-publication.md) · [Student source](original/student-lesson.md)
- Worked on the role-aware publication API and the student-facing response projection. [Original backend](original/publication-backend.md) · [Runnable Java source](publication-artifact/src/main/java/com/contest/ProjectService.java)

## Repository Structure

```text
publication-artifact/
  pom.xml                 Java build and pinned test dependencies
  src/main/java/          Publication, student views and Q&A resource context
  src/test/java/          Workflow tests and response exposure comparison
docs/                     Illustrated workflow and reproduction guide in Chinese
original/                 Source excerpts for publishing and student lookup
research/                 Public overview of the unpublished study
src/ and index.html       Standalone student reader
test/                     Reader state and progress checks
CITATION.cff              Software citation metadata
```

[`reproducesResponseExposureTable`](publication-artifact/src/test/java/com/contest/PublishedLessonViewTest.java#L61) reproduces the table below. The [research overview](research/README.md) records the manuscript's publication status.

## Reproducibility & Quick Start

**JDK 17 and Maven.** Verified on macOS 26.2 (arm64) with OpenJDK 17.0.20.1 and Maven 3.9.14. The [POM](publication-artifact/pom.xml) pins the Java artifact dependencies. All inputs are small synthetic fixtures included in the tests.

```sh
mvn -B -f publication-artifact/pom.xml test
```

The tests start with a draft, check who can publish it, and use the catalog ID to open the published lesson. They also check which resource text reaches the public question context. These checks run in memory without a model or database. The standalone reader below uses its own sample lesson.

#### Response exposure comparison

Counts present in one synthetic fixture. The raw project record is the unfiltered reference and the two student columns are produced by the original Java projection.

| Field or entry present | Raw project record | Student catalog | Student detail |
| --- | ---: | ---: | ---: |
| Lesson text fields (slides and script) | 2 | 0 | 2 |
| Learner records | 1 | 0 | 0 |
| Entries containing raw error-log text | 1 | 0 | 0 |

To reproduce just this table:

```sh
mvn -B -f publication-artifact/pom.xml \
  '-Dtest=PublishedLessonViewTest#reproducesResponseExposureTable' test
```

For the standalone reader, run `node --test` (verified with Node.js 25.9.0) and serve the repository with `python3 -m http.server 8000 --bind 127.0.0.1`. Open [http://127.0.0.1:8000/](http://127.0.0.1:8000/) to navigate the synthetic lesson and verify progress restoration.

## Citation, License & Acknowledgments

Use [`CITATION.cff`](CITATION.cff) to cite the software artifact. The repository is released under the [MIT License](LICENSE). The original application uses Spring Boot, and the runnable Java checks use JUnit.
