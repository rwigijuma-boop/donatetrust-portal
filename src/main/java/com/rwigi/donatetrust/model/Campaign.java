package com.rwigi.donatetrust.model;

import jakarta.persistence.*;

@Entity
@Table(name = "campaigns")
public class Campaign {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "image_url", length = 500)
    private String imageUrl;

    @Column(name = "target_amount", nullable = false)
    private Double targetAmount;

    @Column(name = "raised_amount")
    private Double raisedAmount = 0.0;

    @Column(name = "backers_count")
    private Integer backersCount = 0;

    @Column(name = "days_left")
    private Integer daysLeft = 30;

    public Campaign() {}

    // Getters na Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public Double getTargetAmount() { return targetAmount; }
    public void setTargetAmount(Double targetAmount) { this.targetAmount = targetAmount; }

    public Double getRaisedAmount() { return raisedAmount; }
    public void setRaisedAmount(Double raisedAmount) { this.raisedAmount = raisedAmount; }

    public Integer getBackersCount() { return backersCount; }
    public void setBackersCount(Integer backersCount) { this.backersCount = backersCount; }

    public Integer getDaysLeft() { return daysLeft; }
    public void setDaysLeft(Integer daysLeft) { this.daysLeft = daysLeft; }
}