package com.example.demo.utils;

import org.springframework.stereotype.Component;

@Component
public class Base62Encoder {
    
    private static final String ALPHABET = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final int BASE = ALPHABET.length();

    public String encode(long id){
        if (id <= 0) {
            throw new IllegalArgumentException("ID must be positive");
        }

        StringBuilder sb = new StringBuilder();
        while (id > 0){
            int remainder = (int) (id % BASE);
            sb.append(ALPHABET.charAt(remainder));
            id /= BASE;
        }

        return sb.reverse().toString();
    }

    public long decode(String shortCode) {
        if(shortCode == null || shortCode.isEmpty()) {
            throw new IllegalArgumentException("Short code cannot be null or empty");
        }

        long id = 0;
        for (int i=0; i<shortCode.length(); i++){
            char c = shortCode.charAt(i);
            int charIndex = ALPHABET.indexOf(c);

            if(charIndex == -1){
                throw new IllegalArgumentException("Invalid Base62 character: " + c);
            }

            id = id * BASE + charIndex;
        }
        return id;
    }
}
