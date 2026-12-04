import { Injectable, computed, signal } from '@angular/core';

export interface ModelOption {
  label: string;
  id: string;
  custom?: boolean;
}

export const DEFAULT_MODELS: ModelOption[] = [
  { label: 'Nemotron 3.5 Super VL', id: 'nvidia/nemotron-3.5-super-vl:free' },
  { label: 'Gemma 4 31B', id: 'google/gemma-4-31b-it:free' },
  { label: 'GeXing4.0 29B A4B', id: 'xingchen-agi/xing4.0-29b-a4b:free' },
];

// OpenRouter model IDs look like "provider/model-name" with an optional ":variant", e.g. ":free".
const MODEL_ID_PATTERN = /^[\w.-]+\/[\w.-]+(:[\w.-]+)?$/;

// Selecting this asks several models at once and lets a judge model pick the best answer.
// The backend/llm-proxy side lives in docs/features/multi-model-council.md.
export const COUNCIL_ID = 'council';
const MIN_COUNCIL_MEMBERS = 2;

const CUSTOM_KEY = 'customModels';
const SELECTED_KEY = 'selectedModel';
const COUNCIL_KEY = 'councilModels';

// Keeps the list of models, including ones the user added, in localStorage so they survive a reload.
@Injectable({ providedIn: 'root' })
export class ModelStore {
  private readonly customIds = signal<string[]>(readJson<string[]>(CUSTOM_KEY, []));

  readonly models = computed<ModelOption[]>(() => [
    ...DEFAULT_MODELS,
    ...this.customIds().map((id) => ({ id, label: labelFromId(id), custom: true })),
  ]);

  readonly selected = signal<string>(this.initialSelection());

  readonly isCouncil = computed(() => this.selected() === COUNCIL_ID);

  // Models that answer when the council is selected. Defaults to the built-in models.
  readonly councilMembers = signal<string[]>(this.initialCouncil());

  readonly selectedLabel = computed(() =>
    this.isCouncil()
      ? `AI Council (${this.councilMembers().length})`
      : (this.models().find((m) => m.id === this.selected())?.label ?? labelFromId(this.selected())),
  );

  isCouncilMember(id: string): boolean {
    return this.councilMembers().includes(id);
  }

  // Adds or removes a model from the council. Keeps at least two members, since a council of one is
  // just a normal answer.
  toggleCouncilMember(id: string): void {
    const members = this.councilMembers();
    if (members.includes(id)) {
      if (members.length <= MIN_COUNCIL_MEMBERS) {
        return;
      }
      this.setCouncil(members.filter((m) => m !== id));
    } else {
      this.setCouncil([...members, id]);
    }
  }

  canRemoveCouncilMember(id: string): boolean {
    return !this.isCouncilMember(id) || this.councilMembers().length > MIN_COUNCIL_MEMBERS;
  }

  select(id: string): void {
    this.selected.set(id);
    localStorage.setItem(SELECTED_KEY, id);
  }

  // Adds an OpenRouter model ID and selects it. Returns an error message, or null on success.
  add(rawId: string): string | null {
    const id = rawId.trim();
    if (!MODEL_ID_PATTERN.test(id)) {
      return 'Use an OpenRouter model ID, like provider/model-name:free';
    }

    if (!this.models().some((m) => m.id === id)) {
      this.customIds.update((list) => [...list, id]);
      localStorage.setItem(CUSTOM_KEY, JSON.stringify(this.customIds()));
    }
    this.select(id);
    return null;
  }

  remove(id: string): void {
    this.customIds.update((list) => list.filter((m) => m !== id));
    localStorage.setItem(CUSTOM_KEY, JSON.stringify(this.customIds()));
    if (this.selected() === id) {
      this.select(DEFAULT_MODELS[0].id);
    }
    if (this.isCouncilMember(id)) {
      const remaining = this.councilMembers().filter((m) => m !== id);
      this.setCouncil(remaining.length >= MIN_COUNCIL_MEMBERS ? remaining : defaultCouncil());
    }
  }

  private setCouncil(members: string[]): void {
    this.councilMembers.set(members);
    localStorage.setItem(COUNCIL_KEY, JSON.stringify(members));
  }

  private initialSelection(): string {
    const saved = localStorage.getItem(SELECTED_KEY);
    const known = [COUNCIL_ID, ...DEFAULT_MODELS.map((m) => m.id), ...this.customIds()];
    return saved && known.includes(saved) ? saved : DEFAULT_MODELS[0].id;
  }

  private initialCouncil(): string[] {
    const known = this.models().map((m) => m.id);
    const saved = readJson<string[]>(COUNCIL_KEY, []).filter((id) => known.includes(id));
    return saved.length >= MIN_COUNCIL_MEMBERS ? saved : defaultCouncil();
  }
}

function defaultCouncil(): string[] {
  return DEFAULT_MODELS.map((m) => m.id);
}

// "meta-llama/llama-3.3-70b-instruct:free" -> "llama-3.3-70b-instruct:free"
function labelFromId(id: string): string {
  return id.slice(id.indexOf('/') + 1);
}

function readJson<T>(key: string, fallback: T): T {
  try {
    const value = localStorage.getItem(key);
    return value ? (JSON.parse(value) as T) : fallback;
  } catch {
    return fallback;
  }
}
