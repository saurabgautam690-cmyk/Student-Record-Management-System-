import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.util.List;

/**
 * Graphical user interface (Swing). Uses the same StudentManager and FileHandler
 * as the text interface. Every add, update, delete and evaluation is saved to the file at once.
 */
public class StudentGUI extends JFrame {
    private final StudentManager manager;
    private final String dataFile, transactionFile;
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Type", "ID", "Name", "Email", "Course", "GPA", "Points", "Status"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private final JTextField idF = new JTextField(7), nameF = new JTextField(11),
            emailF = new JTextField(15), courseF = new JTextField(8), gpaF = new JTextField(5),
            searchF = new JTextField(12);
    private final JLabel status = new JLabel(" Ready");

    public StudentGUI(StudentManager m, String file, String transFile) {
        super("Student Record System - Admin");
        this.manager = m;
        this.dataFile = file;
        this.transactionFile = transFile;
        try {
            manager.replaceAll(FileHandler.load(file));
            status.setText(" Loaded " + manager.getAll().size() + " record(s) from " + file);
        } catch (IOException e) {
            alert("Could not load " + file + ": " + e.getMessage() + "\nStarting with an empty list.");
        }

        // ---- form panel ----
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.setBorder(BorderFactory.createTitledBorder("Student details"));
        form.add(new JLabel("ID")); form.add(idF);
        form.add(new JLabel("Name")); form.add(nameF);
        form.add(new JLabel("Email")); form.add(emailF);
        form.add(new JLabel("Course")); form.add(courseF);
        form.add(new JLabel("GPA (0-4)")); form.add(gpaF);

        // ---- button panels (two rows) ----
        JButton add = new JButton("Add"), upd = new JButton("Update"), del = new JButton("Delete"),
                undo = new JButton("Undo Delete"), clear = new JButton("Clear Form"),
                pos = new JButton("+ Feedback"), neg = new JButton("- Feedback"),
                eval = new JButton("Run Evaluation"),
                find = new JButton("Search"), all = new JButton("Show All"),
                exit = new JButton("Exit");
        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        for (JButton b : new JButton[]{add, upd, del, undo, clear, pos, neg, eval}) row1.add(b);
        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row2.add(new JLabel("Search ID or name:")); row2.add(searchF); row2.add(find); row2.add(all); row2.add(exit);
        JPanel buttons = new JPanel(new GridLayout(2, 1));
        buttons.add(row1); buttons.add(row2);

        add.addActionListener(e -> run(() -> {
            manager.add(new Student(idF.getText().trim(), nameF.getText(), emailF.getText(),
                    courseF.getText(), Double.parseDouble(gpaF.getText().trim())));
            saveAndRefresh("Student " + idF.getText().trim() + " added and saved to file.");
            clearForm();
        }));
        upd.addActionListener(e -> run(() -> {
            Double g = gpaF.getText().isBlank() ? null : Double.parseDouble(gpaF.getText().trim());
            manager.update(idF.getText().trim(), nameF.getText(), emailF.getText(), courseF.getText(), g);
            saveAndRefresh("Student " + idF.getText().trim() + " updated and saved to file.");
        }));
        del.addActionListener(e -> run(() -> {
            String id = idF.getText().trim();
            manager.get(id); // throws if not found, before asking for confirmation
            int ok = JOptionPane.showConfirmDialog(this, "Delete student " + id + "?",
                    "Confirm delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (ok == JOptionPane.YES_OPTION) {
                manager.delete(id);
                saveAndRefresh("Student " + id + " deleted and saved to file.");
                clearForm();
            }
        }));
        undo.addActionListener(e -> run(() -> {
            Person p = manager.undoDelete();
            if (p == null) info("Nothing to undo.");
            else saveAndRefresh("Restored " + p.getName() + " and saved to file.");
        }));
        clear.addActionListener(e -> clearForm());
        pos.addActionListener(e -> run(() -> feedback(true)));
        neg.addActionListener(e -> run(() -> feedback(false)));
        eval.addActionListener(e -> run(this::runEvaluation));
        find.addActionListener(e -> {
            List<Person> r = manager.searchByIdOrName(searchF.getText());
            refresh(r);
            status.setText(" Search found " + r.size() + " record(s).");
            if (r.isEmpty()) info("No students match that ID or name.");
        });
        all.addActionListener(e -> { refresh(manager.getAll()); status.setText(" Showing all records."); });
        exit.addActionListener(e -> exitApp());

        // clicking a table row fills the form so the admin can update or delete it
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (!e.getValueIsAdjusting() && row >= 0) {
                idF.setText(model.getValueAt(row, 1).toString());
                nameF.setText(model.getValueAt(row, 2).toString());
                emailF.setText(model.getValueAt(row, 3).toString());
                courseF.setText(model.getValueAt(row, 4).toString());
                gpaF.setText(model.getValueAt(row, 5).toString());
            }
        });

        JPanel top = new JPanel(new BorderLayout());
        top.add(form, BorderLayout.NORTH);
        top.add(buttons, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        status.setBorder(BorderFactory.createEtchedBorder());
        add(status, BorderLayout.SOUTH);

        refresh(manager.getAll());
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) { exitApp(); }
        });
        setSize(1100, 500);
        setLocationRelativeTo(null);
    }

    private interface Action { void go() throws Exception; }

    /** Runs an action and shows friendly alerts for any error. */
    private void run(Action a) {
        try { a.go(); }
        catch (NumberFormatException ex) { alert("Please enter a valid number."); }
        catch (Exception ex) { alert(ex.getMessage()); }
    }

    /** Adds a positive or negative feedback event for the student in the ID box. */
    private void feedback(boolean positive) throws Exception {
        String id = idF.getText().trim();
        manager.get(id);
        String pts = JOptionPane.showInputDialog(this, (positive ? "Positive" : "Negative")
                + " feedback points for " + id + ":", "5");
        if (pts == null) return;
        String note = JOptionPane.showInputDialog(this, "Note:", "");
        int pending = manager.addFeedback(id, positive, Integer.parseInt(pts.trim()), note);
        String msg = "Feedback queued (" + pending + " pending). Click Run Evaluation to apply it.";
        status.setText(" " + msg);
        info(msg);
    }

    /** Runs the periodic evaluation, saves records and transactions, and shows what happened. */
    private void runEvaluation() throws IOException {
        int pending = manager.getPendingCount();
        List<String> log = manager.runEvaluation();
        FileHandler.save(dataFile, manager.getAll());
        FileHandler.appendTransactions(transactionFile, log);
        refresh(manager.getAll());
        String text = "Events processed: " + pending + "\n\n"
                + (log.isEmpty() ? "No events or status changes." : String.join("\n", log));
        JTextArea area = new JTextArea(text, 10, 60);
        area.setEditable(false);
        status.setText(" Evaluation complete. Saved to file.");
        JOptionPane.showMessageDialog(this, new JScrollPane(area), "Periodic evaluation results",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void saveAndRefresh(String message) throws IOException {
        FileHandler.save(dataFile, manager.getAll());
        refresh(manager.getAll());
        status.setText(" " + message);
        info(message);
    }

    private void refresh(List<Person> list) {
        model.setRowCount(0);
        for (Person p : list) {
            Student s = (Student) p;
            model.addRow(new Object[]{p.getType(), p.getId(), p.getName(), p.getEmail(),
                    s.getCourse(), s.getGpa(), s.getPoints(), s.getStatus()});
        }
    }

    private void clearForm() {
        idF.setText(""); nameF.setText(""); emailF.setText(""); courseF.setText(""); gpaF.setText("");
        table.clearSelection();
    }

    private void exitApp() {
        int ok = JOptionPane.showConfirmDialog(this, "Save and exit the application?",
                "Exit", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            try { FileHandler.save(dataFile, manager.getAll()); }
            catch (IOException e) { alert("Could not save before exit: " + e.getMessage()); }
            dispose();
            System.exit(0);
        }
    }

    private void info(String t) { JOptionPane.showMessageDialog(this, t, "Success", JOptionPane.INFORMATION_MESSAGE); }
    private void alert(String t) { JOptionPane.showMessageDialog(this, t, "Alert", JOptionPane.ERROR_MESSAGE); }

    public static void launch(StudentManager m, String file, String transFile) {
        SwingUtilities.invokeLater(() -> new StudentGUI(m, file, transFile).setVisible(true));
    }
}
