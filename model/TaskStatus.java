package model;

public enum TaskStatus {
    TODO,
    IN_PROGRESS,
    DONE;

    @Override
    public String toString() {
        return name();
    }
}
