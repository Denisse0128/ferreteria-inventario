import { inject } from '@angular/core';
import { CanActivateFn, Router, Routes } from '@angular/router';
import { AuthService } from './core/auth.service';
import { authGuard } from './core/auth.guard';
import { Categorias } from './pages/categorias';
import { Login } from './pages/login';
import { Movimientos } from './pages/movimientos';
import { Productos } from './pages/productos';
import { Proveedores } from './pages/proveedores';

// Solo deja pasar al administrador; al almacenero lo devuelve a Productos
const soloAdmin: CanActivateFn = () =>
  inject(AuthService).esAdmin() ? true : inject(Router).createUrlTree(['/productos']);

export const routes: Routes = [
  { path: 'login', component: Login },
  { path: 'productos', component: Productos, canActivate: [authGuard] },
  { path: 'movimientos', component: Movimientos, canActivate: [authGuard] },
  { path: 'proveedores', component: Proveedores, canActivate: [authGuard, soloAdmin] },
  { path: 'categorias', component: Categorias, canActivate: [authGuard, soloAdmin] },
  { path: '**', redirectTo: 'productos' },
];
