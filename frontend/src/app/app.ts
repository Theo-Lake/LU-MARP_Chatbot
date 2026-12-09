import { Component } from '@angular/core';
import { Chatpage } from './pages/chatPage/chatpage';

@Component({
  selector: 'app-root',
  imports: [Chatpage],
  templateUrl: './app.html',
})
export class App {}
