import { useContext, useEffect, useRef, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import flatpickr from 'flatpickr';
import 'flatpickr/dist/flatpickr.min.css';
import { Spanish } from 'flatpickr/dist/l10n/es.js';
import { AppContext } from '../context/AppContext';
import CATALOGO_SERVICIOS from '../data/catalogoServicios';
import { obtenerAgendaCitasApi } from '../service/api';

const TAMANIO_AGENDA = 20;
const FILTROS_VACIOS = { correo: '', mascota: '', fecha: '', servicio: '' };

const puedeEditarCita = (cita) => {
  if (!cita?.fecha || !cita?.hora) return false;
  const [dia, mes, anio] = cita.fecha.split('/').map(Number);
  const [horas, minutos] = cita.hora.split(':').map(Number);
  const fechaCita = new Date(anio, mes - 1, dia, horas, minutos);
  const diffHoras = (fechaCita.getTime() - Date.now()) / (1000 * 60 * 60);
  return diffHoras >= 2;
};

export default function ModalMisCitas() {
  const {
    usuarioActual,
    citas,
    cargandoCitas,
    solicitarAperturaCita,
    iniciarEdicionCita,
    cancelarCita,
    cerrarModalBootstrap
  } = useContext(AppContext);

  const [confirmandoId, setConfirmandoId] = useState(null);
  const [eliminandoId, setEliminandoId] = useState(null);
  const [errorComprobante, setErrorComprobante] = useState('');
  const [filtrosAgenda, setFiltrosAgenda] = useState(FILTROS_VACIOS);
  const [filtrosAplicados, setFiltrosAplicados] = useState(FILTROS_VACIOS);
  const [paginaAgenda, setPaginaAgenda] = useState(0);
  const [resultadoAgenda, setResultadoAgenda] = useState(null);
  const filtroFechaRef = useRef(null);
  const calendarioFechaRef = useRef(null);
  const navigate = useNavigate();

  const esPersonal = ['VENDEDOR', 'ADMINISTRADOR'].includes(usuarioActual?.rol);
  const esVendedor = usuarioActual?.rol === 'VENDEDOR';
  const claveAgenda = JSON.stringify({ filtrosAplicados, paginaAgenda });
  const resultadoAgendaActual = resultadoAgenda?.clave === claveAgenda
    ? resultadoAgenda.respuesta
    : null;
  const errorAgenda = resultadoAgenda?.clave === claveAgenda
    ? resultadoAgenda.error
    : '';
  const cargandoLista = esPersonal ? resultadoAgendaActual === null : cargandoCitas;
  const citasAgenda = resultadoAgendaActual?.citas || [];
  const misCitas = esPersonal
    ? citasAgenda
    : citas.filter(
      (cita) => usuarioActual && cita.usuario.toLowerCase() === usuarioActual.correo.toLowerCase()
    );

  useEffect(() => {
    if (!esPersonal || !filtroFechaRef.current) return undefined;

    calendarioFechaRef.current = flatpickr(filtroFechaRef.current, {
      locale: Spanish,
      dateFormat: 'd/m/Y',
      disableMobile: true,
      onChange: (_, fecha) => {
        setFiltrosAgenda((actuales) => ({ ...actuales, fecha }));
      }
    });

    return () => {
      calendarioFechaRef.current?.destroy();
      calendarioFechaRef.current = null;
    };
  }, [esPersonal]);

  useEffect(() => {
    if (!esPersonal) return undefined;

    let activo = true;
    obtenerAgendaCitasApi({
      ...filtrosAplicados,
      pagina: paginaAgenda,
      tamanio: TAMANIO_AGENDA
    })
      .then((respuesta) => {
        if (activo) setResultadoAgenda({ clave: claveAgenda, respuesta, error: '' });
      })
      .catch((error) => {
        if (activo) {
          setResultadoAgenda({
            clave: claveAgenda,
            respuesta: null,
            error: error.message || 'No se pudo cargar la agenda.'
          });
        }
      });

    return () => {
      activo = false;
    };
  }, [citas, esPersonal, filtrosAplicados, paginaAgenda, claveAgenda]);

  const buscarAgenda = (event) => {
    event.preventDefault();
    setPaginaAgenda(0);
    setFiltrosAplicados({
      correo: filtrosAgenda.correo.trim(),
      mascota: filtrosAgenda.mascota.trim(),
      fecha: filtrosAgenda.fecha,
      servicio: filtrosAgenda.servicio.trim()
    });
  };

  const limpiarFiltrosAgenda = () => {
    calendarioFechaRef.current?.clear();
    setFiltrosAgenda(FILTROS_VACIOS);
    setFiltrosAplicados(FILTROS_VACIOS);
    setPaginaAgenda(0);
  };

  const citasPendientes = misCitas.filter((cita) => !cita.pagado);
  const citasPagadas = misCitas.filter((cita) => cita.pagado);

  const irAPagar = (idCita) => {
    cerrarModalBootstrap('modalMisCitas');
    navigate(`/pago?id=${idCita}`);
  };

  const abrirNuevaCita = () => {
    cerrarModalBootstrap('modalMisCitas');
    setTimeout(() => solicitarAperturaCita(''), 200);
  };

  const confirmarCancelacion = async (idCita) => {
    setEliminandoId(idCita);
    await cancelarCita(idCita);
    setEliminandoId(null);
    setConfirmandoId(null);
  };

  const verComprobante = async (cita) => {
    const ventanaPdf = window.open('about:blank', '_blank');
    if (!ventanaPdf) {
      setErrorComprobante('Permite las ventanas emergentes para abrir el comprobante.');
      return;
    }
    ventanaPdf.opener = null;

    setErrorComprobante('');
    try {
      const { jsPDF } = await import('jspdf');
      const doc = new jsPDF();

      doc.setFontSize(22);
      doc.setTextColor(18, 62, 50);
      doc.text('Veterinaria San Marcos', 105, 20, null, null, 'center');

      doc.setFontSize(14);
      doc.setTextColor(100, 100, 100);
      doc.text('Comprobante de Pago Anticipado', 105, 30, null, null, 'center');

      doc.setLineWidth(0.5);
      doc.setDrawColor(200, 200, 200);
      doc.line(20, 40, 190, 40);

      doc.setFontSize(12);
      doc.setTextColor(0, 0, 0);
      doc.text('Código de Transacción:', 20, 55);
      doc.setFont(undefined, 'bold');
      doc.text(cita.transaccion || 'N/A', 75, 55);

      doc.setFont(undefined, 'normal');
      doc.text('Fecha de Emisión:', 20, 65);
      doc.text(new Date().toLocaleDateString('es-CL'), 75, 65);

      doc.text('Paciente (Mascota):', 20, 75);
      doc.text(cita.mascota, 75, 75);

      doc.text('Fecha de la Cita:', 20, 85);
      doc.text(`${cita.fecha} a las ${cita.hora}`, 75, 85);

      doc.text('Servicio Pagado:', 20, 95);
      const servicioSplit = doc.splitTextToSize(cita.servicio, 110);
      doc.text(servicioSplit, 75, 95);

      doc.setDrawColor(18, 62, 50);
      doc.line(20, 115, 190, 115);

      doc.setFontSize(10);
      doc.setTextColor(100, 100, 100);
      doc.text('¡Gracias por confiar el cuidado de tu mascota en nosotros!', 105, 125, null, null, 'center');

      const pdfUrl = URL.createObjectURL(doc.output('blob'));
      ventanaPdf.location.replace(pdfUrl);
      window.setTimeout(() => URL.revokeObjectURL(pdfUrl), 60000);
    } catch (error) {
      ventanaPdf.close();
      console.error('No se pudo generar el comprobante PDF:', error);
      setErrorComprobante('No se pudo generar el comprobante. Intenta nuevamente.');
    }
  };

  const renderLista = (lista, esPendiente) => {
    if (cargandoLista) {
      return (
        <div className="text-center py-4" role="status" aria-live="polite">
          <span className="spinner-border text-success mb-2" aria-hidden="true"></span>
          <p className="text-muted small mb-0">
            {esPersonal ? 'Cargando agenda...' : 'Cargando tus citas...'}
          </p>
        </div>
      );
    }

    if (esPersonal && errorAgenda) {
      return <div className="alert alert-danger mb-0" role="alert">{errorAgenda}</div>;
    }

    if (lista.length === 0) {
      return (
        <div className="text-center py-4 px-3">
          <div className="fs-1 text-muted mb-2">
            <i className={`fa-regular ${esPendiente ? 'fa-calendar-plus' : 'fa-folder-open'}`}></i>
          </div>
          <p className="fw-semibold mb-1">
            {esPersonal
              ? 'No hay citas para mostrar'
              : esPendiente ? 'No tienes citas pendientes' : 'Aún no tienes citas pagadas'}
          </p>
          <p className="text-muted small mb-3">
            {esPersonal
              ? 'Prueba ajustar o limpiar los filtros de búsqueda.'
              : esPendiente
              ? 'Agenda una hora para tu mascota en menos de un minuto.'
              : 'Cuando pagues una cita, tu comprobante aparecerá aquí.'}
          </p>
          {esPendiente && !esPersonal && (
            <button type="button" className="btn btn-primary btn-sm px-4" onClick={abrirNuevaCita}>
              <i className="fa-solid fa-plus me-1"></i> Solicitar una cita
            </button>
          )}
        </div>
      );
    }

    return lista.map((cita) => (
      <div className="cita-card" key={cita.id}>
        <div className="d-flex justify-content-between align-items-start gap-2 mb-2">
          <h3 className="h6 fw-bold mb-0">
            <i className="fa-regular fa-calendar me-2 text-success"></i>
            {cita.servicio}
          </h3>
          <span className={`badge ${cita.pagado ? 'bg-success' : 'bg-warning text-dark'}`}>
            {cita.pagado ? 'Pagada' : cita.estado}
          </span>
        </div>

        <div className="small mb-2">
          {esPersonal && <p className="mb-1"><strong>Cliente:</strong> {cita.usuario}</p>}
          <p className="mb-1"><strong>Mascota:</strong> {cita.mascota} ({cita.tipoMascota})</p>
          <p className="mb-1"><strong>Fecha y hora:</strong> {cita.fecha} · {cita.hora} hrs</p>
          <p className="mb-0"><strong>Motivo:</strong> {cita.motivo}</p>
        </div>

        {esVendedor ? (
          <p className="small text-muted mt-3 mb-0">Vista de agenda: solo lectura.</p>
        ) : cita.pagado ? (
          <div className="mt-3 p-3 bg-light rounded text-center border">
            <span className="badge bg-success mb-2">
              <i className="fa-solid fa-circle-check me-1"></i> Pago Confirmado
            </span>
            <small className="text-muted d-block mb-2">Código Tx: {cita.transaccion}</small>
            <button
              type="button"
              className="btn btn-sm btn-info text-white fw-bold w-100"
              onClick={() => verComprobante(cita)}
            >
              <i className="fa-solid fa-file-invoice me-1"></i> Ver Comprobante PDF
            </button>
          </div>
) : confirmandoId === cita.id ? (
          <div className="mt-3 p-2 bg-danger-subtle border border-danger rounded" role="alert" aria-live="polite">
            <p className="small fw-semibold text-danger mb-1">¿Seguro que deseas cancelar esta cita?</p>
            <p className="small text-muted mb-2">
              El horario ({cita.fecha} · {cita.hora} hrs) se liberará de inmediato para otros pacientes.
            </p>
            <div className="d-grid gap-2 d-sm-flex">
              <button
                type="button"
                className="btn btn-sm btn-danger"
                disabled={eliminandoId === cita.id}
                onClick={() => confirmarCancelacion(cita.id)}
              >
                {eliminandoId === cita.id ? 'Cancelando...' : 'Sí, cancelar cita'}
              </button>
              <button
                type="button"
                className="btn btn-sm btn-outline-secondary"
                disabled={eliminandoId === cita.id}
                onClick={() => setConfirmandoId(null)}
              >
                Volver
              </button>
            </div>
          </div>
        ) : (
          <div className="mt-3">
            <div className="d-grid gap-2 d-sm-flex acciones-cita-movil">
              <button
                type="button"
                className="btn btn-sm btn-success"
                onClick={() => irAPagar(cita.id)}
              >
                <i className="fa-regular fa-credit-card me-1"></i> Pagar anticipado
              </button>
              <button
                type="button"
                className="btn btn-sm btn-outline-primary"
                disabled={!puedeEditarCita(cita)}
                title={!puedeEditarCita(cita) ? 'Solo editable con al menos 2 horas de anticipación' : 'Editar cita'}
                onClick={() => iniciarEdicionCita(cita)}
              >
                <i className="fa-regular fa-pen-to-square me-1"></i> Editar
              </button>
              <button
                type="button"
                className="btn btn-sm btn-outline-danger"
                onClick={() => setConfirmandoId(cita.id)}
              >
                <i className="fa-regular fa-trash-can me-1"></i> Cancelar
              </button>
            </div>
            {!puedeEditarCita(cita) && (
              <small className="text-muted d-block mt-2">
                <i className="fa-solid fa-circle-info me-1"></i>
                Esta cita no se puede editar porque faltan menos de 2 horas para la atención.
              </small>
            )}
          </div>
        )}
      </div>
    ));
  };

  return (
    <div className="modal fade" id="modalMisCitas" tabIndex="-1" aria-labelledby="modalMisCitasLabel" aria-hidden="true">
      <div className="modal-dialog modal-dialog-centered modal-lg">
        <div className="modal-content">
          <div className="modal-header">
            <h2 className="modal-title fs-5" id="modalMisCitasLabel">
                <i className="fa-solid fa-list-check me-2"></i>
                {esPersonal ? 'Agenda de la clínica' : 'Mis citas'}
            </h2>
            <button type="button" className="btn-close" data-bs-dismiss="modal" aria-label="Cerrar"></button>
          </div>
          <div className="modal-body">
            {errorComprobante && (
              <div className="alert alert-warning small" role="alert" aria-live="polite">
                {errorComprobante}
              </div>
            )}
            {esPersonal && (
              <form className="row g-3 mb-3" onSubmit={buscarAgenda} aria-label="Filtros de agenda">
                <p className="small text-muted mb-0">
                  Los filtros son opcionales: usa uno, combina varios o déjalos vacíos para ver toda la agenda.
                </p>
                <div className="col-md-6">
                  <label htmlFor="filtroClienteAgenda" className="form-label">Correo del cliente</label>
                  <input
                    id="filtroClienteAgenda"
                    className="form-control"
                    type="email"
                    value={filtrosAgenda.correo}
                    onChange={(event) => setFiltrosAgenda({ ...filtrosAgenda, correo: event.target.value })}
                    placeholder="cliente@correo.cl"
                  />
                </div>
                <div className="col-md-6">
                  <label htmlFor="filtroMascotaAgenda" className="form-label">Mascota</label>
                  <input
                    id="filtroMascotaAgenda"
                    className="form-control"
                    type="search"
                    value={filtrosAgenda.mascota}
                    onChange={(event) => setFiltrosAgenda({ ...filtrosAgenda, mascota: event.target.value })}
                    placeholder="Nombre de la mascota"
                  />
                </div>
                <div className="col-md-6">
                  <label htmlFor="filtroFechaAgenda" className="form-label">Día</label>
                  <div className="input-group">
                    <input
                      ref={filtroFechaRef}
                      id="filtroFechaAgenda"
                      className="form-control"
                      type="text"
                      placeholder="dd/mm/aaaa"
                      value={filtrosAgenda.fecha}
                      readOnly
                    />
                    <button
                      type="button"
                      className="btn btn-outline-success"
                      onClick={() => calendarioFechaRef.current?.open()}
                      aria-label="Abrir calendario de filtros"
                    >
                      <i className="fa-regular fa-calendar" aria-hidden="true"></i>
                    </button>
                  </div>
                </div>
                <div className="col-md-6">
                  <label htmlFor="filtroServicioAgenda" className="form-label">Tratamiento o servicio</label>
                  <select
                    id="filtroServicioAgenda"
                    className="form-select"
                    value={filtrosAgenda.servicio}
                    onChange={(event) => setFiltrosAgenda({ ...filtrosAgenda, servicio: event.target.value })}
                  >
                    <option value="">Todos los servicios</option>
                    {Object.entries(CATALOGO_SERVICIOS).map(([categoria, servicios]) => (
                      <optgroup key={categoria} label={categoria}>
                        <option value={categoria}>Toda la categoría: {categoria}</option>
                        {servicios.map((servicio) => (
                          <option key={servicio.valor} value={servicio.valor}>
                            {servicio.texto}
                          </option>
                        ))}
                      </optgroup>
                    ))}
                  </select>
                </div>
                <div className="col-12 d-flex gap-2">
                  <button type="submit" className="btn btn-success">
                    <i className="fa-solid fa-magnifying-glass me-1"></i> Buscar
                  </button>
                  <button type="button" className="btn btn-outline-secondary" onClick={limpiarFiltrosAgenda}>
                    Limpiar filtros
                  </button>
                </div>
              </form>
            )}

            {esPersonal ? (
              <>
                {!cargandoLista && !errorAgenda && (
                  <p className="small text-muted mb-2">
                    Se muestran primero las citas más recientes.
                  </p>
                )}
                <div className="pt-2" id="listaAgenda">{renderLista(misCitas, true)}</div>
                {resultadoAgendaActual && !errorAgenda
                  && (misCitas.length > 0 || paginaAgenda > 0) && (
                  <div className="d-flex flex-wrap justify-content-between align-items-center gap-2 mt-3">
                    <small className="text-muted">
                      {misCitas.length} cita(s) en esta página
                    </small>
                    <div className="d-flex align-items-center gap-2">
                      <button
                        type="button"
                        className="btn btn-sm btn-outline-secondary"
                        disabled={!resultadoAgendaActual.hayAnterior}
                        onClick={() => setPaginaAgenda((pagina) => pagina - 1)}
                      >
                        Anterior
                      </button>
                      <span className="small" aria-live="polite">
                        Página {paginaAgenda + 1}
                      </span>
                      <button
                        type="button"
                        className="btn btn-sm btn-outline-secondary"
                        disabled={!resultadoAgendaActual.haySiguiente}
                        onClick={() => setPaginaAgenda((pagina) => pagina + 1)}
                      >
                        Siguiente
                      </button>
                    </div>
                  </div>
                )}
              </>
            ) : (
              <>
                <ul className="nav nav-tabs" id="misCitasTabs" role="tablist">
                  <li className="nav-item" role="presentation">
                    <button
                      className="nav-link active fw-bold"
                      id="pendientes-tab"
                      data-bs-toggle="tab"
                      data-bs-target="#pendientes"
                      type="button"
                      role="tab"
                      aria-controls="pendientes"
                      aria-selected="true"
                      style={{ color: '#123e32' }}
                    >
                      <i className="fa-regular fa-clock me-1"></i> Por Pagar ({citasPendientes.length})
                    </button>
                  </li>
                  <li className="nav-item" role="presentation">
                    <button
                      className="nav-link fw-bold"
                      id="pagadas-tab"
                      data-bs-toggle="tab"
                      data-bs-target="#pagadas"
                      type="button"
                      role="tab"
                      aria-controls="pagadas"
                      aria-selected="false"
                      style={{ color: '#495057' }}
                    >
                      <i className="fa-solid fa-check-double me-1"></i> Historial ({citasPagadas.length})
                    </button>
                  </li>
                </ul>

                <div className="tab-content pt-3" id="misCitasTabsContent">
                  <div className="tab-pane fade show active" id="pendientes" role="tabpanel" aria-labelledby="pendientes-tab">
                    <div id="listaCitasPendientes">{renderLista(citasPendientes, true)}</div>
                  </div>

                  <div className="tab-pane fade" id="pagadas" role="tabpanel" aria-labelledby="pagadas-tab">
                    <div id="listaCitasPagadas">{renderLista(citasPagadas, false)}</div>
                  </div>
                </div>
              </>
            )}
          </div>
          <div className="modal-footer">
            <button
              type="button"
              className="btn btn-outline-primary me-auto"
              data-bs-toggle="modal"
              data-bs-target="#modalCuenta"
            >
              <i className="fa-solid fa-arrow-left me-2"></i> Volver a Mi cuenta
            </button>
            <button type="button" className="btn btn-secondary" data-bs-dismiss="modal">
              Cerrar
            </button>
          </div>
        </div>
      </div>
    </div>
  );
}