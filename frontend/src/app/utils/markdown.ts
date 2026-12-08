import { Marked } from 'marked';

const marked = new Marked({ gfm: true, breaks: true });

export function renderMarkdown(text: string): string {
  const html = marked.parse(text, { async: false });
  // Open links in a new tab, so the chat isn't lost.
  return html.replace(/<a href=/g, '<a target="_blank" rel="noopener noreferrer" href=');
}
