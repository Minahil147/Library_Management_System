import java.awt.EventQueue;
import java.awt.Font;
import java.awt.Color;
import java.util.Date;
import java.util.Calendar;
import java.text.SimpleDateFormat;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JTextPane;
import javax.swing.JTextField;
import javax.swing.JRadioButton;
import javax.swing.JTextArea;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JComboBox;
import javax.swing.JSpinner;
import javax.swing.JSeparator;
import javax.swing.ButtonGroup;
import javax.swing.DefaultComboBoxModel;
import javax.swing.SpinnerDateModel;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;

import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;


class EmptyFieldException extends Exception {
    public EmptyFieldException(String fieldName) {
        super("Required field is empty: " + fieldName);
    }
}

class InvalidRollNumberException extends Exception {
    public InvalidRollNumberException(String value) {
        super("Invalid Roll Number \"" + value + "\".\n"
            + "Roll number must contain digits only (e.g. 2023001).");
    }
}

class InvalidDateException extends Exception {
    private final Date issueDate;
    private final Date returnDate;

    public InvalidDateException(Date issueDate, Date returnDate) {
        super("Invalid Date Range:\n"
            + "Return Date must be strictly after Issue Date.\n"
            + "Please pick a return date that comes after the issue date.");
        this.issueDate  = issueDate;
        this.returnDate = returnDate;
    }

    public Date getIssueDate()  { return issueDate;  }
    public Date getReturnDate() { return returnDate; }
}

class NullSelectionException extends Exception {
    public NullSelectionException(String fieldName) {
        super("No selection made for: " + fieldName + ".\nPlease choose an option.");
    }
}

public class GA extends JFrame {

    private static final long   serialVersionUID = 1L;
    private static final String DATE_FORMAT      = "dd/MM/yyyy";

    private JPanel     contentPane;
    private JTextField textFieldName;
    private JTextField textFieldRollNo;
    private JTextField textFieldTitle;

    private JSpinner spinnerIssueDate;
    private JSpinner spinnerReturnDate;

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            try {
                GA frame = new GA();
                frame.setVisible(true);
            }
            catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    public GA() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setTitle("Library Management System");
        setBounds(100, 100, 532, 510);
        contentPane = new JPanel();
        contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
        setContentPane(contentPane);
        contentPane.setLayout(null);

        addBoldLabel("Library Management System", 155, 11, 210, 20);
        addBoldLabel("Student Information",         45, 42, 140, 20);
        addBoldLabel("Book Information",            341, 42, 140, 20);

        addBoldLabel("Student Name :",  10,  85,  99, 20);
        addBoldLabel("Roll Number :",   10, 127,  90, 20);

        addBoldLabel("Book Title :",   283,  85,  77, 20);
        addBoldLabel("Category :",     283, 127,  77, 20);
        addBoldLabel("Book Type :",    283, 171,  77, 20);

        addBoldLabel("Issue Date :",    10, 218,  77, 20);
        addBoldLabel("Return Date :",  283, 218,  90, 20);

        addHintLabel("(dd/MM/yyyy)",  84, 240, 116, 16);
        addHintLabel("(dd/MM/yyyy)", 368, 240, 116, 16);

        addBoldLabel("Remarks :",       10, 275,  71, 20);

        textFieldName   = addTextField(109,  85, 116);
        textFieldRollNo = addTextField(109, 127, 116);
        textFieldTitle  = addTextField(362,  85, 116);

        JComboBox<String> categoryComboBox = new JComboBox<>();
        categoryComboBox.setFont(new Font("Times New Roman", Font.BOLD | Font.ITALIC, 12));
        categoryComboBox.setModel(new DefaultComboBoxModel<>(
                new String[]{"-- Select One --", "Programming", "AI", "Databases", "Networking"}));
        categoryComboBox.setBounds(362, 127, 124, 22);
        contentPane.add(categoryComboBox);

        JRadioButton rdbtnOld = new JRadioButton("Old");
        JRadioButton rdbtnNew = new JRadioButton("New");
        rdbtnOld.setBounds(366, 171, 48, 23);
        rdbtnNew.setBounds(424, 171, 62, 23);
        contentPane.add(rdbtnOld);
        contentPane.add(rdbtnNew);

        ButtonGroup group = new ButtonGroup();
        group.add(rdbtnOld);
        group.add(rdbtnNew);

