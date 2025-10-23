import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.*;

public final class Cli {
    private final FamilyTree tree = new FamilyTree();

    private void run() throws Exception {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        String line;
        while ((line = br.readLine()) != null) {
            line = line.trim();
            if (line.isEmpty()) continue;
            try {
                dispatch(line);
            } catch (IllegalArgumentException iae) {
                System.out.println("ERROR: " + iae.getMessage());
            } catch (Exception e) {
                System.out.println("ERROR: " + e);
            }
        }
    }

    private void dispatch(String line) {
        // Very small free-form parser; commands are case-insensitive by keyword.
        if (line.toUpperCase().startsWith("ADD_PERSON")) {
            handleAddPerson(line);
        } else if (line.toUpperCase().startsWith("ADD_PARENT_CHILD")) {
            String[] tok = line.split("\\s+");
            if (tok.length != 3) throw new IllegalArgumentException("Usage: ADD_PARENT_CHILD <parentId> <childId>");
            tree.addParentChild(tok[1], tok[2]);
            System.out.println("OK");
        } else if (line.toUpperCase().startsWith("MARRY")) {
            String[] tok = line.split("\\s+");
            if (tok.length != 4) throw new IllegalArgumentException("Usage: MARRY <personAId> <personBId> <Year>");
            tree.marry(tok[1], tok[2], Integer.parseInt(tok[3]));
            System.out.println("OK");
        } else if (line.toUpperCase().startsWith("ANCESTORS")) {
            String[] tok = line.split("\\s+");
            if (tok.length != 3) throw new IllegalArgumentException("Usage: ANCESTORS <personId> <generations>");
            tree.printAncestors(tok[1], Integer.parseInt(tok[2]));
        } else if (line.toUpperCase().startsWith("DESCENDANTS")) {
            String[] tok = line.split("\\s+");
            if (tok.length != 3) throw new IllegalArgumentException("Usage: DESCENDANTS <personId> <generations>");
            tree.printDescendants(tok[1], Integer.parseInt(tok[2]));
        } else if (line.toUpperCase().startsWith("SIBLINGS")) {
            String[] tok = line.split("\\s+");
            if (tok.length != 2) throw new IllegalArgumentException("Usage: SIBLINGS <personId>");
            tree.printSiblings(tok[1]);
        } else if (line.toUpperCase().startsWith("SHOW")) {
            String[] tok = line.split("\\s+");
            if (tok.length != 2) throw new IllegalArgumentException("Usage: SHOW <personId>");
            tree.show(tok[1]);
        } else if (line.equalsIgnoreCase("SET_TRAVERSAL DFS")) {
            tree.setTraversalStrategy(new DFSTraversal());
            System.out.println("Traversal=DFS");
        } else if (line.equalsIgnoreCase("SET_TRAVERSAL BFS")) {
            tree.setTraversalStrategy(new BFSTraversal());
            System.out.println("Traversal=BFS");
        } else {
            System.out.println("ERROR: Unknown command");
        }
    }

    private void handleAddPerson(String line) {
        // Syntax: ADD_PERSON "<Full Name>" <Gender> <BirthYear> [DeathYear]
        int q1 = line.indexOf('"');
        int q2 = line.indexOf('"', q1 + 1);
        if (q1 < 0 || q2 <= q1) throw new IllegalArgumentException("Full name must be in quotes");
        String name = line.substring(q1 + 1, q2).trim();

        String rest = line.substring(q2 + 1).trim();
        // Split remaining args by whitespace
        String[] tok = rest.split("\\s+");
        // Expect at least: Gender BirthYear
        if (tok.length < 2) {
            throw new IllegalArgumentException("Usage: ADD_PERSON \"Full Name\" <Gender> <BirthYear> [DeathYear]");
        }
        Gender g = Gender.valueOf(tok[0].toUpperCase());
        int birth = Integer.parseInt(tok[1]);

        Integer death = null;
        if (tok.length >= 3) {
            death = Integer.valueOf(tok[2]);
            if (tok.length > 3) {
                throw new IllegalArgumentException("Too many arguments");
            }
        }

        String id = tree.addPerson(name, g, birth, death);
        System.out.println("-> " + id);
    }

    public static void main(String[] args) throws Exception {
        new Cli().run();
    }
}
