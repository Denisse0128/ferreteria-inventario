import { Component, input } from '@angular/core';

@Component({
  selector: 'app-estado-stock',
  template: `
    @if (bajo()) {
      <span class="etiqueta peligro">Bajo stock</span>
    } @else {
      <span class="etiqueta ok">OK</span>
    }
  `,
})
export class EstadoStock {
  bajo = input.required<boolean>();
}
