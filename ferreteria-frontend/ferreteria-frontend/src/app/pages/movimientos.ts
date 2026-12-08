import { DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { InventarioService, mensajeError } from '../core/inventario.service';
import { Movimiento, Producto, Proveedor } from '../core/modelos';

// Fecha local en formato yyyy-MM-dd (toISOString usaria la hora UTC)
function fechaLocal(d: Date): string {
  const dos = (n: number) => String(n).padStart(2, '0');
  return `${d.getFullYear()}-${dos(d.getMonth() + 1)}-${dos(d.getDate())}`;
}

@Component({
  selector: 'app-movimientos',
  imports: [DatePipe, FormsModule],
  templateUrl: './movimientos.html',
})
export class Movimientos implements OnInit {
  private api = inject(InventarioService);

  productos = signal<Producto[]>([]);
  proveedores = signal<Proveedor[]>([]);
  movimientos = signal<Movimiento[]>([]);
  tipo = signal<'entradas' | 'salidas'>('entradas');
  error = signal('');
  exito = signal('');

  desde = fechaLocal(new Date(new Date().getFullYear(), new Date().getMonth(), 1));
  hasta = fechaLocal(new Date());
  datos = this.vacio();

  ngOnInit(): void {
    this.cargarProductos();
    this.api.proveedores().subscribe((p) => this.proveedores.set(p));
    this.buscar();
  }

  cargarProductos(): void {
    // Hasta 500 productos en la lista desplegable
    this.api.productos(0, 500, 'asc').subscribe((r) => this.productos.set(r.content));
  }

  buscar(): void {
    this.api.movimientos(this.desde, this.hasta).subscribe({
      next: (m) => this.movimientos.set(m),
      error: (e: HttpErrorResponse) => this.error.set(mensajeError(e)),
    });
  }

  registrar(form: NgForm): void {
    this.error.set('');
    this.exito.set('');
    this.api.registrar(this.tipo(), this.datos).subscribe({
      next: () => {
        this.exito.set('Movimiento registrado.');
        this.datos = this.vacio();
        form.resetForm(this.datos);
        this.cargarProductos();
        this.buscar();
      },
      error: (e: HttpErrorResponse) => this.error.set(mensajeError(e)),
    });
  }

  private vacio() {
    return {
      idProducto: null as number | null,
      cantidad: 1,
      idProveedor: null as number | null,
      numeroGuia: '',
      motivo: '',
      destino: '',
      observacion: '',
    };
  }
}
