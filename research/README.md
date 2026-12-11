# Research overview · Evidence in courseware question answering

**Status:** Unpublished manuscript.

## Research question

When a learner asks a question while viewing a course slide, supplementary reading can provide relevant background. The answer still needs to address the material the learner is looking at and make its sources traceable. This work studies how to evaluate both properties in courseware question answering.

## Evaluation design

| Dimension | What is checked |
| --- | --- |
| Lesson grounding | Whether the material visible to the learner is available to support the answer. |
| Supplementary evidence | Whether relevant course references are available alongside the lesson material. |
| Answer coverage | How many expected points the answer addresses with supporting evidence. |
| Source traceability | Whether references can be traced to the evidence that supports each answer. |

The study compares configurations across course materials and model backends. These dimensions separate evidence availability from how well the generated answer uses and cites that evidence.

## Related software artifact

The [Java publication artifact](../publication-artifact/) is the reproducible systems component in this repository. It tests the data visible to a learner when a teacher publishes a lesson. See the [teacher and student source excerpts](../original/) for the corresponding application flow.
