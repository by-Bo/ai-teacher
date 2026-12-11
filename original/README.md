# Fused edition source reference

The Java host serves the teacher workspace at `/workspace.html`. A teacher can publish an existing project and copy a link to `/student.html?projectId=…`. This lesson page reads the same project through the student-facing API.

The student portal also has a Vue SPA. The host forwards `/student/home`, `/student/course-center`, and `/student/course-study` to `zhixueti-spa.html`. Those portal routes are distinct from the direct lesson link in the teacher workspace. In the reviewed fused edition, the SPA entry loads compiled frontend assets. The host can proxy platform API requests to a separate Python service.

The files in this directory are original source excerpts from the fused edition. They are intended for code review; running the complete platform requires its surrounding application and services. The student reader at the repository root is a separate, runnable demo.
