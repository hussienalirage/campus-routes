# Campus Routes

A command-line tool that finds the shortest walking route through a weighted campus graph. Each tab-separated row contains two stops and the walking time in minutes. The sample map is made up.

## Run

Requires Java 21 or newer.

```sh
javac --release 21 -d out RoutePlanner.java RoutePlannerTest.java
java -cp out RoutePlanner campus.tsv Residence Station
java -cp out RoutePlannerTest
```

```text
Residence -> Gym -> Library -> Lab -> Station
14 minutes
```

## How it works

An adjacency list stores each connection in both directions. Dijkstra's algorithm uses a priority queue to visit the stop with the lowest known travel time. When a shorter path is found, the planner records the previous stop and uses it to rebuild the path after reaching the destination. Connection times must be positive. Stop names are case-sensitive.
