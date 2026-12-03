
import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;
 
public class Main {
 
    // Mean radius of the Earth in meters
    private static final double EARTH_RADIUS_M = 6371000.0;
 
    public static void main(String[] args) {
        Graph graph = new Graph();
 
        String fileName = "map.dat";
        
        /* Reads in data from map.dat file */
        Scanner data;
        try {
            data = new Scanner(new File(fileName));
        } catch (FileNotFoundException e) {
            System.out.println("Could not open " + fileName);
            return;
        }
 
        /* Creating Nodes and setting node attributes */
        int numNodes = Integer.parseInt(data.nextLine().trim());
        Node[] nodes = new Node[numNodes];
 
        for (int i = 0; i < numNodes; i++) {
            // limit 5 so a description containing a comma stays in one piece
            String[] parts = data.nextLine().split(",", 5);
 
            int id = Integer.parseInt(parts[0].trim());
            double lon = Double.parseDouble(parts[1].trim());
            double lat = Double.parseDouble(parts[2].trim());
            String description = parts[4].trim();
 
            Node node = new Node(description);
            node.x = lon;   
            node.y = lat;   
 
            nodes[id] = node;
            graph.addNode(node);
        }
 
        /* Creating Edges & Using Haversine to calculate weight */
        /* Had AI's assistance with haversine function */
        /* Links used for function: https://www.movable-type.co.uk/scripts/latlong.html & http://en.wikipedia.org/wiki/Haversine_formula */
        int numEdges = Integer.parseInt(data.nextLine().trim());
 
        for (int i = 0; i < numEdges; i++) {
            String[] parts = data.nextLine().trim().split("\\s+");
 
            Node from = nodes[Integer.parseInt(parts[0])];
            Node to = nodes[Integer.parseInt(parts[1])];
            int direction = Integer.parseInt(parts[2]);
 
            int weight = (int) Math.round(haversine(from.y, from.x, to.y, to.x));
 
            graph.addEdge(from, to, weight);
            if (direction == 2) {
                graph.addEdge(to, from, weight);
            }
        }
 
        /* Parsing cases for dynamic case testing */
        int numCases = Integer.parseInt(data.nextLine().trim());
        int[][] cases = new int[numCases][2];
 
        for (int i = 0; i < numCases; i++) {
            String[] parts = data.nextLine().trim().split("\\s+");
            cases[i][0] = Integer.parseInt(parts[0]);
            cases[i][1] = Integer.parseInt(parts[1]);
        }
        data.close();
 
        /* Running Dijkstras on each case */
        for (int i = 0; i < numCases; i++) {
            Node start = nodes[cases[i][0]];
            Node end = nodes[cases[i][1]];
 
            System.out.println("==================================================");
            System.out.println("Case " + (i + 1) + ": " + start + " (id " + cases[i][0] + ") -> "
                    + end + " (id " + cases[i][1] + ")");
            System.out.println("==================================================");
 
            // Graph.dijkstras() waits for ENTER after each step and closes System.in
            // when it finishes, which would break the next case. Give it a fresh
            // input stream of blank lines each time so it runs straight through.
 
            graph.dijkstras(start, end);
 
            System.out.println("Total distance: " + end.distance + " meters");
            System.out.println();
        }
    }
 
    /*
        Haversine formula: great-circle distance in meters between two
        points given in degrees of latitude and longitude.
    */
    private static double haversine(double lat1, double lon1, double lat2, double lon2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
 
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                 + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                 * Math.sin(dLon / 2) * Math.sin(dLon / 2);
 
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
 
        return EARTH_RADIUS_M * c;
    }
}