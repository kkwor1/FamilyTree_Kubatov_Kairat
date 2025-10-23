import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Aggregate root/registry. All mutations validated here. */
public final class FamilyTree {
    private final Map<String, Person> people = new LinkedHashMap<>();
    private TraversalStrategy traversal = new DFSTraversal(); // default
    private final Renderer renderer = new IndentedTreeRenderer();

    // ---- Strategy injection (runtime polymorphism) ----
    public void setTraversalStrategy(TraversalStrategy s) {
        this.traversal = Objects.requireNonNull(s);
    }

    // ---- Registry ops ----
    public String addPerson(String fullName, Gender gender, int birthYear, Integer deathYear) {
        Person p = PersonFactory.create(fullName, gender, birthYear, deathYear);
        if (people.containsKey(p.getId())) throw new IllegalStateException("Duplicate id? " + p.getId());
        people.put(p.getId(), p);
        return p.getId();
    }

    public Optional<Person> find(String id) { return Optional.ofNullable(people.get(id)); }
    public Person require(String id) {
        return find(id).orElseThrow(() -> new IllegalArgumentException("Unknown id: " + id));
    }

    // ---- Relationship ops ----
    public void addParentChild(String parentId, String childId) {
        Person parent = require(parentId);
        Person child = require(childId);

        if (parentId.equals(childId)) throw new IllegalArgumentException("Cannot link person as their own parent");

        if (child.parentIds().size() >= 2) throw new IllegalArgumentException("Child already has 2 parents");
        if (child.parentIds().contains(parentId)) throw new IllegalArgumentException("Duplicate parent-child link");

        // cycle check: parent cannot be a descendant of child
        if (isAncestor(child, parent)) {
            throw new IllegalArgumentException("Cycle detected: linking would make a person their own ancestor");
        }

        parent.childIds().add(childId);
        child.parentIds().add(parentId);
    }

    private boolean isAncestor(Person potentialAncestor, Person targetDescendant) {
        // Does targetDescendant already descend from potentialAncestor?
        Deque<Person> stack = new ArrayDeque<>();
        stack.push(targetDescendant);
        Set<String> seen = new HashSet<>();
        while (!stack.isEmpty()) {
            Person cur = stack.pop();
            if (!seen.add(cur.getId())) continue;
            if (cur.parentIds().contains(potentialAncestor.getId())) return true;
            for (String pid : cur.parentIds()) stack.push(require(pid));
        }
        return false;
    }

    public void marry(String aId, String bId, int year) {
        Person a = require(aId);
        Person b = require(bId);
        if (aId.equals(bId)) throw new IllegalArgumentException("Cannot marry oneself");
        Validation.yearPlausible(year, "marriageYear");

        if (a.currentSpouseId() != null) throw new IllegalArgumentException(aId + " already married");
        if (b.currentSpouseId() != null) throw new IllegalArgumentException(bId + " already married");

        a.linkSpouse(bId, year);
        b.linkSpouse(aId, year);
    }

    public Optional<Person> spouseOf(String personId) {
        Person p = require(personId);
        String sid = p.currentSpouseId();
        return sid == null ? Optional.empty() : Optional.of(require(sid));
    }

    // ---- Queries ----
    public List<Person> ancestorsOf(String id, int generations) {
        Person root = require(id);
        return traversal.traverseAncestors(this, root, generations);
    }

    public List<Person> descendantsOf(String id, int generations) {
        Person root = require(id);
        return traversal.traverseDescendants(this, root, generations);
    }

    public List<Person> siblingsOf(String id) {
        Person self = require(id);
        if (self.parentIds().isEmpty()) return List.of();
        Set<String> sibIds = new LinkedHashSet<>();
        for (String pid : self.parentIds()) {
            Person parent = require(pid);
            for (String cid : parent.childIds()) if (!cid.equals(id)) sibIds.add(cid);
        }
        return sibIds.stream().map(this::require).collect(Collectors.toList());
    }

    public List<Person> childrenOf(String id) {
        Person p = require(id);
        return p.childIds().stream().map(this::require).collect(Collectors.toList());
    }

    public List<Person> cousinsOf(String id) { // optional bonus
        Person self = require(id);
        Set<String> cousinIds = new LinkedHashSet<>();
        for (String pid : self.parentIds()) {
            Person parent = require(pid);
            for (String gpid : parent.parentIds()) {
                Person grandparent = require(gpid);
                // aunts/uncles = grandparent's children excluding own parent
                for (String auntUncleId : grandparent.childIds()) {
                    if (auntUncleId.equals(parent.getId())) continue;
                    Person auntUncle = require(auntUncleId);
                    cousinIds.addAll(auntUncle.childIds());
                }
            }
        }
        cousinIds.remove(self.getId());
        return cousinIds.stream().map(this::require).collect(Collectors.toList());
    }

    // ---- Render helpers ----
    public void printAncestors(String id, int generations) {
        var list = ancestorsOf(id, generations);
        renderer.printIndentedTree(this, list, Direction.ANCESTORS, generations);
    }

    public void printDescendants(String id, int generations) {
        var list = descendantsOf(id, generations);
        renderer.printIndentedTree(this, list, Direction.DESCENDANTS, generations);
    }

    public void printSiblings(String id) {
        List<Person> sibs = siblingsOf(id);
        if (sibs.isEmpty()) System.out.println("<none>");
        else sibs.forEach(p -> System.out.println("- " + p.label()));
    }

    public void show(String id) {
        System.out.println(renderer.line(require(id), this));
    }

    // ---- Debug/utility ----
    public String snapshot() {
        return people.values().stream().map(Person::label).collect(Collectors.joining("\n"));
    }
}
