import { describe, expect, it } from 'vitest';
import { renderMarkdown } from './markdown';

describe('renderMarkdown', () => {
  it('renders bold text and lists', () => {
    const html = renderMarkdown('**Important**\n\n- one\n- two');
    expect(html).toContain('<strong>Important</strong>');
    expect(html).toContain('<ul>');
    expect(html).toContain('<li>one</li>');
  });

  it('renders headings and tables', () => {
    const html = renderMarkdown('## Rules\n\n| Week | Penalty |\n| --- | --- |\n| 1 | 10% |');
    expect(html).toContain('<h2>Rules</h2>');
    expect(html).toContain('<table>');
    expect(html).toContain('<td>10%</td>');
  });

  it('keeps single line breaks', () => {
    expect(renderMarkdown('line one\nline two')).toContain('<br>');
  });

  it('opens links in a new tab', () => {
    const html = renderMarkdown('[Regulations](https://example.com/regs.pdf)');
    expect(html).toContain('<a target="_blank" rel="noopener noreferrer" href="https://example.com/regs.pdf">');
  });

  it('turns bare URLs into links without the full stop at the end', () => {
    const html = renderMarkdown('Read https://example.com/page.');
    expect(html).toContain('href="https://example.com/page"');
  });
});
