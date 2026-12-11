import assert from 'node:assert/strict';
import { test } from 'node:test';
import { clearLocalProgress, extractSlides, getLocalProgress, setLocalProgress } from '../src/study-state.mjs';

function useStorage() {
  const data = new Map();
  return { getItem: (key) => data.get(key), setItem: (key, value) => data.set(key, value) };
}

test('preserves source slide numbers and line order', () => {
  assert.deepEqual(extractSlides('=== 第2页 ===\r\nTitle\r\nDetail\r\n=== 第7页 ===\r\nNext'), [
    { page: 2, lines: ['Title', 'Detail'] },
    { page: 7, lines: ['Next'] },
  ]);
});

test('handles unsegmented and empty lesson text', () => {
  assert.deepEqual(extractSlides('Introduction\nObjectives'), [{ page: 1, lines: ['Introduction', 'Objectives'] }]);
  assert.deepEqual(extractSlides('  '), []);
});

test('restores progress by lesson and bounds the index after a lesson shrinks', () => {
  const storage = useStorage();
  setLocalProgress(storage, 'A', 4, 5);
  setLocalProgress(storage, 'B', 2, 5);
  assert.equal(getLocalProgress(storage, 'A', 5), 4);
  assert.equal(getLocalProgress(storage, 'A', 3), 2);
  assert.equal(getLocalProgress(storage, 'B', 5), 2);
});

test('reset only clears the selected lesson', () => {
  const storage = useStorage();
  setLocalProgress(storage, 'A', 3, 5);
  setLocalProgress(storage, 'B', 2, 5);
  clearLocalProgress(storage, 'A');
  assert.equal(getLocalProgress(storage, 'A', 5), 0);
  assert.equal(getLocalProgress(storage, 'B', 5), 2);
});

test('unavailable storage does not interrupt navigation', () => {
  const blocked = {
    getItem() { throw new Error('Storage blocked'); },
    setItem() { throw new Error('Storage blocked'); },
  };
  assert.doesNotThrow(() => setLocalProgress(blocked, 'A', 3, 5));
  assert.equal(getLocalProgress(blocked, 'A', 5), 0);
});
