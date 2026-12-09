import { Marked } from 'marked';

const marked = new Marked({ gfm: true, breaks: true });

const CITATION =
  /\[([^\[\]]+?),\s*((?:pp?\.|pages?)\s*(\d+)(?:\s*[-–]\s*\d+)?)\s*,\s*(https?:\/\/[^\s\]]+)\s*\]/g;

export function renderMarkdown(text: string): string {
  const html = marked.parse(citationsToMarkdown(text), { async: false });
  return html.replace(/<a href=/g, '<a target="_blank" rel="noopener noreferrer" href=');
}

export function citationsToMarkdown(text: string): string {
  return text.replace(
    CITATION,
    (
      _match,
      title: string,
      page: string,
      pageNumber: string,
      url: string,
      offset: number,
      whole: string,
    ) => {
      const href = url.includes('#') ? url : `${url}#page=${pageNumber}`;
      const space = offset > 0 && /[^\s(*_~]/.test(whole[offset - 1]) ? ' ' : '';
      return `${space}[${title.trim()}, ${page.trim()}](${safeForMarkdown(href)})`;
    },
  );
}

function safeForMarkdown(url: string): string {
  return url.replace(/ /g, '%20').replace(/\(/g, '%28').replace(/\)/g, '%29');
}
