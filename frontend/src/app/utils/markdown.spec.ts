import { describe, expect, it } from 'vitest';
import { citationsToMarkdown, renderMarkdown } from './markdown';

const PDF = 'http://localhost:8001/documents/files/General-Regs.pdf';

describe('citationsToMarkdown', () => {
  it('turns a citation into a markdown link that opens the PDF at that page', () => {
    expect(citationsToMarkdown(`See [General Regulations, p.18, ${PDF}].`)).toBe(
      `See [General Regulations, p.18](${PDF}#page=18).`
    );
  });

  it('accepts other ways of writing the page', () => {
    expect(citationsToMarkdown(`[Regs, p. 4, ${PDF}]`)).toBe(`[Regs, p. 4](${PDF}#page=4)`);
    expect(citationsToMarkdown(`[Regs, pp. 3-4, ${PDF}]`)).toBe(`[Regs, pp. 3-4](${PDF}#page=3)`);
    expect(citationsToMarkdown(`[Regs, page 7, ${PDF}]`)).toBe(`[Regs, page 7](${PDF}#page=7)`);
  });

  it('keeps titles that contain commas', () => {
    expect(citationsToMarkdown(`[Assessment, Award and Progression, p.2, ${PDF}]`)).toBe(
      `[Assessment, Award and Progression, p.2](${PDF}#page=2)`
    );
  });

  it('converts several citations in one answer', () => {
    const out = citationsToMarkdown(`[A, p.1, ${PDF}] and [B, p.9, ${PDF}]`);
    expect(out).toBe(`[A, p.1](${PDF}#page=1) and [B, p.9](${PDF}#page=9)`);
  });

  it('keeps a URL that already has an anchor', () => {
    expect(citationsToMarkdown(`[Regs, p.5, ${PDF}#section-2]`)).toBe(`[Regs, p.5](${PDF}#section-2)`);
  });

  it('adds a space when the citation is stuck to the sentence', () => {
    expect(citationsToMarkdown(`once.[Regs, p.5, ${PDF}]`)).toBe(`once. [Regs, p.5](${PDF}#page=5)`);
  });

  it('leaves normal text alone', () => {
    expect(citationsToMarkdown('No citations [here], just text.')).toBe('No citations [here], just text.');
  });
});

describe('renderMarkdown', () => {
  it('renders bold text and lists', () => {
    const html = renderMarkdown('**Important**\n\n- one\n- two');
    expect(html).toContain('<strong>Important</strong>');
    expect(html).toContain('<ul>');
    expect(html).toContain('<li>one</li>');
  });

  it('renders citations as short links that open in a new tab', () => {
    const html = renderMarkdown(`You can resit once [General Regulations, p.18, ${PDF}].`);
    expect(html).toContain(
      `<a target="_blank" rel="noopener noreferrer" href="${PDF}#page=18">General Regulations, p.18</a>`
    );
    expect(html).not.toContain('%5D');
  });

  it('turns bare URLs into links without the full stop at the end', () => {
    const html = renderMarkdown('Read https://example.com/page.');
    expect(html).toContain('href="https://example.com/page"');
  });
});
