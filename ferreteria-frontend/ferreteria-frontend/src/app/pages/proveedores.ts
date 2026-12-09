import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { InventarioService, mensajeError } from '../core/inventario.service';
import { Proveedor, ProveedorNuevo } from '../core/modelos';

@Component({
  selector: 'app-proveedores',
  imports: [FormsModule],
  templateUrl: './proveedores.html',
})
export class Proveedores implements OnInit {
  private api = inject(InventarioService);

  proveedores = signal<Proveedor[]>([]);
  error = signal('');
  exito = signal('');
  nuevo = this.vacio();

  ngOnInit(): void {
    this.cargar();
  }

  cargar(): void {
    this.api.proveedores().subscribe({
      next: (lista) => this.proveedores.set(lista),
      error: (e: HttpErrorResponse) => this.error.set(mensajeError(e)),
    });
  }

  guardar(form: NgForm): void {
    this.error.set('');
    this.exito.set('');
    const datos: ProveedorNuevo = {
      ...this.nuevo,
      telefono: this.nuevo.telefono || null,
      correo: this.nuevo.correo || null,
      direccion: this.nuevo.direccion || null,
    };
    this.api.crearProveedor(datos).subscribe({
      next: (p) => {
        this.exito.set(`Proveedor "${p.razonSocial}" registrado.`);
        this.nuevo = this.vacio();
        form.resetForm(this.nuevo);
        this.cargar();
      },
      error: (e: HttpErrorResponse) => this.error.set(mensajeError(e)),
    });
  }

  private vacio(): ProveedorNuevo {
    return {
      ruc: '',
      razonSocial: '',
      telefono: '',
      correo: '',
      direccion: '',
    };
  }
}
