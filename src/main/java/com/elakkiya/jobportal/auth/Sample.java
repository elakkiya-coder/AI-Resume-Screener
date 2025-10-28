package com.elakkiya.jobportal.auth;

import lombok.Data;

@Data
public class Sample {
    private String name;
    private String email;

    public static void main(String[] args) {
        Sample test = new Sample();
        test.setName("Elakkiya");
        test.setEmail("test@gmail.com");
        System.out.println(test.getName());
        System.out.println(test.getEmail());
    }
}
