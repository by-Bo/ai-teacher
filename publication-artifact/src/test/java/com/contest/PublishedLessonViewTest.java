package com.contest;

import org.junit.jupiter.api.Test;

import java.util.List;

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
