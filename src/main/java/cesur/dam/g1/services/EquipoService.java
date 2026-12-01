package cesur.dam.g1.services;

import cesur.dam.g1.models.Equipo;
import cesur.dam.g1.repositories.EquipoRepository;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.security.InvalidParameterException;
import java.util.List;

/**
 * Servicio de negocio para la gestión de {@link Equipo}.
 *
 * <p>Es la capa responsable de las transacciones: obtiene la sesión con
 * {@code getCurrentSession()}, abre una {@link Transaction}, delega el acceso
 * a datos en {@link EquipoRepository} y hace {@code commit} o {@code rollback}.</p>
 *
 * <p>Con {@code current_session_context_class=thread}, Hibernate prohíbe
 * cualquier operación sin transacción activa; por eso hasta las lecturas
 * abren una.</p>
 */
public class EquipoService {

    private final SessionFactory sf;
    private final EquipoRepository eRepo;

    /**
     * Crea el servicio inyectando sus dependencias.
     *
     * @param sf                fábrica de sesiones compartida
     * @param equipoRepository  repositorio de equipos (no gestiona transacciones)
     */
    public EquipoService(SessionFactory sf, EquipoRepository equipoRepository) {
        this.sf = sf;
        this.eRepo = equipoRepository;
    }

    /**
     * Busca un equipo por su id y devuelve un mensaje descriptivo.
     *
     * <p>Aunque es una lectura, abre transacción porque el contexto {@code thread}
     * lo exige. Aquí {@code commit()} no modifica datos: solo cierra la transacción
     * y libera la conexión.</p>
     *
     * @param id identificador del equipo
     * @return mensaje indicando si existe (con sus datos) o no
     */
    public String infoEquipoById(Long id) {
        Session session = sf.getCurrentSession();
        Transaction tx = session.beginTransaction();
        try {
            var opt = eRepo.findById(id);
            String msg;
            if (opt.isEmpty()) msg = "Equipo no existe";
            else msg = "Equipo existe : " + opt.get();
            tx.commit();
            return msg;
        } catch (RuntimeException ex) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw ex;
        }
    }

    /**
     * Da de alta un equipo aplicando validaciones de negocio.
     *
     * <p>Flujo:</p>
     * <ol>
     *   <li>Valida nombre y categoría antes de tocar la BD.</li>
     *   <li>Normaliza con {@code trim()}.</li>
     *   <li>Abre transacción y comprueba duplicados por nombre (consulta a BD,
     *       por eso va dentro de la transacción).</li>
     *   <li>Delega el guardado en {@link EquipoRepository#save(Equipo)}.</li>
     *   <li>{@code commit} si todo va bien; {@code rollback} ante cualquier error.</li>
     * </ol>
     *
     * @param nombre     nombre del equipo; obligatorio
     * @param categoria  categoría del equipo; obligatoria
     * @param disponible indica si está disponible
     * @return mensaje con el id asignado y los datos guardados
     * @throws IllegalArgumentException si nombre/categoría están vacíos o si ya
     *         existe un equipo con ese nombre
     */
    public String crearEquipo(String nombre, String categoria, boolean disponible) {

        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre no puede estar vacío");
        }
        if (categoria == null || categoria.isBlank()) {
            throw new IllegalArgumentException("La categoría no puede estar vacía");
        }

        nombre = nombre.trim();
        categoria = categoria.trim();

        Session session = sf.getCurrentSession();
        Transaction tx = session.beginTransaction();
        try {
            if (eRepo.findByNombre(nombre).isPresent()) {
                throw new IllegalArgumentException("Ya existe un equipo con el nombre: " + nombre);
            }

            Equipo equipo = new Equipo();
            equipo.setNombre(nombre);
            equipo.setCategoria(categoria);
            equipo.setDisponible(disponible);

            Equipo guardado = eRepo.save(equipo);

            tx.commit();
            return "Equipo guardado con id " + guardado.getId() + " : " + guardado;

        } catch (RuntimeException ex) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw ex;
        }
    }


    public List<Equipo> H1EquiposDisponiblesPorCategoria(String cat){
        if(cat==null || cat.isBlank()){
            throw new IllegalArgumentException("categoria vacia");
        }
        Session session = sf.getCurrentSession();
        Transaction tx = session.beginTransaction();
        List<Equipo> equiposDisponibles = eRepo.findDisponibleByCategoria(cat);
        tx.commit();
        return equiposDisponibles;
    }
}
