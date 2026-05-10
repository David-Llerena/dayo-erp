import { useEffect, useState } from 'react';
import { Select, Spin } from 'antd';
import { proveedoresApi } from '../../api/maestros';
import type { Proveedor } from '../../types';

interface Props {
  value?: number;
  onChange?: (id: number | undefined, p?: Proveedor) => void;
  placeholder?: string;
  style?: React.CSSProperties;
}

let timeoutId: ReturnType<typeof setTimeout> | null = null;

export const SelectorProveedor = ({ value, onChange, placeholder = 'Buscar proveedor...', style }: Props) => {
  const [opciones, setOpciones] = useState<Proveedor[]>([]);
  const [loading, setLoading] = useState(false);

  const buscar = (q: string) => {
    if (timeoutId) clearTimeout(timeoutId);
    if (!q || q.length < 2) { setOpciones([]); return; }
    timeoutId = setTimeout(async () => {
      setLoading(true);
      try {
        const res = await proveedoresApi.buscar(q, 0, 20);
        setOpciones(res.content);
      } finally { setLoading(false); }
    }, 300);
  };

  useEffect(() => {
    if (value && !opciones.find(o => o.id === value)) {
      proveedoresApi.obtener(value).then(p => setOpciones([p, ...opciones]));
    }
  }, [value]);

  return (
    <Select
      showSearch filterOption={false} value={value}
      onChange={(v) => {
        const p = opciones.find(o => o.id === v);
        onChange?.(v, p);
      }}
      placeholder={placeholder} style={style}
      onSearch={buscar} notFoundContent={loading ? <Spin size="small" /> : 'Escribe para buscar'}
      options={opciones.map(p => ({
        value: p.id,
        label: `${p.identificacion} - ${p.razonSocial}`,
      }))}
      allowClear
    />
  );
};
