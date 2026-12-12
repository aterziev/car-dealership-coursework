import java.awt.BorderLayout;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;
import java.util.Vector;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableModel;


public class CarDealershipCoursework {

    private static final String TOPIC = "Car Dealership";
    private static final String STUDENT_NAME = "Angel Terziev";
    private static final String FACULTY_NUMBER = "24180003";

    JScrollPane scrollPane;
    JTable table;

    private static final Properties CONFIG = loadConfig();

    private static Properties loadConfig() {
        Properties p = new Properties();
        p.setProperty("server", "localhost");
        p.setProperty("database", "cardealership");
        p.setProperty("user", "sa");
        p.setProperty("password", "");
        try (FileInputStream in = new FileInputStream("db.properties")) {
            p.load(in);
        } catch (IOException ex) {
        }
        return p;
    }

    private static Connection getConnection() throws SQLException {
        String url = "jdbc:sqlserver://" + CONFIG.getProperty("server")
                + ";DatabaseName=" + CONFIG.getProperty("database")
                + ";encrypt=true;trustServerCertificate=true;";
        return DriverManager.getConnection(url,
                CONFIG.getProperty("user"), CONFIG.getProperty("password"));
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(scrollPane, message, "Error",
                JOptionPane.ERROR_MESSAGE);
    }

    private static Vector<String> columnNames() {
        Vector<String> names = new Vector<>();
        names.add("ID");
        names.add("Brand");
        names.add("Model");
        names.add("Year");
        names.add("Price");
        names.add("Qty");
        return names;
    }

    private static DefaultTableModel readOnlyModel(Vector<Vector<String>> data,
            Vector<String> columns) {
        return new DefaultTableModel(data, columns) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    public JMenuBar createMenuBar() {
        JMenuBar menuBar;
        JMenu menu;
        JMenuItem menuItem;

        // Създаване на меню бар.
        menuBar = new JMenuBar();

        // Създаване на първото меню.
        menu = new JMenu("File");
        menu.setMnemonic(KeyEvent.VK_F);

        // a JMenuItem
        menuItem = new JMenuItem("Exit", KeyEvent.VK_X);
        menuItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });
        menu.add(menuItem);
        menuBar.add(menu);

        // Създаване на второто меню.
        menu = new JMenu("Data");
        menu.setMnemonic(KeyEvent.VK_D);

