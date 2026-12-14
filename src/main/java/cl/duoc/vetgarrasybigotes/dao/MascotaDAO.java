package cl.duoc.vetgarrasybigotes.dao;

import cl.duoc.vetgarrasybigotes.model.Mascota;
import java.util.List;
import cl.duoc.vetgarrasybigotes.model.Propietario;
public interface MascotaDAO {

    List<Mascota> obtenerTodos() throws PersistenciaException;

    void insertar(Mascota mascota) throws PersistenciaException;

    Mascota  buscar (int id) throws PersistenciaException;

    void actualizar(Mascota mascota) throws PersistenciaException;

    void eliminar(int id) throws PersistenciaException;

    List<Propietario> obtenerPropietarios()
            throws PersistenciaException;

    void insertarPropietario(Propietario propietario)
            throws PersistenciaException;
}