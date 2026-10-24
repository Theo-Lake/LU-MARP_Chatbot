import { Component, Input } from '@angular/core';

type ButtonType = 'button' | 'submit' | 'reset';

@Component({
  selector: 'app-button',
  templateUrl: './button.html',
  styleUrl: './button.css'
})
export class Button {
  @Input({ required: true }) text = '';
  @Input() type: ButtonType = 'button';
}