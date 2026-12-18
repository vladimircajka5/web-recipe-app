import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

// Displays the administration dashboard.
@Component({
  selector: 'app-administration',
  imports: [RouterLink],
  templateUrl: './administration.html',
  styleUrl: './administration.css',
})
export class Administration {
}
