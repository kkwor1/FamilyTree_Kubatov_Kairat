import java.util.*;

interface Renderer {
    void printIndentedTree(FamilyTree tree, List<Person> traversalOrder, Direction direction, int generations);
    String line(Person p, FamilyTree tree); // one-line summary
}

enum Direction { ANCESTORS, DESCENDANTS }

