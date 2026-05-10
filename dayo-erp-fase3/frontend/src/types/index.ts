export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
  timestamp: string;
}

export interface PageResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
}

export interface UsuarioSesion {
  id: number;
  username: string;
  nombres: string;
  apellidos: string;
  email: string;
  debeCambiarPassword: boolean;
  roles: string[];
  permisos: string[];
}

export interface LoginResponse {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
  expiresIn: number;
  usuario: UsuarioSesion;
}

export interface Usuario {
  id: number;
  username: string;
  email: string;
  nombres: string;
  apellidos: string;
  telefono?: string;
  activo: boolean;
  bloqueado: boolean;
  debeCambiarPassword: boolean;
  intentosFallidos: number;
  ultimoLogin?: string;
  fechaCreacion: string;
  roles: string[];
}

export interface Permiso {
  id: number;
  codigo: string;
  nombre: string;
  modulo: string;
  descripcion?: string;
  activo: boolean;
}

export interface Rol {
  id: number;
  codigo: string;
  nombre: string;
  descripcion?: string;
  esSistema: boolean;
  activo: boolean;
  permisos: Permiso[];
}

export interface CrearUsuarioRequest {
  username: string;
  email: string;
  password: string;
  nombres: string;
  apellidos: string;
  telefono?: string;
  rolIds?: number[];
}

export interface EditarUsuarioRequest {
  email: string;
  nombres: string;
  apellidos: string;
  telefono?: string;
  activo?: boolean;
  rolIds?: number[];
}

export interface CrearRolRequest {
  codigo: string;
  nombre: string;
  descripcion?: string;
  permisoIds?: number[];
}

export interface EditarRolRequest {
  nombre: string;
  descripcion?: string;
  activo?: boolean;
  permisoIds?: number[];
}

// ============================================
// FASE 2: Configuracion Ecuador
// ============================================

export interface Empresa {
  id?: number;
  ruc: string;
  razonSocial: string;
  nombreComercial?: string;
  direccionMatriz: string;
  telefono?: string;
  email?: string;
  sitioWeb?: string;
  obligadoContabilidad: boolean;
  contribuyenteEspecial?: string;
  agenteRetencion?: string;
  regimenRimpe: boolean;
  logoPath?: string;
  ambienteSri: string;
  tipoEmision: string;
  activo?: boolean;
}

export interface Sucursal {
  id: number;
  empresaId: number;
  codigo: string;
  nombre: string;
  direccion?: string;
  telefono?: string;
  esMatriz: boolean;
  activo: boolean;
}

export interface Bodega {
  id: number;
  sucursalId: number;
  codigo: string;
  nombre: string;
  direccion?: string;
  esPrincipal: boolean;
  activo: boolean;
}

export interface Caja {
  id: number;
  sucursalId: number;
  codigo: string;
  nombre: string;
  descripcion?: string;
  activo: boolean;
}

export interface PuntoEmision {
  id: number;
  establecimientoId: number;
  codigo: string;
  descripcion: string;
  activo: boolean;
}

export interface Establecimiento {
  id: number;
  empresaId: number;
  sucursalId?: number;
  codigo: string;
  nombre: string;
  direccion: string;
  activo: boolean;
  puntosEmision: PuntoEmision[];
}

export interface Secuencial {
  id: number;
  empresaId: number;
  establecimiento: string;
  puntoEmision: string;
  tipoComprobante: string;
  ambiente: string;
  secuenciaActual: number;
  activo: boolean;
  siguienteNumero: string;
}

export interface InfoFirma {
  id: number;
  nombreFirmante: string;
  cedulaFirmante?: string;
  emisor?: string;
  fechaEmision?: string;
  fechaCaducidad: string;
  activo: boolean;
  caducada: boolean;
  caducaPronto: boolean;
  diasParaCaducar: number;
}