        // Група от менюта JMenuItems
        menuItem = new JMenuItem("Create new", KeyEvent.VK_N);
        menuItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                createNew();
            }
        });
        menu.add(menuItem);
        menuItem = new JMenuItem("Delete row", KeyEvent.VK_D);
        menuItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deleteRow();
            }
        });
        menu.add(menuItem);
        menuItem = new JMenuItem("Refresh table", KeyEvent.VK_R);
        menuItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                refreshTable();
            }
        });
        menu.add(menuItem);
        menuBar.add(menu);

        // Трето меню: Help -> About (име на темата, имена, факултетен номер)
        menu = new JMenu("Help");
        menu.setMnemonic(KeyEvent.VK_H);
        menuItem = new JMenuItem("About", KeyEvent.VK_A);
        menuItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showAbout();
            }
        });
        menu.add(menuItem);
        menuBar.add(menu);

        return menuBar;
    }

    public Container createContentPane() {
        // Създаване на панела със съдържанието, който ще се показва.
        JPanel contentPane = new JPanel(new BorderLayout());
        contentPane.setOpaque(true);

        // Надпис с темата, името и факултетния номер.
        JLabel lblInfo = new JLabel(TOPIC + "  |  " + STUDENT_NAME
                + "  |  Faculty No: " + FACULTY_NUMBER, SwingConstants.CENTER);
        lblInfo.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        contentPane.add(lblInfo, BorderLayout.NORTH);

        // Създаване на таблица.
        TableModel model = selectData();
        table = new JTable(model != null ? model
                : readOnlyModel(new Vector<Vector<String>>(), columnNames()));
        table.setPreferredScrollableViewportSize(new Dimension(700, 250));
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);
        scrollPane = new JScrollPane(table);

        // Добавяне на таблицата към панела със съдържанието.
        contentPane.add(scrollPane, BorderLayout.CENTER);

        return contentPane;
    }

    /**
     * Чете данните от базата и връща модел за таблицата
     * (или null при грешка).
     */
    private TableModel selectData() {
        // Стъпка 3: Писане на SQL заявка.
        String strSelect = "select id, brand, model, year_made, price, qty "
                + "from cars order by id";

        try (
                // Стъпка 1: Създаване на обект за връзка с базата данни 'Connection'
                Connection conn = getConnection();
                // Стъпка 2: Създаване на обект 'Statement' вътре във връзката
                Statement stmt = conn.createStatement();
                // Стъпка 3: Изпълнение на заявката. Резултатът е в 'ResultSet'.
                ResultSet rset = stmt.executeQuery(strSelect)) {

            // Инициализиране на колекция за данните на редовете
            Vector<Vector<String>> data = new Vector<>();

            // Стъпка 4: Обработване на 'ResultSet' чрез преместване на курсора
            // напред с next(). За всеки ред се извлича съдържанието на клетките
            // с getXxx(columnName).
            while (rset.next()) {
                Vector<String> currentRow = new Vector<>();
                currentRow.add(rset.getInt("id") + "");
                currentRow.add(rset.getString("brand"));
                currentRow.add(rset.getString("model"));
                currentRow.add(rset.getInt("year_made") + "");
                currentRow.add(rset.getDouble("price") + "");
                currentRow.add(rset.getInt("qty") + "");
                data.add(currentRow);
            }

            // Създаване на модел на таблицата от колекцията с данни
            return readOnlyModel(data, columnNames());

        } catch (SQLException ex) {
            // Показване на диалог вместо ex.printStackTrace();
            showError("Cannot read the data from the database:\n"
                    + ex.getMessage()
                    + "\n\nCheck that SQL Server is running, that db.properties "
                    + "is correct and that the JDBC driver jar is in the lib folder.");
        }
        // Стъпка 5: Затваряне на conn, stmt и rset - автоматично от
        // try-with-resources

        return null;
    }

    /**
     * Обновяване на таблицата.
     */
    private void refreshTable() {
        TableModel model = selectData();
        if (model != null) {
            table.setModel(model);
        }
    }

    /**
     * Създаване на UI за вмъкване на данни.
     */
    private void createNew() {
        // 1. Създаване на прозореца.
        final JFrame frame = new JFrame("Create new");

        // 2. Определяне какво да се случва, когато прозореца се затвори.
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // 3. Създаване на компоненти и тяхното поставяне в прозореца.
        JPanel contentPane = new JPanel(new FlowLayout());
        contentPane.add(new JLabel("ID"));
        final JTextField tfId = new JTextField(4);
        contentPane.add(tfId);
        contentPane.add(new JLabel("Brand"));
        final JTextField tfBrand = new JTextField(12);
        contentPane.add(tfBrand);
        contentPane.add(new JLabel("Model"));
        final JTextField tfModel = new JTextField(12);
        contentPane.add(tfModel);
        contentPane.add(new JLabel("Year"));
        final JTextField tfYear = new JTextField(4);
        contentPane.add(tfYear);
        contentPane.add(new JLabel("Price"));
        final JTextField tfPrice = new JTextField(8);
        contentPane.add(tfPrice);
        contentPane.add(new JLabel("Qty"));
        final JTextField tfQty = new JTextField(3);
        contentPane.add(tfQty);

        JButton bInsert = new JButton("Insert");
        bInsert.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    int id = Integer.parseInt(tfId.getText().trim());
                    int year = Integer.parseInt(tfYear.getText().trim());
                    double price = Double.parseDouble(
                            tfPrice.getText().trim().replace(',', '.'));
                    int qty = Integer.parseInt(tfQty.getText().trim());

                    if (insertData(id, tfBrand.getText().trim(),
                            tfModel.getText().trim(), year, price, qty)) {
                        frame.dispose();
                        refreshTable();
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(frame,
                            "ID, Year and Qty must be whole numbers, Price must be a number.",
                            "Invalid input", JOptionPane.WARNING_MESSAGE);
                }
            }
        });
        contentPane.add(bInsert);
        frame.add(contentPane);

        // 4. Задаване на размер на прозореца.
        frame.pack();

        // 5. Показване на прозореца.
        frame.setLocationRelativeTo(scrollPane);
        frame.setVisible(true);
    }

    /**
     * Изтриване на избрания ред от таблицата.
     */
    private void deleteRow() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(scrollPane,
                    "Please select a row in the table first.");
            return;
        }
        // getValueAt на таблицата (не на модела) - работи правилно и след сортиране
        int id = Integer.parseInt(table.getValueAt(viewRow, 0).toString());

        int answer = JOptionPane.showConfirmDialog(scrollPane,
                "Delete the car with ID " + id + "?", "Confirm delete",
                JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }

        // Изтриване на запис
        String sqlDelete = "delete from cars where id=?";
        try (Connection conn = getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sqlDelete)) {

            pstmt.setInt(1, id);
            pstmt.executeUpdate();

        } catch (SQLException ex) {
            // Показване на диалог вместо ex.printStackTrace();
            showError(ex.toString());
            return;
        }
        refreshTable();
    }

    /**
     * Вмъкване на нов ред в таблицата.
     */
    private boolean insertData(int id, String brand, String model,
            int year, double price, int qty) {
        // Вмъкване на запис
        String sqlInsert = "insert into cars (id, brand, model, year_made, price, qty)"
                + " values (?, ?, ?, ?, ?, ?)";

        try (Connection conn = getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sqlInsert)) {

            pstmt.setInt(1, id);
            pstmt.setString(2, brand);
            pstmt.setString(3, model);
            pstmt.setInt(4, year);
            pstmt.setDouble(5, price);
            pstmt.setInt(6, qty);

            pstmt.executeUpdate();
            return true;

        } catch (SQLException ex) {
            // Показване на диалог вместо ex.printStackTrace();
            showError(ex.toString());
        }
        return false;
    }

    /**
     * Help -> About: тема, имена и факултетен номер.
     */
    private void showAbout() {
        JOptionPane.showMessageDialog(scrollPane,
                "Topic: " + TOPIC + "\nStudent: " + STUDENT_NAME
                        + "\nFaculty number: " + FACULTY_NUMBER,
                "About", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Създаване на графичния интерфейс и показването му. За безопасност
     * при нишки този метод трябва да се извика от нишката за разпределение
     * на събития.
     */
    private static void createAndShowGUI() {
        // Създаване на прозореца и настройване на него.
        JFrame frame = new JFrame(TOPIC + " - " + STUDENT_NAME
                + " (" + FACULTY_NUMBER + ")");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Създаване и настройване на съдържанието на прозореца.
        CarDealershipCoursework demo = new CarDealershipCoursework();
        frame.setJMenuBar(demo.createMenuBar());
        frame.setContentPane(demo.createContentPane());

        // Показване на прозореца.
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    public static void main(String[] args) {
        // Планиране на задача за нишката за разпределение на събития:
        // създаване и показване на графичния интерфейс на това приложение.
        javax.swing.SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                createAndShowGUI();
            }
        });
    }
}
