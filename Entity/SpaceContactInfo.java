package com.kannan.project.DeskHub.Entity;

import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Embeddable
public class SpaceContactInfo {

    private String address;
    private String phoneNumber;
    private String email;
    private String location; // Google Maps link or coordinates
}
