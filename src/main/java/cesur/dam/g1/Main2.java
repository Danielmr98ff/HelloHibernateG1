package cesur.dam.g1;

import cesur.dam.g1.models.Compra;
import cesur.dam.g1.models.Equipo;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

import java.time.LocalDate;

public class Main2 {
    static void main() {
        var cfg = new Configuration().configure();
        SessionFactory sf = cfg.buildSessionFactory();

//        sf.inTransaction( (session) -> {
//            Equipo e1 = session.find(Equipo.class, 10 );
//            Compra compra = new Compra();
//            compra.setCantidad(5);
//            compra.setFecha(LocalDate.now());
//            compra.setResponsable("Francisco");
//            compra.setEquipo(e1);
//            session.persist(compra);
//
//            System.out.println( compra );
//        });

//        sf.inTransaction(session -> {
//
//            Equipo equipo = new Equipo();
//            equipo.setNombre("Pepote2");
//            equipo.setCategoria("pepo");
//            equipo.setDisponible(false);
//
//            Compra compra = new Compra();
//            compra.setFecha(LocalDate.now());
//            compra.setResponsable("Pepote");
//            compra.setCantidad(9999);
//            compra.setEquipo(equipo);
//
//            session.persist(compra);
//
//        });

        sf.inSession( (session) -> {
            session.find(Compra.class, 1);
        });

    }
}
