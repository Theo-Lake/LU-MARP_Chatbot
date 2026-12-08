import { Marked } from 'marked';

const marked = new Marked({ gfm: true, breaks: true });

// The model cites sources as [Title, p.18, URL]. Also accepts "p. 18", "pp. 3-4", "page 18"
// and "pages 3–4". The title is matched lazily, so titles that contain commas still work.
const CITATION =
  /\[([^\[\]]+?),\s*((?:pp?\.|pages?)\s*(\d+)(?:\s*[-–]\s*\d+)?)\s*,\s*(https?:\/\/[^\s\]]+)\s*\]/g;

export function renderMarkdown(text: string): string {
  const html = marked.parse(citationsToMarkdown(text), { async: false });
  // Open links in a new tab, so the chat isn't lost.
  return html.replace(/<a href=/g, '<a target="_blank" rel="noopener noreferrer" href=');
}

// [Title, p.18, URL]  ->  [Title, p.18](URL#page=18), a short link that opens the PDF at that page.
export function citationsToMarkdown(text: string): string {
  return text.replace(
    CITATION,
    (_match, title: string, page: string, pageNumber: string, url: string, offset: number, whole: string) => {
      const href = url.includes('#') ? url : `${url}#page=${pageNumber}`;
      const space = offset > 0 && /[^\s(*_~]/.test(whole[offset - 1]) ? ' ' : '';
      return `${space}[${title.trim()}, ${page.trim()}](${safeForMarkdown(href)})`;
    }
  );
}

// Spaces and brackets would end a markdown link early, so encode them.
function safeForMarkdown(url: string): string {
  return url.replace(/ /g, '%20').replace(/\(/g, '%28').replace(/\)/g, '%29');
}
