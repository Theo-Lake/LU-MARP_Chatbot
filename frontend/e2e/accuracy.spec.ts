/// <reference types="node" />
import { test, expect, APIRequestContext } from '@playwright/test';
import { QUESTIONS } from './questions';

const ORCHESTRATOR_URL = 'http://localhost:8080/api/chats';
const MODEL = 'meta-llama/llama-3.1-8b-instruct'; // the default model in the chat
const REQUIRED_ACCURACY = 0.9;

// Each question gets its own chat, so earlier answers can't help or confuse the chatbot.
async function askChatbot(request: APIRequestContext, question: string): Promise<string> {
  const created = await request.post(ORCHESTRATOR_URL, { data: { title: 'Citation test' } });
  const chat = await created.json();

  try {
    const response = await request.post(`${ORCHESTRATOR_URL}/${chat.id}/messages`, {
      data: { content: question, model: MODEL },
      timeout: 120_000,
    });
    if (!response.ok()) {
      throw new Error(`the orchestrator returned ${response.status()}`);
    }
    const messages: { role: string; content: string }[] = await response.json();
    return messages.find((m) => m.role === 'assistant')?.content ?? '';
  } finally {
    await request.delete(`${ORCHESTRATOR_URL}/${chat.id}`);
  }
}

// Citations look like [Title, p.N, URL]. Returns each one as "File.pdf p.N".
function findCitations(answer: string): string[] {
  const matches = [...answer.matchAll(/p\.\s*(\d+),\s*\S*\/([\w-]+\.pdf)/gi)];
  return [...new Set(matches.map(([, page, file]) => `${file} p.${page}`))];
}

test('chatbot_marpQuestions_citeTheRightSource', async ({ request }) => {
  test.skip(!!process.env['CI'], 'Makes paid AI calls, so run it by hand');
  test.setTimeout(20 * 60_000);

  let correct = 0;

  for (const { question, pdf, pages } of QUESTIONS) {
    const expected = pages.map((page) => `${pdf} p.${page}`);
    let cited: string[] = [];
    let problem = 'no citation';

    try {
      cited = findCitations(await askChatbot(request, question));
    } catch (error) {
      problem = String(error);
    }

    // One correct citation is enough.
    if (cited.some((citation) => expected.includes(citation))) {
      correct++;
      console.log(`PASS  ${question}`);
    } else {
      console.log(`FAIL  ${question}`);
      console.log(`      expected: ${expected.join(' or ')}`);
      console.log(`      cited:    ${cited.join(', ') || problem}`);
    }
  }

  const accuracy = correct / QUESTIONS.length;
  const result = `Citation accuracy: ${correct}/${QUESTIONS.length} = ${Math.round(accuracy * 100)}%`;
  console.log(`\n${result}`);

  expect(accuracy, result).toBeGreaterThanOrEqual(REQUIRED_ACCURACY);
});
