package cesur.dam.g1.repositories;

import cesur.dam.g1.models.Equipo;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

import java.util.List;
import java.util.Optional;

/**
 * Implementación del repositorio de {@link Equipo} sobre Hibernate.
 *
 * <p>Usa {@code getCurrentSession()} (sesión ligada al hilo). Por la config
 * {@code current_session_context_class=thread}, toda operación requiere una
 * transacción activa; este repositorio NO abre ni cierra transacciones: eso es
 * responsabilidad del servicio.</p>
 */
public class EquipoRepository implements Repository<Equipo,Long> {

    private final SessionFactory sessionFactory;

    /**
     * @param sf fábrica de sesiones compartida de la que se obtienen las sesiones
     */
    public EquipoRepository(SessionFactory sf){
        this.sessionFactory = sf;
    }

    /**
     * {@inheritDoc}
     * <p>Usa {@link Session#find(Class, Object)} y envuelve el posible {@code null}
     * en un {@link Optional}.</p>
     */
    @Override
    public Optional<Equipo> findById(Long id) {
        return Optional.ofNullable(
                this.sessionFactory
                        .getCurrentSession()
                        .find(Equipo.class,id)
        );
    }

    /**
     * {@inheritDoc}
     * <p>Ejecuta la consulta HQL {@code FROM Equipo}.</p>
     */
    @Override
    public List<Equipo> findAll() {
        return this.sessionFactory.getCurrentSession()
                .createQuery("FROM Equipo", Equipo.class)
                .getResultList();
    }

    /**
     * {@inheritDoc}
     * <p>Decide automáticamente:</p>
     * <ul>
     *   <li>{@code persist} si la entidad es nueva (id nulo o inexistente en BD).</li>
     *   <li>{@code merge} si ya existe.</li>
     * </ul>
     * <p>Requiere una transacción activa gestionada fuera del repositorio.</p>
     */
    @Override
    public Equipo save(Equipo entity) {
        Session session = this.sessionFactory.getCurrentSession();

        boolean existe = entity.getId() != null
                && session.find(Equipo.class, entity.getId()) != null;

        if (existe) {
            return session.merge(entity);
        }

        session.persist(entity);
        return entity;
    }

    /**
     * {@inheritDoc}
     * <p>Usa {@link Session#remove(Object)}; requiere transacción activa.</p>
     */
    @Override
    public void delete(Equipo entity) {
        this.sessionFactory.getCurrentSession().remove(entity);
    }

    /**
     * Busca un equipo por nombre sin distinguir mayúsculas/minúsculas.
     *
     * @param nombre nombre a buscar
     * @return {@link Optional} con el equipo encontrado, o vacío si no existe
     * @throws org.hibernate.NonUniqueResultException si hubiera más de uno
     */
    public Optional<Equipo> findByNombre(String nombre) {
        return this.sessionFactory.getCurrentSession()
                .createQuery("FROM Equipo e WHERE lower(e.nombre) = lower(:nombre)", Equipo.class)
                .setParameter("nombre", nombre)
                .uniqueResultOptional();
    }

    /**
     * Recupera las categorías distintas de todos los equipos.
     *
     * <p>Ejecuta la consulta HQL {@code SELECT DISTINCT e.categoria FROM Equipo e}.
     * La lista devuelta puede contener {@code null} si algún equipo no tiene
     * categoría. Requiere una transacción activa gestionada fuera del
     * repositorio.</p>
     *
     * @return lista (posiblemente vacía) con las categorías únicas
     */
    public List<String> distinctCategoria(){
        return this.sessionFactory.getCurrentSession()
                .createQuery("SELECT DISTINCT e.categoria FROM Equipo e", String.class)
                .getResultList();
    }

    /**
     * Busca equipos disponibles de una categoría concreta.
     *
     * <p>Filtra los equipos con {@code disponible = true} cuya categoría
     * coincida sin distinguir mayúsculas/minúsculas. Usa una consulta
     * parametrizada para evitar inyección HQL. Requiere una transacción activa
     * gestionada fuera del repositorio.</p>
     *
     * @param categoria categoría a buscar
     * @return lista (posiblemente vacía) con los equipos disponibles de esa
     *         categoría; vacía si no hay coincidencias o si {@code categoria}
     *         es {@code null}
     */
    public List<Equipo> findDisponibleByCategoria(String categoria){
        return this.sessionFactory.getCurrentSession()
                .createQuery(
                        "FROM Equipo e WHERE e.disponible = true AND lower(e.categoria) = lower(:categoria) ORDER BY e.nombre ASC",
                        Equipo.class)
                .setParameter("categoria", categoria)
                .getResultList();
    }
}
