import { useState } from 'react';
import { useAuth } from './context/AuthContext';
import Login from './components/Login';
import Catalogo from './components/Catalogo';
import MisSolicitudes from './components/MisSolicitudes';
import AdminSolicitudes from './components/AdminSolicitudes';

export default function App() {
  const { usuario, cargando, cerrarSesion } = useAuth();
  const [vista, setVista] = useState<'catalogo' | 'solicitudes'>('catalogo');

  async function salir() {
    await cerrarSesion();
    setVista('catalogo');
  }

  if (cargando) {
    return <div className="centrado">Cargando...</div>;
  }

  if (!usuario) {
    return <Login />;
  }

  const esLaboratorista = usuario.rol === 'LABORATORISTA';

  return (
    <div className="app">
      <header className="cabecera">
        <div>
          <strong>Prestamo de equipos</strong>
          <nav className="tabs">
            <button className={vista === 'catalogo' ? 'activo' : ''} onClick={() => setVista('catalogo')}>
              Catalogo
            </button>
            <button className={vista === 'solicitudes' ? 'activo' : ''} onClick={() => setVista('solicitudes')}>
              {esLaboratorista ? 'Todas las solicitudes' : 'Mis solicitudes'}
            </button>
          </nav>
        </div>
        <div className="usuario">
          <span>{usuario.username} ({usuario.rol})</span>
          <button className="secundario" onClick={salir}>Salir</button>
        </div>
      </header>

      <main>
        {vista === 'catalogo' && <Catalogo esLaboratorista={esLaboratorista} />}
        {vista === 'solicitudes' && (esLaboratorista ? <AdminSolicitudes /> : <MisSolicitudes />)}
      </main>
    </div>
  );
}
