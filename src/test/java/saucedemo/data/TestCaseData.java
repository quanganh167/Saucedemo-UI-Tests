package saucedemo.data;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

public record TestCaseData(Map<String, String> cells) {

    public String value(String column) {
        if (!cells.containsKey(column)) {
            throw new IllegalArgumentException("Thiếu cột " + column + " ở " + id());
        }
        return cells.get(column);
    }

    public String id() {
        return cells.getOrDefault("CaseId", "(chưa có mã)");
    }

    public List<String> codes(String column) {
        String text = value(column);
        return text.isBlank() ? List.of() : Arrays.stream(text.split(",", -1)).map(String::strip).toList();
    }

    @Override
    public String toString() {
        return id() + " – " + value("Description");
    }
}
