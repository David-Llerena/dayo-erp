import { useEffect, useState } from 'react';
import { Select, Spin } from 'antd';
import { productosApi } from '../../api/maestros';
import type { Producto } from '../../types';

interface Props {
  value?: number;
  onChange?: (productoId: number | undefined, producto?: Producto) => void;
  placeholder?: string;
  disabled?: boolean;
  style?: React.CSSProperties;
}

let timeoutId: ReturnType<typeof setTimeout> | null = null;

export const SelectorProducto = ({ value, onChange, placeholder = 'Buscar producto...', disabled, style }: Props) => {
  const [opciones, setOpciones] = useState<Producto[]>([]);
  const [loading, setLoading] = useState(false);

  const buscar = (q: string) => {
    if (timeoutId) clearTimeout(timeoutId);
    if (!q || q.length < 2) { setOpciones([]); return; }
    timeoutId = setTimeout(async () => {
      setLoading(true);
      try {
        const res = await productosApi.buscar({ q, soloActivos: true, page: 0, size: 20 });
        setOpciones(res.content);
      } finally { setLoading(false); }
    }, 300);
  };

  // Si llega un value, pero no esta en opciones, buscar el producto
  useEffect(() => {
    if (value && !opciones.find(o => o.id === value)) {
      productosApi.obtener(value).then(p => setOpciones([p, ...opciones]));
    }
  }, [value]);

  return (
    <Select
      showSearch filterOption={false} value={value} onChange={(v) => {
        const prod = opciones.find(o => o.id === v);
        onChange?.(v, prod);
      }}
      placeholder={placeholder} disabled={disabled} style={style}
      onSearch={buscar} notFoundContent={loading ? <Spin size="small" /> : 'Escribe para buscar'}
      options={opciones.map(p => ({ value: p.id, label: `${p.codigo} - ${p.nombre}` }))}
      allowClear
    />
  );
};