        JSeparator separator = new JSeparator(JSeparator.VERTICAL);
        separator.setBackground(UIManager.getColor("Button.focus"));
        separator.setForeground(UIManager.getColor("Button.focus"));
        separator.setBounds(260, 35, 2, 220);
        contentPane.add(separator);

        SpinnerDateModel issueDateModel = new SpinnerDateModel(
                new Date(),
                null,
                null,
                Calendar.DAY_OF_MONTH);
        spinnerIssueDate = new JSpinner(issueDateModel);
        JSpinner.DateEditor issueEditor =
                new JSpinner.DateEditor(spinnerIssueDate, DATE_FORMAT);
        spinnerIssueDate.setEditor(issueEditor);
        spinnerIssueDate.setBounds(88, 218, 116, 22);
        contentPane.add(spinnerIssueDate);

        Calendar tomorrow = Calendar.getInstance();
        tomorrow.add(Calendar.DAY_OF_MONTH, 1);

        SpinnerDateModel returnDateModel = new SpinnerDateModel(
                tomorrow.getTime(),
                null,
                null,
                Calendar.DAY_OF_MONTH);
        spinnerReturnDate = new JSpinner(returnDateModel);
        JSpinner.DateEditor returnEditor =
                new JSpinner.DateEditor(spinnerReturnDate, DATE_FORMAT);
        spinnerReturnDate.setEditor(returnEditor);
        spinnerReturnDate.setBounds(374, 218, 116, 22);
        contentPane.add(spinnerReturnDate);

        JTextArea textAreaRemarks = new JTextArea();
        textAreaRemarks.setBounds(84, 275, 202, 65);
        contentPane.add(textAreaRemarks);

        JButton btnIssue = new JButton("Issue Book");
        btnIssue.setBounds(63, 420, 108, 28);
        contentPane.add(btnIssue);

