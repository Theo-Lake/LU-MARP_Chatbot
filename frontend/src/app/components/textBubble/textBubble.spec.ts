import { TestBed } from '@angular/core/testing';
import { describe, expect, it } from 'vitest';
import { TextBubble, TextBubbleRole } from './textBubble';

function render(role: TextBubbleRole, text: string): HTMLElement {
  const fixture = TestBed.createComponent(TextBubble);
  fixture.componentRef.setInput('role', role);
  fixture.componentRef.setInput('text', text);
  fixture.detectChanges();
  return fixture.nativeElement.querySelector('article');
}

describe('TextBubble', () => {
  it('shows assistant replies as formatted markdown', () => {
    const bubble = render('assistant', '**Bold** text');
    expect(bubble.querySelector('strong')?.textContent).toBe('Bold');
  });

  it('removes unsafe HTML from assistant replies', () => {
    const bubble = render(
      'assistant',
      'Hi <img src="x" onerror="alert(1)"> <a href="javascript:alert(1)">x</a>',
    );
    expect(bubble.innerHTML).not.toContain('onerror');
    // Angular disables javascript: links by prefixing them with "unsafe:", so clicking does nothing.
    expect(bubble.querySelector('a')?.getAttribute('href')).toMatch(/^unsafe:/);
  });

  it('shows user messages exactly as typed', () => {
    const bubble = render('user', '**not bold**');
    expect(bubble.querySelector('strong')).toBeNull();
    expect(bubble.textContent).toContain('**not bold**');
  });
});
