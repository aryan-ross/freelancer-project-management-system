package util;

import javax.swing.*;
import javax.swing.table.TableModel;
import java.awt.Component;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

/** Export any table's visible model data to a CSV file chosen by the user. */
public class CsvExport {

    private CsvExport() {}

    /**
     * Ask where to save, then write headers + all model rows as CSV.
     * Shows a friendly success/failure dialog. Returns true if written.
     */
    public static boolean exportTable(Component parent, JTable table, String suggestedName) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export to CSV");
        chooser.setSelectedFile(new File(suggestedName));
        if (chooser.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) {
            return false;
        }
        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".csv")) {
            file = new File(file.getAbsolutePath() + ".csv");
        }
        TableModel model = table.getModel();
        try (PrintWriter out = new PrintWriter(new FileWriter(file))) {
            StringBuilder header = new StringBuilder();
            for (int col = 0; col < model.getColumnCount(); col++) {
                if (col > 0) header.append(',');
                header.append(escape(model.getColumnName(col)));
            }
            out.println(header);
            for (int row = 0; row < model.getRowCount(); row++) {
                StringBuilder line = new StringBuilder();
                for (int col = 0; col < model.getColumnCount(); col++) {
                    if (col > 0) line.append(',');
                    Object value = model.getValueAt(row, col);
                    line.append(escape(value == null ? "" : value.toString()));
                }
                out.println(line);
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(parent,
                    "Could not write the CSV file:\n" + e.getMessage(),
                    "Export failed", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        JOptionPane.showMessageDialog(parent,
                "Exported " + model.getRowCount() + " row(s) to:\n" + file.getAbsolutePath(),
                "Export complete", JOptionPane.INFORMATION_MESSAGE);
        return true;
    }

    private static String escape(String value) {
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
