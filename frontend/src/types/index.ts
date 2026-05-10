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

// ============ FASE 4: INVENTARIO ============

export interface StockDetalle {
  productoId: number;
  productoCodigo: string;
  productoNombre: string;
  bodegaId: number;
  bodegaNombre: string;
  cantidad: number;
  costoPromedio: number;
  valorTotal: number;
  stockMinimo: number;
  stockMaximo: number;
  stockBajo: boolean;
  fechaUltimoMovimiento?: string;
}

export interface KardexLinea {
  id: number;
  fecha: string;
  tipoMovimiento: string;
  productoId: number;
  productoCodigo: string;
  productoNombre: string;
  bodegaId: number;
  bodegaNombre: string;
  cantidad: number;
  saldoAnterior: number;
  saldoNuevo: number;
  costoUnitario: number;
  costoTotal: number;
  documentoTipo?: string;
  documentoNumero?: string;
  observacion?: string;
  usuario: string;
}

export interface MovimientoLinea {
  id?: number;
  productoId: number;
  productoCodigo: string;
  productoNombre: string;
  cantidad: number;
  costoUnitario: number;
}

export interface MovimientoDetalle {
  id: number;
  numero: string;
  tipo: string;
  bodegaOrigenId?: number;
  bodegaOrigenNombre?: string;
  bodegaDestinoId?: number;
  bodegaDestinoNombre?: string;
  motivo: string;
  observacion?: string;
  estado: string;
  fecha: string;
  fechaAplicado?: string;
  usuario: string;
  detalles: MovimientoLinea[];
}

export interface TomaFisica {
  id: number;
  numero: string;
  bodegaId: number;
  bodegaNombre: string;
  fechaInicio: string;
  fechaCierre?: string;
  estado: string;
  observacion?: string;
  usuario: string;
  movimientoId?: number;
  totalLineas: number;
  lineasContadas: number;
  lineasConDiferencia: number;
}

export interface TomaFisicaLinea {
  id: number;
  productoId: number;
  productoCodigo: string;
  productoNombre: string;
  stockSistema: number;
  stockFisico?: number;
  diferencia?: number;
  observacion?: string;
}

// ============ FASE 5: COMPRAS Y CXP ============

export interface CompraLinea {
  id?: number;
  productoId: number;
  productoCodigo: string;
  productoNombre: string;
  cantidad: number;
  costoUnitario: number;
  descuentoPorcentaje: number;
  descuentoValor: number;
  ivaTarifaId?: number;
  ivaPorcentaje: number;
  subtotal: number;
  iva: number;
  total: number;
}

export interface Compra {
  id: number;
  numero: string;
  proveedorId: number;
  proveedorRuc: string;
  proveedorNombre: string;
  bodegaId: number;
  bodegaNombre: string;
  tipoDocumento: string;
  serieDocumento?: string;
  numeroDocumento?: string;
  fechaEmision: string;
  fechaRecepcion: string;
  autorizacionSri?: string;
  formaPago: string;
  plazoDias: number;
  fechaVencimiento?: string;
  subtotal: number;
  descuento: number;
  baseIva: number;
  baseNoIva: number;
  iva: number;
  ice: number;
  total: number;
  estado: string;
  observacion?: string;
  fechaCreacion: string;
  fechaAplicacion?: string;
  fechaAnulacion?: string;
  motivoAnulacion?: string;
  usuario: string;
  detalles: CompraLinea[];
}

export interface Cxp {
  id: number;
  proveedorId: number;
  proveedorRuc: string;
  proveedorNombre: string;
  documentoTipo: string;
  documentoId: number;
  documentoNumero: string;
  fechaEmision: string;
  fechaVencimiento: string;
  montoTotal: number;
  montoPagado: number;
  saldo: number;
  estado: string;
  diasVencido: number;
  observacion?: string;
}

export interface PagoCxp {
  id: number;
  cuentaPagarId: number;
  fecha: string;
  monto: number;
  formaPago: string;
  referencia?: string;
  observacion?: string;
  usuario: string;
}

// ============ FASE 6: VENTAS, CAJA, CXC ============

// CAJA
export interface AperturaCaja {
  id: number;
  cajaId: number;
  cajaNombre: string;
  usuarioId: number;
  usuario: string;
  fechaApertura: string;
  montoInicial: number;
  fechaCierre?: string;
  montoEsperado?: number;
  montoFisico?: number;
  diferencia?: number;
  observacionApertura?: string;
  observacionCierre?: string;
  estado: string;
  totalEfectivoEnCaja: number;
  totalVentas: number;
  totalCobros: number;
  totalIngresosOtros: number;
  totalEgresos: number;
}

