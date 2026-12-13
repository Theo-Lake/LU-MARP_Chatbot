import { Component, EventEmitter, Input, Output } from '@angular/core';

export interface ModelOption {
  label: string;
  id: string;
}

// Small, cheap, paid (not ":free") models without reasoning mode, so they answer fast and are rarely
// rate-limited. The first one is the default model, and the first two are the AI Council's default
// pair. Don't add mistralai/mistral-nemo here: it is the council's judge (llm-proxy/app/config.py).
export const MODEL_OPTIONS: ModelOption[] = [
  { label: 'Llama 3.1 8B', id: 'meta-llama/llama-3.1-8b-instruct' },
  { label: 'Gemma 3 12B', id: 'google/gemma-3-12b-it' },
  { label: 'Command R7B', id: 'cohere/command-r7b-12-2024' },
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
  @Input() selectedModel = MODEL_OPTIONS[0].id;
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
