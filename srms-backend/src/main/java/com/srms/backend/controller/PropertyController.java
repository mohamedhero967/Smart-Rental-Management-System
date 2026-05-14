package com.srms.backend.controller;

import com.srms.backend.model.PropertyEntity;
import com.srms.backend.repository.PropertyRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/properties") // ده الرابط اللي هنستخدمه
public class PropertyController {

    private final PropertyRepository repository;

    public PropertyController(PropertyRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/all") // لما تفتح اللينك ده يرجعلك كل الشقق
    public List<PropertyEntity> getAllProperties() {
        return repository.findAll();
    }

    @PostMapping("/add") // لما تحب تضيف شقة جديدة
    public PropertyEntity addProperty(@RequestBody PropertyEntity property) {
        return repository.save(property);
    }
}