import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;

class Movie {
    String title;
    String genre;
    String year;
    double rating;
    String language;
    String posterPath;

    public Movie(String title, String genre, String year, double rating, String language, String posterPath) {
        this.title = title;
        this.genre = genre;
        this.year = year;
        this.rating = rating;
        this.language = language;
        this.posterPath = posterPath;
    }
}

public class MovieRecommenderAPI {

    private static List<Movie> loadMoviesFromCSV(String filename) {
        List<Movie> movies = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line;
            br.readLine();
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",", -1);
                if (parts.length >= 6) {
                    try {
                        String title = parts[0].trim();
                        String genre = parts[1].trim();
                        String year = parts[2].trim();
                        double rating = Double.parseDouble(parts[3].trim());
                        String language = parts[4].trim();
                        String poster = parts[5].trim();
                        movies.add(new Movie(title, genre, year, rating, language, poster));
                    } catch (NumberFormatException e) {
                        System.out.println("Skipping invalid entry: " + line);
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return movies;
    }

    public static void main(String[] args) {
        JFrame frame = new JFrame("Offline Movie Recommender");
        frame.setSize(900, 600);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout(10, 10));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));

        JLabel genreLabel = new JLabel("Genre:");
        JComboBox<String> genreCombo = new JComboBox<>(new String[]{"All", "Action", "Comedy", "Drama", "Horror", "Romance"});
        genreCombo.setPreferredSize(new Dimension(120, 25));

        JLabel ratingLabel = new JLabel("Min Rating:");
        JTextField ratingField = new JTextField(6);

        JLabel languageLabel = new JLabel("Language:");
        JComboBox<String> languageCombo = new JComboBox<>(new String[]{"All", "English", "Hindi", "Telugu"});
        languageCombo.setPreferredSize(new Dimension(120, 25));

        JButton searchBtn = new JButton("Search");
        searchBtn.setPreferredSize(new Dimension(90, 30));
        searchBtn.setBackground(new Color(60, 130, 200));
        searchBtn.setForeground(Color.WHITE);
        searchBtn.setFocusPainted(false);

        topPanel.add(genreLabel);
        topPanel.add(genreCombo);
        topPanel.add(ratingLabel);
        topPanel.add(ratingField);
        topPanel.add(languageLabel);
        topPanel.add(languageCombo);
        topPanel.add(searchBtn);

        JPanel resultPanel = new JPanel();
        resultPanel.setLayout(new BoxLayout(resultPanel, BoxLayout.Y_AXIS));
        JScrollPane scrollPane = new JScrollPane(resultPanel);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Recommended Movies"));

        frame.add(topPanel, BorderLayout.NORTH);
        frame.add(scrollPane, BorderLayout.CENTER);

        List<Movie> movieList = loadMoviesFromCSV("movies.csv");

        searchBtn.addActionListener(e -> {
            resultPanel.removeAll();
            String selectedGenre = genreCombo.getSelectedItem().toString();
            String selectedLanguage = languageCombo.getSelectedItem().toString();
            String ratingInput = ratingField.getText().trim();
            double minRating = ratingInput.isEmpty() ? 0 : Double.parseDouble(ratingInput);

            for (Movie movie : movieList) {
                boolean match = true;

                if (!selectedGenre.equals("All") && !movie.genre.equalsIgnoreCase(selectedGenre)) match = false;
                if (!selectedLanguage.equals("All") && !movie.language.equalsIgnoreCase(selectedLanguage)) match = false;
                if (movie.rating < minRating) match = false;

                if (match) {
                    JPanel card = new JPanel(new BorderLayout(10, 10));
                    card.setBackground(new Color(245, 245, 245));
                    card.setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createEmptyBorder(10, 10, 10, 10),
                            BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1)
                    ));

                    JLabel imageLabel = new JLabel();
                    try {
                        BufferedImage img = ImageIO.read(new File(movie.posterPath));
                        Image scaledImage = img.getScaledInstance(100, 140, Image.SCALE_SMOOTH);
                        imageLabel.setIcon(new ImageIcon(scaledImage));
                    } catch (Exception ex) {
                        imageLabel.setText("No Image");
                        imageLabel.setPreferredSize(new Dimension(100, 140));
                        imageLabel.setHorizontalAlignment(JLabel.CENTER);
                    }

                    JPanel infoPanel = new JPanel(new BorderLayout());
                    JLabel titleLabel = new JLabel(movie.title + " (" + movie.year + ")");
                    titleLabel.setFont(new Font("Arial", Font.BOLD, 16));

                    JTextArea details = new JTextArea(
                            "Genre: " + movie.genre +
                                    "\nRating: " + movie.rating +
                                    "\nLanguage: " + movie.language
                    );
                    details.setFont(new Font("Arial", Font.PLAIN, 14));
                    details.setEditable(false);
                    details.setBackground(null);

                    infoPanel.add(titleLabel, BorderLayout.NORTH);
                    infoPanel.add(details, BorderLayout.CENTER);

                    card.add(imageLabel, BorderLayout.WEST);
                    card.add(infoPanel, BorderLayout.CENTER);
                    card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 160));

                    resultPanel.add(card);
                    resultPanel.add(Box.createVerticalStrut(10));
                }
            }

            if (resultPanel.getComponentCount() == 0) {
                JLabel noResult = new JLabel("No movies found for your criteria.");
                noResult.setFont(new Font("Arial", Font.ITALIC, 14));
                noResult.setForeground(Color.RED);
                resultPanel.add(noResult);
            }

            resultPanel.revalidate();
            resultPanel.repaint();
        });

        frame.setVisible(true);
    }
}

