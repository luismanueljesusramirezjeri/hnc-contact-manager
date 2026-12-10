package pe.hnc.contact_manager.repository;

import pe.hnc.contact_manager.models.Contact;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ContactRepository extends JpaRepository<Contact, Long> {

    @Override
    @EntityGraph(attributePaths = "createdBy")
    Optional<Contact> findById(Long id);

    Optional<Contact> findByDni(String dni);

    boolean existsByDni(String dni);

    java.util.List<Contact> findByDniContainingIgnoreCaseOrFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(
            String dni, String firstName, String lastName
    );
}
