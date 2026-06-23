import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class LibraryApp {

    // Настройки подключения к БД (ЗАМЕНИТЕ НА СВОИ ДАННЫЕ)
    private static final String DB_URL = "jdbc:sqlserver://DESKTOP-L9H4QD0;databaseName=LibraryBookBD;encrypt=true;trustServerCertificate=true;";
    private static final String DB_USER = "User"; // Ваш логин
    private static final String DB_PASS = "1234"; // Ваш пароль

    private static int currentUserId = -1;
    private static String currentUserName = "";

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Электронная библиотека LibraryBook");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(800, 600);
            frame.setLocationRelativeTo(null);

            // Используем CardLayout для переключения между Окном входа и Главным окном
            JPanel cardPanel = new JPanel(new CardLayout());
            LoginPanel loginPanel = new LoginPanel(cardPanel);
            MainPanel mainPanel = new MainPanel();

            cardPanel.add(loginPanel, "LOGIN");
            cardPanel.add(mainPanel, "MAIN");

            frame.add(cardPanel);
            frame.setVisible(true);
        });
    }

    // Метод получения соединения с БД
    private static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
    }

    // ==========================================
    // ПАНЕЛЬ АВТОРИЗАЦИИ
    // ==========================================
    static class LoginPanel extends JPanel {
        private JTextField tfEmail = new JTextField(15);
        private JPasswordField tfPass = new JPasswordField(15);
        private JPanel cardPanel;

        public LoginPanel(JPanel cardPanel) {
            this.cardPanel = cardPanel;
            setLayout(new GridBagLayout());
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(5, 5, 5, 5);
            gbc.anchor = GridBagConstraints.WEST;

            // Заголовок
            JLabel lblTitle = new JLabel("Вход в систему");
            lblTitle.setFont(new Font("Arial", Font.BOLD, 18));
            gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
            gbc.anchor = GridBagConstraints.CENTER;
            add(lblTitle, gbc);
            gbc.gridwidth = 1;

            // Поля ввода
            gbc.gridx = 0; gbc.gridy = 1; add(new JLabel("Email:"), gbc);
            gbc.gridx = 1; add(tfEmail, gbc);
            gbc.gridx = 0; gbc.gridy = 2; add(new JLabel("Пароль:"), gbc);
            gbc.gridx = 1; add(tfPass, gbc);

            // Кнопка "Войти"
            JButton btnLogin = new JButton("Войти");
            gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
            gbc.anchor = GridBagConstraints.CENTER;
            add(btnLogin, gbc);
            gbc.gridwidth = 1;

            // Кнопка "Регистрация"
            JButton btnRegister = new JButton("Регистрация");
            gbc.gridy = 4;
            add(btnRegister, gbc);

            btnLogin.addActionListener(e -> attemptLogin());
            btnRegister.addActionListener(e -> openRegistration());
        }

        private void attemptLogin() {
            String email = tfEmail.getText().trim();
            String pass = new String(tfPass.getPassword());

            if (email.isEmpty() || pass.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Заполните все поля!", "Ошибка", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try (Connection conn = getConnection();
                 PreparedStatement ps = conn.prepareStatement("SELECT id, name FROM Users WHERE email=? AND password_hash=?")) {
                ps.setString(1, email);
                ps.setString(2, pass);
                ResultSet rs = ps.executeQuery();

                if (rs.next()) {
                    currentUserId = rs.getInt("id");
                    currentUserName = rs.getString("name");
                    CardLayout cl = (CardLayout) cardPanel.getLayout();
                    cl.show(cardPanel, "MAIN");
                    MainPanel mainPanel = (MainPanel) cardPanel.getComponent(1);
                    mainPanel.refreshData();
                } else {
                    JOptionPane.showMessageDialog(this, "Неверный email или пароль!", "Ошибка входа", JOptionPane.ERROR_MESSAGE);
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Ошибка БД: " + ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
            }
        }

        // ========== НОВАЯ ФУНКЦИЯ: РЕГИСТРАЦИЯ ==========
        private void openRegistration() {
            // Создаём диалоговое окно с формой регистрации
            JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
                    "Регистрация нового пользователя", true);
            dialog.setSize(350, 250);
            dialog.setLocationRelativeTo(this);
            dialog.setLayout(new GridBagLayout());
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(5, 5, 5, 5);
            gbc.anchor = GridBagConstraints.WEST;

            JTextField tfName = new JTextField(15);
            JTextField tfRegEmail = new JTextField(15);
            JPasswordField tfRegPass = new JPasswordField(15);

            gbc.gridx = 0; gbc.gridy = 0; dialog.add(new JLabel("Имя:"), gbc);
            gbc.gridx = 1; dialog.add(tfName, gbc);
            gbc.gridx = 0; gbc.gridy = 1; dialog.add(new JLabel("Email:"), gbc);
            gbc.gridx = 1; dialog.add(tfRegEmail, gbc);
            gbc.gridx = 0; gbc.gridy = 2; dialog.add(new JLabel("Пароль:"), gbc);
            gbc.gridx = 1; dialog.add(tfRegPass, gbc);

            JButton btnSubmit = new JButton("Зарегистрироваться");
            gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
            gbc.anchor = GridBagConstraints.CENTER;
            dialog.add(btnSubmit, gbc);

            btnSubmit.addActionListener(e -> {
                String name = tfName.getText().trim();
                String email = tfRegEmail.getText().trim();
                String pass = new String(tfRegPass.getPassword());

                // Валидация
                if (name.isEmpty() || email.isEmpty() || pass.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Заполните все поля!", "Ошибка", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                if (!email.contains("@") || !email.contains(".")) {
                    JOptionPane.showMessageDialog(dialog, "Некорректный email!", "Ошибка", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                if (pass.length() < 4) {
                    JOptionPane.showMessageDialog(dialog, "Пароль должен быть не менее 4 символов!", "Ошибка", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                // Сохранение в БД
                try (Connection conn = getConnection();
                     PreparedStatement check = conn.prepareStatement("SELECT id FROM Users WHERE email=?")) {
                    check.setString(1, email);
                    if (check.executeQuery().next()) {
                        JOptionPane.showMessageDialog(dialog, "Пользователь с таким email уже существует!", "Ошибка", JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    PreparedStatement insert = conn.prepareStatement(
                            "INSERT INTO Users (email, password_hash, name) VALUES (?, ?, ?)");
                    insert.setString(1, email);
                    insert.setString(2, pass);
                    insert.setString(3, name);
                    insert.executeUpdate();

                    JOptionPane.showMessageDialog(dialog, "Регистрация успешна!\nТеперь войдите в систему.",
                            "Успех", JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();

                    // Автозаполнение полей входа
                    tfEmail.setText(email);
                    tfPass.setText(pass);
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(dialog, "Ошибка регистрации: " + ex.getMessage(),
                            "Ошибка", JOptionPane.ERROR_MESSAGE);
                }
            });

            dialog.setVisible(true);
        }
    }

    // ==========================================
    // ГЛАВНАЯ ПАНЕЛЬ (Вкладки: Книги и Коллекции)
    // ==========================================
    static class MainPanel extends JPanel {
        private JTable tableBooks, tableCollections;
        private DefaultTableModel modelBooks, modelCollections;

        public MainPanel() {
            setLayout(new BorderLayout());

            // Заголовок
            JLabel lblWelcome = new JLabel("Добро пожаловать, " + currentUserName, SwingConstants.CENTER);
            lblWelcome.setFont(new Font("Arial", Font.BOLD, 16));
            add(lblWelcome, BorderLayout.NORTH);

            // Вкладки
            JTabbedPane tabbedPane = new JTabbedPane();

            // 1. Вкладка Книги
            modelBooks = new DefaultTableModel(new Object[]{"ID", "Название", "Автор"}, 0) {
                public boolean isCellEditable(int row, int column) { return false; }
            };
            tableBooks = new JTable(modelBooks);
            JPanel booksPanel = createCrudPanel(tableBooks, modelBooks, "Книга", "Название", "Автор");
            tabbedPane.addTab("Книги", booksPanel);

            // 2. Вкладка Коллекции
            modelCollections = new DefaultTableModel(new Object[]{"ID", "Название коллекции"}, 0) {
                public boolean isCellEditable(int row, int column) { return false; }
            };
            tableCollections = new JTable(modelCollections);
            JPanel collPanel = createCrudPanel(tableCollections, modelCollections, "Коллекцию", "Название", null);

            // Добавим кнопку привязки книги к коллекции
            JButton btnAssign = new JButton("Добавить книгу в коллекцию");
            btnAssign.addActionListener(e -> assignBookToCollection());
            collPanel.add(btnAssign, BorderLayout.SOUTH);

            tabbedPane.addTab("Коллекции", collPanel);

            add(tabbedPane, BorderLayout.CENTER);
        }

        // Универсальный метод для создания панели с таблицей и кнопкой "Добавить"
        private JPanel createCrudPanel(JTable table, DefaultTableModel model, String entityName, String field1, String field2) {
            JPanel panel = new JPanel(new BorderLayout());
            panel.add(new JScrollPane(table), BorderLayout.CENTER);

            JPanel btnPanel = new JPanel();
            JButton btnAdd = new JButton("Добавить " + entityName);
            JButton btnDelete = new JButton("Удалить");

            btnAdd.addActionListener(e -> addItem(model, entityName, field1, field2));
            btnDelete.addActionListener(e -> deleteItem(table, model, entityName));

            btnPanel.add(btnAdd);
            btnPanel.add(btnDelete);
            panel.add(btnPanel, BorderLayout.SOUTH);
            return panel;
        }

        // Обновление данных при входе
        public void refreshData() {
            loadBooks();
            loadCollections();
        }

        private void loadBooks() {
            modelBooks.setRowCount(0);
            try (Connection conn = getConnection();
                 PreparedStatement ps = conn.prepareStatement("SELECT id, title, author FROM Books WHERE user_id=?")) {
                ps.setInt(1, currentUserId);
                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    modelBooks.addRow(new Object[]{rs.getInt("id"), rs.getString("title"), rs.getString("author")});
                }
            } catch (SQLException ex) { ex.printStackTrace(); }
        }

        private void loadCollections() {
            modelCollections.setRowCount(0);
            try (Connection conn = getConnection();
                 PreparedStatement ps = conn.prepareStatement("SELECT id, name FROM Collections WHERE user_id=?")) {
                ps.setInt(1, currentUserId);
                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    modelCollections.addRow(new Object[]{rs.getInt("id"), rs.getString("name")});
                }
            } catch (SQLException ex) { ex.printStackTrace(); }
        }

        private void addItem(DefaultTableModel model, String entity, String f1, String f2) {
            String val1 = JOptionPane.showInputDialog(this, "Введите " + f1 + ":");
            if (val1 == null || val1.trim().isEmpty()) return;

            String val2 = null;
            if (f2 != null) {
                val2 = JOptionPane.showInputDialog(this, "Введите " + f2 + ":");
            }

            try (Connection conn = getConnection()) {
                if (entity.equals("Книга")) {
                    PreparedStatement ps = conn.prepareStatement("INSERT INTO Books (title, author, user_id) VALUES (?, ?, ?)");
                    ps.setString(1, val1);
                    ps.setString(2, val2);
                    ps.setInt(3, currentUserId);
                    ps.executeUpdate();
                    loadBooks();
                } else {
                    PreparedStatement ps = conn.prepareStatement("INSERT INTO Collections (name, user_id) VALUES (?, ?)");
                    ps.setString(1, val1);
                    ps.setInt(2, currentUserId);
                    ps.executeUpdate();
                    loadCollections();
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Ошибка сохранения: " + ex.getMessage());
            }
        }

        private void deleteItem(JTable table, DefaultTableModel model, String entity) {
            int selectedRow = table.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Выберите запись для удаления!");
                return;
            }
            int id = (int) model.getValueAt(selectedRow, 0);
            String tableName = entity.equals("Книга") ? "Books" : "Collections";

            try (Connection conn = getConnection();
                 PreparedStatement ps = conn.prepareStatement("DELETE FROM " + tableName + " WHERE id=? AND user_id=?")) {
                ps.setInt(1, id);
                ps.setInt(2, currentUserId);
                ps.executeUpdate();

                if (entity.equals("Книга")) loadBooks(); else loadCollections();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Ошибка удаления: " + ex.getMessage());
            }
        }

        // Логика привязки книги к коллекции (реализация связи многие-ко-многим)
        private void assignBookToCollection() {
            if (modelBooks.getRowCount() == 0 || modelCollections.getRowCount() == 0) {
                JOptionPane.showMessageDialog(this, "Сначала создайте хотя бы одну книгу и одну коллекцию!");
                return;
            }

            String bookStr = (String) JOptionPane.showInputDialog(this, "Выберите книгу:", "Книга", JOptionPane.QUESTION_MESSAGE, null, getBookNames(), null);
            if (bookStr == null) return;

            String collStr = (String) JOptionPane.showInputDialog(this, "В какую коллекцию добавить?", "Коллекция", JOptionPane.QUESTION_MESSAGE, null, getCollectionNames(), null);
            if (collStr == null) return;

            int bookId = getIdByName("Books", bookStr);
            int collId = getIdByName("Collections", collStr);

            try (Connection conn = getConnection();
                 PreparedStatement ps = conn.prepareStatement("INSERT INTO Book_Collections (book_id, collection_id) VALUES (?, ?)")) {
                ps.setInt(1, bookId);
                ps.setInt(2, collId);
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Книга успешно добавлена в коллекцию!");
            } catch (SQLIntegrityConstraintViolationException ex) {
                JOptionPane.showMessageDialog(this, "Эта книга уже есть в данной коллекции.");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Ошибка: " + ex.getMessage());
            }
        }

        private String[] getBookNames() {
            String[] names = new String[modelBooks.getRowCount()];
            for (int i = 0; i < modelBooks.getRowCount(); i++) names[i] = modelBooks.getValueAt(i, 1).toString();
            return names;
        }

        private String[] getCollectionNames() {
            String[] names = new String[modelCollections.getRowCount()];
            for (int i = 0; i < modelCollections.getRowCount(); i++) names[i] = modelCollections.getValueAt(i, 1).toString();
            return names;
        }

        private int getIdByName(String table, String name) {
            DefaultTableModel model = table.equals("Books") ? modelBooks : modelCollections;
            for (int i = 0; i < model.getRowCount(); i++) {
                if (model.getValueAt(i, 1).toString().equals(name)) return (int) model.getValueAt(i, 0);
            }
            return -1;
        }
    }
}