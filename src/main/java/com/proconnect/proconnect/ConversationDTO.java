package com.proconnect.proconnect;

public class ConversationDTO {
    private Long id;
    private String name;
    private String role; // "USER" or "PROFESSIONAL"

    public ConversationDTO(Long id, String name, String role) {
        this.id = id;
        this.name = name;
        this.role = role;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getRole() { return role; }
}
