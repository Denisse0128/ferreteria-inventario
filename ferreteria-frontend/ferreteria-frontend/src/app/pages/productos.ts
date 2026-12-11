import { CurrencyPipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { AuthService } from '../core/auth.service';
import { InventarioService, mensajeError } from '../core/inventario.service';
import { Categoria, Producto, ProductoNuevo } from '../core/modelos';
import { AlertaStock } from '../shared/alerta-stock';
import { EstadoStock } from '../shared/estado-stock';
import { Paginador } from '../shared/paginador';

@Component({
  selector: 'app-productos',
  imports: [CurrencyPipe, FormsModule, AlertaStock, EstadoStock, Paginador],
  templateUrl: './productos.html',
})
export class Productos implements OnInit {
  private api = inject(InventarioService);
  auth = inject(AuthService);

  readonly tamanio = 4;
  productos = signal<Producto[]>([]);
  alertas = signal<Producto[]>([]);
  categorias = signal<Categoria[]>([]);
  pagina = signal(0);
  totalPaginas = signal(0);
  orden = signal<'asc' | 'desc'>('asc');
  error = signal('');
  editando = signal<Producto | null>(null);
  nuevo = this.vacio();

  ngOnInit(): void {
    this.cargar();
    if (this.auth.esAdmin()) {
      this.api.categorias().subscribe((c) => this.categorias.set(c));
    }
  }

  cargar(): void {
    this.api.productos(this.pagina(), this.tamanio, this.orden()).subscribe({
      next: (r) => {
        this.productos.set(r.content);
        this.totalPaginas.set(r.page.totalPages);
      },
      error: (e: HttpErrorResponse) => this.error.set(mensajeError(e)),
    });
    this.api.bajoStock().subscribe((a) => this.alertas.set(a));
  }

  irA(pagina: number): void {
    this.pagina.set(pagina);
    this.cargar();
  }

  cambiarOrden(): void {
    this.orden.set(this.orden() === 'asc' ? 'desc' : 'asc');
    this.irA(0);
  }

  guardar(form: NgForm): void {
    this.error.set('');
    const actual = this.editando();
    const peticion = actual
      ? this.api.actualizarProducto(actual.id, this.nuevo)
      : this.api.crearProducto(this.nuevo);
    peticion.subscribe({
      next: () => {
        this.terminarEdicion(form);
        this.cargar();
      },
      error: (e: HttpErrorResponse) => this.error.set(mensajeError(e)),
    });
  }

  editar(p: Producto): void {
    this.error.set('');
    this.editando.set(p);
    this.nuevo = {
      sku: p.sku,
      nombre: p.nombre,
      descripcion: p.descripcion ?? '',
      precioUnitario: p.precioUnitario,
      stockActual: p.stockActual,
      stockMinimo: p.stockMinimo,
      idCategoria: p.idCategoria,
    };
    document.getElementById('formulario')?.scrollIntoView({ behavior: 'smooth' });
  }

  cancelar(form: NgForm): void {
    this.terminarEdicion(form);
  }

  desactivar(p: Producto): void {
    if (!confirm(`¿Dar de baja "${p.nombre}"?`)) return;
    this.api.desactivarProducto(p.id).subscribe({
      next: () => this.irA(0),
      error: (e: HttpErrorResponse) => this.error.set(mensajeError(e)),
    });
  }

  private terminarEdicion(form: NgForm): void {
    this.editando.set(null);
    this.nuevo = this.vacio();
    form.resetForm(this.nuevo);
  }

  private vacio(): ProductoNuevo {
    return {
      sku: '',
      nombre: '',
      descripcion: '',
      precioUnitario: 0,
      stockActual: 0,
      stockMinimo: 5,
      idCategoria: null as unknown as number,
    };
  }
}
