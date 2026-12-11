# AI Teacher · 智课共生

AI Teacher turns course slides into a student learning workspace. A learner can move between sections, read or listen to the current slide, and return to their saved position.

**This repository contains a standalone student-side demo** maintained by Boyang Hu, the AI Teacher project lead. The demo uses a synthetic lesson and local browser progress. The practice prompts and answers are authored examples. Narration uses browser text-to-speech when available.

## Run the demo

From the repository root, serve the folder with Python 3:

```sh
python3 -m http.server 8000 --bind 127.0.0.1
```

Open [the student workspace](http://127.0.0.1:8000/). Try moving to another section, reloading to resume, and revealing its practice answer. An API key and a database are unnecessary for the demo.

## Code and tests

| File | What to review |
| --- | --- |
| [Student workspace](src/app.mjs) | Section navigation, narration, and rendering the current lesson state. |
| [Study state](src/study-state.mjs) | Slide segmentation and progress handling adapted from the platform's student course reader. A shortened lesson clamps the saved section, and a blocked browser store still allows navigation. |
| [State tests](test/study-state.test.mjs) | Source slide numbering, fallback text, per-lesson progress, reset behavior, and blocked storage. |

Use Node.js 18 or later to run the tests:

```sh
node --test
```

## My contributions

I led the AI Teacher project and worked on the Java/Spring Boot workflows that turn teacher materials into lessons students can open and navigate. This demo shows one part of that handoff: preserving the course structure and resuming the learner's place. [Cadence Campus](https://github.com/by-Bo/cadence-campus-open) is my companion sample for backend engineering and integration tests.
