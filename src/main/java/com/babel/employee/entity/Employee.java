package com.babel.employee.entity;

import com.babel.employee.entity.enums.Gender;
import com.babel.employee.util.AgeCalculator;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.PrePersist;
import javax.persistence.PreUpdate;
import javax.persistence.Table;
import javax.persistence.Version;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

import static com.babel.employee.constants.PersistenceConstants.EMPLOYEES_TABLE;
import static com.babel.employee.constants.PersistenceConstants.GENDER_MAX_LENGTH;
import static com.babel.employee.constants.PersistenceConstants.JOB_TITLE_MAX_LENGTH;
import static com.babel.employee.constants.PersistenceConstants.NAME_MAX_LENGTH;

@Entity
@Table(name = EMPLOYEES_TABLE)
@Getter
@Setter
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = NAME_MAX_LENGTH)
    private String firstName;

    @Column(length = NAME_MAX_LENGTH)
    private String middleName;

    @Column(nullable = false, length = NAME_MAX_LENGTH)
    private String paternalLastName;

    @Column(length = NAME_MAX_LENGTH)
    private String maternalLastName;

    @Column(nullable = false)
    private Integer age;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = GENDER_MAX_LENGTH)
    private Gender gender;

    @Column(nullable = false)
    private LocalDate birthDate;

    @Column(nullable = false, length = JOB_TITLE_MAX_LENGTH)
    private String jobTitle;

    @Column(nullable = false, updatable = false)
    private LocalDateTime registrationDate;

    @Column(nullable = false)
    private Boolean active;

    @Version
    @Column(nullable = false)
    private Long version;

    @PrePersist
    void onCreate() {
        this.registrationDate = LocalDateTime.now(ZoneOffset.UTC);
        if (this.active == null) {
            this.active = Boolean.TRUE;
        }
        refreshAge();
    }

    @PreUpdate
    void onUpdate() {
        refreshAge();
    }

    private void refreshAge() {
        if (this.birthDate != null) {
            this.age = AgeCalculator.calculate(this.birthDate);
        }
    }
}
