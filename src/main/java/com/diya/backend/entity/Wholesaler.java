package com.diya.backend.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.UUID;
import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;

@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "id")
@JsonIgnoreProperties({ "hibernateLazyInitializer", "handler" })
@Entity
@Table(name = "wholesaler_profiles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Wholesaler {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @OneToOne
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(nullable = false, unique = true)
    private String handle;

    @Column(nullable = false)
    private String businessName;

    private String gstin;
    private String address;
    private String city;
    private String state;
    private String pincode;
    private String phoneContact;
    private String logoUrl;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    private VisibilityMode visibilityMode = VisibilityMode.PUBLIC;

    @Builder.Default
    private Integer invoiceSequence = 0;

    public enum VisibilityMode {
        PUBLIC, PRIVATE
    }
}
