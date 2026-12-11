package com.contest;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PublishedLessonViewTest {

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
    }

    @Test
    void reproducesResponseExposureTable() {
        ProjectService.ProjectRecord record = sampleProject();
        ProjectService.PublishedLessonView catalog = ProjectService.PublishedLessonView.from(record, false);
        ProjectService.PublishedLessonView detail = ProjectService.PublishedLessonView.from(record, true);

        List<Long> lessonText = List.of(
                countPresent(record.getPptRawText(), record.getScript()),
                countPresent(catalog.getPptRawText(), catalog.getScript()),
                countPresent(detail.getPptRawText(), detail.getScript()));
        List<Integer> learnerRecords = List.of(
                record.getLearningRecords().size(),
                catalog.getLearningRecords().size(),
                detail.getLearningRecords().size());
        List<Long> rawErrorLogs = List.of(
                record.getResources().stream().filter(item -> hasRawErrorLog(item.getResourceType(), item.getRawContent())).count(),
                catalog.getResources().stream().filter(item -> hasRawErrorLog(item.getResourceType(), item.getRawContent())).count(),
                detail.getResources().stream().filter(item -> hasRawErrorLog(item.getResourceType(), item.getRawContent())).count());

        assertEquals(List.of(2L, 0L, 2L), lessonText);
        assertEquals(List.of(1, 0, 0), learnerRecords);
        assertEquals(List.of(1L, 0L, 0L), rawErrorLogs);

        System.out.println("| Field or entry present | Raw project record | Student catalog | Student detail |");
        System.out.println("| --- | ---: | ---: | ---: |");
        printRow("Lesson text fields (slides and script)", lessonText);
        printRow("Learner records", learnerRecords);
        printRow("Entries containing raw error-log text", rawErrorLogs);
    }

    private static long countPresent(String... fields) {
        return Stream.of(fields).filter(value -> value != null && !value.isBlank()).count();
    }

    private static boolean hasRawErrorLog(String type, String content) {
        return "error_log".equals(type) && content != null && !content.isBlank();
    }

    private static void printRow(String label, List<? extends Number> counts) {
        System.out.printf("| %s | %d | %d | %d |%n", label, counts.get(0), counts.get(1), counts.get(2));
    }

    private ProjectService.ProjectRecord sampleProject() {
        ProjectService.ProjectResource source = new ProjectService.ProjectResource();
        source.setId("source");
        source.setResourceType("source_code");
        source.setFileName("Demo.java");
        source.setRawContent("public class Demo {}");

        ProjectService.ProjectResource log = new ProjectService.ProjectResource();
        log.setId("log");
        log.setResourceType("error_log");
        log.setFileName("server.log");
        log.setRawContent("synthetic diagnostic text");
        log.setStructuredContent("NullPointerException");

        ProjectService.LearningRecord learning = new ProjectService.LearningRecord();
        learning.setLearnerUsername("student-a");
        learning.setQuestion("为什么报错？");

        ProjectService.ProjectRecord record = new ProjectService.ProjectRecord();
        record.setId("project");
        record.setPptRawText("private ppt");
        record.setScript("private script");
        record.setResources(List.of(source, log));
        record.setLearningRecords(List.of(learning));
        return record;
    }
}
