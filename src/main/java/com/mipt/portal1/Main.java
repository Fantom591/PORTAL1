package com.mipt.portal1;

import com.mipt.portal1.Controller.PostgreSQL;
import com.mipt.portal1.Controller.ViewController;
import com.mipt.portal1.model.User;
import com.mipt.portal1.service.AuthenticationService;
import com.mipt.portal1.util.InputReader;

public class Main {
    public static void main(String[] args) {
        do {
            User user = AuthenticationService.start();
            if (user == null) {
                return;
            }
            ViewController viewController = new ViewController(user);
            viewController.mainMenu();
        } while (true);
    }
}
