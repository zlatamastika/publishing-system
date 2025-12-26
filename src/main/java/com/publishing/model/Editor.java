package com.publishing.model;

import java.util.List;

public class Editor {
    private Long editorId;
    private String firstName;
    private String lastName;
    private String email;
    private List<String> assignedSubjectAreas;
    private boolean isActive;

    public Editor() {}

    public Editor(Long editorId, String firstName, String lastName,
                  String email, List<String> assignedSubjectAreas, boolean isActive) {
        this.editorId = editorId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.assignedSubjectAreas = assignedSubjectAreas;
        this.isActive = isActive;
    }

    @Override
    public String toString() {
        return firstName + " " + lastName;
    }

    public Long getEditorId() { return editorId; }
    public void setEditorId(Long editorId) { this.editorId = editorId; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public List<String> getAssignedSubjectAreas() { return assignedSubjectAreas; }
    public void setAssignedSubjectAreas(List<String> assignedSubjectAreas) { this.assignedSubjectAreas = assignedSubjectAreas; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }
}