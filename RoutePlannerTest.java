import java.nio.file.Path;
import java.util.List;

public final class RoutePlannerTest {
    public static void main(String[] args) throws Exception {
        RoutePlanner planner = RoutePlanner.load(Path.of("campus.tsv"));
        expect(planner.shortestRoute("Residence", "Station").orElseThrow().equals(
            new RoutePlanner.Route(List.of("Residence", "Gym", "Library", "Lab", "Station"), 14)
        ));
        expect(planner.shortestRoute("Station", "Residence").orElseThrow().minutes() == 14);
        expect(planner.shortestRoute("Residence", "Field").isEmpty());
        expect(planner.shortestRoute("Library", "Library").orElseThrow().minutes() == 0);
        try {
            planner.shortestRoute("Library", "Unknown");
            throw new AssertionError("Unknown stop was accepted.");
        } catch (IllegalArgumentException expected) {
            expect(expected.getMessage().contains("Unknown"));
        }
        try {
            planner.addConnection("Library", "Lab", -1);
            throw new AssertionError("Negative travel time was accepted.");
        } catch (IllegalArgumentException expected) {
            expect(expected.getMessage().contains("positive"));
        }
        System.out.println("Route planner tests passed.");
    }

    private static void expect(boolean condition) {
        if (!condition) throw new AssertionError("Unexpected route result.");
    }
}
