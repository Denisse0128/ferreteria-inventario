import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../core/auth.service';
import { mensajeError } from '../core/inventario.service';

@Component({
  selector: 'app-login',
  imports: [FormsModule],
  template: `
    <form class="tarjeta login" (ngSubmit)="ingresar()">
      <h1>Ferretería · Inventario</h1>
      <label>Usuario <input name="username" [(ngModel)]="username" required /></label>
      <label>Clave <input name="password" type="password" [(ngModel)]="password" required /></label>
      @if (error()) {
        <p class="error">{{ error() }}</p>
      }
      <button type="submit">Ingresar</button>
    </form>
  `,
})
export class Login {
  private auth = inject(AuthService);
  private router = inject(Router);

  username = '';
  password = '';
  error = signal('');

  ingresar(): void {
    this.error.set('');
    this.auth.ingresar(this.username, this.password).subscribe({
      next: () => this.router.navigate(['/productos']),
      error: (e: HttpErrorResponse) =>
        this.error.set(e.status === 401 ? 'Usuario o clave incorrectos.' : mensajeError(e)),
    });
  }
}
