
import javax.swing.*;
import java.awt.*;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class SimpleFileSearchEngine extends JFrame {

    private static final Path DOCUMENT_FILE =
            Paths.get("documents.txt");

    private static final Path HISTORY_FILE =
            Paths.get("history.txt");

    private final JTextField searchField = new JTextField(25);
    private final JTextArea resultsArea = new JTextArea();
    private final JLabel matchLabel = new JLabel("Total matches: 0");
    private final JCheckBox historyCheckBox =
            new JCheckBox("Enable search history", true);

    private final List<Document> documents = new ArrayList<>();

    public SimpleFileSearchEngine() {
        setTitle("Simple File Search Engine");
        setSize(650, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        createGUI();
        loadDocuments();
    }

    // Represents one document from documents.txt.
    private static class Document {
        String title;
        String description;

        Document(String title, String description) {
            this.title = title;
            this.description = description;
        }
    }

    // Creates the graphical user interface.
    private void createGUI() {
        setLayout(new BorderLayout(10, 10));

        JLabel heading = new JLabel(
                "\uD83D\uDD0D Simple File Search Engine",
                SwingConstants.CENTER
        );
        heading.setFont(new Font("Arial", Font.BOLD, 22));

        JPanel topPanel = new JPanel(new BorderLayout(5, 5));
        topPanel.add(heading, BorderLayout.NORTH);

        JPanel searchPanel = new JPanel(new FlowLayout());
        searchPanel.add(new JLabel("Enter keyword or phrase:"));
        searchPanel.add(searchField);

        JButton searchButton = new JButton("Search");
        JButton clearButton = new JButton("Clear");
        JButton historyButton = new JButton("Search History");

        searchPanel.add(searchButton);
        searchPanel.add(clearButton);
        searchPanel.add(historyButton);
        searchPanel.add(historyCheckBox);

        topPanel.add(searchPanel, BorderLayout.CENTER);
        add(topPanel, BorderLayout.NORTH);

        resultsArea.setEditable(false);
        resultsArea.setFont(new Font("Arial", Font.PLAIN, 14));
        resultsArea.setLineWrap(true);
        resultsArea.setWrapStyleWord(true);

        JScrollPane scrollPane = new JScrollPane(resultsArea);
        scrollPane.setBorder(
                BorderFactory.createTitledBorder("Search Results")
        );

        add(scrollPane, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout());
        matchLabel.setFont(new Font("Arial", Font.BOLD, 14));
        bottomPanel.add(matchLabel);

        add(bottomPanel, BorderLayout.SOUTH);

        // Button actions.
        searchButton.addActionListener(e -> searchDocuments());

        searchField.addActionListener(e -> searchDocuments());

        clearButton.addActionListener(e -> clearResults());

        historyButton.addActionListener(e -> showHistory());
    }

    // Loads documents from the local text file.
    private void loadDocuments() {
        documents.clear();

        try (BufferedReader reader = Files.newBufferedReader(
                DOCUMENT_FILE, StandardCharsets.UTF_8)) {

            String line;

            while ((line = reader.readLine()) != null) {

                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] parts = line.split("\\|", 2);

                if (parts.length == 2) {
                    String title = parts[0].trim();
                    String description = parts[1].trim();

                    documents.add(new Document(title, description));
                }
            }

            resultsArea.setText(
                    "Documents loaded successfully: "
                    + documents.size()
                    + "\nEnter a keyword or phrase to begin searching."
            );

        } catch (IOException ex) {
            resultsArea.setText(
                    "Unable to load documents.txt.\n"
                    + "Check that the file exists and is readable."
            );

            JOptionPane.showMessageDialog(
                    this,
                    "The document file could not be loaded.\n"
                    + "Please check documents.txt.",
                    "File Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Searches document titles and descriptions.
    private void searchDocuments() {
        String query = searchField.getText().trim();

        if (query.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a keyword or phrase.",
                    "Empty Search",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        if (documents.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "No documents are available to search.",
                    "Search Error",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        String lowerQuery = query.toLowerCase(Locale.ROOT);

        int matchCount = 0;
        StringBuilder results = new StringBuilder();

        // Check each document for the search query.
        for (Document document : documents) {

            String lowerTitle =
                    document.title.toLowerCase(Locale.ROOT);

            String lowerDescription =
                    document.description.toLowerCase(Locale.ROOT);

            if (lowerTitle.contains(lowerQuery)
                    || lowerDescription.contains(lowerQuery)) {

                matchCount++;

                results.append("Title: ")
                       .append(document.title)
                       .append("\n");

                results.append("Description: ")
                       .append(document.description)
                       .append("\n");

                results.append("--------------------------------\n");
            }
        }

        // Display the search results.
        if (matchCount == 0) {
            results.append("No matching documents found.");
        }

        resultsArea.setText(results.toString());

        matchLabel.setText("Total matches: " + matchCount);

        // Save the search if history is enabled.
        if (historyCheckBox.isSelected()) {
            saveSearchHistory(query, matchCount);
        }
    }

    // Saves the search query and number of matches.
    private void saveSearchHistory(String query, int matchCount) {
        try (BufferedWriter writer = Files.newBufferedWriter(
                HISTORY_FILE,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND)) {

            String timestamp = LocalDateTime.now().format(
                    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
            );

            writer.write(
                    timestamp + " | Query: " + query
                    + " | Matches: " + matchCount
            );

            writer.newLine();

        } catch (IOException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Search completed, but history could not be saved.",
                    "History File Error",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }

    // Displays saved searches in a separate window.
    private void showHistory() {
        if (!Files.exists(HISTORY_FILE)) {
            JOptionPane.showMessageDialog(
                    this,
                    "No search history is available yet.",
                    "Search History",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        try {
            String history = new String(
                    Files.readAllBytes(HISTORY_FILE),
                    StandardCharsets.UTF_8
            );

            if (history.trim().isEmpty()) {
                history = "No searches have been recorded.";
            }

            JTextArea historyArea = new JTextArea(history);
            historyArea.setEditable(false);
            historyArea.setLineWrap(true);
            historyArea.setWrapStyleWord(true);

            JScrollPane scrollPane = new JScrollPane(historyArea);
            scrollPane.setPreferredSize(new Dimension(500, 300));

            JOptionPane.showMessageDialog(
                    this,
                    scrollPane,
                    "Search History",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (IOException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Unable to read the search history file.",
                    "History File Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Clears the search bar and previous results.
    private void clearResults() {
        searchField.setText("");
        resultsArea.setText("");
        matchLabel.setText("Total matches: 0");
        searchField.requestFocus();
    }

    // Starts the application.
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            SimpleFileSearchEngine app =
                    new SimpleFileSearchEngine();

            app.setVisible(true);
        });
    }
}
