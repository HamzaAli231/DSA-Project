
package com.cafegaming.backend.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.cafegaming.backend.model.WaitingQueue;
import com.cafegaming.backend.repository.WaitingQueueRepository;
import com.cafegaming.backend.repository.CustomerRepository;

@Service
public class WaitingQueueService {

    private final WaitingQueueRepository repository;
    private final CustomerRepository customerRepository;

    public WaitingQueueService(
            WaitingQueueRepository repository,
            CustomerRepository customerRepository) {
        this.repository = repository;
        this.customerRepository = customerRepository;
    }

    public List<WaitingQueue> getAllQueueEntries() {
        return repository.findAll();
    }

    public WaitingQueue getQueueEntryById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Queue entry not found."));
    }

    public List<WaitingQueue> getWaitingQueueByType(String type) {
        validateStationType(type);
        return repository.findWaitingByType(type);
    }

    public int addToQueue(WaitingQueue queue) {
        if (queue == null ||
                queue.getCustomerId() == null ||
                queue.getQueuePosition() == null ||
                queue.getQueuePosition() <= 0) {
            throw new IllegalArgumentException(
                    "Customer ID and a positive queue position are required.");
        }

        validateStationType(queue.getStationType());

        customerRepository.findById(queue.getCustomerId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Customer does not exist."));

        queue.setQueueStatus("WAITING");

        return repository.save(queue);
    }


    public int updateQueueEntry(Long id, WaitingQueue queue) {
        getQueueEntryById(id);

        if (queue == null || queue.getCustomerId() == null ||
                queue.getQueuePosition() == null || queue.getQueuePosition() <= 0) {
            throw new IllegalArgumentException(
                    "Customer ID and a positive queue position are required.");
        }

        validateStationType(queue.getStationType());
        validateQueueStatus(queue.getQueueStatus());

        customerRepository.findById(queue.getCustomerId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Customer does not exist."));

        return repository.update(id, queue);
    }

    public int updateQueueStatus(Long id, String status) {
        getQueueEntryById(id);
        validateQueueStatus(status);

        return repository.updateStatus(id, status.toUpperCase());
    }

    public int removeFromQueue(Long id) {
        getQueueEntryById(id);
        return repository.deleteById(id);
    }

    private void validateStationType(String type) {
        if (type == null ||
                (!type.equalsIgnoreCase("PC") &&
                 !type.equalsIgnoreCase("PS5"))) {
            throw new IllegalArgumentException(
                    "Station type must be PC or PS5.");
        }
    }

    private void validateQueueStatus(String status) {
        if (status == null ||
                (!status.equalsIgnoreCase("WAITING") &&
                 !status.equalsIgnoreCase("ASSIGNED") &&
                 !status.equalsIgnoreCase("CANCELLED"))) {
            throw new IllegalArgumentException(
                    "Invalid queue status.");
        }
    }
}