export interface MovimientoCaja {
  id: number;
  aperturaCajaId: number;
  tipo: string;
  monto: number;
  formaPago: string;
  descripcion: string;
  documentoTipo?: string;
  documentoId?: number;
  documentoNumero?: string;
  fecha: string;
}

// COTIZACION
export interface CotizacionLinea {
  id?: number;
  productoId: number;
  productoCodigo: string;
  productoNombre: string;
  cantidad: number;
  precioUnitario: number;
  descuentoPorcentaje: number;
  descuentoValor: number;
  ivaTarifaId?: number;
  ivaPorcentaje: number;
  subtotal: number;
  iva: number;
  total: number;
}

export interface Cotizacion {
  id: number;
  numero: string;
  clienteId: number;
  clienteIdentif: string;
  clienteNombre: string;
  vendedorId?: number;
  vendedorNombre?: string;
  bodegaId: number;
  bodegaNombre: string;
  fecha: string;
  fechaValidez: string;
  observacion?: string;
  subtotal: number;
  descuento: number;
  baseIva: number;
  baseNoIva: number;
  iva: number;
  total: number;
  estado: string;
  ventaId?: number;
  usuario: string;
  detalles: CotizacionLinea[];
}

// VENTA
export interface VentaLinea {
  id?: number;
  productoId: number;
  productoCodigo: string;
  productoNombre: string;
  cantidad: number;
  precioUnitario: number;
  costoUnitario: number;
  descuentoPorcentaje: number;
  descuentoValor: number;
  ivaTarifaId?: number;
  ivaPorcentaje: number;
  subtotal: number;
  iva: number;
  total: number;
  cantidadDevuelta: number;
}

export interface VentaPago {
  id?: number;
  formaPago: string;
  monto: number;
  referencia?: string;
}

export interface Venta {
  id: number;
  numero: string;
  clienteId: number;
  clienteIdentif: string;
  clienteNombre: string;
  vendedorId?: number;
  vendedorNombre?: string;
  bodegaId: number;
  bodegaNombre: string;
  aperturaCajaId?: number;
  tipoComprobante: string;
  serieDocumento?: string;
  numeroDocumento?: string;
  fechaEmision: string;
  formaPago: string;
  plazoDias: number;
  fechaVencimiento?: string;
  subtotal: number;
  descuento: number;
  baseIva: number;
  baseNoIva: number;
  iva: number;
  total: number;
  totalPagado: number;
  observacion?: string;
  estado: string;
  fechaAnulacion?: string;
  motivoAnulacion?: string;
  fechaCreacion: string;
  usuario: string;
  detalles: VentaLinea[];
  pagos: VentaPago[];
}

// CXC
export interface Cxc {
  id: number;
  clienteId: number;
  clienteIdentif: string;
  clienteNombre: string;
  documentoTipo: string;
  documentoId: number;
  documentoNumero: string;
  fechaEmision: string;
  fechaVencimiento: string;
  montoTotal: number;
  montoCobrado: number;
  saldo: number;
  estado: string;
  diasVencido: number;
  observacion?: string;
}

export interface Cobro {
  id: number;
  cuentaCobrarId: number;
  aperturaCajaId?: number;
  fecha: string;
  monto: number;
  formaPago: string;
  referencia?: string;
  observacion?: string;
  usuario: string;
}

// NOTA CREDITO
export interface NotaCreditoLinea {
  id?: number;
  ventaDetId: number;
  productoId: number;
  productoCodigo: string;
  productoNombre: string;
  cantidad: number;
  precioUnitario: number;
  ivaPorcentaje: number;
  subtotal: number;
  iva: number;
  total: number;
}

export interface NotaCredito {
  id: number;
  numero: string;
  ventaId: number;
  ventaNumero: string;
  fecha: string;
  motivo: string;
  devuelveAInventario: boolean;
  subtotal: number;
  iva: number;
  total: number;
  estado: string;
  usuario: string;
  detalles: NotaCreditoLinea[];
}

// ============ FASE 7: FACTURACION ELECTRONICA ============

