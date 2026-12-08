// todo add functionality

import { Component, ElementRef, EventEmitter, Input, Output, ViewChild } from '@angular/core';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-past-convo',
  imports: [FormsModule],
  templateUrl: './pastConvo.html',
  styleUrl: './pastConvo.css'
})
export class PastConvo {
  @Input({ required: true }) title = '';
  @Input() active = false;
  @Output() selected = new EventEmitter<void>();
  @Output() deleted = new EventEmitter<void>();
  @Output() renamed = new EventEmitter<string>();

  @ViewChild('renameInput') renameInput?: ElementRef<HTMLInputElement>;

  editing = false;
  draft = '';

  startRename(): void {
    this.draft = this.title;
    this.editing = true;
    setTimeout(() => this.renameInput?.nativeElement.select());
  }

  saveRename(): void {
    if (!this.editing) {
      return;
    }

    this.editing = false;
    const title = this.draft.trim();

    if (title && title !== this.title) {
      this.renamed.emit(title);
    }
  }

  cancelRename(): void {
    this.editing = false;
  }
}
