import { Component, EventEmitter, Input, Output } from '@angular/core';

export interface ModelOption {
  label: string;
  id: string;
}

// The first two are paid (cheap) models with many providers on OpenRouter, so they are rarely
// rate-limited. They are also the AI Council's default pair. Nemotron is free but can be rate-limited.
export const MODEL_OPTIONS: ModelOption[] = [
  { label: 'DeepSeek V4.1 Flash', id: 'deepseek/deepseek-v4.1-flash-1017' },
  { label: 'GPT-OSS 120B', id: 'openai/gpt-oss-120b' },
  { label: 'Nemotron 3.5 Super VL', id: 'nvidia/nemotron-3.5-super-vl:free' },
];

// Selecting this asks two models the same question. Both answers are shown side by side and the user
// picks the better one. See docs/features/multi-model-council.md.
export const COUNCIL_ID = 'council';
export const COUNCIL_SIZE = 2;

// The name shown for a model ID, e.g. above each answer in a comparison.
export function modelLabel(id: string): string {
  return MODEL_OPTIONS.find((m) => m.id === id)?.label ?? id;
}

@Component({
  selector: 'app-model-selector',
  templateUrl: './modelSelector.html',
  styleUrl: './modelSelector.css',
})
export class ModelSelector {
  @Input() open = false;
  @Input() selectedModel = 'deepseek/deepseek-v4.1-flash-1017';
  // The two models that answer when the AI Council is selected.
  @Input() councilModels: string[] = [];
  @Output() modelSelected = new EventEmitter<string>();
  @Output() councilModelsChange = new EventEmitter<string[]>();

  readonly models = MODEL_OPTIONS;
  readonly councilId = COUNCIL_ID;

  selectModel(model: string): void {
    this.modelSelected.emit(model);
  }

  isCouncilMember(id: string): boolean {
    return this.councilModels.includes(id);
  }

  // An unticked model can't be ticked while two are already ticked: untick one first.
  canToggle(id: string): boolean {
    return this.isCouncilMember(id) || this.councilModels.length < COUNCIL_SIZE;
  }

  toggleCouncilMember(id: string): void {
    if (this.isCouncilMember(id)) {
      this.councilModelsChange.emit(this.councilModels.filter((m) => m !== id));
    } else if (this.councilModels.length < COUNCIL_SIZE) {
      this.councilModelsChange.emit([...this.councilModels, id]);
    }
  }
}
