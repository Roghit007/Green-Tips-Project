import java.awt.*;
import java.io.*;
import java.util.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

// ===== Tip Class =====
class Tip {
    String message, category;
    Icon icon;

    Tip(String message, String category, Icon icon) {
        this.message = message;
        this.category = category;
        this.icon = icon;
    }

    void display(JTextArea output) {
        output.append("🌿 " + category + " Tip: " + message + "\n");
    }
}

// ===== Tip Manager =====
class TipManager {
    ArrayList<Tip> tips = new ArrayList<>();

    void addTip(Tip t) { tips.add(t); }
    ArrayList<Tip> getTips() { return tips; }
    ArrayList<Tip> getTipsByCategory(String category) {
        ArrayList<Tip> res = new ArrayList<>();
        for (Tip t : tips)
            if (t.category.equalsIgnoreCase(category)) res.add(t);
        return res;
    }
    ArrayList<Tip> searchTips(String keyword) {
        ArrayList<Tip> res = new ArrayList<>();
        for (Tip t : tips)
            if (t.message.toLowerCase().contains(keyword.toLowerCase())) res.add(t);
        return res;
    }

    void exportTipsToCSV(String filename) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename))) {
            writer.write("Category,Tip\n");
            for (Tip t : tips) writer.write(t.category + "," + t.message + "\n");
            JOptionPane.showMessageDialog(null, "All tips exported to " + filename);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error exporting tips: " + e.getMessage());
        }
    }
}

// ===== Favorites Manager =====
class FavoritesManager {
    ArrayList<Tip> favorites = new ArrayList<>();
    String filename = "favorites.txt";

    void addFavorite(Tip tip) {
        favorites.add(tip);
        saveFavorites();
    }

    void saveFavorites() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename))) {
            for (Tip t : favorites) writer.write(t.category + "|" + t.message + "\n");
        } catch (IOException e) {}
    }

    ArrayList<Tip> loadFavorites() {
        favorites.clear();
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|", 2);
                if (parts.length == 2) {
                    favorites.add(new Tip(parts[1], parts[0], null));
                }
            }
        } catch (IOException e) {}
        return favorites;
    }

    void exportFavoritesToCSV(String filename) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename))) {
            writer.write("Category,Favorite Tip\n");
            for (Tip t : favorites) writer.write(t.category + "," + t.message + "\n");
            JOptionPane.showMessageDialog(null, "Favorites exported to " + filename);
        } catch (IOException e) {}
    }

    void clearFavorites() {
        favorites.clear();
        try {
            new FileWriter(filename, false).close();
        } catch (IOException e) {}
    }
}

// ===== Tip History =====
class TipHistory {
    String filename = "tip_history.txt";

    void saveTip(Tip tip) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename, true))) {
            writer.write(tip.category + "|" + tip.message + "\n");
        } catch (IOException e) {}
    }

    ArrayList<Tip> loadHistory() {
        ArrayList<Tip> list = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|", 2);
                if (parts.length == 2) {
                    list.add(new Tip(parts[1], parts[0], null));
                }
            }
        } catch (IOException e) {}
        return list;
    }

    void clearHistory() {
        try {
            new FileWriter(filename, false).close();
        } catch (IOException e) {}
    }
}

// ===== Tip Generator =====
class TipGenerator {
    TipManager manager;
    Random rand = new Random();

    TipGenerator(TipManager manager) { this.manager = manager; }

    Tip getRandomTip(ArrayList<Tip> list) {
        if (list.isEmpty()) return new Tip("No tips available.", "General", null);
        return list.get(rand.nextInt(list.size()));
    }
}

// ===== GUI Application =====
public class GreenTipsGUI extends JFrame {
    TipManager manager;
    TipGenerator generator;
    TipHistory history;
    FavoritesManager favManager;

    CardLayout cardLayout;
    JPanel cards, mainPanel, secondaryPanel;

    JTextArea output, secondaryOutput;
    JComboBox<String> categoryBox;
    JTextField searchField;

    JTextField locationField;

    boolean darkMode = false;
    Map<String, Icon> categoryIcons = new HashMap<>();
    Map<String, ArrayList<Tip>> locationTips = new HashMap<>();

    Set<String> indianLocations = new HashSet<>();

