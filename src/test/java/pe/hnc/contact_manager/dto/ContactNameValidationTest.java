package pe.hnc.contact_manager.dto;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ContactNameValidationTest {

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void closeValidator() {
        validatorFactory.close();
    }

    @Test
    void acceptsAccentedNamesWithSpacesHyphensAndApostrophes() {
        ContactCreateDTO createDTO = new ContactCreateDTO(
                "José María",
                "O’Neil-Ramírez",
                "12345678",
                List.of("987654321"),
                List.of("contact@example.com")
        );
        ContactUpdateDTO updateDTO = new ContactUpdateDTO(
                "Muñoz",
                "Anne-Marie",
                List.of("987654321"),
                List.of("contact@example.com")
        );

        assertTrue(validator.validate(createDTO).isEmpty());
        assertTrue(validator.validate(updateDTO).isEmpty());
    }

    @Test
    void rejectsNumbersAndDisallowedCharactersInNames() {
        ContactCreateDTO createDTO = new ContactCreateDTO(
                "Ana2",
                "López!",
                "12345678",
                List.of("987654321"),
                List.of("contact@example.com")
        );
        ContactUpdateDTO updateDTO = new ContactUpdateDTO(
                "123",
                "Smith_Lee",
                List.of("987654321"),
                List.of("contact@example.com")
        );

        assertTrue(validator.validate(createDTO).stream()
                .anyMatch(violation -> violation.getPropertyPath().toString().equals("firstName")));
        assertTrue(validator.validate(createDTO).stream()
                .anyMatch(violation -> violation.getPropertyPath().toString().equals("lastName")));
        assertTrue(validator.validate(updateDTO).stream()
                .anyMatch(violation -> violation.getPropertyPath().toString().equals("firstName")));
        assertTrue(validator.validate(updateDTO).stream()
                .anyMatch(violation -> violation.getPropertyPath().toString().equals("lastName")));
    }

    @Test
    void enforcesNameLengthAndWhitespaceRulesOnCreateAndUpdate() {
        for (String invalidName : List.of("A", "A".repeat(51), " Ana", "Ana ", "Ana  María", "Ana_Lee")) {
            ContactCreateDTO createDTO = createDTO(invalidName, "López");
            ContactUpdateDTO updateDTO = updateDTO(invalidName, "López");

            assertTrue(hasViolation(createDTO, "firstName"), invalidName);
            assertTrue(hasViolation(updateDTO, "firstName"), invalidName);
        }

        assertTrue(validator.validate(createDTO("Jo", "Smith")).isEmpty());
        assertTrue(validator.validate(createDTO("A".repeat(50), "B".repeat(50))).isEmpty());
        assertTrue(validator.validate(updateDTO("Jo", "Smith")).isEmpty());
        assertTrue(validator.validate(updateDTO("A".repeat(50), "B".repeat(50))).isEmpty());
    }

    @Test
    void validatesDniPhonesEmailLengthAndEmailUniquenessForCreateAndUpdate() {
        ContactCreateDTO invalidCreate = new ContactCreateDTO(
                "Ana", "Lopez", "1234567", List.of("812345678"), List.of("bad", "a".repeat(243) + "@example.com")
        );
        ContactUpdateDTO invalidUpdate = new ContactUpdateDTO(
                "Ana", "Lopez", List.of("812345678"), List.of("bad", "a".repeat(243) + "@example.com")
        );
        ContactCreateDTO duplicateCreate = new ContactCreateDTO(
                "Ana", "Lopez", "12345678", List.of("912345678"),
                List.of("Person@example.com", " person@example.com ")
        );
        ContactUpdateDTO duplicateUpdate = new ContactUpdateDTO(
                "Ana", "Lopez", List.of("912345678"),
                List.of("Person@example.com", " person@example.com ")
        );

        Set<String> createPaths = validator.validate(invalidCreate).stream()
                .map(violation -> violation.getPropertyPath().toString()).collect(Collectors.toSet());
        Set<String> updatePaths = validator.validate(invalidUpdate).stream()
                .map(violation -> violation.getPropertyPath().toString()).collect(Collectors.toSet());
        assertTrue(createPaths.contains("dni"));
        assertTrue(createPaths.stream().anyMatch(path -> path.startsWith("phones")));
        assertTrue(createPaths.stream().anyMatch(path -> path.startsWith("emails")));
        assertTrue(updatePaths.stream().anyMatch(path -> path.startsWith("phones")));
        assertTrue(updatePaths.stream().anyMatch(path -> path.startsWith("emails")));
        assertTrue(hasViolation(duplicateCreate, "emailsUnique"));
        assertTrue(hasViolation(duplicateUpdate, "emailsUnique"));

        ContactCreateDTO valid = new ContactCreateDTO(
                "Ana", "Lopez", "12345678", List.of("912345678"),
                List.of("a".repeat(64) + "@" + "b".repeat(63) + "."
                        + "c".repeat(63) + "." + "d".repeat(61))
        );
        assertTrue(validator.validate(valid).isEmpty());
    }

    private boolean hasViolation(Object dto, String property) {
        return validator.validate(dto).stream()
                .anyMatch(violation -> violation.getPropertyPath().toString().equals(property));
    }

    private ContactCreateDTO createDTO(String firstName, String lastName) {
        return new ContactCreateDTO(
                firstName, lastName, "12345678", List.of("912345678"), List.of("contact@example.com")
        );
    }

    private ContactUpdateDTO updateDTO(String firstName, String lastName) {
        return new ContactUpdateDTO(
                firstName, lastName, List.of("912345678"), List.of("contact@example.com")
        );
    }
}
