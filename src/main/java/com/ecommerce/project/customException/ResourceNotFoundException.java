package com.ecommerce.project.customException;

public class ResourceNotFoundException extends RuntimeException{

    String resourceName;
    String filed;
    Long filedId;
    String filedName;


    public ResourceNotFoundException(){

    }
    public ResourceNotFoundException(String resourceName, String filed, String filedName) {
        super(String.format("%s not found with %s: %s",resourceName,filed,filedName)); // Category not found with id
        this.filedName = filedName;
        this.resourceName = resourceName;
        this.filed = filed;
    }

    public ResourceNotFoundException(String resourceName, String filed, Long filedId) {
        super(String.format("%s not found with %s: %d",resourceName,filed,filedId));
        this.filed = filed;
        this.resourceName = resourceName;
        this.filedId=filedId;
    }
}
