import { Component, EventEmitter, Input, Output, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { COUNCIL_ID, ModelStore } from '../../services/modelStore';

@Component({
  selector: 'app-model-selector',
  imports: [FormsModule],
  templateUrl: './modelSelector.html',
  styleUrl: './modelSelector.css',
})
export class ModelSelector {
  readonly store = inject(ModelStore);
  readonly councilId = COUNCIL_ID;

  @Input() open = false;
  @Output() modelSelected = new EventEmitter<string>();

  customModelId = '';
  error = '';

  selectModel(model: string): void {
    this.store.select(model);
    // Keep the menu open for the council, so its members can be picked straight away.
    if (model !== COUNCIL_ID) {
      this.modelSelected.emit(model);
    }
  }

  addCustomModel(): void {
    if (!this.customModelId.trim()) {
      return;
    }
    const error = this.store.add(this.customModelId);
    if (error) {
      this.error = error;
      return;
    }
    const id = this.customModelId.trim();
    this.customModelId = '';
    this.error = '';
    this.modelSelected.emit(id);
  }

  removeCustomModel(id: string): void {
    this.store.remove(id);
  }
}
