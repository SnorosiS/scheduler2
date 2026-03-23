package com.example.scheduler.Validation.Group;

public enum ValidationGroup {
    AddPotentialDate(AddPotentialDate.class),
    AddEntryUser(AddEntryUser.class);

    private final Class<?> groupClass;

    ValidationGroup(Class<?> groupClass) {
        this.groupClass = groupClass;
    }

    public Class<?> getGroupClass() {
        return groupClass;
    }
}
