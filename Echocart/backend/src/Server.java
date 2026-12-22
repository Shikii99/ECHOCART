import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Locale;

public class Server {
    private static final int PORT = 8080;

    // Change these values to match your local MySQL setup.
    private static final String DB_URL = "jdbc:mysql://localhost:3306/echocart";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "root";

    private static Connection connection;

    private static void connectDB() throws Exception {
        Class.forName("com.mysql.cj.jdbc.Driver");
        connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
        System.out.println("Database connected!");
    }

    public static void main(String[] args) {
        try {
            connectDB();

            HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);
            String[] categories = {"electronics", "fashion", "accessories", "groceries"};

            for (String category : categories) {
                server.createContext("/" + category, exchange -> handleProducts(exchange, category));
            }

            server.createContext("/", exchange ->
                send(exchange, 404, "application/json",
                    "{\"error\":\"Unknown endpoint. Try /electronics, /fashion, /accessories or /groceries.\"}")
            );

            server.setExecutor(null);
            server.start();
            System.out.println("EchoCart server running at http://localhost:" + PORT);
        } catch (Exception e) {
            System.err.println("Could not start EchoCart server.");
            e.printStackTrace();
        }
    }

    private static void handleProducts(HttpExchange exchange, String category) throws IOException {
        addCorsHeaders(exchange);

        if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(204, -1);
            exchange.close();
            return;
        }

        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            send(exchange, 405, "application/json", "{\"error\":\"Method not allowed\"}");
            return;
        }

        String sql = "SELECT product_id, product_name, brand, price FROM " + category;
        StringBuilder json = new StringBuilder("[");

        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            boolean first = true;
            while (result.next()) {
                if (!first) json.append(",");
                first = false;

                json.append("{")
                    .append("\"product_id\":").append(result.getInt("product_id")).append(",")
                    .append("\"product_name\":\"").append(escapeJson(result.getString("product_name"))).append("\",")
                    .append("\"brand\":\"").append(escapeJson(result.getString("brand"))).append("\",")
                    .append("\"price\":").append(result.getBigDecimal("price"))
                    .append("}");
            }
            json.append("]");
            send(exchange, 200, "application/json; charset=UTF-8", json.toString());
        } catch (SQLException e) {
            e.printStackTrace();
            send(exchange, 500, "application/json",
                "{\"error\":\"Database query failed. Check the database and table setup.\"}");
        }
    }

    private static String escapeJson(String value) {
        if (value == null) return "";
        return value.replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\n", "\\n")
                    .replace("\r", "\\r");
    }

    private static void addCorsHeaders(HttpExchange exchange) {
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, OPTIONS");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
    }

    private static void send(HttpExchange exchange, int status, String contentType, String body)
            throws IOException {
        addCorsHeaders(exchange);
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream output = exchange.getResponseBody()) {
            output.write(bytes);
        }
    }
}
