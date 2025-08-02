package com.nishikatakagi.ProductDigital.model;
import java.util.Date;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.experimental.FieldDefaults;

@Entity
@Data
@Table(name = "feedbacks")
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Feedback {
    public Feedback() {
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    int id;
    @ManyToOne
    @JoinColumn(name = "created_by")
    User createdBy;
    Integer rating;
    @Column(columnDefinition = "TEXT")
    String feedbackContent;
    Date createdDate;
    String status;
    @Column(columnDefinition = "TEXT")
    String answerContent;
    Date answeredDate;
    @ManyToOne
    @JoinColumn(name = "answered_by")
    User answeredBy;
}
