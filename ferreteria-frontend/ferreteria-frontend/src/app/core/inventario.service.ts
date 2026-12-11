import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Categoria, Movimiento, Pagina, Producto, ProductoNuevo, Proveedor } from './modelos';

export function mensajeError(e: HttpErrorResponse): string {
  if (e.status === 0 || e.status >= 500) return 'No hay conexión con el backend. ¿Está encendido?';
  if (e.status === 403) return 'Tu rol no permite esta acción.';
  return e.error?.detail ?? 'No se pudo completar la operación.';
}

@Injectable({ providedIn: 'root' })
export class InventarioService {
  private http = inject(HttpClient);

  productos(page: number, size: number, direccion: 'asc' | 'desc') {
    return this.http.get<Pagina<Producto>>('/api/productos', {
      params: { page, size, sort: `stockActual,${direccion}` },
    });
  }

  actualizarProducto(id: number, p: ProductoNuevo) {
    return this.http.put<Producto>(`/api/productos/${id}`, p);
  }

  bajoStock() {
    return this.http.get<Producto[]>('/api/productos/bajo-stock');
  }

  crearProducto(p: ProductoNuevo) {
    return this.http.post<Producto>('/api/productos', p);
  }

  desactivarProducto(id: number) {
    return this.http.delete<void>(`/api/productos/${id}`);
  }

  categorias() {
    return this.http.get<Categoria[]>('/api/categorias');
  }

  proveedores() {
    return this.http.get<Proveedor[]>('/api/proveedores');
  }

  movimientos(desde: string, hasta: string) {
    return this.http.get<Movimiento[]>('/api/movimientos', { params: { desde, hasta } });
  }

  registrar(tipo: 'entradas' | 'salidas', datos: object) {
    return this.http.post<Movimiento>(`/api/movimientos/${tipo}`, datos);
  }
}
