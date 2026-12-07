import { Component, inject, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { FormsModule } from '@angular/forms';
import { AddedDocument, DocumentSourceService, IngestResult } from '../../services/documentSourceService';

type Status = { kind: 'working' | 'done' | 'error'; text: string };

// Sidebar panel for adding documents: paste a URL (a PDF, or a page with PDF links) or upload PDFs.
@Component({
  selector: 'app-add-documents',
  imports: [FormsModule],
  templateUrl: './addDocuments.html',
  styleUrl: './addDocuments.css',
})
export class AddDocuments {
  private sources = inject(DocumentSourceService);

  open = false;
  url = '';
  status = signal<Status | null>(null);
  added = signal<AddedDocument[]>([]); // names shown in the panel

  get busy(): boolean {
    return this.status()?.kind === 'working';
  }

  toggle(): void {
    this.open = !this.open;
    if (this.open) {
      this.loadAdded();
    }
  }

  // Asks the document-service which documents have been added. If it isn't reachable, the list stays empty.
  private loadAdded(): void {
    this.sources.listAdded().subscribe({
      next: (documents) => this.added.set(documents),
      error: () => this.added.set([]),
    });
  }

  addUrl(): void {
    const url = this.url.trim();
    if (!url || this.busy) {
      return;
    }
    this.status.set({ kind: 'working', text: 'Finding and reading PDFs… this can take a minute.' });
    this.sources.addFromUrl(url).subscribe({
      next: (result) => {
        this.url = '';
        this.showResult(result);
      },
      error: (err) => this.showError(err),
    });
  }

  upload(input: HTMLInputElement): void {
    const files = Array.from(input.files ?? []);
    input.value = ''; // so picking the same file again still triggers a change
    if (files.length === 0 || this.busy) {
      return;
    }
    this.status.set({ kind: 'working', text: `Reading ${files.length === 1 ? files[0].name : files.length + ' PDFs'}…` });
    this.sources.uploadPdfs(files).subscribe({
      next: (result) => this.showResult(result),
      error: (err) => this.showError(err),
    });
  }

  private showResult(result: IngestResult): void {
    const added = result.documents.length;
    let text =
      added === 1
        ? `Added "${result.documents[0].title}".`
        : `Added ${added} documents.`;
    if (result.failed.length > 0) {
      text += ` ${result.failed.length} couldn't be added.`;
    }
    // The embedding service indexes them in the background after this returns.
    text += added === 1 ? ' It can take a minute before answers use it.' : ' It can take a minute before answers use them.';
    this.status.set({ kind: 'done', text });
    this.loadAdded(); // so the new documents appear in the list
  }

  private showError(err: HttpErrorResponse): void {
    const detail = typeof err.error?.detail === 'string' ? err.error.detail : null;
    this.status.set({
      kind: 'error',
      text: detail ?? (err.status === 0 ? 'Could not reach the document service. Is it running?' : 'Something went wrong. Try again.'),
    });
  }
}
