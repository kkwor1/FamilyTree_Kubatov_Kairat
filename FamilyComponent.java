import java.util.List;

/**
 * Composite Pattern (Component).
 * Person implements this to be renderable as a tree node.
 */
interface FamilyComponent {
    String id();
    String label(); // compact line label for printing
    List<? extends FamilyComponent> childrenView(); // “children” for rendering (descendant-views)
}
