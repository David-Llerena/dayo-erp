import { useEffect, useState } from 'react';
import { Select, Spin } from 'antd';
import { clientesApi } from '../../api/maestros';
import type { Cliente } from '../../types';

interface Props {
  value?: number;
  onChange?: (id: number | undefined, c?: Cliente) => void;
  placeholder?: string;
  style?: React.CSSProperties;
  disabled?: boolean;
}

let timeoutId: ReturnType<typeof setTimeout> | null = null;

export const SelectorCliente = ({ value, onChange, placeholder = 'Buscar cliente...', style, disabled }: Props) => {
  const [opciones, setOpciones] = useState<Cliente[]>([]);
  const [loading, setLoading] = useState(false);

  const buscar = (q: string) => {
    if (timeoutId) clearTimeout(timeoutId);
    if (!q || q.length < 2) { setOpciones([]); return; }
    timeoutId = setTimeout(async () => {
      setLoading(true);
      try {
        const res = await clientesApi.buscar(q, 0, 20);
        setOpciones(res.content);
      } finally { setLoading(false); }
    }, 300);
  };

  useEffect(() => {
    if (value && !opciones.find(o => o.id === value)) {
      clientesApi.obtener(value).then(c => setOpciones([c, ...opciones]));
    }
  }, [value]);

  return (
    <Select showSearch filterOption={false} value={value}
      onChange={(v) => {
        const c = opciones.find(o => o.id === v);
        onChange?.(v, c);
      }}
      placeholder={placeholder} style={style} disabled={disabled}
      onSearch={buscar} notFoundContent={loading ? <Spin size="small" /> : 'Escribe para buscar'}
      options={opciones.map(c => ({
        value: c.id,
        label: `${c.identificacion} - ${c.razonSocial}`,
      }))}
      allowClear />
  );
};
