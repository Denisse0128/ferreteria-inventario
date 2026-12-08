import { Component, input, output } from '@angular/core';

@Component({
  selector: 'app-paginador',
  template: `
    <div class="paginador">
      <button class="secundario" [disabled]="pagina() === 0" (click)="cambiar.emit(pagina() - 1)">
        Anterior
      </button>
      <span>Página {{ pagina() + 1 }} de {{ totalPaginas() || 1 }}</span>
      <button
        class="secundario"
        [disabled]="pagina() + 1 >= totalPaginas()"
        (click)="cambiar.emit(pagina() + 1)"
      >
        Siguiente
      </button>
    </div>
  `,
})
export class Paginador {
  pagina = input.required<number>();
  totalPaginas = input.required<number>();
  cambiar = output<number>();
}
