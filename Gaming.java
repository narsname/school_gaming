// The fact that you're reading this means you were curious and didn't blindly run random code; I like you already.
// Would appreciate if you didn't touch my code tho, if you're just looking thats great!
// All credits go to their respective developers and porters, I did apply a few patches tho.
// Direct all your questions, game requests and bug reports to discussions.txt.
// P.S. Don't get caught playing this, We both will get in trouble lol
// -- Him (Last update: week 2, June, 2026)

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;

public class Gaming extends JFrame {

    private static final int PORT = 8813;
    private HttpServer server;
    private File activeFolder = null;
    private JButton activeLauncherButton = null;
    
    private JButton openBrowserButton;
    private JButton stopAllButton;
    private JPanel gridPanel;

    public Gaming() {
        setTitle("Inconspicuous window with 0 correlation to video games (trust)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(700, 500);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(0, 10));

        // --- HEADER ---
        JLabel headerLabel = new JLabel("HIS GAME LIBRARY", SwingConstants.CENTER);
        headerLabel.setFont(new Font("Arial", Font.BOLD, 22));
        headerLabel.setBorder(BorderFactory.createEmptyBorder(15, 10, 5, 10));
        add(headerLabel, BorderLayout.NORTH);

        // --- GRID ---
        File currentDir = new File(".");
        List<File> gameFolders = findGameFolders(currentDir);

        if (gameFolders.isEmpty()) {
            JLabel noFoldersLabel = new JLabel("Couldn't find any valid games... Leave a note in the discussion.txt and I'll look into it.", SwingConstants.CENTER);
            noFoldersLabel.setFont(new Font("Arial", Font.PLAIN, 14));
            add(noFoldersLabel, BorderLayout.CENTER);
            return;
        }

        gridPanel = new JPanel(new GridLayout(0, 3, 15, 15));
        gridPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        for (File folder : gameFolders) {
            JButton tileButton = new JButton(folder.getName());
            tileButton.setFont(new Font("Arial", Font.BOLD, 14));
            tileButton.setFocusPainted(false);
            
            tileButton.addActionListener(e -> {
                handleTileClick(folder, tileButton);
            });
            
            gridPanel.add(tileButton);
        }
        add(new JScrollPane(gridPanel), BorderLayout.CENTER);

        // --- FOOTER ---
        JPanel footerPanel = new JPanel(new BorderLayout());
        footerPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JPanel leftControlsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        
        stopAllButton = new JButton("Stop");
        stopAllButton.setEnabled(false); // disabled until a game is actually runnin
        stopAllButton.addActionListener(e -> {
            stopServer();
            resetButtonStates();
        });

        openBrowserButton = new JButton("(WIP) Open browser");
        openBrowserButton.setEnabled(false); 
        openBrowserButton.addActionListener(e -> launchDefaultBrowser());

		JLabel urlLabel = new JLabel("https://localhost:" + PORT);
		urlLabel.setFont(new Font("Arial", Font.PLAIN, 12));
		urlLabel.setForeground(new Color(100, 100, 100));

		JLabel discLabel = new JLabel("Questions: discussions.txt");
		discLabel.setFont(new Font("Arial", Font.PLAIN, 12));
		discLabel.setForeground(new Color(100, 100, 100)); // Clean gray text
        
        leftControlsPanel.add(stopAllButton);
        leftControlsPanel.add(urlLabel);
        leftControlsPanel.add(openBrowserButton);
        leftControlsPanel.add(discLabel);
        
        footerPanel.add(leftControlsPanel, BorderLayout.WEST);

        JLabel signatureLabel = new JLabel("Made by Him <3");
        signatureLabel.setFont(new Font("Comic Sans MS", Font.ITALIC | Font.BOLD, 14));
        footerPanel.add(signatureLabel, BorderLayout.EAST);

        add(footerPanel, BorderLayout.SOUTH);

        Runtime.getRuntime().addShutdownHook(new Thread(this::stopServer));
    }

    private List<File> findGameFolders(File baseDir) {
        List<File> results = new ArrayList<>();
        File[] files = baseDir.listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.isDirectory() && new File(file, "index.html").exists()) {
                    results.add(file);
                }
            }
        }
        return results;
    }

    private void handleTileClick(File targetFolder, JButton clickedButton) {
        if (activeFolder != null && activeFolder.equals(targetFolder)) {
            stopServer();
            resetButtonStates();
            return;
        }

        if (activeFolder != null) {
            stopServer();
        }

        if (startServer(targetFolder)) {
            activeFolder = targetFolder;
            activeLauncherButton = clickedButton;
            
            updateButtonUI(clickedButton);
            openBrowserButton.setEnabled(true);
            stopAllButton.setEnabled(true);
            
            launchDefaultBrowser();
        }
    }

	// start http server
    private boolean startServer(File targetDir) {
        try {
            server = HttpServer.create(new InetSocketAddress(PORT), 0);
            server.createContext("/", new StaticFileHandler(targetDir));
            server.setExecutor(null);
            server.start();
            return true;
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Port " + PORT + " is busy or server initialization failed...  Leave a note in discussion.txt and I'll take a look into it.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    private void stopServer() {
        if (server != null) {
            server.stop(0);
            server = null;
        }
        activeFolder = null;
        activeLauncherButton = null;
        openBrowserButton.setEnabled(false);
        stopAllButton.setEnabled(false);
    }

    private void resetButtonStates() {
        for (Component comp : gridPanel.getComponents()) {
            if (comp instanceof JButton) {
                comp.setBackground(UIManager.getColor("Button.background"));
                comp.setForeground(Color.BLACK);
                String currentText = ((JButton) comp).getText();
                if (currentText.endsWith(" (Running)")) {
                    ((JButton) comp).setText(currentText.substring(0, currentText.length() - 10));
                }
            }
        }
    }

    private void updateButtonUI(JButton activeBtn) {
        resetButtonStates(); 
        activeBtn.setBackground(new Color(76, 175, 80)); 
        activeBtn.setForeground(Color.WHITE);
        if (!activeBtn.getText().contains(" (Running)")) {
            activeBtn.setText(activeBtn.getText() + " (Running)");
        }
    }

	// too lazy to get ts to work
    private void launchDefaultBrowser() {
        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(new URI("http://localhost:" + PORT + "/"));
            }
        } catch (Exception ex) {
            System.err.println("Couldn't automatically open it for your lazy bum. Open your browser and go to http://localhost: " + PORT + "/");
        }
    }

    public static void main(String[] args) {
    	System.out.println("Use the GUI to select a game...");
    	System.out.println("All games appear at http://localhost: " + PORT + "/");
    	System.out.println("You have to reload the page every time you switch to a different game.");
    	System.out.println("\tHave fun and pay a lil attention to class");
    	System.out.println("\t\t-- Him");
        SwingUtilities.invokeLater(() -> {
            new Gaming().setVisible(true);
        });
    }

    private static class StaticFileHandler implements HttpHandler {
        private final File rootDir;

        public StaticFileHandler(File rootDir) {
            this.rootDir = rootDir.getAbsoluteFile();
        }

        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String path = exchange.getRequestURI().getPath();
            if (path.equals("/")) {
                path = "/index.html";
            }

            File targetFile = new File(rootDir, path).getAbsoluteFile();

            if (!targetFile.toPath().startsWith(rootDir.toPath())) {
                String response = "403 Forbidden";
                exchange.sendResponseHeaders(403, response.length());
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(response.getBytes());
                }
                return;
            }

            if (!targetFile.exists() || targetFile.isDirectory()) {
                String response = "404 Not Found";
                exchange.sendResponseHeaders(404, response.length());
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(response.getBytes());
                }
            } else {
                String contentType = getContentType(targetFile.getName());
                exchange.getResponseHeaders().set("Content-Type", contentType);

                exchange.sendResponseHeaders(200, targetFile.length());
                try (FileInputStream fis = new FileInputStream(targetFile);
                     OutputStream os = exchange.getResponseBody()) {
                    byte[] buffer = new byte[4096];
                    int bytesRead;
                    while ((bytesRead = fis.read(buffer)) != -1) {
                        os.write(buffer, 0, bytesRead);
                    }
                }
            }
        }

        private String getContentType(String fileName) {
            String name = fileName.toLowerCase();
            if (name.endsWith(".html") || name.endsWith(".htm")) return "text/html; charset=utf-8";
            if (name.endsWith(".css")) return "text/css";
            if (name.endsWith(".js")) return "application/javascript";
            if (name.endsWith(".png")) return "image/png";
            if (name.endsWith(".jpg") || name.endsWith(".jpeg")) return "image/jpeg";
            if (name.endsWith(".gif")) return "image/gif";
            if (name.endsWith(".svg")) return "image/svg+xml";
            if (name.endsWith(".json")) return "application/json";
            return "application/octet-stream";
        }
    }
}
