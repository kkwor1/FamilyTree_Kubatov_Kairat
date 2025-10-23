import java.util.*;

interface TraversalStrategy {
    List<Person> traverseDescendants(FamilyTree tree, Person root, int generations);
    List<Person> traverseAncestors(FamilyTree tree, Person root, int generations);
}

final class DFSTraversal implements TraversalStrategy {
    @Override
    public List<Person> traverseDescendants(FamilyTree tree, Person root, int generations) {
        List<Person> order = new ArrayList<>();
        dfsDesc(tree, root, generations, new HashSet<>(), order);
        return order;
    }
    private void dfsDesc(FamilyTree tree, Person p, int g, Set<String> seen, List<Person> out) {
        if (!seen.add(p.getId())) return;
        out.add(p);
        if (g == 0) return;
        for (String cid : p.childIds()) {
            dfsDesc(tree, tree.require(cid), g - 1, seen, out);
        }
    }

    @Override
    public List<Person> traverseAncestors(FamilyTree tree, Person root, int generations) {
        List<Person> order = new ArrayList<>();
        dfsAnc(tree, root, generations, new HashSet<>(), order);
        return order;
    }
    private void dfsAnc(FamilyTree tree, Person p, int g, Set<String> seen, List<Person> out) {
        if (!seen.add(p.getId())) return;
        out.add(p);
        if (g == 0) return;
        for (String pid : p.parentIds()) {
            dfsAnc(tree, tree.require(pid), g - 1, seen, out);
        }
    }
}

final class BFSTraversal implements TraversalStrategy {
    @Override
    public List<Person> traverseDescendants(FamilyTree tree, Person root, int generations) {
        List<Person> out = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        record Frame(Person p, int depth) {}
        Deque<Frame> q = new ArrayDeque<>();
        q.add(new Frame(root, 0));
        while (!q.isEmpty()) {
            Frame f = q.removeFirst();
            if (!seen.add(f.p.getId())) continue;
            out.add(f.p);
            if (f.depth == generations) continue;
            for (String cid : f.p.childIds()) {
                q.addLast(new Frame(tree.require(cid), f.depth + 1));
            }
        }
        return out;
    }

    @Override
    public List<Person> traverseAncestors(FamilyTree tree, Person root, int generations) {
        List<Person> out = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        record Frame(Person p, int depth) {}
        Deque<Frame> q = new ArrayDeque<>();
        q.add(new Frame(root, 0));
        while (!q.isEmpty()) {
            Frame f = q.removeFirst();
            if (!seen.add(f.p.getId())) continue;
            out.add(f.p);
            if (f.depth == generations) continue;
            for (String pid : f.p.parentIds()) {
                q.addLast(new Frame(tree.require(pid), f.depth + 1));
            }
        }
        return out;
    }
}
