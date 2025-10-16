import java.util.Stack;
import java.util.ArrayList;
import java.util.List;

class DatabaseConnection {
    private String connectionId;
    private boolean isAvailable;

    public DatabaseConnection(String connectionId) {
        this.connectionId = connectionId;
        this.isAvailable = true;
    }

    public String getConnectionId() {
        return connectionId;
    }

    public boolean isAvailable() {
        return isAvailable;
    }

    public void setAvailable(boolean available) {
        isAvailable = available;
    }

    public void executeQuery(String query) {
        System.out.println("Executing query on " + connectionId + ": " + query);
    }

    public void close() {
        System.out.println("Connection " + connectionId + " closed");
    }
}

class DatabaseConnectionPool {
    private static DatabaseConnectionPool instance;
    private Stack<DatabaseConnection> availableConnections;
    private List<DatabaseConnection> allConnections;
    private final int POOL_SIZE = 5;

    private DatabaseConnectionPool() {
        availableConnections = new Stack<>();
        allConnections = new ArrayList<>();
        initializePool();
    }

    public static synchronized DatabaseConnectionPool getInstance() {
        if (instance == null) {
            instance = new DatabaseConnectionPool();
        }
        return instance;
    }

    private void initializePool() {
        for (int i = 1; i <= POOL_SIZE; i++) {
            DatabaseConnection conn = new DatabaseConnection("Connection-" + i);
            availableConnections.push(conn);
            allConnections.add(conn);
        }
        System.out.println("Database Connection Pool initialized with " + POOL_SIZE + " connections");
    }

    public synchronized DatabaseConnection getConnection() {
        while (availableConnections.isEmpty()) {
            try {
                System.out.println("No connections available, waiting...");
                wait();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        DatabaseConnection connection = availableConnections.pop();
        connection.setAvailable(false);
        System.out.println("Connection obtained: " + connection.getConnectionId());
        return connection;
    }

    public synchronized void releaseConnection(DatabaseConnection connection) {
        if (connection != null && allConnections.contains(connection)) {
            connection.setAvailable(true);
            availableConnections.push(connection);
            System.out.println("Connection released: " + connection.getConnectionId());
            notify();
        }
    }

    public int getAvailableConnectionCount() {
        return availableConnections.size();
    }

    public int getTotalConnectionCount() {
        return allConnections.size();
    }
}

class DatabaseClient implements Runnable {
    private String clientName;

    public DatabaseClient(String clientName) {
        this.clientName = clientName;
    }

    @Override
    public void run() {
        DatabaseConnectionPool pool = DatabaseConnectionPool.getInstance();

        for (int i = 1; i <= 2; i++) {
            DatabaseConnection connection = pool.getConnection();

            try {
                connection.executeQuery("SELECT * FROM users WHERE id = " + i);
                Thread.sleep(2000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }

            pool.releaseConnection(connection);

            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        System.out.println(clientName + " finished");
    }
}

public class SingletonDatabasePoolDemo {
    public static void main(String[] args) {
        System.out.println("=== Singleton Database Connection Pool Demo ===\n");

        DatabaseConnectionPool pool = DatabaseConnectionPool.getInstance();
        System.out.println("Initial Available Connections: " + pool.getAvailableConnectionCount());
        System.out.println("Total Connections: " + pool.getTotalConnectionCount() + "\n");

        Thread client1 = new Thread(new DatabaseClient("Client-1"));
        Thread client2 = new Thread(new DatabaseClient("Client-2"));
        Thread client3 = new Thread(new DatabaseClient("Client-3"));
        Thread client4 = new Thread(new DatabaseClient("Client-4"));

        client1.start();
        client2.start();
        client3.start();
        client4.start();

        try {
            client1.join();
            client2.join();
            client3.join();
            client4.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        System.out.println("\n=== Demo Complete ===");
        System.out.println("Final Available Connections: " + pool.getAvailableConnectionCount());
    }
}