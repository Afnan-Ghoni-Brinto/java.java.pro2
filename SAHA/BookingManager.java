import java.io.*;

public class BookingManager {

    private static final String FILE_NAME = "bookings.txt";

    public static void saveBooking(String name, String movie, String hall, String time, int pricePerSeat, int quantity) {
        int totalPrice = pricePerSeat * quantity;
        try (FileWriter writer = new FileWriter(FILE_NAME, true)) {
            writer.write(name + " | Movie: " + movie + ", Hall: " + hall +
                         ", Time: " + time + ", Quantity: " + quantity +
                         ", Total Price: $" + totalPrice + "\n");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static String getAllBookings() {
        StringBuilder bookings = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new FileReader(FILE_NAME))) {
            String line;
            while ((line = reader.readLine()) != null) {
                bookings.append(line).append("\n");
            }
        } catch (IOException e) {
            return "Error reading bookings.";
        }
        return bookings.length() > 0 ? bookings.toString() : "No bookings found.";
    }

    public static boolean cancelBooking(String name) {
        File inputFile = new File(FILE_NAME);
        File tempFile = new File("temp.txt");
        boolean found = false;

        try (
            BufferedReader reader = new BufferedReader(new FileReader(inputFile));
            PrintWriter writer = new PrintWriter(new FileWriter(tempFile))
        ) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith(name + " ")) {
                    found = true;
                    continue;
                }
                writer.println(line);
            }
        } catch (IOException e) {
            return false;
        }

        if (found) {
            inputFile.delete();
            tempFile.renameTo(inputFile);
        } else {
            tempFile.delete();
        }

        return found;
    }
}