package ma.projet.util;

import java.net.URL;
import org.hibernate.SessionFactory;
import static org.hibernate.cfg.AvailableSettings.URL;
import org.hibernate.cfg.Configuration;

public class HibernateUtil {
    private static final SessionFactory sessionFactory = buildSessionFactory();

    private static SessionFactory buildSessionFactory() {
        try {
            // Charge la configuration depuis hibernate.cfg.xml
            URL url = HibernateUtil.class.getClassLoader().getResource("hibernate.cfg.xml");
return new Configuration().configure(url).buildSessionFactory(); 
        } catch (Throwable ex) {
            System.err.println("Initial SessionFactory creation failed." + ex);
            throw new ExceptionInInitializerError(ex);
        }
    }

    public static SessionFactory getSessionFactory() {
        return sessionFactory;
    }

    public static void shutdown() {
        // Optionnel: Ferme les caches et pools de connexions
        getSessionFactory().close();
    }
}