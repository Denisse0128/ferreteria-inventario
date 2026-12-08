import { Component, input } from '@angular/core';
import { Producto } from '../core/modelos';

@Component({
  selector: 'app-alerta-stock',
  template: `
    @if (productos().length) {
      <div class="alerta" role="alert">
        <strong>⚠ {{ productos().length }} producto(s) por reabastecer</strong>
        <ul>
          @for (p of productos(); track p.id) {
            <li>{{ p.nombre }}: quedan {{ p.stockActual }} (mínimo {{ p.stockMinimo }})</li>
          }
        </ul>
      </div>
    }
  `,
})
export class AlertaStock {
  productos = input.required<Producto[]>();
}
