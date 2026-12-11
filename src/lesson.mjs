// Synthetic course material written for the public demo.
export const lesson = {
  id: 'reliable-web-apis',
  title: 'Building reliable web APIs',
  slides: `=== 第1页 ===
Designing for retries
A client can lose a response even when the server successfully completed its work.
Classify which operations can be retried safely.
Keep the identity of an operation stable across attempts.
Return a consistent response when an operation was already processed.
=== 第2页 ===
What an idempotency key means
A client-generated key lets a server associate multiple attempts with one operation.
Scope each key to the caller and to the operation.
Record the request payload alongside the result.
Reject reuse of a key for a different payload.
=== 第3页 ===
Testing ambiguous outcomes
A test can drop the response after the first successful write, then send the same request again.
Assert that only one business record exists.
Check that the successful retry returns the original result.
Cover the case where two requests arrive concurrently.`,
  practice: [
    ['Why can a request fail from the client’s perspective after succeeding on the server?',
      'The server may commit the operation and then lose the connection before the response reaches the client.'],
    ['What should happen when a request reuses a key with a changed payload?',
      'Reject the request. The key already identifies a different operation and should not silently return its result.'],
    ['What two outcomes should a retry test assert?',
      'Assert that the business mutation happened once and that the retry returns the result of that mutation.'],
  ],
};
