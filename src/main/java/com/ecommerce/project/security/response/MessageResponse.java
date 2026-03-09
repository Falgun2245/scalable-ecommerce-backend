package com.ecommerce.project.security.response;

import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class MessageResponse extends RuntimeException{

    String message;

    public MessageResponse(String message) {
        super(String.format("%s",message));
        this.message=message;
    }
}