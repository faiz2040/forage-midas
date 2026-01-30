package com.jpmc.midascore.controller;

import com.jpmc.midascore.entity.UserRecord;
import com.jpmc.midascore.foundation.Balance;
import com.jpmc.midascore.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class BalanceController {

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/balance")
    public Balance getBalance(@RequestParam long userId) {
        // Passing 'long' userId ensures we use the custom method
        UserRecord user = userRepository.findById(userId);

        if (user != null) {
            Balance b = new Balance();
            b.setAmount(user.getBalance());
            return b;
        } else {
            Balance b = new Balance();
            b.setAmount(0f);
            return b;
        }
    }
}