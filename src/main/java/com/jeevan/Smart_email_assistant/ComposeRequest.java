package com.jeevan.Smart_email_assistant;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
public class ComposeRequest {
    private String prompt;
    private String tone;
}
