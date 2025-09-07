package com.example.ecommercecore.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Getter
@Setter
@Entity
@Table(name = "daily_checkins", schema = "public")
public class DailyCheckin {
    @EmbeddedId
    private DailyCheckinId id;

    @MapsId("userId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @NotNull
    @ColumnDefault("0")
    @Column(name = "coins_earned", nullable = false)
    private Integer coinsEarned;

    @NotNull
    @ColumnDefault("1")
    @Column(name = "streak_count", nullable = false)
    private Integer streakCount;

    @ColumnDefault("false")
    @Column(name = "bonus_applied")
    private Boolean bonusApplied;

}