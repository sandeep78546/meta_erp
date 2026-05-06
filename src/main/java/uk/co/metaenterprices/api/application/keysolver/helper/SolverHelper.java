package uk.co.metaenterprices.api.application.keysolver.helper;

import java.util.Map;

public class SolverHelper {

    private Map<String, String> replacements;

    public SolverHelper() {
    }

    public SolverHelper(Map<String, String> replacements) {
        this.replacements = replacements;
    }

    public void setReplacements(Map<String, String> replacements) {
        this.replacements = replacements;
    }

    private String getValueOrEmpty(String value) {
        return value != null ? value : "";
    }

    public void putValue(String key, String value) {
        this.replacements.put(key, this.getValueOrEmpty(value));
    }
}
