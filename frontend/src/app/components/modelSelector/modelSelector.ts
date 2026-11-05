// todo add functionality

import { Component, EventEmitter, Input, Output } from '@angular/core';

@Component({
  selector: 'app-model-selector',
  templateUrl: './modelSelector.html',
  styleUrl: './modelSelector.css'
})
export class ModelSelector {
  @Input() open = false;
  @Input() selectedModel = 'chatGPT';
  @Output() modelSelected = new EventEmitter<string>();

  readonly models = ['chatGPT', 'Claude', 'Gemini'];

  selectModel(model: string): void {
    this.modelSelected.emit(model);
  }
}