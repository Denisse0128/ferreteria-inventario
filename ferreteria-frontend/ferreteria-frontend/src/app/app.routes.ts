import { Routes } from '@angular/router';
import { authGuard } from './core/auth.guard';
import { Login } from './pages/login';
import { Movimientos } from './pages/movimientos';
import { Productos } from './pages/productos';

export const routes: Routes = [
  { path: 'login', component: Login },
  { path: 'productos', component: Productos, canActivate: [authGuard] },
  { path: 'movimientos', component: Movimientos, canActivate: [authGuard] },
  { path: '**', redirectTo: 'productos' },
];
