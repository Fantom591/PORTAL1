package com.mipt.portal1;

import com.mipt.portal1.controller.ViewController;
import com.mipt.portal1.model.User;
import com.mipt.portal1.service.AuthenticationService;

public class Main {
    public static void main(String[] args) {
        do {
            User user;
            try{
            user = AuthenticationService.start();
            } catch (Exception e) {
                System.out.println("Извинити возникла ошибка порубуйте ещё раз");
                continue;
            }
            if (user == null) {
                continue;
            }
            ViewController viewController = new ViewController(user);
            viewController.mainMenu();
        } while (true);
    }
}
