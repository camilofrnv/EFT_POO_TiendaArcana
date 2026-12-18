package cl.duoc.alquimia.dao;

import cl.duoc.alquimia.model.Pocion;

import java.util.List;

public interface PocionDAO {

    List<Pocion> obtenerTodos() throws PersistenciaException;

    void insertar(Pocion pocion) throws PersistenciaException;

    void actualizar(Pocion pocion) throws PersistenciaException;

    void eliminar(int id) throws PersistenciaException;
}
