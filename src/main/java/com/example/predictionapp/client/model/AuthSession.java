package com.example.predictionapp.client.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AuthSession {
    private String token;
    private String username;
}