export interface ComprobanteElectronico {
  id: number;
  tipoComprobante: string;
  documentoTipo: string;
  documentoId: number;
  documentoNumero: string;
  establecimiento: string;
  puntoEmision: string;
  secuencial: string;
  numeroCompleto: string;
  claveAcceso: string;
  ambiente: string;
  tipoEmision: string;
  rucEmisor: string;
  razonSocialEmisor: string;
  tipoIdentificacionReceptor?: string;
  identificacionReceptor?: string;
  razonSocialReceptor?: string;
  emailReceptor?: string;
  fechaEmision: string;
  totalSinImpuestos: number;
  totalDescuento: number;
  valorIva: number;
  valorIce: number;
  importeTotal: number;
  estado: string;
  motivoRechazo?: string;
  intentosEnvio: number;
  numeroAutorizacion?: string;
  fechaAutorizacion?: string;
  emailEnviado: boolean;
  fechaEmail?: string;
  fechaCreacion: string;
}

export interface RespuestaSri {
  id: number;
  operacion: string;
  estadoRespuesta: string;
  mensaje: string;
  fecha: string;
}

export interface CertificadoInfo {
  id: number;
  nombreArchivo: string;
  razonSocial: string;
  serial: string;
  fechaEmision: string;
  fechaExpiracion: string;
  activo: boolean;
  expirado: boolean;
  diasParaVencer: number;
}

// ============ FASE 8: PAGOS EN LINEA ============

export interface Pasarela {
  id: number;
  codigo: string;
  nombre: string;
  proveedor: string;
  activo: boolean;
  ambiente: string;
  moneda: string;
  comisionPorcentaje: number;
  comisionFija: number;
  credencialesConfiguradas: boolean;
  merchantId?: string;
  urlBasePruebas?: string;
  urlBaseProduccion?: string;
}

export interface OrdenPago {
  id: number;
  codigo: string;
  tokenPublico: string;
  documentoTipo?: string;
  documentoId?: number;
  documentoNumero?: string;
  clienteId?: number;
  clienteEmail?: string;
  clienteNombre?: string;
  clienteIdentif?: string;
  monto: number;
  moneda: string;
  descripcion: string;
  referenciaExterna?: string;
  fechaExpiracion?: string;
  estado: string;
  fechaCreacion: string;
  urlPago: string;
  intentos: number;
  tieneAprobada: boolean;
}

export interface TransaccionPago {
  id: number;
  codigo: string;
  ordenPagoId: number;
  pasarelaId: number;
  pasarelaNombre: string;
  monto: number;
  moneda: string;
  referenciaPasarela?: string;
  paymentId?: string;
  authorizationCode?: string;
  metodoPago?: string;
  ultimos4Tarjeta?: string;
  marcaTarjeta?: string;
  estado: string;
  mensajePasarela?: string;
  fechaCreacion: string;
  fechaAprobacion?: string;
  cobroId?: number;
  conciliada: boolean;
}

export interface WebhookPago {
  id: number;
  proveedor: string;
  eventoTipo?: string;
  pasarelaId?: number;
  transaccionId?: number;
  firmaValida: boolean;
  estadoProcesamiento: string;
  mensajeProcesamiento?: string;
  intentos: number;
  ipOrigen?: string;
  fechaRecepcion: string;
  fechaProcesamiento?: string;
}

export interface PasarelaPublica {
  id: number;
  codigo: string;
  nombre: string;
  proveedor: string;
  ambiente: string;
}

export interface InfoPagoPublica {
  tokenPublico: string;
  monto: number;
  moneda: string;
  descripcion: string;
  clienteNombre?: string;
  documentoNumero?: string;
  estado: string;
  fechaExpiracion?: string;
  pasarelasDisponibles: PasarelaPublica[];
  expirada: boolean;
}

// ============ FASE 9: BANCOS ============

export interface Banco {
  id: number;
  codigo: string;
  nombre: string;
  swift?: string;
  pais: string;
  activo: boolean;
}

export interface CuentaBancaria {
  id: number;
  bancoId: number;
  bancoNombre: string;
  alias: string;
  numeroCuenta: string;
  tipoCuenta: string;
  titular: string;
  moneda: string;
  saldoInicial: number;
  saldoActual: number;
  saldoConciliado: number;
  fechaApertura?: string;
  activo: boolean;
  observacion?: string;
}

