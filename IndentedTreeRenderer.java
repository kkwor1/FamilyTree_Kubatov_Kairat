import java.util.*;

final class IndentedTreeRenderer implements Renderer {
    @Override
    public void printIndentedTree(FamilyTree tree, List<Person> order, Direction dir, int generations) {
        // We’ll rebuild parent/child edges by depth using a mini index from the traversal.
        Map<String,Integer> depth = new HashMap<>();
        // First pass: compute depth by walking as traversal order was generated (root first)
        // NOTE: DFSTraversal/BFSTraversal include root at depth 0, then layer by layer.
        int idx = 0;
        for (Person p : order) {
            if (idx == 0) depth.put(p.getId(), 0);
            idx++;
        }
        // Recompute depths explicitly by a BFS from root (safer for printing):
        if (!order.isEmpty()) {
            Person root = order.get(0);
            record Frame(Person p, int d){}
            Deque<Frame> q = new ArrayDeque<>();
            q.add(new Frame(root,0));
            Set<String> seen = new HashSet<>();
            while(!q.isEmpty()) {
                Frame f = q.removeFirst();
                if (!seen.add(f.p.getId())) continue;
                depth.put(f.p.getId(), f.d);
                if (f.d == generations) continue;
                Collection<String> next = (dir == Direction.DESCENDANTS) ? f.p.childIds() : f.p.parentIds();
                for (String nid : next) q.addLast(new Frame(tree.require(nid), f.d+1));
            }
        }

        // Print nodes we actually encountered, sorted by depth order of traversal
        Set<String> printed = new HashSet<>();
        for (Person p : order) {
            Integer d = depth.get(p.getId());
            if (d == null) continue;
            if (!printed.add(p.getId())) continue;
            System.out.println("  ".repeat(d) + "- " + p.label());
        }
    }

    @Override
    public String line(Person p, FamilyTree tree) {
        String spouse = tree.spouseOf(p.getId()).map(Person::getId).orElse("<none>");
        int ch = p.childIds().size();
        return p.getId() + " | " + p.getFullName() + " | " + p.getGender()
                + " | b." + p.getBirthYear()
                + (p.getDeathYear() != null ? " | d." + p.getDeathYear() : "")
                + " | spouse=" + spouse + " | children=" + ch
                + " | kind=" + p.personKind();
    }
}
