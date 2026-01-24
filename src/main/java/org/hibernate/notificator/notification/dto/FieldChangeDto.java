package org.hibernate.notificator.notification.dto;

public class FieldChangeDto {

    private String oldField;

    private String newField;

    public FieldChangeDto() {
    }

    public FieldChangeDto(
            String oldField,
            String newField
    ) {
        this.oldField = oldField;
        this.newField = newField;
    }

    public String getOldField() {
        return oldField;
    }

    public void setOldField(String oldField) {
        this.oldField = oldField;
    }

    public String getNewField() {
        return newField;
    }

    public void setNewField(String newField) {
        this.newField = newField;
    }
}
