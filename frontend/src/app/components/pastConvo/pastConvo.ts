import { Component, ElementRef, EventEmitter, Input, Output, ViewChild } from '@angular/core';

let nextId = 0;

@Component({
  selector: 'app-past-convo',
  templateUrl: './pastConvo.html',
  styleUrl: './pastConvo.css',
})
export class PastConvo {
  @Input({ required: true }) title = '';
  @Input() active = false;
  @Output() selected = new EventEmitter<void>();
  @Output() deleted = new EventEmitter<void>();
  @Output() renamed = new EventEmitter<string>();

  @ViewChild('renameInput') set renameInput(ref: ElementRef<HTMLInputElement> | undefined) {
    if (ref) {
      ref.nativeElement.focus();
      ref.nativeElement.select();
    }
  }

  readonly inputId = `rename-conversation-${nextId++}`;
  editing = false;
  draftTitle = '';

  startRename(): void {
    this.draftTitle = this.title;
    this.editing = true;
  }

  cancelRename(): void {
    this.editing = false;
  }

  commitRename(): void {
    if (!this.editing) {
      return;
    }
    this.editing = false;
    const title = this.draftTitle.trim();
    if (title && title !== this.title) {
      this.renamed.emit(title);
    }
  }
}
