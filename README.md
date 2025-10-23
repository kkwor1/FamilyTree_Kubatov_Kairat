What this design demonstrates:

-Encapsulation: all fields are private; mutations only via validated methods on FamilyTree / controlled setters in Person.

-Inheritance & Polymorphism: Person is abstract; runtime subtype chosen by PersonFactory (Adult or Minor). FamilyTree uses a Strategy (TraversalStrategy) swapped at runtime (DFS/BFS).

-Abstraction/Interfaces: FamilyComponent, TraversalStrategy, Renderer define stable contracts.

-Design Patterns:

1) Composite (required): Person implements FamilyComponent, acting as a node; the app uniformly renders subtrees from any person.

2) Strategy: DFSTraversal and BFSTraversal; also a separate Renderer strategy (IndentedTreeRenderer).

3) Simple Factory: PersonFactory centralizes creation and ID assignment.

-Validation & Error Handling:

1) Name not blank; plausible years; deathYear >= birthYear.

2) At most 2 parents; no cycles (prevents making a descendant their own ancestor).

3) One active spouse at a time; marrying already married → error.

4) Unknown IDs → clear IllegalArgumentException.


To run the program:

javac *.java

java Cli