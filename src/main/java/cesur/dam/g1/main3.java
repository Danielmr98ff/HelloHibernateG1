package cesur.dam.g1;

import cesur.dam.g1.models.Equipo;
import cesur.dam.g1.repositories.EquipoRepository;
import cesur.dam.g1.services.EquipoService;
import com.mysql.cj.Session;
import org.hibernate.Transaction;

import java.util.Optional;

public class main3 {
    static void main() {

        EquipoRepository repoEquipo = new EquipoRepository(
                SessionFactoryProvider.getSessionFactory()
        );


        EquipoService equipoService = new EquipoService(
                SessionFactoryProvider.getSessionFactory(),
                repoEquipo
        );

        Transaction tx = SessionFactoryProvider.getSessionFactory()
                .getCurrentSession()
                .beginTransaction();
        var s = repoEquipo.findByNombre("PEPOTE");
        s.ifPresent(System.out::println);
        tx.commit();

        //String texto = equipoService.infoEquipoById(99L);
        //System.out.println(texto);

    }
}
