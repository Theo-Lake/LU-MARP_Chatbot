import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';

export interface AddedDocument {
  title: string;
  url: string;
}

export interface IngestResult {
  documents: { title: string; url: string }[];
  failed: { title: string; url: string; error: string }[];
}

// Adds documents to the chatbot's knowledge through the document-service (see docs/api.md).
@Injectable({ providedIn: 'root' })
export class DocumentSourceService {
  private http = inject(HttpClient);
  private baseUrl = 'http://localhost:8001/documents';

  // The documents users have added (not the MARP ones), newest first.
  listAdded() {
    return this.http.get<AddedDocument[]>(`${this.baseUrl}/added`);
  }

  // A link to a PDF, or a web page: every PDF linked on the page is added.
  addFromUrl(url: string) {
    return this.http.post<IngestResult>(`${this.baseUrl}/ingest`, { url });
  }

  uploadPdfs(files: File[]) {
    const form = new FormData();
    for (const file of files) {
      form.append('files', file, file.name);
    }
    return this.http.post<IngestResult>(`${this.baseUrl}/upload`, form);
  }
}
