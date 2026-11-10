// todo add functionality

import { Component, EventEmitter, Input, Output } from '@angular/core';

export interface ModelOption {
  label: string;
  id: string;
}

export const MODEL_OPTIONS: ModelOption[] = [
  { label: 'Nemotron 3.5 Super VL', id: 'nvidia/nemotron-3.5-super-vl:free' },
  { label: 'Gemma 4 31B', id: 'google/gemma-4-31b-it:free' },
  { label: 'GeXing4.0 29B A4B', id: 'xingchen-agi/xing4.0-29b-a4b:free' },
];

@Component({
  selector: 'app-model-selector',
  templateUrl: './modelSelector.html',
  styleUrl: './modelSelector.css',
})
export class ModelSelector {
  @Input() open = false;
  @Input() selectedModel = 'google/gemma-4-31b-it:free';
  @Output() modelSelected = new EventEmitter<string>();

  readonly models = MODEL_OPTIONS;

  selectModel(model: string): void {
    this.modelSelected.emit(model);
  }
}
