import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Injectable, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { tap } from 'rxjs';
import { Usuario } from './modelos';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private http = inject(HttpClient);
  private router = inject(Router);

  usuario = signal<Usuario | null>(JSON.parse(sessionStorage.getItem('usuario') ?? 'null'));

  get token(): string | null {
    return sessionStorage.getItem('token');
  }

  esAdmin(): boolean {
    return this.usuario()?.rol === 'ADMINISTRADOR';
  }

  ingresar(username: string, password: string) {
    const token = btoa(`${username}:${password}`);
    const headers = new HttpHeaders({ Authorization: `Basic ${token}` });
    return this.http.get<Usuario>('/api/auth/me', { headers }).pipe(
      tap((u) => {
        sessionStorage.setItem('token', token);
        sessionStorage.setItem('usuario', JSON.stringify(u));
        this.usuario.set(u);
      }),
    );
  }

  salir(): void {
    sessionStorage.clear();
    this.usuario.set(null);
    this.router.navigate(['/login']);
  }
}
