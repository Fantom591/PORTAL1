package org.example;


public class Main {
    public static void main(String[] args) {
        while (true) {
            User user = Authorization.start();
            if (user == null) {
                return;
            }
        }
    }
}
