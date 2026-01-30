package com.jpmc.midascore.component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jpmc.midascore.entity.TransactionRecord;
import com.jpmc.midascore.entity.UserRecord;
import com.jpmc.midascore.foundation.Incentive;
import com.jpmc.midascore.foundation.Transaction;
import com.jpmc.midascore.repository.TransactionRecordRepository;
import com.jpmc.midascore.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class TransactionListener {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TransactionRecordRepository transactionRecordRepository;

    @Autowired
    private RestTemplate restTemplate;

    @KafkaListener(topics = "${general.kafka-topic}", groupId = "midas")
    public void listen(String message) {
        try {
            // 1. Deserialize
            Transaction transaction = objectMapper.readValue(message, Transaction.class);

            // 2. Fetch Users
            long senderId = transaction.getSenderId();
            long recipientId = transaction.getRecipientId();

            UserRecord sender = userRepository.findById(senderId);
            UserRecord recipient = userRepository.findById(recipientId);

            // 3. Validation
            if (sender != null && recipient != null) {
                if (sender.getBalance() >= transaction.getAmount()) {

                    float transactionAmount = transaction.getAmount();

                    // --- TASK 4: CALL INCENTIVE API ---
                    ResponseEntity<Incentive> response = restTemplate.postForEntity(
                            "http://localhost:8080/incentive",
                            transaction,
                            Incentive.class
                    );

                    double incentiveAmount = 0;
                    if (response.getBody() != null) {
                        incentiveAmount = response.getBody().getAmount();
                    }

                    // 4. Update Balances
                    // Sender loses transaction amount only
                    sender.setBalance(sender.getBalance() - transactionAmount);

                    // Recipient gains transaction amount + incentive amount
                    recipient.setBalance(recipient.getBalance() + transactionAmount + (float) incentiveAmount);

                    userRepository.save(sender);
                    userRepository.save(recipient);

                    // 5. Save Record with Incentive
                    TransactionRecord record = new TransactionRecord(sender, recipient, transactionAmount);
                    record.setIncentive(incentiveAmount);
                    transactionRecordRepository.save(record);

                    System.out.println("SUCCESS: " + sender.getName() + " sent " + transactionAmount + " to " + recipient.getName());
                    System.out.println("Incentive Applied: " + incentiveAmount);
                    System.out.println("New Balance of " + recipient.getName() + ": " + recipient.getBalance());
                    System.out.println("New Balance of " + sender.getName() + ": " + sender.getBalance());

                } else {
                    System.out.println("FAILED: Insufficient funds for " + sender.getName());
                }
            } else {
                System.out.println("FAILED: User not found (Sender: " + senderId + ", Recipient: " + recipientId + ")");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}