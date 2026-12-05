package com.vbs.demo.controllers;

import com.vbs.demo.dto.TransactionsDto;
import com.vbs.demo.dto.TransferDto;
import com.vbs.demo.models.Transactions;
import com.vbs.demo.models.User;
import com.vbs.demo.repositories.TransactionsRepo;
import com.vbs.demo.repositories.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin(origins = "*")
public class TransactionsController {
    @Autowired
    UserRepo userRepo;
    @Autowired
    TransactionsRepo transactionsRepo;

    @PostMapping("/deposit")
    public String deposit(@RequestBody TransactionsDto obj) {
        User user = userRepo.findById(obj.getId()).orElseThrow(() -> new RuntimeException("User not found"));
        double newBalance = user.getBalance() + obj.getAmount();
        user.setBalance(newBalance);
        userRepo.save(user);

        Transactions t = new Transactions();
        t.setAmount(obj.getAmount());
        t.setCurrBalance(newBalance);
        t.setDescription("Rs" + obj.getAmount() + " Deposited successfully");
        t.setUserId(obj.getId());

        transactionsRepo.save(t);

        return "Deposited Successfully";
    }

    @PostMapping("/withdraw")
    public String withdraw(@RequestBody TransactionsDto obj) {
        User user = userRepo.findById(obj.getId()).orElseThrow(() -> new RuntimeException("User not found"));

        if(user.getBalance() < obj.getAmount()) {
            return "Balance insufficient";
        }
            double newBalance = user.getBalance() - obj.getAmount();
            user.setBalance(newBalance);
            userRepo.save(user);

            Transactions t = new Transactions();
            t.setAmount(obj.getAmount());
            t.setCurrBalance(newBalance);
            t.setDescription("Rs" + obj.getAmount() + " Withdrawal successfully");
            t.setUserId(obj.getId());

            transactionsRepo.save(t);

            return "Withdrawal Successfully";
    }

    @PostMapping("/transfer")
    public String transfer(@RequestBody TransferDto obj) {
        User sender = userRepo.findById(obj.getId()).orElseThrow(() -> new RuntimeException("User not found"));
        User rec = userRepo.findByUsername(obj.getUsername());

        if(rec == null) return "Receiver not found";
        if(obj.getAmount() < 0) return "Invalid amount";
        if(sender.getId() == rec.getId()) return "Self transfer not allowed";
        double sbalance = sender.getBalance() - obj.getAmount();
        if(sbalance < 0) return "Insufficient balance";
        sender.setBalance(sbalance);
        rec.setBalance(rec.getBalance() + obj.getAmount());

        userRepo.save(sender);
        userRepo.save(rec);

        Transactions t1 = new Transactions();
        t1.setAmount(obj.getAmount());
        t1.setCurrBalance(sbalance);
        t1.setDescription("Rs " + obj.getAmount() + " Sent to " + rec.getUsername());
        t1.setUserId(sender.getId());

        Transactions t2 = new Transactions();
        t2.setAmount(obj.getAmount());
        t2.setCurrBalance(rec.getBalance());
        t2.setDescription("Rs " + obj.getAmount() + " Received from " + sender.getUsername());
        t2.setUserId(rec.getId());

        transactionsRepo.save(t1);
        transactionsRepo.save(t2);

        return "Transferred Successfully";
    }

    @GetMapping("/passbook/{id}")
    public List<Transactions> getPassbook(@PathVariable int id) {
        return transactionsRepo.findAllByUserId(id);
    }
}
