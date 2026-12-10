package pe.hnc.contact_manager.repository;

import pe.hnc.contact_manager.models.Contact;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ContactRepository extends JpaRepository<Contact, Long> {

    Optional<Contact> findByDni(String dni);

    boolean existsByDni(String dni);
}
