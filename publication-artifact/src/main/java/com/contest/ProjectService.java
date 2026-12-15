package com.contest;

import java.util.ArrayList;
import java.util.List;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.time.Instant;

/** In-memory extract of the fused edition. No web session, database or model is started. */
public final class ProjectService {
    private final Map<String, ProjectRecord> projects = new LinkedHashMap<>();

    // The test supplies fixtures in place of the platform's database initialization.
    ProjectService(ProjectRecord... records) {
        for (ProjectRecord record : records) {
            projects.put(record.getId(), record);
        }
    }

    public synchronized ProjectRecord getProject(String username, String projectId) {
        ProjectRecord record = projects.get(projectId);
        if (record == null) {
            throw new ProjectException("项目不存在");
        }
        String normalized = username == null ? "" : username.trim().toLowerCase();
        if (!normalized.equals(record.getUsername())) {
            throw new ProjectException("无权访问该项目");
        }
        return record;
    }

    public synchronized ProjectRecord publishProject(
            String username,
            String projectId,
            String lessonTitle,
            String lessonIntro,
            String audioUrl,
            String digitalUrl
    ) {
        ProjectRecord record = getProject(username, projectId);
        record.setPublished(true);
        record.setPublishedAt(Instant.now().toString());
        record.setLessonTitle(isBlank(lessonTitle) ? record.getName() : lessonTitle.trim());
        record.setLessonIntro(isBlank(lessonIntro) ? record.getSummary() : lessonIntro.trim());
        if (audioUrl != null) {
            record.setAudioUrl(audioUrl.trim());
        }
        if (digitalUrl != null) {
            record.setDigitalUrl(digitalUrl.trim());
        }
        record.setUpdatedAt(Instant.now().toString());
        projects.put(projectId, record);
        return record;
    }

    public synchronized List<ProjectRecord> listPublishedProjects() {
        List<ProjectRecord> items = new ArrayList<>();
        for (ProjectRecord record : projects.values()) {
            if (record.isPublished()) {
                items.add(record);
            }
        }
        items.sort(Comparator.comparing(ProjectRecord::getPublishedAt, Comparator.nullsLast(String::compareTo)).reversed());
        return items;
    }

    public synchronized List<PublishedLessonView> listPublishedLessonViews() {
        List<PublishedLessonView> items = new ArrayList<>();
        for (ProjectRecord record : listPublishedProjects()) {
            items.add(PublishedLessonView.from(record, false));
        }
        return items;
    }

    public synchronized ProjectRecord getPublishedProject(String projectId) {
        ProjectRecord record = projects.get(projectId);
        if (record == null || !record.isPublished()) {
            throw new ProjectException("智课不存在或尚未发布");
        }
        return record;
    }

