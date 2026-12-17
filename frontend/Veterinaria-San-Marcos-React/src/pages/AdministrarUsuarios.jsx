import { useContext, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { AppContext } from '../context/AppContext';
import { cambiarRolUsuarioApi, obtenerUsuariosAdmin } from '../service/api';

const ROLES = ['CLIENTE', 'VENDEDOR', 'ADMINISTRADOR'];
const TAMANIO_PAGINA = 20;

export default function AdministrarUsuarios() {
  const { usuarioActual } = useContext(AppContext);
  const esAdministrador = usuarioActual?.rol === 'ADMINISTRADOR';
  const [usuarios, setUsuarios] = useState([]);
  const [correoFiltro, setCorreoFiltro] = useState('');
  const [correoBuscado, setCorreoBuscado] = useState('');
  const [pagina, setPagina] = useState(0);
  const [totalUsuarios, setTotalUsuarios] = useState(0);
  const [totalPaginas, setTotalPaginas] = useState(0);
  const [rolesPendientes, setRolesPendientes] = useState({});
  const [cargando, setCargando] = useState(true);
  const [guardandoId, setGuardandoId] = useState(null);
  const [error, setError] = useState('');
  const [mensaje, setMensaje] = useState('');

  useEffect(() => {
    if (!esAdministrador) return;

    let activo = true;
    obtenerUsuariosAdmin({
      correo: correoBuscado,
      pagina,
      tamanio: TAMANIO_PAGINA
    })
      .then((resultado) => {
        if (!activo) return;
        setUsuarios(resultado.usuarios);
        setTotalUsuarios(resultado.total);
        setTotalPaginas(resultado.totalPaginas);
      })
      .catch((err) => {
        if (activo) setError(err.message || 'No se pudieron cargar los usuarios.');
      })
      .finally(() => {
        if (activo) setCargando(false);
      });

    return () => {
      activo = false;
    };
  }, [esAdministrador, correoBuscado, pagina]);

  const buscarCorreo = (event) => {
    event.preventDefault();
    setCargando(true);
    setError('');
    setPagina(0);
    setCorreoBuscado(correoFiltro.trim());
  };

  const limpiarBusqueda = () => {
    setCargando(true);
    setError('');
    setCorreoFiltro('');
    setPagina(0);
    setCorreoBuscado('');
  };

  const cambiarPagina = (nuevaPagina) => {
    setCargando(true);
    setError('');
    setPagina(nuevaPagina);
  };

  const guardarRol = async (usuario) => {
    const rol = rolesPendientes[usuario.id] || usuario.rol;
    if (rol === usuario.rol) return;

    setError('');
    setMensaje('');
    setGuardandoId(usuario.id);
    try {
      const actualizado = await cambiarRolUsuarioApi(usuario.id, rol);
      setUsuarios((actuales) =>
        actuales.map((actual) => actual.id === actualizado.id ? actualizado : actual)
      );
      setRolesPendientes((pendientes) => {
        const siguientes = { ...pendientes };
        delete siguientes[usuario.id];
        return siguientes;
      });
      setMensaje(`Se actualizó el rol de ${actualizado.nombre}.`);
    } catch (err) {
      setError(err.message || 'No se pudo actualizar el rol.');
    } finally {
      setGuardandoId(null);
    }
  };

  if (!esAdministrador) {
    return (
      <section className="container py-5">
        <div className="alert alert-danger" role="alert">
          No tienes permisos para administrar usuarios.
        </div>
        <Link className="btn btn-outline-primary" to="/">Volver al inicio</Link>
      </section>
    );
  }

  return (
    <section className="container py-5">
      <div className="d-flex flex-column flex-md-row justify-content-between align-items-md-center gap-3 mb-4">
        <div>
          <h1 className="h3 mb-1">Administrar usuarios</h1>
          <p className="text-muted mb-0">Asigna permisos de cliente, vendedor o administrador.</p>
        </div>
        <Link className="btn btn-outline-primary" to="/">Volver al inicio</Link>
      </div>

      {error && <div className="alert alert-danger" role="alert">{error}</div>}
      {mensaje && <div className="alert alert-success" role="status">{mensaje}</div>}

      <form className="row g-2 mb-4" onSubmit={buscarCorreo}>
        <div className="col-sm-8 col-md-6">
          <label className="form-label" htmlFor="filtroCorreoUsuario">Buscar por correo exacto</label>
          <input
            id="filtroCorreoUsuario"
            className="form-control"
            type="email"
            value={correoFiltro}
            onChange={(event) => setCorreoFiltro(event.target.value)}
            placeholder="nombre@correo.cl"
          />
        </div>
        <div className="col-auto align-self-end">
          <button className="btn btn-primary" type="submit">Buscar</button>
        </div>
        {correoBuscado && (
          <div className="col-auto align-self-end">
            <button className="btn btn-outline-secondary" type="button" onClick={limpiarBusqueda}>
              Mostrar todos
            </button>
          </div>
        )}
      </form>

      {cargando ? (
        <div className="text-center py-5" role="status">
          <span className="spinner-border text-success me-2" aria-hidden="true"></span>
          Cargando usuarios...
        </div>
      ) : (
        <div className="table-responsive">
          <table className="table table-striped align-middle">
            <thead>
              <tr>
                <th scope="col">Nombre</th>
                <th scope="col">Correo</th>
                <th scope="col">Teléfono</th>
                <th scope="col">Rol</th>
                <th scope="col"><span className="visually-hidden">Acciones</span></th>
              </tr>
            </thead>
            <tbody>
              {usuarios.map((usuario) => {
                const esCuentaActual = usuario.correo.toLowerCase() ===
                  usuarioActual.correo.toLowerCase();
                const rolSeleccionado = rolesPendientes[usuario.id] || usuario.rol;

                return (
                  <tr key={usuario.id}>
                    <td>{usuario.nombre}</td>
                    <td>{usuario.correo}</td>
                    <td>{usuario.telefono}</td>
                    <td>
                      <select
                        className="form-select"
                        aria-label={`Rol de ${usuario.nombre}`}
                        value={rolSeleccionado}
                        disabled={esCuentaActual || guardandoId === usuario.id}
                        onChange={(event) => setRolesPendientes((pendientes) => ({
                          ...pendientes,
                          [usuario.id]: event.target.value
                        }))}
                      >
                        {ROLES.map((rol) => <option key={rol} value={rol}>{rol}</option>)}
                      </select>
                    </td>
                    <td>
                      <button
                        type="button"
                        className="btn btn-sm btn-primary"
                        disabled={esCuentaActual || rolSeleccionado === usuario.rol ||
                          guardandoId === usuario.id}
                        onClick={() => guardarRol(usuario)}
                      >
                        {guardandoId === usuario.id ? 'Guardando...' : 'Guardar rol'}
                      </button>
                    </td>
                  </tr>
                );
              })}
              {usuarios.length === 0 && !error && (
                <tr>
                  <td colSpan="5" className="text-center text-muted py-4">
                    {correoBuscado ? 'No se encontró un usuario con ese correo.' : 'No hay usuarios registrados.'}
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      )}
      {!cargando && totalUsuarios > 0 && (
        <div className="d-flex flex-column flex-sm-row justify-content-between align-items-sm-center gap-2 mt-3">
          <span className="small text-muted">
            {correoBuscado
              ? `Resultado para ${correoBuscado}`
              : `${totalUsuarios} usuarios · Página ${pagina + 1} de ${totalPaginas}`}
          </span>
          {!correoBuscado && (
            <div className="btn-group">
              <button
                type="button"
                className="btn btn-outline-primary"
                disabled={pagina === 0}
                onClick={() => cambiarPagina(pagina - 1)}
              >
                Anterior
              </button>
              <button
                type="button"
                className="btn btn-outline-primary"
                disabled={pagina + 1 >= totalPaginas}
                onClick={() => cambiarPagina(pagina + 1)}
              >
                Siguiente
              </button>
            </div>
          )}
        </div>
      )}
      <p className="small text-muted mt-3">
        Para proteger el acceso, no puedes cambiar tu propio rol desde esta pantalla.
        Los cambios se aplican al backend de inmediato; el usuario debe iniciar sesión nuevamente
        para actualizar su interfaz.
      </p>
    </section>
  );
}