    public GreenTipsGUI() {
        manager = new TipManager();
        favManager = new FavoritesManager();
        history = new TipHistory();
        generator = new TipGenerator(manager);

        loadCategoryIcons();
        addSampleTips();
        loadLocationTips();

        setTitle("🌱 Green Tips App (Location-Aware)");
        setSize(900, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        cardLayout = new CardLayout();
        cards = new JPanel(cardLayout);

        mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(230, 255, 230));

        output = new JTextArea();
        output.setEditable(false);
        output.setFont(new Font("Monospaced", Font.PLAIN, 14));
        output.setBackground(new Color(210, 255, 210));
        output.setBorder(new EmptyBorder(10, 10, 10, 10));

        categoryBox = new JComboBox<>(new String[]{"All", "General", "Energy", "Water", "Transport", "Environment"});
        searchField = new JTextField(15);
        locationField = new JTextField(10);

        JPanel topPanel = new JPanel();
        topPanel.setBackground(new Color(200, 255, 200));
        topPanel.add(new JLabel("Category:"));
        topPanel.add(categoryBox);
        topPanel.add(new JLabel("🔍"));
        topPanel.add(searchField);
        topPanel.add(new JLabel("📍 Location "));
        topPanel.add(locationField);

        JButton btnSearch = new JButton("🔍");
        btnSearch.setToolTipText("Search Tips");
        JButton btnShowTip = new JButton("🎲 Show Random Tip");
        JButton btnHistory = new JButton("📜 View History");
        JButton btnClear = new JButton("🗑️ Clear Output");
        JButton btnFavorite = new JButton("⭐ Add to Favorites");
        JButton btnViewFavorites = new JButton("❤️ View Favorites");
        JButton btnExportAll = new JButton("📤 Export All Tips");
        JButton btnExportFav = new JButton("📤 Export Favorites");
        JButton btnExportLoc = new JButton("📤 Export Location Tips");
        JButton btnToggleDark = new JButton("🌙 Toggle Dark Mode");

        JPanel bottomPanel = new JPanel();
        bottomPanel.setBackground(new Color(200, 255, 200));
        JButton[] buttons = {btnShowTip, btnHistory, btnClear, btnFavorite, btnViewFavorites, btnSearch, btnExportAll, btnExportFav, btnExportLoc, btnToggleDark};
        for (JButton b : buttons) {
            b.setBackground(new Color(144, 238, 144));
            b.setFocusPainted(false);
            bottomPanel.add(b);
        }

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(new JScrollPane(output), BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        // Secondary panel
        secondaryPanel = new JPanel(new BorderLayout());
        secondaryOutput = new JTextArea();
        secondaryOutput.setEditable(false);
        secondaryOutput.setFont(new Font("Monospaced", Font.PLAIN, 14));
        secondaryOutput.setBorder(new EmptyBorder(10, 10, 10, 10));
        secondaryPanel.add(new JScrollPane(secondaryOutput), BorderLayout.CENTER);

        JPanel secBottomPanel = new JPanel();
        JButton btnBack = new JButton("⬅ Back");
        JButton btnClearHistory = new JButton("🗑 Clear History");
        JButton btnClearFavorites = new JButton("🗑 Clear Favorites");
        btnBack.setBackground(new Color(144, 238, 144));
        btnClearHistory.setBackground(new Color(255, 182, 193));
        btnClearFavorites.setBackground(new Color(255, 182, 193));
        secBottomPanel.add(btnBack);
        secBottomPanel.add(btnClearHistory);
        secBottomPanel.add(btnClearFavorites);
        secondaryPanel.add(secBottomPanel, BorderLayout.SOUTH);

        cards.add(mainPanel, "MAIN");
        cards.add(secondaryPanel, "SECONDARY");
        add(cards);

        // Actions
        btnShowTip.addActionListener(e -> showRandomTip());
        btnClear.addActionListener(e -> output.setText(""));
        btnSearch.addActionListener(e -> showSearchResults());
        btnHistory.addActionListener(e -> showHistory());
        btnViewFavorites.addActionListener(e -> showFavorites());
        btnFavorite.addActionListener(e -> addFavorite());
        btnExportAll.addActionListener(e -> manager.exportTipsToCSV("all_tips.csv"));
        btnExportFav.addActionListener(e -> favManager.exportFavoritesToCSV("favorites.csv"));
        btnExportLoc.addActionListener(e -> exportLocationTips());
        btnBack.addActionListener(e -> cardLayout.show(cards, "MAIN"));
        btnClearHistory.addActionListener(e -> clearHistory());
        btnClearFavorites.addActionListener(e -> clearFavorites());
        btnToggleDark.addActionListener(e -> toggleDarkMode());
        locationField.addActionListener(e -> showLocationTips());
        searchField.addActionListener(e -> showSearchResults());

        SwingUtilities.invokeLater(() -> {
            Tip tip = generator.getRandomTip(manager.getTips());
            JOptionPane.showMessageDialog(this, "🌱 Daily Tip: " + tip.message);
        });
    }

    private void loadCategoryIcons() {
        // Using emoji icons for categories
        categoryIcons.put("General", new Icon() {
            public int getIconWidth() { return 20; }
            public int getIconHeight() { return 20; }
            public void paintIcon(Component c, Graphics g, int x, int y) {
                g.setColor(Color.GREEN);
                g.fillOval(x, y, 20, 20);
                g.setColor(Color.WHITE);
                g.drawString("🌍", x+2, y+15);
            }
        });
    }

    private void addSampleTips() {
        // General Tips (25 tips)
        manager.addTip(new Tip("Turn off lights when not in use.", "General", null));
        manager.addTip(new Tip("Recycle paper, glass, and plastic properly.", "General", null));
        manager.addTip(new Tip("Use reusable bags instead of plastic bags.", "General", null));
        manager.addTip(new Tip("Compost kitchen waste for natural fertilizer.", "General", null));
        manager.addTip(new Tip("Plant native trees in your community.", "General", null));
        manager.addTip(new Tip("Use cloth napkins instead of paper ones.", "General", null));
        manager.addTip(new Tip("Buy products with minimal packaging.", "General", null));
        manager.addTip(new Tip("Repair items instead of replacing them.", "General", null));
        manager.addTip(new Tip("Donate unused items instead of throwing away.", "General", null));
        manager.addTip(new Tip("Use rechargeable batteries.", "General", null));
        manager.addTip(new Tip("Choose digital receipts over paper ones.", "General", null));
        manager.addTip(new Tip("Avoid single-use plastics whenever possible.", "General", null));
        manager.addTip(new Tip("Use natural cleaning products.", "General", null));
        manager.addTip(new Tip("Support local farmers markets.", "General", null));
        manager.addTip(new Tip("Grow your own herbs and vegetables.", "General", null));
        manager.addTip(new Tip("Use a programmable thermostat.", "General", null));
        manager.addTip(new Tip("Insulate your home properly.", "General", null));
        manager.addTip(new Tip("Use natural light during daytime.", "General", null));
        manager.addTip(new Tip("Choose energy-efficient appliances.", "General", null));
        manager.addTip(new Tip("Reduce meat consumption once a week.", "General", null));
        manager.addTip(new Tip("Use a clothesline instead of dryer when possible.", "General", null));
        manager.addTip(new Tip("Fix leaky faucets promptly.", "General", null));
        manager.addTip(new Tip("Use a broom instead of hose to clean driveways.", "General", null));
        manager.addTip(new Tip("Educate children about environmental conservation.", "General", null));
        manager.addTip(new Tip("Participate in local clean-up drives.", "General", null));

        // Energy Tips (22 tips)
        manager.addTip(new Tip("Use solar panels to save energy.", "Energy", null));
        manager.addTip(new Tip("Switch to LED bulbs throughout your home.", "Energy", null));
        manager.addTip(new Tip("Unplug electronics when not in use.", "Energy", null));
        manager.addTip(new Tip("Use smart power strips to prevent phantom loads.", "Energy", null));
        manager.addTip(new Tip("Set water heater temperature to 120°F (49°C).", "Energy", null));
        manager.addTip(new Tip("Clean refrigerator coils regularly for efficiency.", "Energy", null));
        manager.addTip(new Tip("Use ceiling fans to reduce AC usage.", "Energy", null));
        manager.addTip(new Tip("Seal windows and doors to prevent drafts.", "Energy", null));
        manager.addTip(new Tip("Use motion sensor lights for outdoor lighting.", "Energy", null));
        manager.addTip(new Tip("Install solar water heaters.", "Energy", null));
        manager.addTip(new Tip("Use energy-efficient windows.", "Energy", null));
        manager.addTip(new Tip("Plant shade trees near windows to reduce cooling needs.", "Energy", null));
        manager.addTip(new Tip("Use pressure cookers for faster cooking.", "Energy", null));
        manager.addTip(new Tip("Air dry dishes instead of using heat dry.", "Energy", null));
        manager.addTip(new Tip("Wash clothes in cold water when possible.", "Energy", null));
        manager.addTip(new Tip("Clean lint filter after every dryer use.", "Energy", null));
        manager.addTip(new Tip("Use microwave instead of oven for small meals.", "Energy", null));
        manager.addTip(new Tip("Install programmable thermostats.", "Energy", null));
        manager.addTip(new Tip("Use natural ventilation instead of AC when possible.", "Energy", null));
        manager.addTip(new Tip("Choose ENERGY STAR certified appliances.", "Energy", null));
        manager.addTip(new Tip("Use task lighting instead of lighting entire rooms.", "Energy", null));
        manager.addTip(new Tip("Install solar attic fans to reduce cooling costs.", "Energy", null));

        // Water Tips (18 tips)
        manager.addTip(new Tip("Fix leaking taps to save water.", "Water", null));
        manager.addTip(new Tip("Use a bucket instead of a shower when possible.", "Water", null));
        manager.addTip(new Tip("Install low-flow showerheads and faucets.", "Water", null));
        manager.addTip(new Tip("Use dual-flush toilets.", "Water", null));
        manager.addTip(new Tip("Collect rainwater for gardening.", "Water", null));
        manager.addTip(new Tip("Water plants early morning or late evening.", "Water", null));
        manager.addTip(new Tip("Use drip irrigation systems for gardens.", "Water", null));
        manager.addTip(new Tip("Turn off tap while brushing teeth.", "Water", null));
        manager.addTip(new Tip("Use a broom instead of hose to clean outdoor areas.", "Water", null));
        manager.addTip(new Tip("Only run dishwasher with full loads.", "Water", null));
        manager.addTip(new Tip("Defrost food in refrigerator, not under running water.", "Water", null));
        manager.addTip(new Tip("Use pool covers to reduce evaporation.", "Water", null));
        manager.addTip(new Tip("Install water-efficient landscaping.", "Water", null));
        manager.addTip(new Tip("Reuse cooking water for plants (after cooling).", "Water", null));
        manager.addTip(new Tip("Check for hidden water leaks regularly.", "Water", null));
        manager.addTip(new Tip("Use water-saving aerators on faucets.", "Water", null));
        manager.addTip(new Tip("Take shorter showers - aim for 5 minutes.", "Water", null));
        manager.addTip(new Tip("Reuse greywater from baths for flushing toilets.", "Water", null));

        // Transport Tips (16 tips)
        manager.addTip(new Tip("Walk or cycle short distances.", "Transport", null));
        manager.addTip(new Tip("Use carpooling to reduce emissions.", "Transport", null));
        manager.addTip(new Tip("Use public transportation whenever possible.", "Transport", null));
        manager.addTip(new Tip("Maintain proper tire pressure for better fuel efficiency.", "Transport", null));
        manager.addTip(new Tip("Combine errands into one trip.", "Transport", null));
        manager.addTip(new Tip("Avoid rapid acceleration and braking.", "Transport", null));
        manager.addTip(new Tip("Use cruise control on highways.", "Transport", null));
        manager.addTip(new Tip("Remove unnecessary weight from vehicle.", "Transport", null));
        manager.addTip(new Tip("Consider electric or hybrid vehicles.", "Transport", null));
        manager.addTip(new Tip("Work from home when possible.", "Transport", null));
        manager.addTip(new Tip("Use video conferencing instead of traveling for meetings.", "Transport", null));
        manager.addTip(new Tip("Plan efficient routes to avoid traffic.", "Transport", null));
        manager.addTip(new Tip("Keep vehicle well-maintained for optimal efficiency.", "Transport", null));
        manager.addTip(new Tip("Use bike sharing programs in cities.", "Transport", null));
        manager.addTip(new Tip("Support and use electric vehicle charging stations.", "Transport", null));
        manager.addTip(new Tip("Avoid idling your vehicle for more than 30 seconds.", "Transport", null));

        // Environment Tips (20 tips)
        manager.addTip(new Tip("Plant trees to absorb CO₂.", "Environment", null));
        manager.addTip(new Tip("Avoid single-use plastics.", "Environment", null));
        manager.addTip(new Tip("Support renewable energy initiatives.", "Environment", null));
        manager.addTip(new Tip("Reduce paper usage - go digital.", "Environment", null));
        manager.addTip(new Tip("Participate in community gardening.", "Environment", null));
        manager.addTip(new Tip("Use eco-friendly pest control methods.", "Environment", null));
        manager.addTip(new Tip("Support wildlife conservation efforts.", "Environment", null));
        manager.addTip(new Tip("Reduce food waste by proper meal planning.", "Environment", null));
        manager.addTip(new Tip("Use natural fertilizers instead of chemical ones.", "Environment", null));
        manager.addTip(new Tip("Create habitats for pollinators like bees.", "Environment", null));
        manager.addTip(new Tip("Avoid products with microbeads.", "Environment", null));
        manager.addTip(new Tip("Support sustainable fishing practices.", "Environment", null));
        manager.addTip(new Tip("Use reusable water bottles and coffee cups.", "Environment", null));
        manager.addTip(new Tip("Choose products with eco-labels.", "Environment", null));
        manager.addTip(new Tip("Reduce consumption of processed foods.", "Environment", null));
        manager.addTip(new Tip("Support companies with green policies.", "Environment", null));
        manager.addTip(new Tip("Use public parks and natural spaces responsibly.", "Environment", null));
        manager.addTip(new Tip("Avoid disturbing natural habitats.", "Environment", null));
        manager.addTip(new Tip("Educate others about environmental issues.", "Environment", null));
        manager.addTip(new Tip("Volunteer for environmental organizations.", "Environment", null));
    }

    private void loadLocationTips() {
        // Major Metropolitan Cities
        locationTips.put("delhi", new ArrayList<>(Arrays.asList(
            new Tip("Use Delhi Metro and electric buses to reduce air pollution.", "Delhi", null),
            new Tip("Grow air-purifying plants like snake plant and money plant at home.", "Delhi", null),
            new Tip("Avoid burning leaves and waste, especially during winter.", "Delhi", null),
            new Tip("Use public transport during smog episodes and odd-even schemes.", "Delhi", null),
            new Tip("Install air purifiers in homes and offices during high pollution days.", "Delhi", null),
            new Tip("Support Yamuna river cleaning initiatives.", "Delhi", null)
        )));

         locationTips.put("mumbai", new ArrayList<>(Arrays.asList(
            new Tip("Avoid plastic waste near beaches and coastal areas.", "Mumbai", null),
            new Tip("Support mangrove restoration programs in coastal regions.", "Mumbai", null),
            new Tip("Use local trains and BEST electric buses for daily commute.", "Mumbai", null),
            new Tip("Participate in beach clean-up drives at Juhu and Versova.", "Mumbai", null),
            new Tip("Install rainwater harvesting systems in buildings.", "Mumbai", null),
            new Tip("Reduce AC usage and use sea breeze for natural ventilation.", "Mumbai", null)
        )));

        locationTips.put("kolkata", new ArrayList<>(Arrays.asList(
            new Tip("Use Kolkata Metro and tram services for eco-friendly travel.", "Kolkata", null),
            new Tip("Protect and maintain East Kolkata Wetlands.", "Kolkata", null),
            new Tip("Install water purification systems instead of buying bottled water.", "Kolkata", null),
            new Tip("Use natural ventilation from river breezes when possible.", "Kolkata", null),
            new Tip("Support Hooghly river cleaning initiatives.", "Kolkata", null),
            new Tip("Plant trees in urban areas to combat heat island effect.", "Kolkata", null)
        )));

        locationTips.put("bengaluru", new ArrayList<>(Arrays.asList(
            new Tip("Adopt terrace gardening to increase green cover in the city.", "Bengaluru", null),
            new Tip("Use Namma Metro and public transport to reduce traffic pollution.", "Bengaluru", null),
            new Tip("Install rainwater harvesting systems in all buildings.", "Bengaluru", null),
            new Tip("Support lake rejuvenation projects across the city.", "Bengaluru", null),
            new Tip("Use solar water heaters to reduce electricity consumption.", "Bengaluru", null),
            new Tip("Practice water conservation methods due to water scarcity issues.", "Bengaluru", null)
        )));

        locationTips.put("hyderabad", new ArrayList<>(Arrays.asList(
            new Tip("Install rainwater harvesting systems for water security.", "Hyderabad", null),
            new Tip("Use Hyderabad Metro for daily commute to reduce traffic.", "Hyderabad", null),
            new Tip("Protect and maintain Hussain Sagar lake and other water bodies.", "Hyderabad", null),
            new Tip("Use solar energy for water heating and electricity.", "Hyderabad", null),
            new Tip("Plant native drought-resistant plants in gardens.", "Hyderabad", null),
            new Tip("Support Musi river rejuvenation projects.", "Hyderabad", null)
        )));

        locationTips.put("ahmedabad", new ArrayList<>(Arrays.asList(
            new Tip("Use BRTS and public transport systems for daily commute.", "Ahmedabad", null),
            new Tip("Install solar panels on rooftops for energy needs.", "Ahmedabad", null),
            new Tip("Practice traditional water conservation methods.", "Ahmedabad", null),
            new Tip("Plant trees along roads to reduce heat island effect.", "Ahmedabad", null),
            new Tip("Use Sabarmati riverfront for cycling and walking.", "Ahmedabad", null),
            new Tip("Support waste segregation and recycling programs.", "Ahmedabad", null)
        )));

        locationTips.put("pune", new ArrayList<>(Arrays.asList(
            new Tip("Use cycling tracks and public transport for daily commute.", "Pune", null),
            new Tip("Install rainwater harvesting in all new constructions.", "Pune", null),
            new Tip("Support Mula-Mutha river cleaning project.", "Pune", null),
            new Tip("Use solar energy for residential and commercial needs.", "Pune", null),
            new Tip("Plant native trees in housing societies.", "Pune", null),
            new Tip("Practice waste segregation at source.", "Pune", null)
        )));

        // State-wise tips
        locationTips.put("maharashtra", new ArrayList<>(Arrays.asList(
            new Tip("Support Western Ghats conservation efforts.", "Maharashtra", null),
            new Tip("Use public transport in cities like Mumbai, Pune, Nagpur.", "Maharashtra", null),
            new Tip("Install solar panels in rural and urban areas.", "Maharashtra", null),
            new Tip("Practice water conservation in drought-prone regions.", "Maharashtra", null),
            new Tip("Protect coastal ecosystems along Konkan coast.", "Maharashtra", null)
        )));

        locationTips.put("tamil nadu", new ArrayList<>(Arrays.asList(
            new Tip("Use solar water heaters to save energy.", "Tamil Nadu", null),
            new Tip("Avoid waste dumping in coastal areas and beaches.", "Tamil Nadu", null),
            new Tip("Support wind energy projects in coastal regions.", "Tamil Nadu", null),
            new Tip("Practice sustainable fishing methods.", "Tamil Nadu", null),
            new Tip("Install rainwater harvesting in all buildings.", "Tamil Nadu", null)
        )));

        locationTips.put("kerala", new ArrayList<>(Arrays.asList(
            new Tip("Avoid plastic bottles near backwaters and water bodies.", "Kerala", null),
            new Tip("Participate in rainwater harvesting drives.", "Kerala", null),
            new Tip("Support organic farming practices.", "Kerala", null),
            new Tip("Protect wetland ecosystems and backwaters.", "Kerala", null),
            new Tip("Use traditional eco-friendly building materials.", "Kerala", null)
        )));

        locationTips.put("karnataka", new ArrayList<>(Arrays.asList(
            new Tip("Support Western Ghats biodiversity conservation.", "Karnataka", null),
            new Tip("Practice water conservation in Cauvery basin.", "Karnataka", null),
            new Tip("Use renewable energy in IT industries.", "Karnataka", null),
            new Tip("Protect forest areas in Malnad region.", "Karnataka", null),
            new Tip("Install solar panels in rural Karnataka.", "Karnataka", null)
        )));

        locationTips.put("andhra pradesh", new ArrayList<>(Arrays.asList(
            new Tip("Use solar power for agricultural pumping.", "Andhra Pradesh", null),
            new Tip("Practice water conservation in Rayalaseema region.", "Andhra Pradesh", null),
            new Tip("Protect coastal ecosystems along Bay of Bengal.", "Andhra Pradesh", null),
            new Tip("Install micro-irrigation systems in farms.", "Andhra Pradesh", null),
            new Tip("Support afforestation in degraded lands.", "Andhra Pradesh", null)
        )));

        locationTips.put("telangana", new ArrayList<>(Arrays.asList(
            new Tip("Install rainwater harvesting in urban and rural areas.", "Telangana", null),
            new Tip("Use solar energy for street lighting and homes.", "Telangana", null),
            new Tip("Support Mission Kakatiya for lake rejuvenation.", "Telangana", null),
            new Tip("Practice water conservation in agriculture.", "Telangana", null),
            new Tip("Plant trees in urban areas of Hyderabad.", "Telangana", null)
        )));

        locationTips.put("gujarat", new ArrayList<>(Arrays.asList(
            new Tip("Install solar panels in residential and industrial areas.", "Gujarat", null),
            new Tip("Practice water conservation in drought-prone areas.", "Gujarat", null),
            new Tip("Use wind energy from coastal regions.", "Gujarat", null),
            new Tip("Protect marine ecosystem in Gulf of Kutch.", "Gujarat", null),
            new Tip("Support Gir forest conservation efforts.", "Gujarat", null)
        )));

        locationTips.put("rajasthan", new ArrayList<>(Arrays.asList(
            new Tip("Plant drought-resistant native trees.", "Rajasthan", null),
            new Tip("Use reflective roofs to reduce indoor heat.", "Rajasthan", null),
            new Tip("Practice traditional water conservation methods.", "Rajasthan", null),
            new Tip("Install solar panels for energy needs.", "Rajasthan", null),
            new Tip("Support Thar desert ecosystem conservation.", "Rajasthan", null)
        )));

        locationTips.put("punjab", new ArrayList<>(Arrays.asList(
            new Tip("Practice crop rotation to maintain soil health.", "Punjab", null),
            new Tip("Use solar power for agricultural needs.", "Punjab", null),
            new Tip("Reduce stubble burning by using alternatives.", "Punjab", null),
            new Tip("Install water-efficient irrigation systems.", "Punjab", null),
            new Tip("Support groundwater recharge initiatives.", "Punjab", null)
        )));

        locationTips.put("haryana", new ArrayList<>(Arrays.asList(
            new Tip("Use public transport in Gurugram and Faridabad.", "Haryana", null),
            new Tip("Practice water conservation in agriculture.", "Haryana", null),
            new Tip("Install solar panels in industrial areas.", "Haryana", null),
            new Tip("Support Aravalli hills conservation.", "Haryana", null),
            new Tip("Reduce stubble burning in agricultural fields.", "Haryana", null)
        )));

        locationTips.put("uttar pradesh", new ArrayList<>(Arrays.asList(
            new Tip("Support Ganga river cleaning mission.", "Uttar Pradesh", null),
            new Tip("Use public transport in cities like Lucknow, Kanpur.", "Uttar Pradesh", null),
            new Tip("Install solar street lights in rural areas.", "Uttar Pradesh", null),
            new Tip("Practice water conservation in Bundelkhand region.", "Uttar Pradesh", null),
            new Tip("Plant trees along highways and urban areas.", "Uttar Pradesh", null)
        )));

        locationTips.put("bihar", new ArrayList<>(Arrays.asList(
            new Tip("Support Ganga river conservation efforts.", "Bihar", null),
            new Tip("Use solar energy for rural electrification.", "Bihar", null),
            new Tip("Practice sustainable agricultural methods.", "Bihar", null),
            new Tip("Install biogas plants in rural households.", "Bihar", null),
            new Tip("Plant trees to prevent soil erosion.", "Bihar", null)
        )));

        locationTips.put("west bengal", new ArrayList<>(Arrays.asList(
            new Tip("Protect Sundarbans mangrove ecosystem.", "West Bengal", null),
            new Tip("Use public transport in Kolkata and other cities.", "West Bengal", null),
            new Tip("Install rainwater harvesting in buildings.", "West Bengal", null),
            new Tip("Support Ganga river cleaning in West Bengal.", "West Bengal", null),
            new Tip("Practice sustainable fishing in coastal areas.", "West Bengal", null)
        )));

        locationTips.put("madhya pradesh", new ArrayList<>(Arrays.asList(
            new Tip("Support forest conservation in national parks.", "Madhya Pradesh", null),
            new Tip("Use solar energy for rural development.", "Madhya Pradesh", null),
            new Tip("Practice water conservation in Malwa region.", "Madhya Pradesh", null),
            new Tip("Install micro-irrigation in agricultural fields.", "Madhya Pradesh", null),
            new Tip("Plant trees in urban areas of Bhopal, Indore.", "Madhya Pradesh", null)
        )));

        // Additional major cities
        locationTips.put("jaipur", new ArrayList<>(Arrays.asList(
            new Tip("Use public transport and cycling in the pink city.", "Jaipur", null),
            new Tip("Install traditional water cooling systems.", "Jaipur", null),
            new Tip("Plant trees in urban areas to combat heat.", "Jaipur", null),
            new Tip("Use solar energy for heritage building lighting.", "Jaipur", null),
            new Tip("Support Aravalli hills conservation.", "Jaipur", null)
        )));

        locationTips.put("lucknow", new ArrayList<>(Arrays.asList(
            new Tip("Use Lucknow Metro for daily commute.", "Lucknow", null),
            new Tip("Install rainwater harvesting in buildings.", "Lucknow", null),
            new Tip("Plant trees in parks and along roads.", "Lucknow", null),
            new Tip("Support Gomti river cleaning project.", "Lucknow", null),
            new Tip("Use cycling tracks for short distances.", "Lucknow", null)
        )));

        locationTips.put("surat", new ArrayList<>(Arrays.asList(
            new Tip("Use BRTS and public transport systems.", "Surat", null),
            new Tip("Install advanced waste management systems.", "Surat", null),
            new Tip("Support Tapi river conservation.", "Surat", null),
            new Tip("Use solar energy in textile industries.", "Surat", null),
            new Tip("Practice water conservation methods.", "Surat", null)
        )));

        // Add all locations to the set
        indianLocations.addAll(locationTips.keySet());
        
         // Add common alternative spellings and abbreviations
        indianLocations.add("ncr");
        indianLocations.add("noida");
        indianLocations.add("gurgaon");
        indianLocations.add("faridabad");
        indianLocations.add("ghaziabad");
        indianLocations.add("navi mumbai");
        indianLocations.add("thane");
        indianLocations.add("pimpri chinchwad");
        indianLocations.add("nagpur");
        indianLocations.add("indore");
        indianLocations.add("bhopal");
        indianLocations.add("visakhapatnam");
        indianLocations.add("vijayawada");
        indianLocations.add("kochi");
        indianLocations.add("kozhikode");
        indianLocations.add("thiruvananthapuram");
        indianLocations.add("coimbatore");
        indianLocations.add("madurai");
        indianLocations.add("vadodara");
        indianLocations.add("rajkot");
        indianLocations.add("varanasi");
        indianLocations.add("allahabad");
        indianLocations.add("kanpur");
        indianLocations.add("patna");
        indianLocations.add("ranchi");
        indianLocations.add("bhubaneswar");
        indianLocations.add("cut tack");
        indianLocations.add("guwahati");
        indianLocations.add("shillong");
        indianLocations.add("imphal");
        indianLocations.add("agartala");
        indianLocations.add("kohima");
        indianLocations.add("itanagar");
        indianLocations.add("gangtok");
        indianLocations.add("shimla");
        indianLocations.add("dehradun");
        indianLocations.add("chandigarh");
        indianLocations.add("pondicherry");
        indianLocations.add("goa");
        indianLocations.add("jharkhand");
        indianLocations.add("odisha");
        indianLocations.add("assam");
        indianLocations.add("northeast");
        indianLocations.add("north east");
        indianLocations.add("north india");
        indianLocations.add("south india");
        indianLocations.add("east india");
        indianLocations.add("west india");
        indianLocations.add("central india");
    }

    // Fuzzy match for spelling mistakes
    private String fuzzyMatchLocation(String input) {
        int minDist = Integer.MAX_VALUE;
        String bestMatch = null;
        for (String loc : indianLocations) {
            int dist = levenshteinDistance(input, loc);
            if (dist < minDist && dist <= 2) {
                minDist = dist;
                bestMatch = loc;
            }
        }
        return bestMatch;
    }

    private int levenshteinDistance(String a, String b) {
        int[][] dp = new int[a.length() + 1][b.length() + 1];
        for (int i = 0; i <= a.length(); i++)
            for (int j = 0; j <= b.length(); j++)
                if (i == 0) dp[i][j] = j;
                else if (j == 0) dp[i][j] = i;
                else dp[i][j] = Math.min(dp[i - 1][j - 1]
                        + (a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1),
                        Math.min(dp[i - 1][j] + 1, dp[i][j - 1] + 1));
        return dp[a.length()][b.length()];
    }

    private void showLocationTips() {
        String loc = locationField.getText().trim().toLowerCase();
        if (loc.isEmpty()) return;

        String matchedLoc = locationTips.containsKey(loc) ? loc : fuzzyMatchLocation(loc);
        if (matchedLoc == null) {
            JOptionPane.showMessageDialog(this, "❌ Invalid location. Please enter a valid Indian states only.");
            return;
        }

        ArrayList<Tip> tips = locationTips.get(matchedLoc);
        output.setText("📍 Eco Tips for " + capitalize(matchedLoc) + ":\n\n");
        for (Tip t : tips) {
            output.append("• " + t.message + "\n");
            history.saveTip(t);
        }
    }

    private void exportLocationTips() {
        String loc = locationField.getText().trim().toLowerCase();
        if (loc.isEmpty()) {
            JOptionPane.showMessageDialog(this, "❌ Please enter a location first.");
            return;
        }

        String matchedLoc = locationTips.containsKey(loc) ? loc : fuzzyMatchLocation(loc);
        if (matchedLoc == null) {
            JOptionPane.showMessageDialog(this, "❌ Invalid location for export.");
            return;
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(matchedLoc + "_tips.csv"))) {
            writer.write("Location,Tip\n");
            for (Tip t : locationTips.get(matchedLoc))
                writer.write(capitalize(matchedLoc) + "," + t.message + "\n");
            JOptionPane.showMessageDialog(this, "✅ Tips for " + capitalize(matchedLoc) + " exported to " + matchedLoc + "_tips.csv");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "❌ Error exporting: " + e.getMessage());
        }
    }

    private String capitalize(String str) {
        if (str.isEmpty()) return str;
        return str.substring(0, 1).toUpperCase() + str.substring(1);
    }

    private void showRandomTip() {
        String category = (String) categoryBox.getSelectedItem();
        ArrayList<Tip> list = category.equals("All") ? manager.getTips() : manager.getTipsByCategory(category);
        Tip tip = generator.getRandomTip(list);
        output.append("\n");
        tip.display(output);
        history.saveTip(tip);
    }

    private void showSearchResults() {
        String keyword = searchField.getText().trim();
        if (keyword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a keyword to search.");
            return;
        }
        ArrayList<Tip> results = manager.searchTips(keyword);
        secondaryOutput.setText("🔍 Search Results for \"" + keyword + "\":\n\n");
        if (results.isEmpty()) secondaryOutput.append("No tips found.\n");
        else {
            for (Tip t : results) {
                secondaryOutput.append("🌿 " + t.category + " Tip: " + t.message + "\n\n");
            }
        }
        cardLayout.show(cards, "SECONDARY");
    }

    private void showHistory() {
        ArrayList<Tip> hist = history.loadHistory();
        secondaryOutput.setText("📜 Viewed History:\n\n");
        if (hist.isEmpty()) secondaryOutput.append("No history yet.\n");
        else {
            for (Tip t : hist) {
                secondaryOutput.append("🌿 " + t.category + " Tip: " + t.message + "\n\n");
            }
        }
        cardLayout.show(cards, "SECONDARY");
    }

    private void clearHistory() {
        history.clearHistory();
        secondaryOutput.setText("✅ History cleared successfully!\n");
        JOptionPane.showMessageDialog(this, "📜 History cleared successfully!");
    }

    private void clearFavorites() {
        favManager.clearFavorites();
        secondaryOutput.setText("✅ Favorites cleared successfully!\n");
        JOptionPane.showMessageDialog(this, "❤️ Favorites cleared successfully!");
    }

    private void showFavorites() {
        ArrayList<Tip> favs = favManager.loadFavorites();
        secondaryOutput.setText("❤️ Favorites:\n\n");
        if (favs.isEmpty()) secondaryOutput.append("No favorites yet.\n");
        else {
            for (Tip t : favs) {
                secondaryOutput.append("🌿 " + t.category + " Tip: " + t.message + "\n\n");
            }
        }
        cardLayout.show(cards, "SECONDARY");
    }

    private void addFavorite() {
        String text = output.getText().trim();
        if (!text.isEmpty()) {
            // Get the last displayed tip
            String[] lines = text.split("\n");
            if (lines.length > 0) {
                String lastLine = lines[lines.length - 1];
                if (lastLine.contains("Tip:")) {
                    String category = lastLine.split(" Tip:")[0].replace("🌿 ", "").trim();
                    String message = lastLine.split("Tip:")[1].trim();
                    favManager.addFavorite(new Tip(message, category, null));
                    JOptionPane.showMessageDialog(this, "⭐ Added to Favorites!");
                    return;
                }
            }
            JOptionPane.showMessageDialog(this, "❌ No tip found to add to favorites.");
        } else {
            JOptionPane.showMessageDialog(this, "❌ No content to add to favorites.");
        }
    }

    private void toggleDarkMode() {
        darkMode = !darkMode;
        Color bg = darkMode ? new Color(45, 45, 50) : new Color(230, 255, 230);
        Color panelBg = darkMode ? new Color(70, 70, 80) : new Color(200, 255, 200);
        Color textColor = darkMode ? Color.WHITE : Color.BLACK;
        Color buttonBg = darkMode ? new Color(100, 100, 110) : new Color(144, 238, 144);
        
        output.setBackground(bg);
        output.setForeground(textColor);
        mainPanel.setBackground(panelBg);
        secondaryPanel.setBackground(panelBg);
        secondaryOutput.setBackground(bg);
        secondaryOutput.setForeground(textColor);
        
        // Update all buttons
        Component[] components = mainPanel.getComponents();
        for (Component comp : components) {
            if (comp instanceof JPanel) {
                JPanel panel = (JPanel) comp;
                panel.setBackground(panelBg);
                for (Component subComp : panel.getComponents()) {
                    if (subComp instanceof JButton) {
                        subComp.setBackground(buttonBg);
                        subComp.setForeground(textColor);
                    }
                }
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GreenTipsGUI().setVisible(true));
    }
}