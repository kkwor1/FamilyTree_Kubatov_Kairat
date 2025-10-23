import java.util.*;

public abstract class Person implements FamilyComponent {
    private final String id;
    private String fullName;
    private final Gender gender;
    private final int birthYear;
    private Integer deathYear; // nullable

    // Relationships (kept symmetric by FamilyTree):
    private final Set<String> parentIds = new LinkedHashSet<>(2);
    private final Set<String> childIds = new LinkedHashSet<>();
    private String currentSpouseId;
    private Integer marriageYear;
    private Integer divorceYear;

    protected Person(String id, String fullName, Gender gender, int birthYear, Integer deathYear) {
        Validation.notBlank(id, "id");
        Validation.notBlank(fullName, "fullName");
        Objects.requireNonNull(gender, "gender");
        Validation.yearPlausible(birthYear, "birthYear");
        if (deathYear != null) Validation.yearPlausible(deathYear, "deathYear");
        Validation.birthDeathOrder(birthYear, deathYear);

        this.id = id;
        this.fullName = fullName.trim();
        this.gender = gender;
        this.birthYear = birthYear;
        this.deathYear = deathYear;
    }

    // ------- Encapsulation (getters + controlled setters) -------
    public String getId() { return id; }
    public String getFullName() { return fullName; }
    public Gender getGender() { return gender; }
    public int getBirthYear() { return birthYear; }
    public Integer getDeathYear() { return deathYear; }

    public void setFullName(String fullName) {
        Validation.notBlank(fullName, "fullName");
        this.fullName = fullName.trim();
    }

    public void setDeathYear(Integer deathYear) {
        if (deathYear != null) {
            Validation.yearPlausible(deathYear, "deathYear");
            Validation.birthDeathOrder(this.birthYear, deathYear);
        }
        this.deathYear = deathYear;
    }

    public boolean isAlive() { return deathYear == null; }

    public int ageIn(int year) {
        Validation.yearPlausible(year, "year");
        int end = Math.min(year, deathYear != null ? deathYear : year);
        int age = end - birthYear;
        if (age < 0) throw new IllegalArgumentException("Year predates birthYear");
        return age;
    }

    // ------- Relationship accessors (package-private; mutated by FamilyTree only) -------
    Set<String> parentIds() { return parentIds; }
    Set<String> childIds() { return childIds; }

    String currentSpouseId() { return currentSpouseId; }
    Integer marriageYear() { return marriageYear; }
    Integer divorceYear() { return divorceYear; }

    void linkSpouse(String spouseId, int year) {
        this.currentSpouseId = spouseId;
        this.marriageYear = year;
        this.divorceYear = null;
    }
    void unlinkSpouse(Integer divorceYear) {
        this.divorceYear = divorceYear;
        this.currentSpouseId = null;
        this.marriageYear = null;
    }

    // ------- Composite interface rendering helpers -------
    @Override public String id() { return id; }
    @Override public String label() {
        String life = "(b." + birthYear + (deathYear != null ? ", d." + deathYear : "") + ")";
        return id + " " + fullName + " " + life;
    }
    @Override public List<? extends FamilyComponent> childrenView() {
        // Default “composite children” = biological children for descendant rendering.
        return Collections.emptyList(); // FamilyTree supplies expanded views for rendering
    }

    // ------- Polymorphic hook -------
    public abstract String personKind(); // e.g., "Adult" vs "Minor"
}
