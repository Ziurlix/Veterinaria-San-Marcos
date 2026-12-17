import { fireEvent, render, screen, waitFor, within } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import { AppContext } from '../context/AppContext';
import { cambiarRolUsuarioApi, obtenerUsuariosAdmin } from '../service/api';
import AdministrarUsuarios from './AdministrarUsuarios';

vi.mock('../service/api', () => ({
  cambiarRolUsuarioApi: vi.fn(),
  obtenerUsuariosAdmin: vi.fn()
}));

const administrador = {
  id: 1,
  nombre: 'Admin',
  correo: 'admin@example.cl',
  telefono: '912345678',
  rol: 'ADMINISTRADOR'
};

const trabajador = {
  id: 2,
  nombre: 'Trabajador',
  correo: 'trabajador@example.cl',
  telefono: '987654321',
  rol: 'CLIENTE'
};

const renderPagina = (usuarioActual = administrador) => render(
  <MemoryRouter>
    <AppContext.Provider value={{ usuarioActual }}>
      <AdministrarUsuarios />
    </AppContext.Provider>
  </MemoryRouter>
);

describe('administración de usuarios', () => {
  beforeEach(() => {
    vi.clearAllMocks();
    obtenerUsuariosAdmin.mockResolvedValue({
      usuarios: [administrador, trabajador],
      pagina: 0,
      tamanio: 20,
      total: 2,
      totalPaginas: 1
    });
  });

  it('solo carga usuarios cuando la sesión tiene rol administrador', async () => {
    renderPagina({ ...trabajador, rol: 'VENDEDOR' });

    expect(screen.getByRole('alert')).toHaveTextContent(
      'No tienes permisos para administrar usuarios.'
    );
    expect(obtenerUsuariosAdmin).not.toHaveBeenCalled();
  });

  it('permite al administrador asignar el rol vendedor', async () => {
    cambiarRolUsuarioApi.mockResolvedValue({ ...trabajador, rol: 'VENDEDOR' });
    renderPagina();

    const filaTrabajador = (await screen.findByText('trabajador@example.cl')).closest('tr');
    fireEvent.change(within(filaTrabajador).getByRole('combobox'), {
      target: { value: 'VENDEDOR' }
    });
    fireEvent.click(within(filaTrabajador).getByRole('button', { name: 'Guardar rol' }));

    await waitFor(() => {
      expect(cambiarRolUsuarioApi).toHaveBeenCalledWith(2, 'VENDEDOR');
    });
    expect(await screen.findByText('Se actualizó el rol de Trabajador.')).toBeInTheDocument();
    expect(screen.getByRole('combobox', { name: 'Rol de Trabajador' })).toHaveValue('VENDEDOR');
  });

  it('no permite editar el rol de la propia cuenta administradora', async () => {
    renderPagina();

    const filaAdministrador = (await screen.findByText('admin@example.cl')).closest('tr');
    expect(within(filaAdministrador).getByRole('combobox')).toBeDisabled();
    expect(within(filaAdministrador).getByRole('button', { name: 'Guardar rol' })).toBeDisabled();
  });
});