    public synchronized PublishedLessonView getPublishedLessonView(String projectId) {
        return PublishedLessonView.from(getPublishedProject(projectId), true);
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    public String buildComputerContext(ProjectRecord record, String preferredResourceId) {
        return buildComputerContext(record, preferredResourceId, true);
    }

    public String buildPublishedComputerContext(ProjectRecord record, String preferredResourceId) {
        return buildComputerContext(record, preferredResourceId, false);
    }

    private String buildComputerContext(
            ProjectRecord record,
            String preferredResourceId,
            boolean includeRawErrorLogs
    ) {
        if (record == null || record.getResources() == null || record.getResources().isEmpty()) {
            return "";
        }
        StringBuilder context = new StringBuilder();
        for (ProjectResource resource : record.getResources()) {
            if (preferredResourceId != null && !preferredResourceId.isBlank()
                    && !preferredResourceId.equals(resource.getId())) {
                continue;
            }
            appendResourceContext(context, resource, includeRawErrorLogs);
        }
        if (context.length() == 0 && preferredResourceId != null && !preferredResourceId.isBlank()) {
            for (ProjectResource resource : record.getResources()) {
                appendResourceContext(context, resource, includeRawErrorLogs);
            }
        }
        return context.length() > 12000 ? context.substring(0, 12000) : context.toString();
    }

    private void appendResourceContext(
            StringBuilder context,
            ProjectResource resource,
            boolean includeRawErrorLogs
    ) {
        context.append("\n【资源：").append(clean(resource.getFileName())).append("】")
                .append("\n类型：").append(clean(resource.getResourceType()))
                .append("，语言：").append(clean(resource.getLanguage()))
                .append("\n结构摘要：").append(clean(resource.getStructuredContent()));
        if (includeRawErrorLogs || !"error_log".equals(resource.getResourceType())) {
            context.append("\n内容：\n").append(clean(resource.getRawContent()));
        } else {
            context.append("\n内容：公开学习模式下已隐藏错误日志原文");
        }
        context.append("\n");
    }

    private static String clean(String value) {
        return value == null ? "" : value.trim();
    }

    public static class ProjectException extends RuntimeException {
        public ProjectException(String message) {
            super(message);
        }
    }

    public static class ProjectRecord {
        private String id;
        private String username;
        private String name;
        private String meta;
        private String createdAt;
        private String updatedAt;
        private String pptRawText;
        private String script;
        private String summary;
        private boolean published;
        private String publishedAt;
        private String lessonTitle;
        private String lessonIntro;
        private String audioUrl;
        private String digitalUrl;
        private String subjectMode = "general";
        private String courseType;
        private String programmingLanguage;
        private String teachingGoal;
        private List<ProjectResource> resources;
        private List<LearningRecord> learningRecords;
        private List<LabTask> labTasks;
        private List<CodeSubmission> codeSubmissions;

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getMeta() {
            return meta;
        }

        public void setMeta(String meta) {
            this.meta = meta;
        }

        public String getCreatedAt() {
            return createdAt;
        }

        public void setCreatedAt(String createdAt) {
            this.createdAt = createdAt;
        }

        public String getUpdatedAt() {
            return updatedAt;
        }

        public void setUpdatedAt(String updatedAt) {
            this.updatedAt = updatedAt;
        }

        public String getPptRawText() {
            return pptRawText;
        }

        public void setPptRawText(String pptRawText) {
            this.pptRawText = pptRawText;
        }

        public String getScript() {
            return script;
        }

        public void setScript(String script) {
            this.script = script;
        }

        public String getSummary() {
            return summary;
        }

        public void setSummary(String summary) {
            this.summary = summary;
        }

        public boolean isPublished() {
            return published;
        }

        public void setPublished(boolean published) {
            this.published = published;
        }

        public String getPublishedAt() {
            return publishedAt;
        }

        public void setPublishedAt(String publishedAt) {
            this.publishedAt = publishedAt;
        }

        public String getLessonTitle() {
            return lessonTitle;
        }

        public void setLessonTitle(String lessonTitle) {
            this.lessonTitle = lessonTitle;
        }

        public String getLessonIntro() {
            return lessonIntro;
        }

        public void setLessonIntro(String lessonIntro) {
            this.lessonIntro = lessonIntro;
        }

        public String getAudioUrl() {
            return audioUrl;
        }

        public void setAudioUrl(String audioUrl) {
            this.audioUrl = audioUrl;
        }

        public String getDigitalUrl() {
            return digitalUrl;
        }

        public void setDigitalUrl(String digitalUrl) {
            this.digitalUrl = digitalUrl;
        }

        public String getSubjectMode() {
            return subjectMode == null || subjectMode.isBlank() ? "general" : subjectMode;
        }

        public void setSubjectMode(String subjectMode) {
            this.subjectMode = subjectMode;
        }

        public boolean isComputerMode() {
            return "computer".equalsIgnoreCase(getSubjectMode());
        }

        public String getCourseType() {
            return courseType;
        }

        public void setCourseType(String courseType) {
            this.courseType = courseType;
        }

        public String getProgrammingLanguage() {
            return programmingLanguage;
        }

        public void setProgrammingLanguage(String programmingLanguage) {
            this.programmingLanguage = programmingLanguage;
        }

        public String getTeachingGoal() {
            return teachingGoal;
        }

        public void setTeachingGoal(String teachingGoal) {
            this.teachingGoal = teachingGoal;
        }

        public List<ProjectResource> getResources() {
            return resources;
        }

        public void setResources(List<ProjectResource> resources) {
            this.resources = resources;
        }

        public List<LearningRecord> getLearningRecords() {
            return learningRecords;
        }

        public void setLearningRecords(List<LearningRecord> learningRecords) {
            this.learningRecords = learningRecords;
        }

        public List<LabTask> getLabTasks() {
            return labTasks;
        }

        public void setLabTasks(List<LabTask> labTasks) {
            this.labTasks = labTasks;
        }

        public List<CodeSubmission> getCodeSubmissions() {
            return codeSubmissions;
        }

        public void setCodeSubmissions(List<CodeSubmission> codeSubmissions) {
            this.codeSubmissions = codeSubmissions;
        }
    }

    public static class PublishedLessonView {
        private String id;
        private String name;
        private String meta;
        private String updatedAt;
        private String pptRawText;
        private String script;
        private String summary;
        private boolean published;
        private String publishedAt;
        private String lessonTitle;
        private String lessonIntro;
        private String audioUrl;
        private String digitalUrl;
        private String subjectMode;
        private String courseType;
        private String programmingLanguage;
        private String teachingGoal;
        private List<PublishedResourceView> resources = new ArrayList<>();
        private List<LearningRecord> learningRecords = new ArrayList<>();
        private List<PublishedLabTaskView> labTasks = new ArrayList<>();

        public static PublishedLessonView from(ProjectRecord record, boolean includeLessonContent) {
            PublishedLessonView view = new PublishedLessonView();
            view.id = record.getId();
            view.name = record.getName();
            view.meta = record.getMeta();
            view.updatedAt = record.getUpdatedAt();
            view.summary = record.getSummary();
            view.published = record.isPublished();
            view.publishedAt = record.getPublishedAt();
            view.lessonTitle = record.getLessonTitle();
            view.lessonIntro = record.getLessonIntro();
            view.subjectMode = record.getSubjectMode();
            view.courseType = record.getCourseType();
            view.programmingLanguage = record.getProgrammingLanguage();
            view.teachingGoal = record.getTeachingGoal();
            if (includeLessonContent) {
                view.pptRawText = record.getPptRawText();
                view.script = record.getScript();
                view.audioUrl = record.getAudioUrl();
                view.digitalUrl = record.getDigitalUrl();
                if (record.getResources() != null) {
                    for (ProjectResource resource : record.getResources()) {
                        view.resources.add(PublishedResourceView.from(resource));
                    }
                }
                if (record.getLabTasks() != null) {
                    for (LabTask task : record.getLabTasks()) {
                        if (task.isPublished()) {
                            view.labTasks.add(PublishedLabTaskView.from(task));
                        }
                    }
                }
            }
            return view;
        }

        public String getId() { return id; }
        public String getName() { return name; }
        public String getMeta() { return meta; }
        public String getUpdatedAt() { return updatedAt; }
        public String getPptRawText() { return pptRawText; }
        public String getScript() { return script; }
        public String getSummary() { return summary; }
        public boolean isPublished() { return published; }
        public String getPublishedAt() { return publishedAt; }
        public String getLessonTitle() { return lessonTitle; }
        public String getLessonIntro() { return lessonIntro; }
        public String getAudioUrl() { return audioUrl; }
        public String getDigitalUrl() { return digitalUrl; }
        public String getSubjectMode() { return subjectMode; }
        public String getCourseType() { return courseType; }
        public String getProgrammingLanguage() { return programmingLanguage; }
        public String getTeachingGoal() { return teachingGoal; }
        public List<PublishedResourceView> getResources() { return resources; }
        public List<LearningRecord> getLearningRecords() { return learningRecords; }
        public List<PublishedLabTaskView> getLabTasks() { return labTasks; }
    }

    public static class PublishedResourceView {
        private String id;
        private String resourceType;
        private String fileName;
        private String language;
        private String rawContent;
        private String structuredContent;

        public static PublishedResourceView from(ProjectResource resource) {
            PublishedResourceView view = new PublishedResourceView();
            view.id = resource.getId();
            view.resourceType = resource.getResourceType();
            view.fileName = resource.getFileName();
            view.language = resource.getLanguage();
            view.structuredContent = resource.getStructuredContent();
            view.rawContent = "error_log".equals(resource.getResourceType()) ? "" : resource.getRawContent();
            return view;
        }

        public String getId() { return id; }
        public String getResourceType() { return resourceType; }
        public String getFileName() { return fileName; }
        public String getLanguage() { return language; }
        public String getRawContent() { return rawContent; }
        public String getStructuredContent() { return structuredContent; }
    }

    public static class LearningRecord {
        private String id;
        private String learnerUsername;
        private String currentSectionId;
        private double progressPercent;
        private String question;
        private String answer;
        private String understandingLevel;
        private String action;
        private String questionType;
        private String resourceId;
        private String errorType;
        private String hintLevel;
        private boolean resolved;
        private String createdAt;

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public String getLearnerUsername() {
            return learnerUsername;
        }

        public void setLearnerUsername(String learnerUsername) {
            this.learnerUsername = learnerUsername;
        }

        public String getCurrentSectionId() {
            return currentSectionId;
        }

        public void setCurrentSectionId(String currentSectionId) {
            this.currentSectionId = currentSectionId;
        }

        public double getProgressPercent() {
            return progressPercent;
        }

        public void setProgressPercent(double progressPercent) {
            this.progressPercent = progressPercent;
        }

        public String getQuestion() {
            return question;
        }

        public void setQuestion(String question) {
            this.question = question;
        }

        public String getAnswer() {
            return answer;
        }

        public void setAnswer(String answer) {
            this.answer = answer;
        }

        public String getUnderstandingLevel() {
            return understandingLevel;
        }

        public void setUnderstandingLevel(String understandingLevel) {
            this.understandingLevel = understandingLevel;
        }

        public String getAction() {
            return action;
        }

        public void setAction(String action) {
            this.action = action;
        }

        public String getQuestionType() {
            return questionType;
        }

        public void setQuestionType(String questionType) {
            this.questionType = questionType;
        }

        public String getResourceId() {
            return resourceId;
        }

        public void setResourceId(String resourceId) {
            this.resourceId = resourceId;
        }

        public String getErrorType() {
            return errorType;
        }

        public void setErrorType(String errorType) {
            this.errorType = errorType;
        }

        public String getHintLevel() {
            return hintLevel;
        }

        public void setHintLevel(String hintLevel) {
            this.hintLevel = hintLevel;
        }

        public boolean isResolved() {
            return resolved;
        }

        public void setResolved(boolean resolved) {
            this.resolved = resolved;
        }

        public String getCreatedAt() {
            return createdAt;
        }

        public void setCreatedAt(String createdAt) {
            this.createdAt = createdAt;
        }
    }

    public static class PublishedLabTaskView {
        private String id;
        private String title;
        private String description;
        private String language;
        private String judgeMode;
        private String starterCode;
        private String sampleInput;
        private String sampleOutput;
        private int timeLimitMs;
        private int testCaseCount;

        public static PublishedLabTaskView from(LabTask task) {
            PublishedLabTaskView view = new PublishedLabTaskView();
            view.id = task.getId();
            view.title = task.getTitle();
            view.description = task.getDescription();
            view.language = task.getLanguage();
            view.judgeMode = task.getJudgeMode();
            view.starterCode = task.getStarterCode();
            view.sampleInput = task.getSampleInput();
            view.sampleOutput = task.getSampleOutput();
            view.timeLimitMs = task.getTimeLimitMs();
            view.testCaseCount = task.getTestCases() == null ? 0 : task.getTestCases().size();
            return view;
        }

        public String getId() { return id; }
        public String getTitle() { return title; }
        public String getDescription() { return description; }
        public String getLanguage() { return language; }
        public String getJudgeMode() { return judgeMode; }
        public String getStarterCode() { return starterCode; }
        public String getSampleInput() { return sampleInput; }
        public String getSampleOutput() { return sampleOutput; }
        public int getTimeLimitMs() { return timeLimitMs; }
        public int getTestCaseCount() { return testCaseCount; }
    }

    public static class LabTask {
        private String id;
        private String title;
        private String description;
        private String language;
        private String judgeMode = "io";
        private String starterCode;
        private String sampleInput;
        private String sampleOutput;
        private int timeLimitMs = 2000;
        private boolean published = true;
        private String createdAt;
        private List<LabTestCase> testCases;

        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public String getLanguage() { return language; }
        public void setLanguage(String language) { this.language = language; }
        public String getJudgeMode() { return judgeMode; }
        public void setJudgeMode(String judgeMode) { this.judgeMode = judgeMode; }
        public String getStarterCode() { return starterCode; }
        public void setStarterCode(String starterCode) { this.starterCode = starterCode; }
        public String getSampleInput() { return sampleInput; }
        public void setSampleInput(String sampleInput) { this.sampleInput = sampleInput; }
        public String getSampleOutput() { return sampleOutput; }
        public void setSampleOutput(String sampleOutput) { this.sampleOutput = sampleOutput; }
        public int getTimeLimitMs() { return timeLimitMs; }
        public void setTimeLimitMs(int timeLimitMs) { this.timeLimitMs = timeLimitMs; }
        public boolean isPublished() { return published; }
        public void setPublished(boolean published) { this.published = published; }
        public String getCreatedAt() { return createdAt; }
        public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
        public List<LabTestCase> getTestCases() { return testCases; }
        public void setTestCases(List<LabTestCase> testCases) { this.testCases = testCases; }
    }

    public static class LabTestCase {
        private String id;
        private String inputText;
        private String expectedOutput;
        private int sortOrder;

        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
        public String getInputText() { return inputText; }
        public void setInputText(String inputText) { this.inputText = inputText; }
        public String getExpectedOutput() { return expectedOutput; }
        public void setExpectedOutput(String expectedOutput) { this.expectedOutput = expectedOutput; }
        public int getSortOrder() { return sortOrder; }
        public void setSortOrder(int sortOrder) { this.sortOrder = sortOrder; }
    }

    public static class CodeSubmission {
        private String id;
        private String taskId;
        private String learnerUsername;
        private String language;
        private String sourceCode;
        private String status;
        private int score;
        private int passedCases;
        private int totalCases;
        private String outputText;
        private String errorText;
        private long durationMs;
        private String createdAt;

        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
        public String getTaskId() { return taskId; }
        public void setTaskId(String taskId) { this.taskId = taskId; }
        public String getLearnerUsername() { return learnerUsername; }
        public void setLearnerUsername(String learnerUsername) { this.learnerUsername = learnerUsername; }
        public String getLanguage() { return language; }
        public void setLanguage(String language) { this.language = language; }
        public String getSourceCode() { return sourceCode; }
        public void setSourceCode(String sourceCode) { this.sourceCode = sourceCode; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public int getScore() { return score; }
        public void setScore(int score) { this.score = score; }
        public int getPassedCases() { return passedCases; }
        public void setPassedCases(int passedCases) { this.passedCases = passedCases; }
        public int getTotalCases() { return totalCases; }
        public void setTotalCases(int totalCases) { this.totalCases = totalCases; }
        public String getOutputText() { return outputText; }
        public void setOutputText(String outputText) { this.outputText = outputText; }
        public String getErrorText() { return errorText; }
        public void setErrorText(String errorText) { this.errorText = errorText; }
        public long getDurationMs() { return durationMs; }
        public void setDurationMs(long durationMs) { this.durationMs = durationMs; }
        public String getCreatedAt() { return createdAt; }
        public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
    }

    public static class ProjectResource {
        private String id;
        private String resourceType;
        private String fileName;
        private String language;
        private String rawContent;
        private String structuredContent;
        private String createdAt;

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public String getResourceType() {
            return resourceType;
        }

        public void setResourceType(String resourceType) {
            this.resourceType = resourceType;
        }

        public String getFileName() {
            return fileName;
        }

        public void setFileName(String fileName) {
            this.fileName = fileName;
        }

        public String getLanguage() {
            return language;
        }

        public void setLanguage(String language) {
            this.language = language;
        }

        public String getRawContent() {
            return rawContent;
        }

        public void setRawContent(String rawContent) {
            this.rawContent = rawContent;
        }

        public String getStructuredContent() {
            return structuredContent;
        }

        public void setStructuredContent(String structuredContent) {
            this.structuredContent = structuredContent;
        }

        public String getCreatedAt() {
            return createdAt;
        }

        public void setCreatedAt(String createdAt) {
            this.createdAt = createdAt;
        }
    }
}
