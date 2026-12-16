package com.example.demo.model;

public class Lesson {
    private String time;
    private String subject;
    private String room;
    private String teacher;
    private int week;

    public Lesson(String time, String subject, String room, String teacher, int week) {
        this.time = time;
        this.subject = subject;
        this.room = room;
        this.teacher = teacher;
        this.week = week;
    }

    public String getTime() { return time; }

    @Override
    public String toString() {
        String roomPart = (room != null && !room.isEmpty()) ? "ауд. " + room : "ауд. не указана";
        String teacherPart = (teacher != null && !teacher.isEmpty()) ? ", " + teacher : "";
        return time + " - " + subject + " (" + roomPart + teacherPart + ")";
    }
}