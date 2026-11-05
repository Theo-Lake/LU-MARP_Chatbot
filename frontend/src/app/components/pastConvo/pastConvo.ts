// todo add functionality

import { Component, EventEmitter, Input, Output } from '@angular/core';

@Component({
  selector: 'app-past-convo',
  templateUrl: './pastConvo.html',
  styleUrl: './pastConvo.css'
})
export class PastConvo {
  @Input({ required: true }) title = '';
  @Input() active = false;
  @Output() selected = new EventEmitter<void>();
  @Output() deleted = new EventEmitter<void>();
}