export interface MovimientoBancario {
  id: number;
  codigo: string;
  cuentaBancariaId: number;
  cuentaAlias: string;
  fecha: string;
  tipo: string;
  monto: number;
  saldoDespues: number;
  descripcion: string;
  referencia?: string;
  documentoTipo?: string;
  documentoId?: number;
  documentoNumero?: string;
  cobroId?: number;
  pagoId?: number;
  transaccionPagoId?: number;
  transferenciaId?: number;
  conciliado: boolean;
  conciliacionId?: number;
  observacion?: string;
  fechaCreacion: string;
  usuario: string;
}

export interface TransferenciaBancaria {
  id: number;
  codigo: string;
  cuentaOrigenId: number;
  cuentaOrigenAlias: string;
  cuentaDestinoId: number;
  cuentaDestinoAlias: string;
  fecha: string;
  monto: number;
  referencia?: string;
  descripcion: string;
  movimientoEnvioId?: number;
  movimientoRecepcionId?: number;
  fechaCreacion: string;
  usuario: string;
}

export interface ConciliacionBancaria {
  id: number;
  codigo: string;
  cuentaBancariaId: number;
  cuentaAlias: string;
  fechaInicio: string;
  fechaFin: string;
  saldoInicialExtracto: number;
  saldoFinalExtracto: number;
  saldoInicialErp: number;
  saldoFinalErp: number;
  diferencia: number;
  movimientosConciliados: number;
  estado: string;
  observacion?: string;
  fechaCierre?: string;
  fechaCreacion: string;
  usuario: string;
  lineasExtracto: number;
  lineasMatcheadas: number;
  lineasNoEncontradas: number;
}

export interface LineaExtracto {
  id: number;
  conciliacionId: number;
  fecha: string;
  descripcion: string;
  referencia?: string;
  monto: number;
  tipo: string;
  movimientoMatchedId?: number;
  estado: string;
  observacion?: string;
}

// ============ FASE 10: CONTABILIDAD ============

export interface CuentaContable {
  id: number;
  codigo: string;
  nombre: string;
  padreId?: number;
  padreCodigo?: string;
  nivel: number;
  tipo: string;
  naturaleza: string;
  movimiento: boolean;
  activo: boolean;
  descripcion?: string;
  saldo: number;
}

export interface CuentaArbol {
  id: number;
  codigo: string;
  nombre: string;
  tipo: string;
  naturaleza: string;
  movimiento: boolean;
  activo: boolean;
  saldo: number;
  nivel: number;
  hijos: CuentaArbol[];
}

export interface CuentaDefault {
  id: number;
  concepto: string;
  cuentaId?: number;
  cuentaCodigo?: string;
  cuentaNombre?: string;
  descripcion?: string;
}

export interface PeriodoContable {
  id: number;
  nombre: string;
  anio: number;
  mes?: number;
  fechaInicio: string;
  fechaFin: string;
  estado: string;
  fechaCierre?: string;
}

export interface AsientoLinea {
  id?: number;
  cuentaId: number;
  cuentaCodigo: string;
  cuentaNombre: string;
  debe: number;
  haber: number;
  descripcion?: string;
  entidadTipo?: string;
  entidadId?: number;
  orden: number;
}

export interface Asiento {
  id: number;
  numero: string;
  fecha: string;
  periodoId: number;
  periodoNombre: string;
  tipo: string;
  descripcion: string;
  referencia?: string;
  documentoTipo?: string;
  documentoId?: number;
  documentoNumero?: string;
  totalDebe: number;
  totalHaber: number;
  estado: string;
  fechaCreacion: string;
  usuario: string;
  fechaAnulacion?: string;
  motivoAnulacion?: string;
  asientoReversaId?: number;
  asientoOriginalId?: number;
  lineas: AsientoLinea[];
}

export interface FilaLibroDiario {
  asientoId: number;
  numero: string;
  fecha: string;
  tipo: string;
  descripcion: string;
  documentoNumero?: string;
  cuentaId: number;
  cuentaCodigo: string;
  cuentaNombre: string;
  debe: number;
  haber: number;
}

export interface FilaLibroMayor {
  asientoId: number;
  numero: string;
  fecha: string;
  descripcion: string;
  documentoNumero?: string;
  debe: number;
  haber: number;
  saldoCorrido: number;
}

export interface LibroMayor {
  cuentaId: number;
  cuentaCodigo: string;
  cuentaNombre: string;
  naturaleza: string;
  saldoInicial: number;
  totalDebe: number;
  totalHaber: number;
  saldoFinal: number;
  movimientos: FilaLibroMayor[];
}

