# Student access to a published lesson

The direct lesson page selects the signed-in or guest endpoint. Both paths resolve the project identifier from the teacher-provided link.

`student.html`, lines 1348–1368 in the fused edition.

```js
      async function getPublishedLessonsForCurrentUser() {
        if (!guestMode) {
          return window.AppStore.getPublishedLessons();
        }
        const payload = await requestJson('/public/published-lessons', {
          method: 'GET',
          headers: undefined
        });
        return payload.data && Array.isArray(payload.data.items) ? payload.data.items : [];
      }

      async function getPublishedLessonForCurrentUser(projectId) {
        if (!guestMode) {
          return window.AppStore.getPublishedLesson(projectId);
        }
        const payload = await requestJson('/public/published-lessons/' + encodeURIComponent(projectId), {
          method: 'GET',
          headers: undefined
        });
        return payload.data && payload.data.project ? payload.data.project : null;
      }
```

The signed-in client resolves the lesson detail by project identifier.

`app.js`, lines 536–542 in the fused edition.

```js
  async function getPublishedLesson(id) {
    const payload = await requestJson('/published-lessons/' + encodeURIComponent(id), {
      method: 'GET',
      headers: undefined
    });
    return payload.data && payload.data.project ? payload.data.project : null;
  }
```
