    package com.MEALONE.KIYUM.model;

    import jakarta.persistence.*;

    import java.time.DayOfWeek;
    import java.time.LocalTime;

    @Entity
    @Table(name = "classes")
    public class ClassSession {
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;
        @Column(nullable = false)
        private String course;
        @Column(nullable = false)
        @Enumerated(EnumType.STRING)
        private DayOfWeek day;
        @Column(nullable = false)
        private LocalTime startTime;
        @Column(nullable = false)
        private LocalTime endTime;
        private String venue;

        public ClassSession() {
        }

        public Long getId() {
            return id;
        }


        public String getVenue() {
            return venue;
        }

        public void setVenue(String venue) {
            this.venue = venue;
        }

        public LocalTime getEndTime() {
            return endTime;
        }

        public void setEndTime(LocalTime endTime) {
            this.endTime = endTime;
        }

        public LocalTime getStartTime() {
            return startTime;
        }

        public void setStartTime(LocalTime startTime) {
            this.startTime = startTime;
        }

        public DayOfWeek getDay() {
            return day;
        }

        public void setDay(DayOfWeek day) {
            this.day = day;
        }

        public String getCourse() {
            return course;
        }

        public void setCourse(String course) {
            this.course = course;
        }
    }

