# Publication and student-facing data

## Publish an existing project

`ProjectController.java`, lines 135–156 in the fused edition.

```java
    @PostMapping("/projects-api/{projectId}/publish")
    public ResponseEntity<ApiResponse<Map<String, Object>>> publishProject(
            @CookieValue(value = AUTH_COOKIE, required = false) String sessionId,
            @PathVariable String projectId,
            @RequestBody Map<String, String> request
    ) {
        AuthService.AuthUserView user = requireUser(sessionId, AuthService.ROLE_TEACHER, AuthService.ROLE_ADMIN);
        if (user == null) {
            return forbiddenOrUnauthorized(sessionId, AuthService.ROLE_TEACHER, AuthService.ROLE_ADMIN);
        }
        ProjectService.ProjectRecord record = projectService.publishProject(
                user.getUsername(),
                projectId,
                request.get("lessonTitle"),
                request.get("lessonIntro"),
                request.get("audioUrl"),
                request.get("digitalUrl")
        );
        Map<String, Object> data = new HashMap<>();
        data.put("project", record);
        return ResponseEntity.ok(ApiResponse.success("智课发布成功", data));
    }
```

## Refuse unpublished lessons

`ProjectService.java`, lines 240–250 in the fused edition.

```java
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
```

## Project a lesson into the student-facing view

`ProjectService.java`, lines 857–891 in the fused edition.

```java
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
```

## Filter raw error logs and hidden test cases

`ProjectService.java`, lines 923–932 in the fused edition.

```java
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
```

`ProjectService.java`, lines 1083–1096 in the fused edition.

```java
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
```
