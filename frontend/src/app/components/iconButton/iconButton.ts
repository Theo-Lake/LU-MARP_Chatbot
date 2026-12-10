// todo add functionality

import { Component, EventEmitter, Input, Output } from '@angular/core';

type IconButtonType = 'button' | 'submit' | 'reset';

@Component({
  selector: 'app-icon-button',
  templateUrl: './iconButton.html',
  styleUrl: './iconButton.css',
})
export class IconButton {
  @Input({ required: true }) icon = '';
  @Input({ required: true }) ariaLabel = '';
  @Input() type: IconButtonType = 'button';
  @Output() clicked = new EventEmitter<void>();
}
