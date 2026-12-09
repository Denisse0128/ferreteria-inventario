import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { InventarioService, mensajeError } from '../core/inventario.service';
import { Categoria, CategoriaNueva } from '../core/modelos';

@Component({
  selector: 'app-categorias',
  imports: [FormsModule],
  templateUrl: './categorias.html',
})
export class Categorias implements OnInit {
  private api = inject(InventarioService);

  categorias = signal<Categoria[]>([]);
  error = signal('');
  exito = signal('');
  nueva = this.vacia();

  ngOnInit(): void {
    this.cargar();
  }

  cargar(): void {
    this.api.categorias().subscribe({
      next: (lista) => this.categorias.set(lista),
      error: (e: HttpErrorResponse) => this.error.set(mensajeError(e)),
    });
  }

  guardar(form: NgForm): void {
    this.error.set('');
    this.exito.set('');
    const datos: CategoriaNueva = {
      ...this.nueva,
      descripcion: this.nueva.descripcion || null,
    };
    this.api.crearCategoria(datos).subscribe({
      next: (c) => {
        this.exito.set(`Categoría "${c.nombre}" registrada.`);
        this.nueva = this.vacia();
        form.resetForm(this.nueva);
        this.cargar();
      },
      error: (e: HttpErrorResponse) => this.error.set(mensajeError(e)),
    });
  }

  private vacia(): CategoriaNueva {
    return {
      nombre: '',
      descripcion: '',
    };
  }
}
