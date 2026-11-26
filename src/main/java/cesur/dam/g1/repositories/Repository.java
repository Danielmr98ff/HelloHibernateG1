package cesur.dam.g1.repositories;

import java.util.List;
import java.util.Optional;

/**
 * Contrato genérico de acceso a datos (patrón Repository/DAO).
 *
 * <p>No conoce Hibernate ni las transacciones: solo define el CRUD. La
 * implementación decide cómo hacerlo y el servicio abre/cierra la transacción.</p>
 *
 * @param <T>  tipo de entidad gestionada
 * @param <ID> tipo del identificador de la entidad
 */
public interface Repository<T,ID> {

    /**
     * Busca una entidad por su identificador.
     *
     * @param id identificador
     * @return {@link Optional} con la entidad si existe, vacío si no
     */
    Optional<T> findById(ID id);

    /**
     * Recupera todas las entidades.
     *
     * @return lista (posiblemente vacía) con todas las entidades
     */
    List<T> findAll();

    /**
     * Guarda una entidad: la crea si es nueva o la actualiza si ya existe.
     *
     * @param entity entidad a guardar
     * @return la entidad guardada (puede ser una instancia distinta)
     */
    T save(T entity);

    /**
     * Elimina una entidad.
     *
     * @param entity entidad a eliminar
     */
    void delete(T entity);
}
