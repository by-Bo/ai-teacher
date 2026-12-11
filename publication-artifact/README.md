# Lesson publication artifact

This module exercises the original student-facing publication projection without starting the teaching platform.

```sh
mvn -B -f publication-artifact/pom.xml test
```

Use JDK 17. Run the command from the repository root.

The [Java source](src/main/java/com/contest/ProjectService.java) contains the unchanged publication view classes and the data types they use, extracted from `src/main/java/com/contest/ProjectService.java` in the fused edition. The enclosing class is a small artifact wrapper. The original web entry points remain visible in the [backend source excerpts](../original/publication-backend.md).

The [JUnit suite](src/test/java/com/contest/PublishedLessonViewTest.java) carries over the three projection checks from the original `PublishedLessonViewTest`. A fourth test compares the raw record with the two student views and prints the Markdown table in the project README. The fixtures are synthetic. The source suite's question-context test requires the original platform services and is outside this module.
