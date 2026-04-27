package com.ur.socketcst.client;

import com.ur.socketcst.common.DepartmentCatalog;
import com.ur.socketcst.common.PersonRecord;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

public final class DirectoryTableModel extends AbstractTableModel {
    private static final String[] COLUMNS = {
            "Dept No.",
            "Department",
            "First Name",
            "Last Name",
            "Phone Number",
            "Email Address"
    };

    private final List<PersonRecord> records = new ArrayList<>();

    @Override
    public int getRowCount() {
        return records.size();
    }

    @Override
    public int getColumnCount() {
        return COLUMNS.length;
    }

    @Override
    public String getColumnName(int column) {
        return COLUMNS[column];
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        PersonRecord record = records.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> record.getDepartmentNumber();
            case 1 -> DepartmentCatalog.departmentName(record.getDepartmentNumber());
            case 2 -> record.getFirstName();
            case 3 -> record.getLastName();
            case 4 -> record.getPhoneNumber();
            case 5 -> record.getEmailAddress();
            default -> "";
        };
    }

    public void setRecords(List<PersonRecord> newRecords) {
        records.clear();
        records.addAll(newRecords);
        fireTableDataChanged();
    }

    public PersonRecord getRecordAt(int rowIndex) {
        return records.get(rowIndex);
    }
}
