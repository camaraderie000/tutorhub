package com.tutorhub.tutor.tutor;

import com.tutorhub.tutor.subject.Subject;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import org.hibernate.annotations.BatchSize;

@Entity
@Table(name = "tutors")
public class Tutor {

    @Id
    @Column(name = "user_id")
    private UUID userId;

    @Column(name = "display_name", nullable = false)
    private String displayName;

    private String bio;

    @Column(name = "hourly_rate", nullable = false)
    private long hourlyRate;

    @Column(nullable = false, length = 3)
    private String currency;

    @Column(nullable = false, length = 2)
    private String language;

    @Column(name = "rating_avg", nullable = false)
    private BigDecimal ratingAvg = BigDecimal.ZERO;

    @Column(name = "rating_count", nullable = false)
    private int ratingCount;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @ManyToMany
    @BatchSize(size = 50)
    @JoinTable(name = "tutor_subjects",
            joinColumns = @JoinColumn(name = "tutor_id"),
            inverseJoinColumns = @JoinColumn(name = "subject_id"))
    private Set<Subject> subjects = new HashSet<>();

    protected Tutor() {
    }

    public Tutor(UUID userId) {
        this.userId = userId;
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;
    }

    public void updateProfile(String displayName, String bio, long hourlyRate, String currency,
                              String language, Set<Subject> subjects) {
        this.displayName = displayName;
        this.bio = bio;
        this.hourlyRate = hourlyRate;
        this.currency = currency;
        this.language = language;
        this.updatedAt = Instant.now();
        this.subjects.clear();
        this.subjects.addAll(subjects);
    }

    public UUID getUserId() { return userId; }
    public String getDisplayName() { return displayName; }
    public String getBio() { return bio; }
    public long getHourlyRate() { return hourlyRate; }
    public String getCurrency() { return currency; }
    public String getLanguage() { return language; }
    public BigDecimal getRatingAvg() { return ratingAvg; }
    public int getRatingCount() { return ratingCount; }
    public Set<Subject> getSubjects() { return subjects; }
}