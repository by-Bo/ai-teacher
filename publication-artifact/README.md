# Lesson publication and question context

Run from the repository root with JDK 17 and Maven.

```sh
mvn -B -f publication-artifact/pom.xml test
```

## What the tests cover

| Scenario | Expected behavior |
| --- | --- |
| A teacher publishes a draft | The draft is absent from the catalog. A different owner cannot publish it. The owner publishes it and the same ID opens the student detail. |
| A student opens the catalog or lesson | Only the detail includes slides and script. Neither view copies learning records. A published task exposes the test count. |
| A student asks about an error log | The public resource context keeps the structured summary and replaces the raw log with a notice. The internal context retains the raw log in the synthetic control. |
| The requested resource ID is unknown | The context includes all project resources and still suppresses raw error logs. |

To run just the public question-context check:

```sh
mvn -B -f publication-artifact/pom.xml \
  '-Dtest=PublishedLessonViewTest#publicQuestionContextHidesRawErrorLogs' test
```

## Source and scope

[ProjectService.java](src/main/java/com/contest/ProjectService.java) extracts the fused edition's project ownership check, publication methods, student views and resource-context builders. An in-memory constructor seeds the project map and the database write in `publishProject` is omitted. The [controller excerpts](../original/publication-backend.md) show where the platform checks the user's role. The tests exercise the service directly, so they do not verify HTTP authentication or persistence.

[PublishedLessonViewTest.java](src/test/java/com/contest/PublishedLessonViewTest.java) includes the original projection checks, an adapted public question-context test, the response exposure table, and additional checks for publishing and resource fallback. All fixtures are synthetic.

The log rule applies to `rawContent` on resources typed `error_log`. The builder still includes structured summaries and other resource types. These tests make no claim about filtering arbitrary sensitive text from those fields or about the accuracy of generated answers.
