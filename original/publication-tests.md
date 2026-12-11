# Original publication view tests

Selected tests from the fused application. The fixtures are synthetic.

`PublishedLessonViewTest.java`, lines 13–35 in the fused edition.

```java
    @Test
    void listViewDoesNotExposeLessonContentOrLearningRecords() {
        ProjectService.ProjectRecord record = sampleProject();

        ProjectService.PublishedLessonView view = ProjectService.PublishedLessonView.from(record, false);

        assertNull(view.getPptRawText());
        assertNull(view.getScript());
        assertTrue(view.getResources().isEmpty());
        assertTrue(view.getLearningRecords().isEmpty());
    }

    @Test
    void detailViewHidesRawErrorLogs() {
        ProjectService.ProjectRecord record = sampleProject();

        ProjectService.PublishedLessonView view = ProjectService.PublishedLessonView.from(record, true);

        assertEquals(2, view.getResources().size());
        assertEquals("public class Demo {}", view.getResources().get(0).getRawContent());
        assertEquals("", view.getResources().get(1).getRawContent());
        assertTrue(view.getLearningRecords().isEmpty());
    }
```

`PublishedLessonViewTest.java`, lines 49–66 in the fused edition.

```java
    @Test
    void publishedTaskViewDoesNotExposeHiddenCases() {
        ProjectService.ProjectRecord record = sampleProject();
        ProjectService.LabTask task = new ProjectService.LabTask();
        task.setId("task");
        task.setTitle("求和");
        task.setLanguage("Java");
        task.setPublished(true);
        ProjectService.LabTestCase hidden = new ProjectService.LabTestCase();
        hidden.setInputText("100 250");
        hidden.setExpectedOutput("350");
        task.setTestCases(List.of(hidden));
        record.setLabTasks(List.of(task));

        ProjectService.PublishedLessonView view = ProjectService.PublishedLessonView.from(record, true);

        assertEquals(1, view.getLabTasks().size());
        assertEquals(1, view.getLabTasks().get(0).getTestCaseCount());
```