        btnIssue.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {

                boolean operationSucceeded = false;

                try {
                    String name    = textFieldName.getText().trim();
                    String rollNo  = textFieldRollNo.getText().trim();
                    String title   = textFieldTitle.getText().trim();
                    String remarks = textAreaRemarks.getText().trim();
                    Object category = categoryComboBox.getSelectedItem();

                    if (name.isEmpty())   throw new EmptyFieldException("Student Name");
                    if (rollNo.isEmpty()) throw new EmptyFieldException("Roll Number");
                    if (title.isEmpty())  throw new EmptyFieldException("Book Title");

                    if (!rollNo.matches("\\d+")) {
                        throw new InvalidRollNumberException(rollNo);
                    }

                    long rollNoNumeric;
                    try {
                        rollNoNumeric = Long.parseLong(rollNo);
                        
                        if (rollNoNumeric <= 0) {
                            throw new NumberFormatException(
                                    "Roll number must be a positive integer.");
                        }
                    }
                    catch (NumberFormatException nfe) {
                        throw new NumberFormatException(
                                "Roll Number Error: " + nfe.getMessage());
                    }

                    if (category == null || category.toString().equals("-- Select One --")) {
                        throw new NullSelectionException("Book Category");
                    }

                    String type;
                    
                    if (rdbtnOld.isSelected()) {
                        type = "Old Edition";
                    }
                    else if (rdbtnNew.isSelected()) {
                        type = "New Edition";
                    }
                    else {
                        throw new NullSelectionException("Book Type");
                    }

                    Date issueDate  = (Date) spinnerIssueDate.getValue();
                    Date returnDate = (Date) spinnerReturnDate.getValue();

                    if (!returnDate.after(issueDate)) {
                        throw new InvalidDateException(issueDate, returnDate);
                    }

                    SimpleDateFormat sdf = new SimpleDateFormat(DATE_FORMAT);
                    String issueDateStr  = sdf.format(issueDate);
                    String returnDateStr = sdf.format(returnDate);

                    operationSucceeded = true;
                    JOptionPane.showMessageDialog(null,
                            "Book Issued Successfully!\n\n"
                            + "Student Name : " + name          + "\n"
                            + "Roll Number  : " + rollNo        + "\n"
                            + "Book Title   : " + title         + "\n"
                            + "Category     : " + category      + "\n"
                            + "Book Type    : " + type          + "\n"
                            + "Issue Date   : " + issueDateStr  + "\n"
                            + "Return Date  : " + returnDateStr + "\n"
                            + "Remarks      : " + remarks,
                            "Success",
                            JOptionPane.INFORMATION_MESSAGE);
                }
                catch (EmptyFieldException ex) {
                    JOptionPane.showMessageDialog(null,
                            ex.getMessage(),
                            "Empty Field", JOptionPane.WARNING_MESSAGE);

                }
                catch (InvalidRollNumberException ex) {
                    JOptionPane.showMessageDialog(null,
                            ex.getMessage(),
                            "Invalid Roll Number", JOptionPane.ERROR_MESSAGE);

                }
                catch (InvalidDateException ex) {
                    SimpleDateFormat sdf = new SimpleDateFormat(DATE_FORMAT);
                    JOptionPane.showMessageDialog(null,
                            ex.getMessage()
                            + "\n\nIssue Date  : " + sdf.format(ex.getIssueDate())
                            + "\nReturn Date : " + sdf.format(ex.getReturnDate()),
                            "Invalid Date Range", JOptionPane.ERROR_MESSAGE);

                }
                catch (NullSelectionException ex) {
                    JOptionPane.showMessageDialog(null,
                            ex.getMessage(),
                            "Selection Required", JOptionPane.WARNING_MESSAGE);

                }
                catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(null,
                            ex.getMessage(),
                            "Number Format Error", JOptionPane.ERROR_MESSAGE);

                }
                catch (Exception ex) {
                    JOptionPane.showMessageDialog(null,
                            "An unexpected error occurred:\n" + ex.getMessage(),
                            "Unexpected Error", JOptionPane.ERROR_MESSAGE);

                }
                finally {
                    String status = operationSucceeded
                            ? "Operation Completed Successfully."
                            : "Operation Completed with errors. Please review the form.";
                    JOptionPane.showMessageDialog(null,
                            status,
                            "Operation Status", JOptionPane.PLAIN_MESSAGE);
                }
            }
        });

        JButton btnReset = new JButton("Reset");
        btnReset.setBounds(210, 420, 89, 28);
        contentPane.add(btnReset);

        btnReset.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                try {
                    textFieldName.setText("");
                    textFieldRollNo.setText("");
                    textFieldTitle.setText("");
                    categoryComboBox.setSelectedIndex(0);
                    group.clearSelection();
                    textAreaRemarks.setText("");

                    spinnerIssueDate.setValue(new Date());
                    Calendar tmr = Calendar.getInstance();
                    tmr.add(Calendar.DAY_OF_MONTH, 1);
                    spinnerReturnDate.setValue(tmr.getTime());

                }
                finally {
                    JOptionPane.showMessageDialog(null,
                            "Operation Completed. Form has been reset.",
                            "Reset", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        });

        JButton btnExit = new JButton("Exit");
        btnExit.setBounds(355, 420, 89, 28);
        contentPane.add(btnExit);

        btnExit.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                try {
                    int confirm = JOptionPane.showConfirmDialog(null,
                            "Are you sure you want to exit?",
                            "Confirm Exit", JOptionPane.YES_NO_OPTION);
                    if (confirm == JOptionPane.YES_OPTION) {
                        System.exit(0);
                    }
                }
                catch (Exception ex) {
                    JOptionPane.showMessageDialog(null,
                            "Error while exiting: " + ex.getMessage(),
                            "Exit Error", JOptionPane.ERROR_MESSAGE);
                }
                finally {
                    System.out.println("Operation Completed: Exit dialog handled.");
                }
            }
        });
    }

    private void addBoldLabel(String text, int x, int y, int w, int h) {
        JTextPane pane = new JTextPane();
        pane.setText(text);
        pane.setFont(new Font("Times New Roman", Font.BOLD, 13));
        pane.setBackground(UIManager.getColor("Button.background"));
        pane.setEditable(false);
        pane.setBounds(x, y, w, h);
        contentPane.add(pane);
    }

    private void addHintLabel(String text, int x, int y, int w, int h) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Times New Roman", Font.ITALIC, 10));
        lbl.setForeground(Color.GRAY);
        lbl.setBounds(x, y, w, h);
        contentPane.add(lbl);
    }

    private JTextField addTextField(int x, int y, int w) {
        JTextField field = new JTextField();
        field.setColumns(10);
        field.setBounds(x, y, w, 20);
        contentPane.add(field);
        return field;
    }
}