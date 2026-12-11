# AI Teacher · 智课共生

AI Teacher is an educational software project that turns instructor materials into interactive lessons. I led the project and worked on the Java/Spring Boot workflows connecting lesson creation, publication, and student learning.

## Original teacher-to-student implementation

The source excerpts below come from the fused application. They trace the same project identifier from the teacher workspace to the learning page.

| Source | Engineering behavior |
| --- | --- |
| [Teacher workspace and API client](original/teacher-publication.md) | Publish a lesson from an existing project and create its student link. |
| [Student lesson loader](original/student-lesson.md) | Read the matching published lesson through a signed-in or guest endpoint. |
| [Spring Boot publication boundary](original/publication-backend.md) | Check the publishing role, reject unpublished records on the student endpoint, and project data into a student-facing view. |
| [Original Java test excerpts](original/publication-tests.md) | Check that list responses omit content and learning records, public resources hide raw error logs, and hidden lab cases remain private. |

The original Vue student portal is a separate frontend entry point in the fused application. [Entry-point notes](original/README.md) explain its relationship to the course learning page.

## Standalone student reader demo

This repository also includes a small reader **adapted from the project's course-reader logic**. It uses a synthetic lesson, local browser progress, and authored practice questions. The original implementation excerpts above are the code review entry point for the teacher-to-student workflow.

From the repository root:

```sh
python3 -m http.server 8000 --bind 127.0.0.1
```

Open [the student reader](http://127.0.0.1:8000/). Move to another section and reload to test progress restoration. Narration uses browser text-to-speech when available.

Run `node --test` with Node.js 18 or later for the [reader demo tests](test/study-state.test.mjs). See the [source reference](original/README.md) for the scope of the original excerpts.
