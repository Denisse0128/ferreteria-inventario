export interface Usuario {
  username: string;
  nombre: string;
  rol: 'ADMINISTRADOR' | 'ALMACENERO';
}

export interface Producto {
  id: number;
  sku: string;
  nombre: string;
  descripcion: string | null;
  precioUnitario: number;
  stockActual: number;
  stockMinimo: number;
  bajoStock: boolean;
  idCategoria: number;
  categoria: string;
}

export type ProductoNuevo = Omit<Producto, 'id' | 'bajoStock' | 'categoria'>;

export interface Pagina<T> {
  content: T[];
  page: { size: number; number: number; totalElements: number; totalPages: number };
}

export interface Categoria {
  id: number;
  nombre: string;
  descripcion: string | null;
  activo: boolean;
}

export type CategoriaNueva = Omit<Categoria, 'id' | 'activo'>;

export interface Proveedor {
  id: number;
  ruc: string;
  razonSocial: string;
  telefono: string | null;
  correo: string | null;
  direccion: string | null;
  activo: boolean;
}

export type ProveedorNuevo = Omit<Proveedor, 'id' | 'activo'>;

export interface Movimiento {
  id: number;
  tipo: 'ENTRADA' | 'SALIDA';
  fecha: string;
  sku: string;
  producto: string;
  cantidad: number;
  usuario: string;
  observacion: string | null;
}
