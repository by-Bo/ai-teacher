import { lesson } from './lesson.mjs';
import { clampSection, clearLocalProgress, extractSlides, getLocalProgress, setLocalProgress } from './study-state.mjs';

const byId = (id) => document.getElementById(id);
const slides = extractSlides(lesson.slides);
let storage;
try {
  storage = window.localStorage;
} catch {
  // Storage access can be blocked by browser settings.
}
let selected = getLocalProgress(storage, lesson.id, slides.length);
const sectionButtons = slides.map((slide, index) => {
  const button = document.createElement('button');
  button.type = 'button';
  button.className = 'section-button';
  const number = document.createElement('span');
  number.className = 'section-index';
  number.textContent = String(index + 1).padStart(2, '0');
  button.append(number, (slide.lines[0] || 'Section'));
  button.addEventListener('click', () => navigate(index));
  return button;
});
byId('sections').replaceChildren(...sectionButtons);
byId('lesson-name').textContent = lesson.title;

function render() {
  const [title, intro, ...points] = slides[selected].lines;
  const [prompt, answer] = lesson.practice[selected];
  byId('section-number').textContent = `Section ${selected + 1} of ${slides.length}`;
  byId('slide-title').textContent = title;
  byId('slide-intro').textContent = intro;
  byId('slide-points').replaceChildren(...points.map((point) => {
    const item = document.createElement('li');
    item.textContent = point;
    return item;
  }));
  byId('practice').open = false;
  byId('prompt').textContent = prompt;
  byId('answer').textContent = answer;

  for (const [index, button] of sectionButtons.entries()) {
    if (index === selected) button.setAttribute('aria-current', 'step');
    else button.removeAttribute('aria-current');
  }
  const progress = Math.round(((selected + 1) / slides.length) * 100);
  byId('progress').value = progress;
  byId('progress-label').textContent = `Lesson progress · ${progress}%`;
  byId('previous').disabled = selected === 0;
  byId('next').disabled = selected === slides.length - 1;
}

function navigate(index) {
  window.speechSynthesis?.cancel();
  selected = clampSection(index, slides.length);
  setLocalProgress(storage, lesson.id, selected, slides.length);
  render();
}

byId('previous').addEventListener('click', () => navigate(selected - 1));
byId('next').addEventListener('click', () => navigate(selected + 1));
byId('reset').addEventListener('click', () => {
  window.speechSynthesis?.cancel();
  selected = 0;
  clearLocalProgress(storage, lesson.id);
  render();
});

if ('speechSynthesis' in window && 'SpeechSynthesisUtterance' in window) {
  const listen = byId('listen');
  listen.hidden = false;
  listen.addEventListener('click', () => {
    window.speechSynthesis.cancel();
    const narration = new SpeechSynthesisUtterance(slides[selected].lines.join('. '));
    narration.lang = 'en-US';
    window.speechSynthesis.speak(narration);
  });
}

render();