export interface FilaBalanceComprobacion {
  cuentaId: number;
  cuentaCodigo: string;
  cuentaNombre: string;
  tipo: string;
  naturaleza: string;
  nivel: number;
  saldoInicial: number;
  totalDebe: number;
  totalHaber: number;
  saldoFinal: number;
}

export interface FilaResultado {
  codigo: string;
  nombre: string;
  monto: number;
}

export interface EstadoResultados {
  fechaInicio: string;
  fechaFin: string;
  totalIngresos: number;
  totalCostos: number;
  totalGastos: number;
  utilidadBruta: number;
  utilidadOperativa: number;
  utilidadNeta: number;
  ingresos: FilaResultado[];
  costos: FilaResultado[];
  gastos: FilaResultado[];
}

export interface FilaBalance {
  codigo: string;
  nombre: string;
  nivel: number;
  saldo: number;
}

export interface BalanceGeneral {
  fechaCorte: string;
  totalActivo: number;
  totalPasivo: number;
  totalPatrimonio: number;
  utilidadEjercicio: number;
  activos: FilaBalance[];
  pasivos: FilaBalance[];
  patrimonio: FilaBalance[];
}

// ============ FASE 11: REPORTES Y DASHBOARD ============

export interface ResumenVentas {
  desde: string; hasta: string;
  cantidadVentas: number; ventasAnuladas: number;
  totalBruto: number; totalDescuentos: number; totalIva: number; totalNeto: number;
  ticketPromedio: number; costoTotal: number; utilidadBruta: number; margenPct: number;
}
export interface VentasPorVendedor {
  vendedorId: number; vendedorNombre: string;
  cantidadVentas: number; totalNeto: number; utilidad: number;
}
export interface VentasPorCliente {
  clienteId: number; identificacion: string; clienteNombre: string;
  cantidadVentas: number; totalNeto: number; ultimaCompra: string;
}
export interface VentasPorProducto {
  productoId: number; codigo: string; nombre: string;
  cantidadVendida: number; totalNeto: number; utilidad: number; margenPct: number;
}
export interface VentasPorDia { fecha: string; cantidad: number; monto: number; }
export interface ResumenCompras {
  desde: string; hasta: string;
  cantidadCompras: number; comprasAnuladas: number;
  totalBruto: number; totalIva: number; totalNeto: number;
}
export interface ComprasPorProveedor {
  proveedorId: number; identificacion: string; proveedorNombre: string;
  cantidadCompras: number; totalNeto: number; ultimaCompra: string;
}
export interface InventarioValorizado {
  productoId: number; codigo: string; nombre: string; marca?: string; categoria?: string;
  stockTotal: number; costoPromedio: number; valorTotal: number;
  precioVenta: number; margenPct: number;
}
export interface RotacionProducto {
  productoId: number; codigo: string; nombre: string;
  stockActual: number; cantidadVendida: number; rotacion: number; diasInventario: number;
}
export interface ProductoSinMovimiento {
  productoId: number; codigo: string; nombre: string;
  stockActual: number; valorInmovilizado: number;
  ultimoMovimiento?: string; diasSinMovimiento: number;
}
export interface StockBajo {
  productoId: number; codigo: string; nombre: string;
  stockActual: number; stockMinimo: number; faltante: number;
}
export interface AntiguedadCartera {
  entidadId: number; identificacion: string; nombre: string;
  corriente: number; hasta30: number; hasta60: number; hasta90: number; mas90: number; total: number;
}
export interface DashboardKPIs {
  ventasHoy: number; cantidadVentasHoy: number;
  ventasMes: number; cantidadVentasMes: number;
  ventasMesAnterior: number; variacionMesPct: number;
  cxcTotal: number; cxcCantidad: number; cxcVencidas: number;
  cxpTotal: number; cxpCantidad: number; cxpVencidas: number;
  valorInventario: number; productosStockBajo: number; productosSinMov60d: number;
  saldoCajasAbiertas: number; cajasAbiertas: number;
  saldoBancos: number; cuentasBancos: number;
  utilidadMes: number;
}
export interface DashboardCompleto {
  kpis: DashboardKPIs;
  serieVentas: { fecha: string; monto: number }[];
  topProductos: { codigo: string; nombre: string; cantidad: number; monto: number }[];
}
