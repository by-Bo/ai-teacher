// Adapted from the AI Teacher student course reader (student/course-study.js).
const PROGRESS_KEY = 'ai_teacher_public_demo_progress_v1';

function loadProgressMap(storage) {
  try {
    const parsed = JSON.parse(storage.getItem(PROGRESS_KEY) || '{}');
    if (parsed && typeof parsed === 'object' && !Array.isArray(parsed)) {
      return Object.assign(Object.create(null), parsed);
    }
  } catch {
    // A blocked store or stale value should not prevent the lesson from opening.
  }
  return Object.create(null);
}

function saveProgressMap(storage, map) {
  try {
    storage.setItem(PROGRESS_KEY, JSON.stringify(map));
  } catch {
    // Navigation still works for the current session when storage is blocked.
  }
}

export function clampSection(index, total) {
  return Number.isInteger(index) ? Math.max(0, Math.min(index, total - 1)) : 0;
}

export function getLocalProgress(storage, lessonId, total) {
  const item = loadProgressMap(storage)[lessonId];
  return item ? clampSection(item.index, total) : 0;
}

export function setLocalProgress(storage, lessonId, index, total) {
  const map = loadProgressMap(storage);
  map[lessonId] = { index: clampSection(index, total) };
  saveProgressMap(storage, map);
}

export function clearLocalProgress(storage, lessonId) {
  const map = loadProgressMap(storage);
  delete map[lessonId];
  saveProgressMap(storage, map);
}

export function extractSlides(rawText) {
  const text = String(rawText || '').trim();
  const slides = [];
  let current = null;

  for (const row of text.split(/\r?\n/)) {
    const line = row.trim();
    const header = line.match(/^===\s*第(\d+)页\s*===$/);
    if (header) {
      if (current) slides.push(current);
      current = { page: Number(header[1]), lines: [] };
    } else if (current && line) {
      current.lines.push(line);
    }
  }

  if (current) slides.push(current);
  if (!slides.length && text) {
    slides.push({ page: 1, lines: text.split(/\r?\n/).filter(Boolean) });
  }
  return slides;
}
