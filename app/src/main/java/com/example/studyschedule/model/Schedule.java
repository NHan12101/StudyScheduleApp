package com.example.studyschedule.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "schedules")
public class Schedule {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private String subject;
    private String room;
    private String day;
    private String time;

    public Schedule(String subject, String room,
                    String day, String time) {
        this.subject = subject;
        this.room = room;
        this.day = day;
        this.time = time;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getSubject() {
        return subject;
    }

    public String getRoom() {
        return room;
    }

    public String getDay() {
        return day;
    }

    public String getTime() {
        return time;
    }
}