export interface Parametro {
  id: number;
  clave: string;
  valor?: string;
  descripcion?: string;
  tipoDato: string;
  grupo?: string;
  editable: boolean;
}

export interface CatalogoItem {
  codigo: string;
  nombre: string;
  [k: string]: any;
}

// ============ FASE 3: MAESTROS ============

export interface Persona {
  id?: number;
  tipoIdentificacion: string;
  identificacion: string;
  razonSocial: string;
  nombreComercial?: string;
  email?: string;
  telefono?: string;
  celular?: string;
  direccion?: string;
  ciudad?: string;
  provincia?: string;
  activo?: boolean;
}

export interface Cliente {
  id: number;
  personaId: number;
  tipoIdentificacion: string;
  identificacion: string;
  razonSocial: string;
  nombreComercial?: string;
  email?: string;
  telefono?: string;
  celular?: string;
  direccion?: string;
  ciudad?: string;
  provincia?: string;
  tipoCliente: string;
  limiteCredito: number;
  diasCredito: number;
  descuentoDefecto: number;
  vendedorId?: number;
  observaciones?: string;
  activo: boolean;
}

export interface Proveedor {
  id: number;
  personaId: number;
  tipoIdentificacion: string;
  identificacion: string;
  razonSocial: string;
  nombreComercial?: string;
  email?: string;
  telefono?: string;
  celular?: string;
  direccion?: string;
  ciudad?: string;
  provincia?: string;
  contactoComercial?: string;
  telefonoContacto?: string;
  emailContacto?: string;
  plazoPagoDias: number;
  cuentaContable?: string;
  observaciones?: string;
  activo: boolean;
}

export interface Vendedor {
  id: number;
  personaId: number;
  tipoIdentificacion: string;
  identificacion: string;
  razonSocial: string;
  email?: string;
  telefono?: string;
  celular?: string;
  codigo: string;
  sucursalId?: number;
  porcentajeComision: number;
  metaMensual: number;
  activo: boolean;
}

export interface MarcaProducto {
  id: number;
  nombre: string;
  descripcion?: string;
  activo: boolean;
}

export interface CategoriaProducto {
  id: number;
  nombre: string;
  padreId?: number;
  descripcion?: string;
  activo: boolean;
}

export interface CategoriaNodo {
  id: number;
  nombre: string;
  descripcion?: string;
  activo: boolean;
  hijos: CategoriaNodo[];
}

export interface UnidadMedida {
  id: number;
  codigo: string;
  nombre: string;
  permiteDecimales: boolean;
  activo: boolean;
}

export interface Producto {
  id: number;
  codigo: string;
  codigoBarras?: string;
  codigoFabricante?: string;
  nombre: string;
  descripcion?: string;
  marcaId?: number;
  categoriaId?: number;
  unidadMedidaId: number;
  costoPromedio: number;
  costoUltimaCompra: number;
  precioMinorista: number;
  precioMayorista: number;
  precioEspecial: number;
  ivaTarifaId?: number;
  iceTarifaId?: number;
  irbpnrTarifaId?: number;
  stockMinimo: number;
  stockMaximo: number;
  controlaStock: boolean;
  permiteDecimales: boolean;
  imagenPath?: string;
  observaciones?: string;
  activo: boolean;
}

export interface CodigoAlterno {
  id: number;
  productoId: number;
  tipo: string;
  codigo: string;
  descripcion?: string;
}

export interface CompatibilidadVehicular {
  id: number;
  productoId: number;
  modeloId: number;
  marcaNombre: string;
  modeloNombre: string;
  anioDesde?: number;
  anioHasta?: number;
  observaciones?: string;
}

export interface MarcaVehiculo {
  id: number;
  nombre: string;
  paisOrigen?: string;
  activo: boolean;
  modelos: ModeloVehiculo[];
}

export interface ModeloVehiculo {
  id: number;
  marcaId: number;
  nombre: string;
  activo: boolean;
}

export interface Page<T> extends PageResponse<T> {}
