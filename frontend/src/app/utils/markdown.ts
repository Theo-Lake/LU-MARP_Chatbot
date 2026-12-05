import { Marked } from 'marked';

// Turns an assistant reply into HTML: markdown formatting (bold, lists, headings, tables…)
// plus clickable citation links.
//
// The backend tells the model to cite sources as [Title, p.N, URL], for example:
//   [General Regulations for Assessment & Award, p.18, https://…/General-Regs.pdf]
// That isn't a markdown link, so step 1 rewrites each citation into one:
//   [General Regulations for Assessment & Award, p.18](https://…/General-Regs.pdf#page=18)
// Step 2 lets the markdown library render everything, citations included.
//
// The HTML is shown with [innerHTML], which Angular sanitizes: scripts, event handlers
// (onclick, onerror…) and javascript: links are removed before they reach the page.

// GitHub-flavoured markdown: tables, ~~strikethrough~~, and bare URLs become links.
// `breaks` keeps the model's single line breaks, like a chat app.
const marked = new Marked({ gfm: true, breaks: true });

// [Title, p.18, https://…]  –  also accepts "p. 18", "pp. 3-4", "page 18" and "pages 3–4".
// The title is matched lazily, so titles that contain commas still work.
const CITATION =
  /\[([^\[\]]+?),\s*((?:pp?\.|pages?)\s*(\d+)(?:\s*[-–]\s*\d+)?)\s*,\s*(https?:\/\/[^\s\]]+)\s*\]/g;

export function renderMarkdown(text: string): string {
  const html = marked.parse(citationsToMarkdown(text), { async: false });
  // Open links in a new tab, so the chat isn't lost.
  return html.replace(/<a href=/g, '<a target="_blank" rel="noopener noreferrer" href=');
}

// Step 1: [Title, p.18, URL]  ->  [Title, p.18](URL#page=18)
export function citationsToMarkdown(text: string): string {
  return text.replace(
    CITATION,
    (_match, title: string, page: string, pageNumber: string, url: string, offset: number, whole: string) => {
      // "#page=N" makes the browser's PDF viewer open the PDF at that page.
      const href = url.includes('#') ? url : `${url}#page=${pageNumber}`;
      // The model often writes "sentence.[Title…]", so add a space to keep the link off the full stop.
      const space = offset > 0 && /[^\s(]/.test(whole[offset - 1]) ? ' ' : '';
      return `${space}[${title.trim()}, ${page.trim()}](${safeForMarkdown(href)})`;
    }
  );
}

// Spaces and brackets would end a markdown link early, so encode them.
function safeForMarkdown(url: string): string {
  return url.replace(/ /g, '%20').replace(/\(/g, '%28').replace(/\)/g, '%29');
}
