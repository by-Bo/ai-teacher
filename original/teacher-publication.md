# Teacher publication

The teacher workspace sends the publication request and offers the student learning link.

`workspace.html`, lines 3399–3440 in the fused edition.

```js
  publishLessonBtn.addEventListener('click', async () => {
    if (!projectId) {
      notify('请先从“我的项目”进入工作台，再进行智课发布。', 'err');
      return;
    }
    if (!currentScript.trim()) {
      notify('请先生成讲稿后再发布。', 'err');
      return;
    }
    publishLessonBtn.disabled = true;
    setPublishStatus('正在发布智课...');
    try {
      const project = await window.AppStore.publishProject(projectId, {
        lessonTitle: lessonTitleInput.value.trim(),
        lessonIntro: lessonIntroInput.value.trim(),
        audioUrl: lessonAudioInput.value.trim(),
        digitalUrl: currentProject && currentProject.digitalUrl ? currentProject.digitalUrl : ''
      });
      currentProject = project;
      syncProjectHeader();
      syncPublishBox();
    } catch (err) {
      setPublishStatus(err.message || '智课发布失败', 'err');
    } finally {
      publishLessonBtn.disabled = !currentScript.trim();
    }
  });

  copyStudentLinkBtn.addEventListener('click', async () => {
    if (!currentProject || !currentProject.published) return;
    const link = `${location.origin}/student.html?projectId=${encodeURIComponent(currentProject.id)}`;
    try {
      await navigator.clipboard.writeText(link);
      const rawText = copyStudentLinkBtn.textContent;
      copyStudentLinkBtn.textContent = '已复制学习链接';
      setTimeout(() => {
        copyStudentLinkBtn.textContent = rawText;
      }, 1400);
    } catch (err) {
      notify('复制失败，请手动复制学生学习页链接。', 'err');
    }
  });
```

The host API client encodes the project identifier before calling the publish endpoint.

`app.js`, lines 518–526 in the fused edition.

```js
  async function publishProject(id, payload) {
    const ret = await requestJson('/projects-api/' + encodeURIComponent(id) + '/publish', {
      method: 'POST',
      body: JSON.stringify(payload || {})
    });
    const title = payload && payload.lessonTitle ? payload.lessonTitle : id;
    addHistory('publish', '发布智课', title);
    return ret.data && ret.data.project ? ret.data.project : null;
  }
```
