import javax.swing.*;
import java.awt.*;

public class CinemaHallManagement extends JFrame {

    private JPanel mainPanel;

    private String[][] movieData = {
            {"pather_panchali.jpg", "PATHAR PANCHALI (1955)", "102", "Drama", "8.3"},
            {"requimeforadream.jpg", "REQUIME FOR A DREAM (2000)", "125", "Psychological Drama", "8.5"},
            {"incendies.jpg", "INCENDIES (2010)", "130", "Drama,Thriller", "8.2"},
            {"lalaland.jpg", "LA LA LAND (2016)", "128", "Musical,Romance", "8.0"}
    };

    private Color[] cardColors = {
            new Color(26, 26, 64),     // Deep Indigo
            new Color(51, 0, 0),       // Rich Maroon
            new Color(43, 27, 48),     // Eggplant
            new Color(27, 38, 59)      // Navy Slate
    };

    public CinemaHallManagement() {
        super("Cinema Hall Management");
        setSize(1200, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        mainPanel = new GradientBackgroundPanel();
        mainPanel.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 20, 15, 20);
        gbc.gridy = 0;

        for (int i = 0; i < movieData.length; i++) {
            gbc.gridx = i;
            JPanel movieCard = createMovieCard(
                    movieData[i][0],
                    movieData[i][1],
                    movieData[i][2],
                    movieData[i][3],
                    movieData[i][4],
                    cardColors[i]
            );
            mainPanel.add(movieCard, gbc);
        }

        JScrollPane scrollPane = new JScrollPane(mainPanel);
        scrollPane.setBorder(null);
        add(scrollPane);
        setVisible(true);
    }

    private JPanel createMovieCard(String imagePath, String title, String runtime, String genre, String imdb, Color bgColor) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(bgColor);
        card.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));
        card.setPreferredSize(new Dimension(250, 500));

        ImageIcon imgIcon = new ImageIcon(imagePath);
        Image scaledImage = imgIcon.getImage().getScaledInstance(230, 300, Image.SCALE_SMOOTH);
        JLabel imgLabel = new JLabel(new ImageIcon(scaledImage));
        imgLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel titleLabel = createLabel(title, 14, Font.BOLD, Color.WHITE);
        JLabel runtimeLabel = createLabel("Run Time: " + runtime + " min", 12, Font.PLAIN, Color.LIGHT_GRAY);
        JLabel genreLabel = createLabel("Genre: " + genre, 12, Font.PLAIN, Color.LIGHT_GRAY);
        JLabel imdbLabel = createLabel("IMDb Rating: " + imdb, 12, Font.PLAIN, Color.YELLOW);

        JButton bookBtn = new JButton("Book Now");
        bookBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        bookBtn.setPreferredSize(new Dimension(200, 30));
        bookBtn.setMaximumSize(new Dimension(200, 30));
        bookBtn.setBackground(new Color(0, 100, 100));
        bookBtn.setForeground(Color.CYAN);
        bookBtn.addActionListener(e -> handleBooking(title));

        card.add(Box.createVerticalStrut(10));
        card.add(imgLabel);
        card.add(Box.createVerticalStrut(10));
        card.add(titleLabel);
        card.add(runtimeLabel);
        card.add(genreLabel);
        card.add(imdbLabel);
        card.add(Box.createVerticalStrut(15));
        card.add(bookBtn);
        card.add(Box.createVerticalStrut(10));

        return card;
    }

    private JLabel createLabel(String text, int size, int style, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", style, size));
        label.setForeground(color);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        return label;
    }

    public void handleBooking(String movieName) {
        String name = JOptionPane.showInputDialog(mainPanel, "Enter your name:");
        if (name == null || name.trim().isEmpty()) return;

        String[] halls = {"Silver Hall", "Gold Hall", "VIP Hall"};
        String hallChoice = (String) JOptionPane.showInputDialog(mainPanel, "Select Hall Type:", "Choose Hall", JOptionPane.PLAIN_MESSAGE, null, halls, halls[0]);
        if (hallChoice == null) return;

        String[] times = {"11:00 AM", "2:00 PM", "6:00 PM"};
        String timeChoice = (String) JOptionPane.showInputDialog(mainPanel, "Select Show Time:", "Choose Time", JOptionPane.PLAIN_MESSAGE, null, times, times[0]);
        if (timeChoice == null) return;

        int quantity = 0;
        while (quantity < 1 || quantity > 10) {
            String qtyInput = JOptionPane.showInputDialog(mainPanel, "Enter quantity of seats (1-10):");
            if (qtyInput == null) return;
            try {
                quantity = Integer.parseInt(qtyInput);
                if (quantity < 1 || quantity > 10) {
                    JOptionPane.showMessageDialog(mainPanel, "Please enter a number between 1 and 10.");
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(mainPanel, "Invalid input. Please enter a valid number.");
            }
        }

        int pricePerSeat = getHallPrice(hallChoice);
        BookingManager.saveBooking(name, movieName, hallChoice, timeChoice, pricePerSeat, quantity);

        StringBuilder receipt = new StringBuilder();
        receipt.append("------ Cinema Ticket Receipt ------\n");
        receipt.append("Name          : ").append(name).append("\n");
        receipt.append("Movie         : ").append(movieName).append("\n");
        receipt.append("Hall          : ").append(hallChoice).append("\n");
        receipt.append("Show Time     : ").append(timeChoice).append("\n");
        receipt.append("Seats         : ").append(quantity).append("\n");
        receipt.append("Price per Seat: $").append(pricePerSeat).append("\n");
        receipt.append("-------------------------------\n");
        receipt.append("TOTAL         : $").append(pricePerSeat * quantity).append("\n");
        receipt.append("-------------------------------\n");
        receipt.append("Thank you for booking with us!\n");

        JTextArea textArea = new JTextArea(receipt.toString());
        textArea.setEditable(false);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(350, 250));
        JOptionPane.showMessageDialog(mainPanel, scrollPane, "Ticket Receipt", JOptionPane.INFORMATION_MESSAGE);
    }

    public int getHallPrice(String hallType) {
        return switch (hallType) {
            case "Silver Hall" -> 4;
            case "Gold Hall" -> 8;
            case "VIP Hall" -> 12;
            default -> 0;
        };
    }

    public static void main(String[] args) {
        new CinemaHallManagement();
    }
}

// 🎨 Gradient Background Panel
class GradientBackgroundPanel extends JPanel {
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        Color color1 = new Color(15, 32, 39);   // #0f2027
        Color color2 = new Color(44, 83, 100);  // #2c5364
        int width = getWidth();
        int height = getHeight();
        GradientPaint gp = new GradientPaint(0, 0, color1, width, height, color2);
        g2d.setPaint(gp);
        g2d.fillRect(0, 0, width, height);
    }
}
