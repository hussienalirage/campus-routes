import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.PriorityQueue;

public final class RoutePlanner {
    private record Edge(String stop, int minutes) {}
    private record Visit(String stop, long minutes) {}
    public record Route(List<String> stops, long minutes) {}

    private final Map<String, List<Edge>> graph = new HashMap<>();

    public static RoutePlanner load(Path file) throws IOException {
        RoutePlanner planner = new RoutePlanner();
        try (BufferedReader reader = Files.newBufferedReader(file)) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank() || line.stripLeading().startsWith("#")) continue;
                String[] fields = line.split("\t", -1);
                if (fields.length != 3) {
                    throw new IllegalArgumentException("Line " + lineNumber + ": expected from, to and minutes.");
                }
                try {
                    planner.addConnection(fields[0].strip(), fields[1].strip(), Integer.parseInt(fields[2].strip()));
                } catch (IllegalArgumentException error) {
                    throw new IllegalArgumentException("Line " + lineNumber + ": invalid stop or travel time.", error);
                }
            }
        }
        return planner;
    }

    void addConnection(String from, String to, int minutes) {
        if (from.isBlank() || to.isBlank() || from.equals(to) || minutes <= 0) {
            throw new IllegalArgumentException("Use different stops and a positive travel time.");
        }
        graph.computeIfAbsent(from, key -> new ArrayList<>()).add(new Edge(to, minutes));
        graph.computeIfAbsent(to, key -> new ArrayList<>()).add(new Edge(from, minutes));
    }

    public Optional<Route> shortestRoute(String start, String end) {
        if (!graph.containsKey(start)) throw new IllegalArgumentException("Unknown stop: " + start);
        if (!graph.containsKey(end)) throw new IllegalArgumentException("Unknown stop: " + end);

        Map<String, Long> distance = new HashMap<>();
        Map<String, String> previous = new HashMap<>();
        PriorityQueue<Visit> queue = new PriorityQueue<>(
            Comparator.comparingLong(Visit::minutes).thenComparing(Visit::stop)
        );
        distance.put(start, 0L);
        queue.add(new Visit(start, 0));

        while (!queue.isEmpty()) {
            Visit current = queue.remove();
            if (current.minutes() != distance.get(current.stop())) continue;
            if (current.stop().equals(end)) {
                ArrayDeque<String> stops = new ArrayDeque<>();
                for (String stop = end; stop != null; stop = previous.get(stop)) {
                    stops.addFirst(stop);
                }
                return Optional.of(new Route(List.copyOf(stops), current.minutes()));
            }
            for (Edge edge : graph.get(current.stop())) {
                long candidate = current.minutes() + edge.minutes();
                if (candidate < distance.getOrDefault(edge.stop(), Long.MAX_VALUE)) {
                    distance.put(edge.stop(), candidate);
                    previous.put(edge.stop(), current.stop());
                    queue.add(new Visit(edge.stop(), candidate));
                }
            }
        }
        return Optional.empty();
    }

    public static void main(String[] args) {
        if (args.length != 3) {
            System.err.println("Usage: java -cp out RoutePlanner <connections.tsv> <start> <end>");
            System.exit(2);
        }
        try {
            Optional<Route> route = load(Path.of(args[0])).shortestRoute(args[1], args[2]);
            if (route.isEmpty()) {
                System.out.println("No route found.");
                return;
            }
            Route result = route.get();
            System.out.println(String.join(" -> ", result.stops()));
            System.out.println(result.minutes() + " minutes");
        } catch (IOException | IllegalArgumentException error) {
            System.err.println(error.getMessage());
            System.exit(1);
        }
    }
}
