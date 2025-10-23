import java.time.Year;

final class PersonFactory {
    private PersonFactory() {}

    static Person create(String fullName, Gender gender, int birthYear, Integer deathYear) {
        Validation.notBlank(fullName, "fullName");
        int thisYear = Year.now().getValue();
        int age = thisYear - birthYear;
        String id = IdGenerator.getInstance().nextId();

        if (age >= 18 || (deathYear != null && (deathYear - birthYear) >= 18)) {
            return new Adult(id, fullName, gender, birthYear, deathYear);
        } else {
            return new Minor(id, fullName, gender, birthYear, deathYear);
        }
    }
}
